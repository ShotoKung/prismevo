package com.example.prismevo;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = PrismEvo.ID)
public class PowerEvents {
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent e) {
        if (e.getEntity().level().isClientSide) return;

        // ดาบปรับตัวตามชนิดของเป้าหมาย
        if (e.getSource().getDirectEntity() instanceof Player attacker) {
            ItemStack sword = attacker.getMainHandItem();
            if (sword.is(PrismEvo.SWORD.get())) {
                String key = String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(e.getEntity().getType()));
                e.setAmount(e.getAmount() + 2F * Adapt.level(sword, "offense", key, 5));
                Adapt.addHit(sword, "offense", key, 5);
                if (attacker.level() instanceof ServerLevel level) {
                    int power = Adapt.level(sword, "offense", key, 5);
                    LivingEntity target = e.getEntity();
                    level.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY(0.6), target.getZ(),
                            6 + power * 6, 0.3, 0.4, 0.3, 0.1);
                }
            }
        }

        // ร่างกายปรับตัวตามชนิดของดาเมจ
        if (e.getEntity() instanceof Player player) {
            ItemStack core = Power.get(player);
            if (!core.is(PrismEvo.CORE.get()) || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
            String key = e.getSource().getMsgId();
            int before = Adapt.level(core, "defense", key, 4);
            e.setAmount(e.getAmount() * (1F - 0.2F * before));
            Adapt.addHit(core, "defense", key, 4);
            if (player instanceof net.minecraft.server.level.ServerPlayer sp) Power.save(sp, core);
            int after = Adapt.level(core, "defense", key, 4);
            if (after > before) {
                if (player.level() instanceof ServerLevel level) burst(level, player);
                player.displayClientMessage(Component.literal("วิวัฒน์! ต้านทาน " + key + " " + (after * 20) + "%"), true);
            }
        }
    }

    /** วงแหวนแสงสามชั้นตอนวิวัฒน์ */
    static void burst(ServerLevel level, Player p) {
        for (int ring = 0; ring < 3; ring++) {
            double radius = 0.8 + ring * 0.4;
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * 2 * i / 32;
                level.sendParticles(ring == 1 ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME,
                        p.getX() + Math.cos(a) * radius, p.getY() + 0.2 + ring * 0.8, p.getZ() + Math.sin(a) * radius,
                        1, 0, 0, 0, 0);
            }
        }
        level.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1F, 1.5F);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        Player p = e.player;
        if (e.phase != TickEvent.Phase.END || p.level().isClientSide || p.tickCount % 20 != 0) return;
        ItemStack core = Power.get(p);
        if (!core.is(PrismEvo.CORE.get())) return;

        int tier = Adapt.best(core, "defense", 4);
        double range = 16 + 8 * tier;
        for (Mob mob : p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(range), m -> m instanceof Enemy)) {
            mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false), p);
        }
        if (tier >= 2) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, false, false));
    }
}

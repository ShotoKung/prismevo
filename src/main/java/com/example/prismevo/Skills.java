package com.example.prismevo;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Skills {
    public static void use(ServerPlayer p, int skill) {
        if (Power.get(p).isEmpty()) return;
        if (skill == 0) wave(p);
        else if (skill == 1) nova(p);
    }

    /** คลื่นดาบ: ฟันระยะไกล 12 บล็อก */
    private static void wave(ServerPlayer p) {
        Item sword = PrismEvo.SWORD.get();
        if (!p.getMainHandItem().is(sword) || p.getCooldowns().isOnCooldown(sword)) return;
        ServerLevel level = p.serverLevel();
        Vec3 look = p.getLookAngle();
        Vec3 side = look.cross(new Vec3(0, 1, 0)).normalize();
        Set<Mob> hit = new HashSet<>();
        for (double d = 1.5; d <= 12; d += 0.75) {
            Vec3 c = p.getEyePosition().add(look.scale(d)).add(0, -0.3, 0);
            if (!level.getBlockState(net.minecraft.core.BlockPos.containing(c)).getCollisionShape(level, net.minecraft.core.BlockPos.containing(c)).isEmpty()) break;
            for (double s = -1.5; s <= 1.5; s += 0.25) {
                Vec3 q = c.add(side.scale(s)).add(look.scale(-s * s * 0.35));
                level.sendParticles(ParticleTypes.END_ROD, q.x, q.y, q.z, 1, 0, 0, 0, 0);
            }
            hit.addAll(level.getEntitiesOfClass(Mob.class, new AABB(c, c).inflate(1.5, 1, 1.5), m -> m instanceof Enemy && p.hasLineOfSight(m)));
        }
        hit.forEach(m -> m.hurt(level.damageSources().playerAttack(p), 10F));
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1F, 0.6F);
        p.getCooldowns().addCooldown(sword, 100);
    }

    /** ระเบิดผลึก: โจมตีรอบตัว 6 บล็อก */
    private static void nova(ServerPlayer p) {
        Item core = PrismEvo.CORE.get();
        if (p.getCooldowns().isOnCooldown(core)) return;
        ServerLevel level = p.serverLevel();
        for (int r = 1; r <= 6; r++) {
            for (int i = 0; i < r * 16; i++) {
                double a = Math.PI * 2 * i / (r * 16);
                level.sendParticles(r % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME,
                        p.getX() + Math.cos(a) * r, p.getY() + 0.2, p.getZ() + Math.sin(a) * r, 1, 0, 0.1, 0, 0.02);
            }
        }
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(6), m -> m instanceof Enemy && p.distanceTo(m) <= 6)) {
            m.hurt(level.damageSources().indirectMagic(p, p), 8F);
            m.knockback(1.5, p.getX() - m.getX(), p.getZ() - m.getZ());
        }
        level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 2F, 0.6F);
        p.getCooldowns().addCooldown(core, 300);
    }
}

package com.example.prismevo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/** พลังติดตัวผู้เล่น เก็บถาวร ตายแล้วไม่หาย */
@Mod.EventBusSubscriber(modid = PrismEvo.ID)
public class Power {
    public static final String KEY = "prismevo_power";

    /** คืนค่า EMPTY ถ้ายังไม่ได้ปลุกพลัง */
    public static ItemStack get(Player p) {
        CompoundTag saved = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!saved.contains(KEY)) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(PrismEvo.CORE.get());
        stack.setTag(saved.getCompound(KEY).copy());
        return stack;
    }

    public static void set(Player p, CompoundTag power) {
        CompoundTag root = p.getPersistentData();
        CompoundTag saved = root.getCompound(Player.PERSISTED_NBT_TAG);
        saved.put(KEY, power);
        root.put(Player.PERSISTED_NBT_TAG, saved);
    }

    public static void save(ServerPlayer p, ItemStack stack) {
        set(p, stack.getOrCreateTag().copy());
        Network.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), packet(p));
    }

    private static Network.SyncPacket packet(Player p) {
        return new Network.SyncPacket(p.getId(), get(p).getOrCreateTag().copy());
    }

    private static void sync(Player subject, Player receiver) {
        if (receiver instanceof ServerPlayer to && !get(subject).isEmpty()) {
            Network.CHANNEL.send(PacketDistributor.PLAYER.with(() -> to), packet(subject));
        }
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) { sync(e.getEntity(), e.getEntity()); }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) { sync(e.getEntity(), e.getEntity()); }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) { sync(e.getEntity(), e.getEntity()); }

    @SubscribeEvent
    public static void tracking(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof Player target) sync(target, e.getEntity());
    }
}

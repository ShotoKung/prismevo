package com.example.prismevo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class Network {
    public record SkillPacket(int skill) {}
    public record SyncPacket(int entityId, CompoundTag power) {}

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(PrismEvo.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public static void register() {
        CHANNEL.registerMessage(1, SyncPacket.class,
                (msg, buf) -> { buf.writeVarInt(msg.entityId()); buf.writeNbt(msg.power()); },
                buf -> new SyncPacket(buf.readVarInt(), buf.readNbt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> com.example.prismevo.client.ClientSync.apply(msg)));
                    ctx.get().setPacketHandled(true);
                });
        CHANNEL.registerMessage(0, SkillPacket.class,
                (msg, buf) -> buf.writeVarInt(msg.skill()),
                buf -> new SkillPacket(buf.readVarInt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer player = ctx.get().getSender();
                        if (player != null && player.isAlive() && !player.isSpectator()) Skills.use(player, msg.skill());
                    });
                    ctx.get().setPacketHandled(true);
                });
    }
}

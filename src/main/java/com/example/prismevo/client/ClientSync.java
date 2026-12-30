package com.example.prismevo.client;

import com.example.prismevo.Network;
import com.example.prismevo.Power;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class ClientSync {
    public static void apply(Network.SyncPacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(msg.entityId()) instanceof Player p) Power.set(p, msg.power());
    }
}

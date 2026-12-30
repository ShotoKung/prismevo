package com.example.prismevo.client;

import com.example.prismevo.Network;
import com.example.prismevo.PrismEvo;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = PrismEvo.ID, value = Dist.CLIENT)
public class Keys {
    public static final KeyMapping WAVE = new KeyMapping("key.prismevo.wave", GLFW.GLFW_KEY_R, "key.categories.prismevo");
    public static final KeyMapping NOVA = new KeyMapping("key.prismevo.nova", GLFW.GLFW_KEY_G, "key.categories.prismevo");

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        while (WAVE.consumeClick()) Network.CHANNEL.sendToServer(new Network.SkillPacket(0));
        while (NOVA.consumeClick()) Network.CHANNEL.sendToServer(new Network.SkillPacket(1));
    }
}

package com.example.prismevo.client;

import com.example.prismevo.Adapt;
import com.example.prismevo.PrismEvo;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public class Hud {
    public static void render(ForgeGui gui, GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        ItemStack core = com.example.prismevo.Power.get(mc.player);
        if (!core.is(PrismEvo.CORE.get())) return;

        g.fillGradient(6, 6, 134, 76, 0xD0101828, 0xD0261844);
        g.renderOutline(6, 6, 128, 70, 0xFF55DDFF);
        g.drawString(mc.font, "PRISM EVOLUTION", 12, 11, 0x66EEFF);

        int tier = Adapt.best(core, "defense", 4);
        for (int i = 0; i < 4; i++) {
            g.fill(12 + i * 29, 23, 38 + i * 29, 28, i < tier ? 0xFFB366FF : 0xFF333A50);
        }
        slot(g, mc, 12, PrismEvo.SWORD.get(), Keys.WAVE, partial);
        slot(g, mc, 46, PrismEvo.CORE.get(), Keys.NOVA, partial);
    }

    private static void slot(GuiGraphics g, Minecraft mc, int x, Item item, KeyMapping key, float partial) {
        g.fill(x, 34, x + 28, 62, 0xFF0B0F1C);
        g.renderOutline(x, 34, 28, 28, 0xFFB366FF);
        g.renderItem(new ItemStack(item), x + 6, 40);
        float cd = mc.player.getCooldowns().getCooldownPercent(item, partial);
        if (cd > 0) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(x + 1, 61 - (int) (26 * cd), x + 27, 61, 0xB0000000);
            g.pose().popPose();
        }
        g.drawCenteredString(mc.font, key.getTranslatedKeyMessage(), x + 14, 65, 0xFFFFFF);
    }
}

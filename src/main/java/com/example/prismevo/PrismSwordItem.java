package com.example.prismevo;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class PrismSwordItem extends SwordItem {
    public PrismSwordItem() { super(Tiers.DIAMOND, 3, -2.4F, new Item.Properties().fireResistant()); }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("ยิ่งฟันมอนชนิดเดิม ยิ่งแรง (สูงสุด +10)"));
        tip.add(Component.literal("ระดับดาบ: " + Adapt.best(stack, "offense", 5) + "/5"));
    }
}

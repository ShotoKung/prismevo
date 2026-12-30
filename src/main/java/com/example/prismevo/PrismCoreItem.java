package com.example.prismevo;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class PrismCoreItem extends Item {
    public PrismCoreItem() { super(new Item.Properties().stacksTo(1).fireResistant()); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!Power.get(player).isEmpty()) return InteractionResultHolder.fail(stack);
        if (player instanceof ServerPlayer sp) {
            Power.save(sp, stack);
            PowerEvents.burst(sp.serverLevel(), sp);
            sp.displayClientMessage(Component.literal("ปลุกพลังผลึกวิวัฒน์แล้ว!").withStyle(ChatFormatting.AQUA), true);
            if (!sp.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("คลิกขวาเพื่อรับพลังติดตัวถาวร").withStyle(ChatFormatting.AQUA));
    }
}

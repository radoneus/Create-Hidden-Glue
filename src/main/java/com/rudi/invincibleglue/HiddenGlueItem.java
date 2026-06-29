package com.rudi.invincibleglue;

import java.util.List;

import com.simibubi.create.content.contraptions.glue.SuperGlueItem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class HiddenGlueItem extends SuperGlueItem {
    public HiddenGlueItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
        TooltipFlag flag) {
        tooltip.add(Component.translatable("item.invincibleglue.invisible_super_glue.tooltip.1")
            .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.invincibleglue.invisible_super_glue.tooltip.2")
            .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("item.invincibleglue.invisible_super_glue.tooltip.3")
            .withStyle(ChatFormatting.DARK_GRAY));
    }
}

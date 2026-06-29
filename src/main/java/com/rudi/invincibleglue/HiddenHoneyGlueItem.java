package com.rudi.invincibleglue;

import java.util.List;

import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueItem;
import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueEntity;
import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueMaxSizing;
import dev.simulated_team.simulated.data.advancements.SimAdvancements;
import dev.simulated_team.simulated.index.SimEntityTypes;
import dev.simulated_team.simulated.index.SimSoundEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class HiddenHoneyGlueItem extends HoneyGlueItem {
    private static final String FIRST_POS_KEY = "InvincibleGlueFirstHoneyPos";

    public HiddenHoneyGlueItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
        TooltipFlag flag) {
        tooltip.add(Component.translatable("item.invincibleglue.invisible_honey_glue.tooltip.1")
            .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.invincibleglue.invisible_honey_glue.tooltip.2")
            .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("item.invincibleglue.invisible_honey_glue.tooltip.3")
            .withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player == null) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }

        BlockPos clickedPos = context.getClickedPos();
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

        if (!tag.contains(FIRST_POS_KEY)) {
            putFirstPos(tag, clickedPos);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            player.displayClientMessage(Component.literal("Hidden Honey Glue: first position set"), true);
            playAddSounds(serverLevel, player, clickedPos);
            return InteractionResult.CONSUME;
        }

        BlockPos firstPos = getFirstPos(tag);
        tag.remove(FIRST_POS_KEY);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

        AABB bounds = AABB.encapsulatingFullBlocks(firstPos, clickedPos);
        if (!HoneyGlueMaxSizing.checkBounds(bounds).getFirst()) {
            player.displayClientMessage(Component.literal("Hidden Honey Glue: area is too large"), true);
            return InteractionResult.CONSUME;
        }

        HoneyGlueEntity honeyGlue = SimEntityTypes.HONEY_GLUE.create(serverLevel);
        if (honeyGlue == null) {
            return InteractionResult.CONSUME;
        }

        ((HiddenHoneyGlueMarker) honeyGlue).invincibleglue$setHiddenHoneyGlue(true);
        honeyGlue.setBounds(bounds);
        serverLevel.addFreshEntity(honeyGlue);
        honeyGlue.spawnParticles();
        playAddSounds(serverLevel, player, clickedPos);

        stack.hurtAndBreak(1, serverLevel, serverPlayer, item -> {
        });
        serverPlayer.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        SimAdvancements.NOT_GONNA_SUGARCOAT_IT.awardTo(serverPlayer);
        return InteractionResult.CONSUME;
    }

    private static void putFirstPos(CompoundTag tag, BlockPos pos) {
        tag.putIntArray(FIRST_POS_KEY, new int[] { pos.getX(), pos.getY(), pos.getZ() });
    }

    private static BlockPos getFirstPos(CompoundTag tag) {
        int[] pos = tag.getIntArray(FIRST_POS_KEY);
        if (pos.length != 3) {
            return BlockPos.ZERO;
        }

        return new BlockPos(pos[0], pos[1], pos[2]);
    }

    private static void playAddSounds(ServerLevel level, Player player, BlockPos pos) {
        level.playSound(player, pos, SimSoundEvents.HONEY_ADDED.event(), SoundSource.BLOCKS, 0.5f, 0.95f);
        level.playSound(player, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75f, 1.0f);
    }
}

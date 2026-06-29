package com.rudi.invincibleglue.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.rudi.invincibleglue.ModItems;

import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueEntity;
import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueMaxSizing;
import dev.simulated_team.simulated.data.advancements.SimAdvancements;
import dev.simulated_team.simulated.index.SimEntityTypes;
import dev.simulated_team.simulated.index.SimSoundEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

@Mixin(targets = "dev.simulated_team.simulated.network.packets.honey_glue.HoneyGlueSpawnPacket", remap = false)
public abstract class HoneyGlueSpawnPacketMixin {
    @Shadow
    @Final
    private BlockPos from;

    @Shadow
    @Final
    private BlockPos to;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void invincibleglue$spawnHiddenHoneyGlue(@Coerce Object context, CallbackInfo ci) {
        if (!(invincibleglue$contextPlayer(context) instanceof ServerPlayer player)) {
            return;
        }

        InteractionHand hand = invincibleglue$getHiddenHoneyGlueHand(player);
        if (hand == null) {
            return;
        }

        AABB bounds = AABB.encapsulatingFullBlocks(this.from, this.to);
        if (!HoneyGlueMaxSizing.checkBounds(bounds).getFirst()) {
            ci.cancel();
            return;
        }

        if (!(invincibleglue$contextLevel(context) instanceof ServerLevel level)) {
            ci.cancel();
            return;
        }

        level.playSound(player, this.to, SimSoundEvents.HONEY_ADDED.event(), SoundSource.BLOCKS, 0.5f, 0.95f);
        level.playSound(player, this.to, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75f, 1.0f);

        ItemStack stack = player.getItemInHand(hand);
        stack.hurtAndBreak(1, level, player, item -> {
        });

        HoneyGlueEntity honeyGlue = SimEntityTypes.HONEY_GLUE.create(level);
        if (honeyGlue == null) {
            ci.cancel();
            return;
        }

        honeyGlue.setBounds(bounds);
        level.addFreshEntity(honeyGlue);
        honeyGlue.spawnParticles();
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        SimAdvancements.NOT_GONNA_SUGARCOAT_IT.awardTo(player);
        ci.cancel();
    }

    @Inject(method = "getHoneyGlueHand", at = @At("HEAD"), cancellable = true)
    private void invincibleglue$getHiddenHoneyGlueHand(Player player, CallbackInfoReturnable<InteractionHand> cir) {
        if (player == null) {
            return;
        }

        if (ModItems.isHiddenHoneyGlue(player.getItemInHand(InteractionHand.MAIN_HAND))) {
            cir.setReturnValue(InteractionHand.MAIN_HAND);
            return;
        }

        if (ModItems.isHiddenHoneyGlue(player.getItemInHand(InteractionHand.OFF_HAND))) {
            cir.setReturnValue(InteractionHand.OFF_HAND);
        }
    }

    @Redirect(
        method = "getHoneyGlueHand",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/core/Holder;)Z",
            remap = true,
            ordinal = 0
        )
    )
    private boolean invincibleglue$acceptHiddenHoneyGlueMainHand(ItemStack stack, Holder<Item> item) {
        return stack.is(item) || ModItems.isHiddenHoneyGlue(stack);
    }

    @Redirect(
        method = "getHoneyGlueHand",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/core/Holder;)Z",
            remap = true,
            ordinal = 1
        )
    )
    private boolean invincibleglue$acceptHiddenHoneyGlueOffHand(ItemStack stack, Holder<Item> item) {
        return stack.is(item) || ModItems.isHiddenHoneyGlue(stack);
    }

    private static InteractionHand invincibleglue$getHiddenHoneyGlueHand(Player player) {
        if (ModItems.isHiddenHoneyGlue(player.getItemInHand(InteractionHand.MAIN_HAND))) {
            return InteractionHand.MAIN_HAND;
        }

        if (ModItems.isHiddenHoneyGlue(player.getItemInHand(InteractionHand.OFF_HAND))) {
            return InteractionHand.OFF_HAND;
        }

        return null;
    }

    private static Object invincibleglue$contextPlayer(Object context) {
        return invincibleglue$callContextGetter(context, "player");
    }

    private static Object invincibleglue$contextLevel(Object context) {
        return invincibleglue$callContextGetter(context, "level");
    }

    private static Object invincibleglue$callContextGetter(Object context, String method) {
        try {
            return context.getClass().getMethod(method).invoke(context);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }
}

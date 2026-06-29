package com.rudi.invincibleglue.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.rudi.invincibleglue.ModItems;
import com.rudi.invincibleglue.HiddenHoneyGlueMarker;
import com.simibubi.create.AllKeys;

import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueEntity;
import dev.simulated_team.simulated.util.click_interactions.InteractCallback;
import net.createmod.catnip.outliner.Outline;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import java.util.List;

@Mixin(targets = "dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueClientHandler", remap = false)
public abstract class HoneyGlueClientHandlerMixin {
    @Shadow
    public abstract boolean selectPos(BlockPos pos, Player player, ItemStack stack);

    @Shadow
    public abstract BlockHitResult getHitResult();

    @Redirect(
        method = { "updateHovered", "renderHoneyGlue" },
        at = @At(
            value = "INVOKE",
            target = "Ldev/simulated_team/simulated/content/entities/honey_glue/HoneyGlueClientHandler;getHoneyGlue(Lnet/minecraft/world/entity/player/Player;)Ljava/util/List;"
        )
    )
    private List<HoneyGlueEntity> invincibleglue$hideHiddenHoneyFromNormalHoneyGlue(Player player) {
        List<HoneyGlueEntity> honeyGlue = invincibleglue$getHoneyGlue(player);
        if (invincibleglue$isHoldingHiddenHoneyGlue()) {
            return honeyGlue;
        }

        return honeyGlue.stream()
            .filter(entity -> !(entity instanceof HiddenHoneyGlueMarker marker) || !marker.invincibleglue$isHiddenHoneyGlue())
            .toList();
    }

    @Inject(method = "onUse", at = @At("HEAD"), cancellable = true)
    private void invincibleglue$useHiddenHoneyGlueOnBlocks(int button, int action, KeyMapping key,
        CallbackInfoReturnable<InteractCallback.Result> cir) {
        if (action != 1 || !AllKeys.altDown()) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isShiftKeyDown()) {
            return;
        }

        InteractionHand hand = invincibleglue$getHiddenHoneyGlueHand(player);
        if (hand == null) {
            return;
        }

        if (this.selectPos(this.getHitResult().getBlockPos(), player, player.getItemInHand(hand))) {
            player.swing(hand);
            cir.setReturnValue(new InteractCallback.Result(true));
        }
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
        method = "renderSelection",
        at = @At(
            value = "INVOKE",
            target = "Lnet/createmod/catnip/outliner/Outliner;showAABB(Ljava/lang/Object;Lnet/minecraft/world/phys/AABB;)Lnet/createmod/catnip/outliner/Outline$OutlineParams;",
            ordinal = 0
        )
    )
    private Outline.OutlineParams invincibleglue$hideHoneySelectionAabb0(Outliner outliner, Object slot, AABB bounds) {
        return invincibleglue$showHiddenAabb(outliner, slot, bounds);
    }

    @Redirect(
        method = "renderSelection",
        at = @At(
            value = "INVOKE",
            target = "Lnet/createmod/catnip/outliner/Outliner;showAABB(Ljava/lang/Object;Lnet/minecraft/world/phys/AABB;)Lnet/createmod/catnip/outliner/Outline$OutlineParams;",
            ordinal = 1
        )
    )
    private Outline.OutlineParams invincibleglue$hideHoneySelectionAabb1(Outliner outliner, Object slot, AABB bounds) {
        return invincibleglue$showHiddenAabb(outliner, slot, bounds);
    }

    @Redirect(
        method = "renderHoneyGlue",
        at = @At(
            value = "INVOKE",
            target = "Lnet/createmod/catnip/outliner/Outliner;showAABB(Ljava/lang/Object;Lnet/minecraft/world/phys/AABB;)Lnet/createmod/catnip/outliner/Outline$OutlineParams;"
        )
    )
    private Outline.OutlineParams invincibleglue$hideHoneyAabb(Outliner outliner, Object slot, AABB bounds) {
        return invincibleglue$showHiddenAabb(outliner, slot, bounds);
    }

    @Redirect(
        method = "renderHoneyGlue",
        at = @At(
            value = "INVOKE",
            target = "Lnet/createmod/catnip/outliner/Outliner;chaseAABB(Ljava/lang/Object;Lnet/minecraft/world/phys/AABB;)Lnet/createmod/catnip/outliner/Outline$OutlineParams;"
        )
    )
    private Outline.OutlineParams invincibleglue$hideHoneyChaseAabb(Outliner outliner, Object slot, AABB bounds) {
        if (!invincibleglue$isHoldingHiddenHoneyGlue()) {
            return outliner.chaseAABB(slot, bounds);
        }

        return outliner.chaseAABB(slot, new AABB(0, 0, 0, 0, 0, 0));
    }

    private static boolean invincibleglue$isHoldingHiddenHoneyGlue() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && invincibleglue$getHiddenHoneyGlueHand(player) != null;
    }

    private static Outline.OutlineParams invincibleglue$showHiddenAabb(Outliner outliner, Object slot, AABB bounds) {
        if (!invincibleglue$isHoldingHiddenHoneyGlue()) {
            return outliner.showAABB(slot, bounds);
        }

        return outliner.showAABB(slot, new AABB(0, 0, 0, 0, 0, 0));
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

    @Unique
    private static List<HoneyGlueEntity> invincibleglue$getHoneyGlue(Player player) {
        return player.level().getEntitiesOfClass(HoneyGlueEntity.class, player.getBoundingBox().inflate(128));
    }
}

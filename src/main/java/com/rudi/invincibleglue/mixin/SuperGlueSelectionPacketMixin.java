package com.rudi.invincibleglue.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.rudi.invincibleglue.HiddenSuperGlueMarker;
import com.rudi.invincibleglue.ModItems;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionPacket;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

@Mixin(value = SuperGlueSelectionPacket.class, remap = false)
public abstract class SuperGlueSelectionPacketMixin {
    @Redirect(
        method = "handle",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z",
            remap = true
        )
    )
    private boolean invincibleglue$markHiddenSuperGlue(Level level, Entity entity, ServerPlayer player) {
        if (entity instanceof SuperGlueEntity
            && entity instanceof HiddenSuperGlueMarker marker
            && invincibleglue$isHoldingHiddenSuperGlue(player)) {
            marker.invincibleglue$setHiddenSuperGlue(true);
        }

        return level.addFreshEntity(entity);
    }

    private static boolean invincibleglue$isHoldingHiddenSuperGlue(ServerPlayer player) {
        return ModItems.isHiddenSuperGlue(player.getItemInHand(InteractionHand.MAIN_HAND))
            || ModItems.isHiddenSuperGlue(player.getItemInHand(InteractionHand.OFF_HAND));
    }
}

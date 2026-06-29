package com.rudi.invincibleglue.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.rudi.invincibleglue.ModItems;
import com.rudi.invincibleglue.HiddenSuperGlueMarker;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionHandler;

import net.createmod.catnip.outliner.Outline;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

@Mixin(value = SuperGlueSelectionHandler.class, remap = false)
public abstract class SuperGlueSelectionHandlerMixin {
    @Redirect(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;",
            remap = true
        )
    )
    private List<SuperGlueEntity> invincibleglue$hideHiddenSuperGlueFromNormalGlue(ClientLevel level,
        Class<SuperGlueEntity> entityClass, AABB bounds) {
        List<SuperGlueEntity> entities = level.getEntitiesOfClass(entityClass, bounds);
        if (invincibleglue$isHoldingHiddenGlue()) {
            return entities;
        }

        return entities.stream()
            .filter(entity -> !(entity instanceof HiddenSuperGlueMarker marker) || !marker.invincibleglue$isHiddenSuperGlue())
            .toList();
    }

    @Redirect(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/createmod/catnip/outliner/Outliner;showAABB(Ljava/lang/Object;Lnet/minecraft/world/phys/AABB;)Lnet/createmod/catnip/outliner/Outline$OutlineParams;"
        )
    )
    private Outline.OutlineParams invincibleglue$hideAabb(Outliner outliner, Object slot, AABB bounds) {
        if (!invincibleglue$isHoldingHiddenGlue() && !invincibleglue$isHiddenSuperGlue(slot)) {
            return outliner.showAABB(slot, bounds);
        }

        return outliner.showAABB(slot, new AABB(0, 0, 0, 0, 0, 0));
    }

    @Redirect(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/createmod/catnip/outliner/Outliner;showCluster(Ljava/lang/Object;Ljava/lang/Iterable;)Lnet/createmod/catnip/outliner/Outline$OutlineParams;"
        )
    )
    private Outline.OutlineParams invincibleglue$hideCluster(Outliner outliner, Object slot, Iterable<BlockPos> cluster) {
        if (!invincibleglue$isHoldingHiddenGlue()) {
            return outliner.showCluster(slot, cluster);
        }

        return outliner.showCluster(slot, List.of());
    }

    @Unique
    private static boolean invincibleglue$isHoldingHiddenGlue() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null
            && (ModItems.isHiddenGlue(player.getMainHandItem())
                || ModItems.isHiddenGlue(player.getOffhandItem()));
    }

    @Unique
    private static boolean invincibleglue$isHiddenSuperGlue(Object slot) {
        return slot instanceof HiddenSuperGlueMarker marker && marker.invincibleglue$isHiddenSuperGlue();
    }
}

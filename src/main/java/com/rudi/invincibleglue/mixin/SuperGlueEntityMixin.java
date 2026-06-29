package com.rudi.invincibleglue.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.rudi.invincibleglue.HiddenSuperGlueMarker;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;

import net.minecraft.nbt.CompoundTag;

@Mixin(value = SuperGlueEntity.class, remap = false)
public abstract class SuperGlueEntityMixin implements HiddenSuperGlueMarker {
    @Unique
    private static final String INVINCIBLEGLUE_HIDDEN_KEY = "InvincibleGlueHidden";

    @Unique
    private boolean invincibleglue$hiddenSuperGlue;

    @Override
    public void invincibleglue$setHiddenSuperGlue(boolean hidden) {
        this.invincibleglue$hiddenSuperGlue = hidden;
    }

    @Override
    public boolean invincibleglue$isHiddenSuperGlue() {
        return this.invincibleglue$hiddenSuperGlue;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void invincibleglue$saveHiddenSuperGlue(CompoundTag tag, CallbackInfo ci) {
        if (this.invincibleglue$hiddenSuperGlue) {
            tag.putBoolean(INVINCIBLEGLUE_HIDDEN_KEY, true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void invincibleglue$readHiddenSuperGlue(CompoundTag tag, CallbackInfo ci) {
        this.invincibleglue$hiddenSuperGlue = tag.getBoolean(INVINCIBLEGLUE_HIDDEN_KEY);
    }
}

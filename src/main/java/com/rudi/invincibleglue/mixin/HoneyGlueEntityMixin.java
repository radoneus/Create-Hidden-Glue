package com.rudi.invincibleglue.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.rudi.invincibleglue.HiddenHoneyGlueMarker;

import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

@Mixin(value = HoneyGlueEntity.class, remap = false)
public abstract class HoneyGlueEntityMixin implements HiddenHoneyGlueMarker {
    @Unique
    private static final String INVINCIBLEGLUE_HIDDEN_KEY = "InvincibleGlueHiddenHoney";

    @Unique
    private static final EntityDataAccessor<Boolean> INVINCIBLEGLUE_HIDDEN_HONEY =
        SynchedEntityData.defineId(HoneyGlueEntity.class, EntityDataSerializers.BOOLEAN);

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void invincibleglue$defineHiddenHoneyData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(INVINCIBLEGLUE_HIDDEN_HONEY, false);
    }

    @Override
    public void invincibleglue$setHiddenHoneyGlue(boolean hidden) {
        ((HoneyGlueEntity) (Object) this).getEntityData().set(INVINCIBLEGLUE_HIDDEN_HONEY, hidden);
    }

    @Override
    public boolean invincibleglue$isHiddenHoneyGlue() {
        return ((HoneyGlueEntity) (Object) this).getEntityData().get(INVINCIBLEGLUE_HIDDEN_HONEY);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void invincibleglue$saveHiddenHoneyGlue(CompoundTag tag, CallbackInfo ci) {
        if (invincibleglue$isHiddenHoneyGlue()) {
            tag.putBoolean(INVINCIBLEGLUE_HIDDEN_KEY, true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void invincibleglue$readHiddenHoneyGlue(CompoundTag tag, CallbackInfo ci) {
        invincibleglue$setHiddenHoneyGlue(tag.getBoolean(INVINCIBLEGLUE_HIDDEN_KEY));
    }
}

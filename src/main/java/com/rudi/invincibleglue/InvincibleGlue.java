package com.rudi.invincibleglue;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(InvincibleGlue.MOD_ID)
public class InvincibleGlue {
    public static final String MOD_ID = "invincibleglue";

    public InvincibleGlue(IEventBus modEventBus) {
        ModItems.register(modEventBus);
    }
}

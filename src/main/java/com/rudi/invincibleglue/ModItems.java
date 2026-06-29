package com.rudi.invincibleglue;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(InvincibleGlue.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, InvincibleGlue.MOD_ID);

    public static final DeferredItem<HiddenGlueItem> INVISIBLE_SUPER_GLUE =
        ITEMS.registerItem("invisible_super_glue", properties -> new HiddenGlueItem(properties.durability(99)));

    public static final DeferredItem<HiddenHoneyGlueItem> INVISIBLE_HONEY_GLUE =
        ITEMS.registerItem("invisible_honey_glue", properties -> new HiddenHoneyGlueItem(properties.durability(200)));

    public static final Supplier<CreativeModeTab> CREATE_HIDDEN_TAB = CREATIVE_TABS.register("create_hidden",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.invincibleglue.create_hidden"))
            .icon(() -> new ItemStack(INVISIBLE_SUPER_GLUE.get()))
            .displayItems((parameters, output) -> {
                output.accept(INVISIBLE_SUPER_GLUE.get());
                output.accept(INVISIBLE_HONEY_GLUE.get());
            })
            .build());

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }

    public static boolean isHiddenGlue(ItemStack stack) {
        return stack.is(INVISIBLE_SUPER_GLUE.get()) || stack.is(INVISIBLE_HONEY_GLUE.get());
    }

    public static boolean isHiddenSuperGlue(ItemStack stack) {
        return stack.is(INVISIBLE_SUPER_GLUE.get());
    }

    public static boolean isHiddenHoneyGlue(ItemStack stack) {
        return stack.is(INVISIBLE_HONEY_GLUE.get());
    }

}

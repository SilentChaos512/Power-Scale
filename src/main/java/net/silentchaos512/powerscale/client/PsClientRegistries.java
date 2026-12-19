package net.silentchaos512.powerscale.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.block.AlchemySetScreen;
import net.silentchaos512.powerscale.client.renderer.properties.DifficultyRatioItemModelProperty;
import net.silentchaos512.powerscale.setup.PsMenuTypes;

/**
 * Client-only registries. Minecraft 26.4 replaced NeoForge's menu screen and item model property registration
 * events with vanilla client registries.
 */
public final class PsClientRegistries {
    public static final DependentDeferredRegister.MenuScreen MENU_SCREENS =
            DependentDeferredRegister.createMenuScreens(PowerScale.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> RANGE_SELECT_PROPERTIES =
            DeferredRegister.create(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, PowerScale.MOD_ID);

    static {
        MENU_SCREENS.registerScreen(PsMenuTypes.ALCHEMY_SET, AlchemySetScreen::new);

        RANGE_SELECT_PROPERTIES.register("difficulty_ratio", () -> DifficultyRatioItemModelProperty.CODEC);
    }

    private PsClientRegistries() {
        throw new IllegalAccessError("Utility class");
    }

    public static void register(IEventBus modEventBus) {
        MENU_SCREENS.register(modEventBus);
        RANGE_SELECT_PROPERTIES.register(modEventBus);
    }
}

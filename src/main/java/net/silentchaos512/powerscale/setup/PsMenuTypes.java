package net.silentchaos512.powerscale.setup;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.block.AlchemySetMenu;

public class PsMenuTypes {
    static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, PowerScale.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<AlchemySetMenu>> ALCHEMY_SET = MENU_TYPES.register(
            "alchemy_set",
            () -> IMenuTypeExtension.create(AlchemySetMenu::new)
    );
}

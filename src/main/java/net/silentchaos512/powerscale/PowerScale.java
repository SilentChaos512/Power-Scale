package net.silentchaos512.powerscale;

import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.silentchaos512.powerscale.client.renderer.properties.DifficultyRatioItemModelProperty;
import net.silentchaos512.powerscale.setup.PsRegistries;
import net.silentchaos512.powerscale.setup.Registration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(PowerScale.MOD_ID)
public class PowerScale {
    public static final String MOD_ID = "powerscale";
    public static final String MOD_NAME = "Silent's Power Scale";
    public static final Logger LOGGER = LogManager.getLogger(MOD_NAME);

    public PowerScale(IEventBus modEventBus, ModContainer modContainer) {
        Registration.register(modEventBus);

        NeoForge.EVENT_BUS.addListener(this::onAddReloadListener);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        // COMMON and SERVER were renamed to LOCAL and SYNCED in FML 12. Keep the old file names so existing configs are still read.
        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.COMMON_SPEC, MOD_ID + "-common.toml");
        modContainer.registerConfig(ModConfig.Type.CLIENT, Config.CLIENT_SPEC);
        modContainer.registerConfig(ModConfig.Type.SYNCED, Config.SERVER_SPEC, MOD_ID + "-server.toml");

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            new PowerScale.Client(modContainer);
        }
    }

    private void onAddReloadListener(AddServerReloadListenersEvent event) {
        event.addListener(getId("scaling_attribute"), PsRegistries.SCALING_ATTRIBUTE);
    }

    @EventBusSubscriber(value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onRegisterRangeSelectItemModelProperties(RegisterRangeSelectItemModelPropertyEvent event) {
            event.register(PowerScale.getId("difficulty_ratio"), DifficultyRatioItemModelProperty.CODEC);
        }
    }

    public static Identifier getId(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean detailedLogging() {
        return Config.COMMON.detailedLogging.get();
    }

    static final class Client {
        public Client(ModContainer modContainer) {
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }
    }
}

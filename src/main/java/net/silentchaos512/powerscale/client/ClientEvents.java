package net.silentchaos512.powerscale.client;

import net.minecraft.world.entity.Mob;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.network.payload.RequestMobDataPayload;
import net.silentchaos512.powerscale.setup.PsAttachmentTypes;

@EventBusSubscriber(modid = PowerScale.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        // Do not carry difficulty values over to the next world or server
        ClientData.reset();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityTick(EntityTickEvent.Post event) {
        var entity = event.getEntity();
        // Request mob data from the server (needed to see mob levels with spyglass, Jade, etc.)
        // This is also necessary for blight fires to render.
        // Integrated server entities also tick in the client distribution, so check the side.
        if (entity.level().isClientSide() && entity instanceof Mob mob && !mob.hasData(PsAttachmentTypes.LEVEL)) {
            if (PowerScale.detailedLogging()) {
                PowerScale.LOGGER.debug("Requesting missing data from {} {}", mob.getId(), mob);
            }
            ClientPacketDistributor.sendToServer(new RequestMobDataPayload(mob));
        }
    }
}

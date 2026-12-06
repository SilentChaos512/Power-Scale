package net.silentchaos512.powerscale.core;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.network.payload.SyncScalingAttributesPayload;

@EventBusSubscriber(modid = PowerScale.MOD_ID)
public class ServerEvents {
    private ServerEvents() {}

    @SubscribeEvent
    public static void onDataPackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) {
            PacketDistributor.sendToPlayer(
                    event.getPlayer(),
                    new SyncScalingAttributesPayload()
            );
        } else {
            PacketDistributor.sendToAllPlayers(
                    new SyncScalingAttributesPayload()
            );
        }
    }
}

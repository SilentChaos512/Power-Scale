package net.silentchaos512.powerscale.core;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.silentchaos512.powerscale.Config;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.setup.PsAttachmentTypes;

@EventBusSubscriber(modid = PowerScale.MOD_ID)
public class CrystalDropEvents {
    /**
     * Starts a cooldown timer which stops drops from the random crystal drops pool for a few minutes. This is called by
     * the {@code powerscale:start_crystal_cooldown} loot function, which is only used on random crystal drops, so
     * guaranteed drops (blights, bosses) do not trigger the cooldown.
     *
     * @param player The player who received the drop
     */
    public static void startCrystalCooldown(Player player) {
        var time = (int) (Config.COMMON.crystalDropCooldown.get() * 1200);
        player.setData(PsAttachmentTypes.CRYSTAL_DROP_COOLDOWN, time);
        PowerScale.LOGGER.debug("Set crystal cooldown timer for {} to {} ticks", player.getScoreboardName(), time);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        var player = event.getEntity();
        int timer = player.getData(PsAttachmentTypes.CRYSTAL_DROP_COOLDOWN);
        if (timer > 0) {
            int newTime = timer - 1;
            player.setData(PsAttachmentTypes.CRYSTAL_DROP_COOLDOWN, newTime);
            if (newTime <= 0) {
                PowerScale.LOGGER.debug("Crystal cooldown time expired for {}", player.getScoreboardName());
            }
        }
    }
}

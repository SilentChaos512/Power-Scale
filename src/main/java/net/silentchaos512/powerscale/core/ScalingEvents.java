package net.silentchaos512.powerscale.core;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.setup.PsAttributes;

@EventBusSubscriber(modid = PowerScale.MOD_ID)
public class ScalingEvents {
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        // Add extra damage to arrows (player and mobs). This is a flat bonus added when the arrow hits, before armor
        // and other reductions. Changing the arrow's base damage instead would multiply the bonus by the arrow's
        // velocity, which scales inconsistently.
        var source = event.getSource();
        if (!(source.getDirectEntity() instanceof AbstractArrow)) return;
        if (!(source.getEntity() instanceof LivingEntity shooter)) return;
        if (!shooter.getAttributes().hasAttribute(PsAttributes.ARROW_DAMAGE)) return;

        var extraDamage = shooter.getAttributeValue(PsAttributes.ARROW_DAMAGE);
        if (extraDamage == 0.0) return;

        var newDamage = (float) Math.max(0.0, event.getAmount() + extraDamage);
        if (PowerScale.detailedLogging()) {
            PowerScale.LOGGER.debug("Arrow damage from {}: {} -> {}", shooter.getScoreboardName(), event.getAmount(), newDamage);
        }
        event.setAmount(newDamage);
    }
}

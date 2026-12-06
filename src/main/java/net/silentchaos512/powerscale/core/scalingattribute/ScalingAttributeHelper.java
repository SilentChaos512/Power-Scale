package net.silentchaos512.powerscale.core.scalingattribute;

import com.google.common.collect.ImmutableMap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.silentchaos512.lib.util.MathUtils;
import net.silentchaos512.powerscale.Config;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.core.resources.DataHolder;
import net.silentchaos512.powerscale.evalex.ExpressionExtension;
import net.silentchaos512.powerscale.setup.PsAttachmentTypes;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class ScalingAttributeHelper {
    public static final Identifier BOOST_MODIFIER_ID = PowerScale.getId("boost");

    /**
     * Clamps a boost amount so that the player's starting value plus the boost stays within the scaling attribute's
     * player bonus settings (min_value and max_value). Other modifiers, like potion effects or equipment, are not
     * counted. Does nothing for non-players or scaling attributes without player bonus settings.
     *
     * @param entity           The entity receiving the boost
     * @param scalingAttribute The scaling attribute being boosted
     * @param amount           The new boost amount
     * @return The clamped boost amount
     */
    public static double clampBoost(LivingEntity entity, ScalingAttribute scalingAttribute, double amount) {
        if (!(entity instanceof Player)) return amount;

        var settingsOptional = scalingAttribute.playerBonusSettings();
        if (settingsOptional.isEmpty()) return amount;

        var settings = settingsOptional.get();
        var startingValue = getPlayerStartingValue(scalingAttribute, settings);
        return MathUtils.clamp(amount, settings.minValue() - startingValue, settings.maxValue() - startingValue);
    }

    private static double getPlayerStartingValue(ScalingAttribute scalingAttribute, PlayerBonusSettings settings) {
        if (isMaxHealthAndUsingPlayerOverrideConfig(scalingAttribute)) {
            return Config.COMMON.playerStartingHealthOverride.get();
        }
        return settings.startingValue();
    }

    public static boolean isMaxHealthAndUsingPlayerOverrideConfig(ScalingAttribute scalingAttribute) {
        return Config.COMMON.playerStartingHealthOverride.get() > 0
                && Attributes.MAX_HEALTH.isBound()
                && scalingAttribute.attribute().is(Objects.requireNonNull(Attributes.MAX_HEALTH.getKey()));
    }

    public static void applyBoostedAttributes(LivingEntity entity) {
        Map<DataHolder<ScalingAttribute>, Double> immutableMap = entity.getData(PsAttachmentTypes.BOOSTED_ATTRIBUTES);
        immutableMap.forEach((attribute, amount) -> applyAttributeBoost(entity, attribute, amount));
    }

    private static void applyAttributeBoost(LivingEntity entity, DataHolder<ScalingAttribute> attribute, Double amount) {
        // The scaling attribute may have been removed by a data pack; keep the stored value but skip it
        var scalingAttribute = attribute.getNullable();
        if (scalingAttribute == null) return;

        var attributeInstance = entity.getAttribute(scalingAttribute.attribute());
        if (attributeInstance == null) return;

        // Get existing modifier value (to check for health increase)
        var oldModifier = attributeInstance.getModifier(BOOST_MODIFIER_ID);
        var oldAmount = oldModifier != null ? oldModifier.amount() : 0.0;

        attributeInstance.addOrReplacePermanentModifier(
                new AttributeModifier(
                        BOOST_MODIFIER_ID,
                        amount,
                        AttributeModifier.Operation.ADD_VALUE
                )
        );
        // Restore health if max health is increasing
        if (attributeInstance.getAttribute().equals(Attributes.MAX_HEALTH) && amount - oldAmount > 0) {
            entity.heal((float) (amount - oldAmount));
        }
    }

    public static void modifyBoostsOnDeath(Player player) {
        modifyBoosts(player, sa -> sa.playerMutators().onDeath(), Config.COMMON.notifyOfAttributeChangesOnDeath.get());
    }

    public static void modifyBoostsOnSleep(Player player) {
        modifyBoosts(player, sa -> sa.playerMutators().onSleep(), Config.COMMON.notifyOfAttributeChangesOnSleep.get());
    }

    public static void modifyBoosts(Player player, Function<ScalingAttribute, ExpressionExtension<?>> mutator, boolean sendNotifications) {
        Map<DataHolder<ScalingAttribute>, Double> immutableMap = player.getData(PsAttachmentTypes.BOOSTED_ATTRIBUTES);
        Map<DataHolder<ScalingAttribute>, Double> newMap = new HashMap<>();
        immutableMap.forEach((attribute, amount) -> {
            var scalingAttribute = attribute.getNullable();
            if (scalingAttribute == null) {
                // Removed by a data pack; keep the stored value in case it is added back later
                newMap.put(attribute, amount);
                return;
            }
            var mutatorExpression = mutator.apply(scalingAttribute);
            // On an expression error, keep the current value rather than wiping the player's boost
            var newAmount = clampBoost(player, scalingAttribute, mutatorExpression
                    .withPlayer(player)
                    .with("value", amount)
                    .evaluateDouble(amount, player));
            newMap.put(attribute, newAmount);
            if (sendNotifications) {
                notifyOfAttributeChange(player, attribute, amount, newAmount);
            }
        });
        player.setData(PsAttachmentTypes.BOOSTED_ATTRIBUTES, ImmutableMap.copyOf(newMap));
        applyBoostedAttributes(player);
    }

    public static void notifyOfAttributeChange(LivingEntity entity, DataHolder<ScalingAttribute> attribute, double originalAmount, double newAmount) {
        var change = newAmount - originalAmount;
        if (MathUtils.doublesEqual(change, 0.0) || !(entity instanceof Player player)) return; // No changes

        var messageColor = change < 0.0 ? ChatFormatting.RED : ChatFormatting.GREEN;
        var changeDirectionText = change < 0.0
                ? Component.translatable("powerscale.notifyAttributeChange.decreased")
                : Component.translatable("powerscale.notifyAttributeChange.increased");
        var changeAmountStr = String.format("%.5f", Math.abs(change))
                .replaceFirst("\\.?0+$", ""); // strip trailing zeros
        var message = Component.translatable(
                "powerscale.notifyAttributeChange",
                attribute.get().getName(),
                changeDirectionText,
                changeAmountStr
        );
        player.sendSystemMessage(message.withStyle(messageColor));
    }
}

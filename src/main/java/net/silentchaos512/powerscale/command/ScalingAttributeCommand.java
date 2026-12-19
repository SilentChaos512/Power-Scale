package net.silentchaos512.powerscale.command;

import com.google.common.collect.ImmutableMap;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.DoubleArgument;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.silentchaos512.powerscale.core.resources.DataHolder;
import net.silentchaos512.powerscale.core.resources.ScalingAttributeManager;
import net.silentchaos512.powerscale.core.scalingattribute.ScalingAttribute;
import net.silentchaos512.powerscale.core.scalingattribute.ScalingAttributeHelper;
import net.silentchaos512.powerscale.setup.PsAttachmentTypes;
import net.silentchaos512.powerscale.setup.PsRegistries;

import java.util.HashMap;
import java.util.Map;

public class ScalingAttributeCommand extends CommandBase {
    // Scaling attributes are only loaded on the server, so the suggestions are made there.
    private static final SuggestionProvider<CommandSourceStack> ATTRIBUTE_SUGGESTIONS = SuggestionProviders.serverOnly((server, ctx, builder) ->
            SuggestionContext.suggestResource(PsRegistries.SCALING_ATTRIBUTE.keySet(), builder));

    private ScalingAttributeCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(
                Commands.literal("ps_attributes")
                        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                        .then(
                                Commands.argument("target", EntityArgument.entity())
                                        .then(
                                                Commands.argument("attribute", IdentifierArgument.id())
                                                        .suggests(ATTRIBUTE_SUGGESTIONS)
                                                        .then(
                                                                Commands.literal("get")
                                                                        .executes(
                                                                                ctx -> getAttributeBoost(
                                                                                        ctx.getSource(),
                                                                                        EntityArgument.getEntity(ctx, "target"),
                                                                                        IdentifierArgument.getId(ctx, "attribute")
                                                                                )
                                                                        )
                                                        )
                                                        .then(
                                                                Commands.literal("set")
                                                                        .then(
                                                                                Commands.argument("amount", DoubleArgument.doubleArg())
                                                                                        .executes(
                                                                                                ctx -> setAttributeBoost(
                                                                                                        ctx.getSource(),
                                                                                                        EntityArgument.getEntity(ctx, "target"),
                                                                                                        IdentifierArgument.getId(ctx, "attribute"),
                                                                                                        DoubleArgument.getDouble(ctx, "amount")
                                                                                                )
                                                                                        )
                                                                        )
                                                        )
                                        )
                        )
        );
    }

    private static int getAttributeBoost(CommandSourceStack source, Entity target, Identifier attributeId) {
        DataHolder<ScalingAttribute> scalingAttribute = ScalingAttributeManager.getHolder(attributeId);
        Map<DataHolder<ScalingAttribute>, Double> boostedAttributes = target.getExistingData(PsAttachmentTypes.BOOSTED_ATTRIBUTES).orElse(null);

        if (!scalingAttribute.isPresent()) {
            source.sendFailure(Component.literal("Scaling Attribute does not exist for " + attributeId));
            return 0;
        }
        if (boostedAttributes == null) {
            source.sendFailure(Component.literal("Target has no boosted attributes"));
            return 0;
        }

        double amount = boostedAttributes.getOrDefault(scalingAttribute, 0.0);
        var attributeName = scalingAttribute.get().getName();
        var amountText = Component.literal((amount > 0 ? "+" : "") + amount);
        source.sendSuccess(() -> Component.translatable("item.powerscale.mutator.desc", attributeName, amountText), true);
        return 1;
    }

    private static int setAttributeBoost(CommandSourceStack source, Entity target, Identifier attributeId, double amount) {
        if (!(target instanceof LivingEntity livingEntity)) {
            source.sendFailure(Component.literal("Target is not a living entity!"));
            return 0;
        }

        DataHolder<ScalingAttribute> scalingAttribute = ScalingAttributeManager.getHolder(attributeId);
        if (!scalingAttribute.isPresent()) {
            source.sendFailure(Component.literal("Scaling Attribute does not exist for " + attributeId));
            return 0;
        }

        Map<DataHolder<ScalingAttribute>, Double> immutableMap = target.getData(PsAttachmentTypes.BOOSTED_ATTRIBUTES);
        var boostedAttributes = new HashMap<>(immutableMap);

        var clampedAmount = ScalingAttributeHelper.clampBoost(livingEntity, scalingAttribute.get(), amount);
        boostedAttributes.put(scalingAttribute, clampedAmount);
        target.setData(PsAttachmentTypes.BOOSTED_ATTRIBUTES, ImmutableMap.copyOf(boostedAttributes));
        ScalingAttributeHelper.applyBoostedAttributes(livingEntity);

        var attributeName = scalingAttribute.get().getName();
        var amountText = Component.literal((clampedAmount > 0 ? "+" : "") + clampedAmount);
        source.sendSuccess(() -> Component.translatable("item.powerscale.mutator.desc", attributeName, amountText), true);
        return 1;
    }
}

package net.silentchaos512.powerscale.loot.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.silentchaos512.powerscale.core.CrystalDropEvents;

import java.util.Optional;

/**
 * Starts the crystal drop cooldown for the player that killed the mob. Use this on random crystal drops only, so that
 * guaranteed drops (blights, bosses) do not affect the cooldown.
 */
public class StartCrystalCooldownFunction extends LootItemConditionalFunction {
    public static final MapCodec<StartCrystalCooldownFunction> CODEC = RecordCodecBuilder.mapCodec(
            instance -> commonFields(instance).apply(instance, StartCrystalCooldownFunction::new)
    );

    private StartCrystalCooldownFunction(Optional<Holder<LootItemCondition>> predicates) {
        super(predicates);
    }

    @Override
    public MapCodec<StartCrystalCooldownFunction> codec() {
        return CODEC;
    }

    @Override
    protected void validateCustom(ValidationContext context) {
    }

    @Override
    protected ItemStack run(ItemStack itemStack, LootContext context) {
        var entity = context.getOptional(LootContextParams.ATTACKING_ENTITY);
        if (entity instanceof Player player && !itemStack.isEmpty()) {
            CrystalDropEvents.startCrystalCooldown(player);
        }
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> builder() {
        return simpleBuilder(StartCrystalCooldownFunction::new);
    }
}

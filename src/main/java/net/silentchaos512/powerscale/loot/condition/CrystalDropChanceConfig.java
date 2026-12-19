package net.silentchaos512.powerscale.loot.condition;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;
import net.silentchaos512.powerscale.Config;

public record CrystalDropChanceConfig(
        Holder<Enchantment> enchantment
) implements LootItemCondition {
    public static final MapCodec<CrystalDropChanceConfig> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Enchantment.CODEC.fieldOf("enchantment").forGetter(CrystalDropChanceConfig::enchantment)
            ).apply(instance, CrystalDropChanceConfig::new)
    );

    @Override
    public void validate(ValidationContext context) {
    }

    @Override
    public @Nullable Boolean constantValue(ConstantConditionEvaluationContext context) {
        return null; // Not constant: checked when the loot is rolled
    }

    @Override
    public MapCodec<? extends LootItemCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.getOptional(LootContextParams.ATTACKING_ENTITY);
        int enchantmentLevel = entity instanceof LivingEntity livingentity ? EnchantmentHelper.getEnchantmentLevel(this.enchantment, livingentity) : 0;
        float baseChance = Config.COMMON.crystalDropChance.get().floatValue();
        float enchantedBonusPerLevel = Config.COMMON.crystalDropChanceLootingBonus.get().floatValue();
        float chance = baseChance + enchantmentLevel * enchantedBonusPerLevel;
        return lootContext.getRandom().nextFloat() < chance;
    }

    public static LootItemCondition.Builder configWithLootingBonus(HolderGetter<Enchantment> enchantments) {
        return () -> new CrystalDropChanceConfig(enchantments.getOrThrow(Enchantments.LOOTING));
    }
}

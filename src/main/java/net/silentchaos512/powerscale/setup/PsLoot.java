package net.silentchaos512.powerscale.setup;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.loot.condition.*;
import net.silentchaos512.powerscale.loot.function.StartCrystalCooldownFunction;
import net.silentchaos512.powerscale.loot.modifier.BonusDropsLootModifier;

import java.util.function.Supplier;

public class PsLoot {
    static final DeferredRegister<MapCodec<? extends LootItemCondition>> LOOT_CONDITION_TYPES =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, PowerScale.MOD_ID);
    static final DeferredRegister<MapCodec<? extends LootItemFunction>> LOOT_FUNCTION_TYPES =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, PowerScale.MOD_ID);
    static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, PowerScale.MOD_ID);

    // Functions

    public static final Supplier<MapCodec<StartCrystalCooldownFunction>> START_CRYSTAL_COOLDOWN = LOOT_FUNCTION_TYPES.register(
            "start_crystal_cooldown",
            () -> StartCrystalCooldownFunction.CODEC
    );

    // Conditions

    public static final Supplier<MapCodec<BlightCrystalDropConfig>> BLIGHT_CRYSTAL_DROPS_CONFIG = LOOT_CONDITION_TYPES.register(
            "blight_crystal_drops_config",
            () -> BlightCrystalDropConfig.CODEC
    );
    public static final Supplier<MapCodec<BossCrystalDropConfig>> BOSS_CRYSTAL_DROPS_CONFIG = LOOT_CONDITION_TYPES.register(
            "boss_crystal_drops_config",
            () -> BossCrystalDropConfig.CODEC
    );
    public static final Supplier<MapCodec<PeacefulHeartDropConfig>> PEACEFUL_HEART_DROPS_CONFIG = LOOT_CONDITION_TYPES.register(
            "peaceful_heart_drops_config",
            () -> PeacefulHeartDropConfig.CODEC
    );
    public static final Supplier<MapCodec<CrystalDropChanceConfig>> CRYSTAL_DROP_CHANCE_CONFIG = LOOT_CONDITION_TYPES.register(
            "crystal_drop_chance_config",
            () -> CrystalDropChanceConfig.CODEC
    );
    public static final Supplier<MapCodec<CrystalDropWithCooldown>> CRYSTAL_DROP_WITH_COOLDOWN = LOOT_CONDITION_TYPES.register(
            "crystal_drop_with_cooldown",
            () -> CrystalDropWithCooldown.CODEC
    );
    public static final Supplier<MapCodec<MobProperties>> MOB_PROPERTIES = LOOT_CONDITION_TYPES.register(
            "mob_properties",
            () -> MobProperties.CODEC
    );

    // Global Modifiers

    public static final Supplier<MapCodec<BonusDropsLootModifier>> MOB_DROPS = LOOT_MODIFIERS.register(
            "bonus_drops",
            BonusDropsLootModifier.CODEC
    );
}

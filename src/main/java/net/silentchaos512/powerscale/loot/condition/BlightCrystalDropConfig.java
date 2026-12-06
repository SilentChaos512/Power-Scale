package net.silentchaos512.powerscale.loot.condition;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.silentchaos512.powerscale.Config;

public class BlightCrystalDropConfig implements LootItemCondition {
    public static final BlightCrystalDropConfig INSTANCE = new BlightCrystalDropConfig();
    public static final MapCodec<BlightCrystalDropConfig> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<? extends LootItemCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        return Config.COMMON.blightsDropCrystals.get();
    }

    public static LootItemCondition.Builder builder() {
        return () -> INSTANCE;
    }
}

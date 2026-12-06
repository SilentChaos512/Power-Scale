package net.silentchaos512.powerscale.loot.condition;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.silentchaos512.powerscale.Config;

public class PeacefulHeartDropConfig implements LootItemCondition {
    public static final PeacefulHeartDropConfig INSTANCE = new PeacefulHeartDropConfig();
    public static final MapCodec<PeacefulHeartDropConfig> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public MapCodec<? extends LootItemCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext lootContext) {
        return Config.COMMON.peacefulMobsDropCursedHearts.get();
    }

    public static LootItemCondition.Builder builder() {
        return () -> INSTANCE;
    }
}

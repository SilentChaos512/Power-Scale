package net.silentchaos512.powerscale.loot.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.IntRangePredicate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;
import net.silentchaos512.powerscale.setup.PsAttachmentTypes;

import java.util.Optional;

public record MobProperties(
        Optional<IntRangePredicate> level,
        Optional<IntRangePredicate> difficulty,
        Optional<Boolean> isBlight
) implements LootItemCondition {
    public static final MapCodec<MobProperties> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    IntRangePredicate.CODEC.optionalFieldOf("level").forGetter(p -> p.level),
                    IntRangePredicate.CODEC.optionalFieldOf("difficulty").forGetter(p -> p.difficulty),
                    Codec.BOOL.optionalFieldOf("is_blight").forGetter(p -> p.isBlight)
            ).apply(instance, MobProperties::new)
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
        var entity = lootContext.getOptional(LootContextParams.THIS_ENTITY);
        if (entity == null) {
            return false;
        }

        if (this.level.isPresent() && !this.level.get().test(lootContext, entity.getData(PsAttachmentTypes.LEVEL))) {
            return false;
        }
        if (this.difficulty.isPresent() && !this.difficulty.get().test(lootContext, entity.getData(PsAttachmentTypes.DIFFICULTY).intValue())) {
            return false;
        }
        if (this.isBlight.isPresent() && this.isBlight.get() != entity.getData(PsAttachmentTypes.IS_BLIGHT)) {
            return false;
        }

        return true;
    }
}

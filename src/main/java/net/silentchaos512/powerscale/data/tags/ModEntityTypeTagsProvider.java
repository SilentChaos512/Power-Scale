package net.silentchaos512.powerscale.data.tags;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.setup.PsTags;

import java.util.concurrent.CompletableFuture;

public class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {
    public ModEntityTypeTagsProvider(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pProvider) {
        super(pOutput, pProvider, PowerScale.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        tag(PsTags.EntityTypes.BLIGHT_EXEMPT)
                .add(
                        key(EntityTypes.WARDEN)
                );
        tag(PsTags.EntityTypes.BLIGHTS_MAKE_GIANT)
                .add(
                        key(EntityTypes.ZOMBIE),
                        key(EntityTypes.DROWNED),
                        key(EntityTypes.HUSK)
                );
        tag(PsTags.EntityTypes.BLIGHTS_STRIKE_WITH_LIGHTNING)
                .add(
                        key(EntityTypes.CREEPER)
                );

        tag(PsTags.EntityTypes.DIFFICULTY_EXEMPT);
    }

    private static ResourceKey<EntityType<?>> key(EntityType<?> entityType) {
        return BuiltInRegistries.ENTITY_TYPE.getResourceKey(entityType).orElseThrow();
    }
}

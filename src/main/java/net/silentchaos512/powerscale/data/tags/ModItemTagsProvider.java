package net.silentchaos512.powerscale.data.tags;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import net.silentchaos512.lib.data.tag.LibItemTagsProvider;
import net.silentchaos512.powerscale.PowerScale;
import net.silentchaos512.powerscale.setup.PsItems;
import net.silentchaos512.powerscale.setup.PsTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends LibItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, PowerScale.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(PsTags.Items.ALCHEMY_BREWS)
                .add(PsItems.HEALTH_BOOSTER_TONIC.getKey())
                .add(PsItems.POWER_BOOSTER_TONIC.getKey())
                .add(PsItems.ARROW_POWER_BOOSTER_TONIC.getKey())
                .add(PsItems.SPEED_BOOSTER_TONIC.getKey())
                .add(PsItems.ARDUOUS_BREW.getKey())
                .add(PsItems.LANGUID_BREW.getKey())
                .add(PsItems.MELLOW_BREW.getKey())
                .add(PsItems.TORPID_BREW.getKey())
                .add(PsItems.PRETENTIOUS_BREW.getKey())
                .add(PsItems.WATER_FLASK.getKey());

        tag(PsTags.Items.ALCHEMY_FUELS)
                .add(PsItems.ALCHEMY_POWDER.getKey());

        tag(PsTags.Items.CRYSTALS)
                .add(PsItems.HEART_CRYSTAL.getKey())
                .add(PsItems.POWER_CRYSTAL.getKey())
                .add(PsItems.ARCHER_CRYSTAL.getKey())
                .add(PsItems.WING_CRYSTAL.getKey());

        tag(PsTags.Items.FLASK_GEMS)
                .addTag(Tags.Items.GEMS_AMETHYST)
                .addTag(Tags.Items.GEMS_EMERALD)
                .addTag(Tags.Items.GEMS_QUARTZ);

        tag(PsTags.Items.POWER_LEVEL_DETECTORS)
                .add(BuiltInRegistries.ITEM.getResourceKey(Items.SPYGLASS).orElseThrow());
    }
}

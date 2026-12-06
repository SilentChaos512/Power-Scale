package net.silentchaos512.powerscale.data.crafting;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.silentchaos512.powerscale.crafting.recipe.AlchemyRecipe;
import org.jetbrains.annotations.Nullable;

public record AlchemyRecipeBuilder(
        Ingredient baseBrewOrWaterFlask,
        Ingredient brewingIngredient,
        ItemStackTemplate result
) implements RecipeBuilder {
    public static AlchemyRecipeBuilder of(ItemLike result, ItemLike baseBrewOrWaterFlask, ItemLike brewingIngredient) {
        return of(new ItemStackTemplate(result.asItem()), baseBrewOrWaterFlask, brewingIngredient);
    }

    public static AlchemyRecipeBuilder of(ItemStackTemplate result, ItemLike baseBrewOrWaterFlask, ItemLike brewingIngredient) {
        return new AlchemyRecipeBuilder(
                Ingredient.of(baseBrewOrWaterFlask),
                Ingredient.of(brewingIngredient),
                result
        );
    }

    @Override
    public RecipeBuilder unlockedBy(String pName, Criterion<?> pCriterion) {
        return this;
    }

    @Override
    public RecipeBuilder group(@Nullable String pGroupName) {
        return this;
    }

    @Override
    public ResourceKey<Recipe<?>> defaultId() {
        return RecipeBuilder.getDefaultRecipeId(this.result);
    }

    @Override
    public void save(RecipeOutput output, ResourceKey<Recipe<?>> id) {
        var recipe = new AlchemyRecipe(this.baseBrewOrWaterFlask, this.brewingIngredient, this.result);
        output.accept(id, recipe, null);
    }
}

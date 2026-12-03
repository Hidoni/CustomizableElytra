package com.hidoni.customizableelytra.data;

import com.hidoni.customizableelytra.recipe.*;
import com.hidoni.customizableelytra.registry.ModItems;
import com.hidoni.customizableelytra.registry.ModRecipes;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class ModRecipeProvider extends RecipeProvider {
    private ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    public static MultiRegistryBootstrap create() {
        return new MultiRegistryBootstrap() {
            @Override
            public @NotNull Set<ResourceKey<? extends Registry<?>>> requestedRegistries() {
                return Set.of(Registries.RECIPE, Registries.ADVANCEMENT);
            }

            @Override
            public void run(@NotNull BootstrapGetter registries) {
                new ModRecipeProvider(registries.get(Registries.RECIPE), registries.get(Registries.ADVANCEMENT)).buildRecipes();
            }
        };
    }

    @Override
    protected void buildRecipes() {
        dyedItem(ModItems.ELYTRA_WING.get(), "dyed_armor");
        SpecialRecipeBuilder.special(ElytraMiscellaneousCustomizationRecipe::new).save(output, ModRecipes.ELYTRA_MISCELLANEOUS_CUSTOMIZATION_RECIPE.getIdentifier().getPath());
        SpecialRecipeBuilder.special(SplitToWingsRecipe::new).save(output, ModRecipes.SPLIT_TO_WINGS_RECIPE.getIdentifier().getPath());
        SpecialRecipeBuilder.special(CombineWingsRecipe::new).save(output, ModRecipes.COMBINE_WINGS_RECIPE.getIdentifier().getPath());
        SpecialRecipeBuilder.special(ElytraBannerRecipe::new).save(output, ModRecipes.ELYTRA_BANNER_RECIPE.getIdentifier().getPath());
        SpecialRecipeBuilder.special(ElytraDyeRecipe::new).save(output, ModRecipes.ELYTRA_DYE_RECIPE.getIdentifier().getPath());
    }
}

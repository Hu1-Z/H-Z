package com.railwayteam.railways.base.data.recipe;

import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipeBuilder;
import com.simibubi.create.content.trains.track.TrackMaterial;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

public class RailwaysSequencedAssemblyRecipeBuilder extends SequencedAssemblyRecipeBuilder {
   private TrackMaterial trackMaterial;

   public RailwaysSequencedAssemblyRecipeBuilder(ResourceLocation id) {
      super(id);
   }

   public RailwaysSequencedAssemblyRecipeBuilder conditionalMaterial(TrackMaterial trackMaterial) {
      this.trackMaterial = trackMaterial;
      return this;
   }

   public void build(RecipeOutput consumer) {
      if (this.trackMaterial != null
         && !this.trackMaterial.id.getNamespace().equals("railways")
         && !this.trackMaterial.id.getNamespace().equals("minecraft")
         && !this.trackMaterial.id.getNamespace().equals("create")) {
         consumer = consumer.withConditions(new ICondition[]{new ModLoadedCondition(this.trackMaterial.id.getNamespace())});
      }

      super.build(consumer);
   }
}

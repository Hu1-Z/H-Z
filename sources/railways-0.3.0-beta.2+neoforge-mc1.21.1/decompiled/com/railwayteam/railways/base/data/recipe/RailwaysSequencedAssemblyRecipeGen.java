package com.railwayteam.railways.base.data.recipe;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.compat.tracks.TrackCompatUtils;
import com.railwayteam.railways.multiloader.CommonTags;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.railwayteam.railways.util.TextUtils;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe.Builder;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipeBuilder;
import com.simibubi.create.content.trains.track.TrackMaterial;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public class RailwaysSequencedAssemblyRecipeGen extends RailwaysRecipeProvider {
   final EnumMap<DyeColor, RailwaysRecipeProvider.GeneratedRecipe> CONDUCTOR_CAPS = new EnumMap<>(DyeColor.class);
   final Map<TrackMaterial, RailwaysRecipeProvider.GeneratedRecipe> TRACKS = new HashMap<>();

   public RailwaysSequencedAssemblyRecipeGen(PackOutput output, CompletableFuture<Provider> lookupProvider) {
      super(output, lookupProvider);

      for (DyeColor color : DyeColor.values()) {
         String colorName = TextUtils.titleCaseConversion(color.getName().replace("_", " "));
         String colorReg = color.getName().toLowerCase(Locale.ROOT);
         this.CONDUCTOR_CAPS
            .put(
               color,
               this.create(
                  colorReg + "_conductor_cap",
                  b -> b.require(CRItems.woolByColor(color))
                     .transitionTo((ItemLike)CRItems.ITEM_INCOMPLETE_CONDUCTOR_CAP.get(color).get())
                     .addOutput((ItemLike)CRItems.ITEM_CONDUCTOR_CAP.get(color).get(), 1.0F)
                     .loops(1)
                     .addStep(CuttingRecipe::new, rb -> rb)
                     .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(Ingredient.of(new ItemLike[]{AllItems.PRECISION_MECHANISM})))
                     .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(Ingredient.of(new ItemLike[]{Items.STRING})))
               )
            );
      }

      List<TrackMaterial> trackMaterials = new ArrayList<>(TrackMaterial.allFromMod("railways"));

      for (String mod : TrackCompatUtils.TRACK_COMPAT_MODS) {
         trackMaterials.addAll(TrackMaterial.allFromMod(mod));
      }

      for (TrackMaterial material : trackMaterials) {
         boolean isCompat = TrackCompatUtils.TRACK_COMPAT_MODS.contains(material.id.getNamespace());
         if (material != CRTrackMaterials.PHANTOM
            && material != CRTrackMaterials.WIDE_GAUGE_PHANTOM
            && material != CRTrackMaterials.NARROW_GAUGE_PHANTOM
            && material != CRTrackMaterials.MONORAIL) {
            if (material.trackType == CRTrackMaterials.CRTrackType.WIDE_GAUGE) {
               TrackMaterial baseMaterial = CRTrackMaterials.getBaseFromWide(material);
               if (baseMaterial != null) {
                  Ingredient sleeperIngredient = material == CRTrackMaterials.WIDE_GAUGE_ANDESITE
                     ? Ingredient.of(AllItemTags.SLEEPERS.tag)
                     : resolveCompatSleeperIngredient(baseMaterial);
                  this.TRACKS
                     .put(
                        material,
                        this.create(
                           "track_" + (material.id.getNamespace().equals("railways") ? "" : material.id.getNamespace() + "_") + material.resourceName(),
                           b -> b.conditionalMaterial(material)
                              .require(baseMaterial.getBlock())
                              .transitionTo((ItemLike)CRItems.ITEM_INCOMPLETE_TRACK.get(material).get())
                              .addOutput(material.getBlock(), 1.0F)
                              .loops(1)
                              .addStep(CuttingRecipe::new, rb -> rb)
                              .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(sleeperIngredient))
                              .addStep(PressingRecipe::new, rb -> rb)
                        )
                     );
               }
            } else if (material.trackType == CRTrackMaterials.CRTrackType.NARROW_GAUGE) {
               TrackMaterial baseMaterial = CRTrackMaterials.getBaseFromNarrow(material);
               if (baseMaterial != null) {
                  Ingredient sleeperIngredient = material == CRTrackMaterials.NARROW_GAUGE_ANDESITE
                     ? Ingredient.of(AllItemTags.SLEEPERS.tag)
                     : resolveCompatSleeperIngredient(baseMaterial);
                  Ingredient finalRailsIngredient = isCompat ? baseMaterial.railsIngredient : baseMaterial.railsIngredient;
                  this.TRACKS
                     .put(
                        material,
                        this.create(
                           "track_" + (material.id.getNamespace().equals("railways") ? "" : material.id.getNamespace() + "_") + material.resourceName(),
                           b -> b.conditionalMaterial(material)
                              .require(sleeperIngredient)
                              .transitionTo((ItemLike)CRItems.ITEM_INCOMPLETE_TRACK.get(material).get())
                              .addOutput(material.getBlock(), 1.0F)
                              .loops(1)
                              .addStep(CuttingRecipe::new, rb -> rb)
                              .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(finalRailsIngredient))
                              .addStep(PressingRecipe::new, rb -> rb)
                        )
                     );
               }
            } else if (isCompat || !material.railsIngredient.isEmpty() && !material.sleeperIngredient.isEmpty()) {
               Ingredient sleeperIngredient = resolveCompatSleeperIngredient(material);
               Ingredient finalRailsIngredient = material.railsIngredient;
               this.TRACKS
                  .put(
                     material,
                     this.create(
                        "track_" + (material.id.getNamespace().equals("railways") ? "" : material.id.getNamespace() + "_") + material.resourceName(),
                        b -> b.conditionalMaterial(material)
                           .require(sleeperIngredient)
                           .transitionTo((ItemLike)CRItems.ITEM_INCOMPLETE_TRACK.get(material).get())
                           .addOutput(material.getBlock(), 1.0F)
                           .loops(1)
                           .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(finalRailsIngredient))
                           .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(finalRailsIngredient))
                           .addStep(PressingRecipe::new, rb -> rb)
                     )
                  );
            }
         }
      }

      this.TRACKS
         .put(
            CRTrackMaterials.PHANTOM,
            this.create(
               "track_phantom",
               b -> b.require(Ingredient.of(new ItemLike[]{Items.PHANTOM_MEMBRANE}))
                  .transitionTo((ItemLike)CRItems.ITEM_INCOMPLETE_TRACK.get(CRTrackMaterials.PHANTOM).get())
                  .addOutput(new ItemStack(CRTrackMaterials.PHANTOM.getBlock(), 32), 1.0F)
                  .loops(1)
                  .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(Ingredient.of(CommonTags.IRON_INGOTS.tag)))
                  .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(Ingredient.of(CommonTags.IRON_INGOTS.tag)))
                  .addStep(PressingRecipe::new, rb -> rb)
            )
         );
      this.TRACKS
         .put(
            CRTrackMaterials.WIDE_GAUGE_PHANTOM,
            this.create(
               "track_phantom_wide",
               b -> b.require(CRTrackMaterials.PHANTOM.getBlock())
                  .transitionTo((ItemLike)CRItems.ITEM_INCOMPLETE_TRACK.get(CRTrackMaterials.WIDE_GAUGE_PHANTOM).get())
                  .addOutput(CRTrackMaterials.WIDE_GAUGE_PHANTOM.getBlock(), 1.0F)
                  .loops(1)
                  .addStep(CuttingRecipe::new, rb -> rb)
                  .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(Ingredient.of(new ItemLike[]{Items.PHANTOM_MEMBRANE})))
                  .addStep(PressingRecipe::new, rb -> rb)
            )
         );
      this.TRACKS
         .put(
            CRTrackMaterials.NARROW_GAUGE_PHANTOM,
            this.create(
               "track_phantom_narrow",
               b -> b.require(Ingredient.of(new ItemLike[]{Items.PHANTOM_MEMBRANE}))
                  .transitionTo((ItemLike)CRItems.ITEM_INCOMPLETE_TRACK.get(CRTrackMaterials.NARROW_GAUGE_PHANTOM).get())
                  .addOutput(new ItemStack(CRTrackMaterials.NARROW_GAUGE_PHANTOM.getBlock(), 32), 1.0F)
                  .loops(1)
                  .addStep(CuttingRecipe::new, rb -> rb)
                  .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(Ingredient.of(CommonTags.IRON_INGOTS.tag)))
                  .addStep(PressingRecipe::new, rb -> rb)
            )
         );
      this.TRACKS
         .put(
            CRTrackMaterials.MONORAIL,
            this.create(
               "track_monorail",
               b -> b.require(Ingredient.of(new ItemLike[]{(ItemLike)AllBlocks.METAL_GIRDER.get()}))
                  .transitionTo((ItemLike)CRItems.ITEM_INCOMPLETE_TRACK.get(CRTrackMaterials.MONORAIL).get())
                  .addOutput(new ItemStack(CRTrackMaterials.MONORAIL.getBlock(), 6), 1.0F)
                  .loops(1)
                  .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(Ingredient.of(new ItemLike[]{(ItemLike)AllBlocks.METAL_BRACKET.get()})))
                  .addStep(DeployerApplicationRecipe::new, rb -> (Builder)rb.require(Ingredient.of(new ItemLike[]{(ItemLike)AllItems.IRON_SHEET.get()})))
                  .addStep(PressingRecipe::new, rb -> rb)
            )
         );
   }

   public static RailwaysSequencedAssemblyRecipeGen create(PackOutput output, CompletableFuture<Provider> lookupProvider) {
      return new RailwaysSequencedAssemblyRecipeGen(output, lookupProvider);
   }

   protected RailwaysRecipeProvider.GeneratedRecipe create(
      String name, Function<RailwaysSequencedAssemblyRecipeBuilder, SequencedAssemblyRecipeBuilder> transform
   ) {
      RailwaysRecipeProvider.GeneratedRecipe generatedRecipe = c -> transform.apply(new RailwaysSequencedAssemblyRecipeBuilder(Railways.asResource(name)))
         .build(c);
      this.all.add(generatedRecipe);
      return generatedRecipe;
   }

   private static Ingredient resolveCompatSleeperIngredient(TrackMaterial material) {
      if (!material.sleeperIngredient.isEmpty()) {
         return material.sleeperIngredient;
      }

      ResourceLocation tagId = ResourceLocation.fromNamespaceAndPath("railways", "compat_slabs/" + material.id.getNamespace() + "/" + material.resourceName());
      return Ingredient.of(TagKey.create(Registries.ITEM, tagId));
   }
}

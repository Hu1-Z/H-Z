package com.railwayteam.railways.compat.tracks;

import com.railwayteam.railways.ModSetup;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.mixin.AccessorIngredient$TagValue;
import com.railwayteam.railways.multiloader.CommonTags;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.railwayteam.railways.util.TextUtils;
import com.railwayteam.railways.util.Utils;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackMaterialFactory;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class GenericTrackCompat {
   private static final Map<String, GenericTrackCompat> ALL = new HashMap<>();
   public final Mods mod;
   public final String modid;
   public boolean modLoaded;
   protected final Map<String, TrackMaterial> MATERIALS = new HashMap<>();
   protected final Map<String, NonNullSupplier<? extends TrackBlock>> BLOCKS = new HashMap<>();

   public GenericTrackCompat(Mods mod) {
      this.mod = mod;
      this.modid = mod.asId();
      this.modLoaded = mod.isLoaded;
      ALL.put(this.modid, this);
   }

   public static GenericTrackCompat get(String modid) {
      return ALL.get(modid);
   }

   public static boolean isDataGen() {
      return Utils.isEnvVarTrue("DATAGEN");
   }

   protected final boolean shouldRegisterMissing() {
      return isDataGen() || CRConfigs.getRegisterMissingTracks() || this.modLoaded;
   }

   public void register(String... names) {
      if (this.shouldRegisterMissing()) {
         for (String name : names) {
            Optional<Block> baseBlock = BuiltInRegistries.BLOCK.getOptional(this.getSlabLocation(name));
            TrackMaterial standardMaterial = TrackCompatUtils.buildCompatModels(
               this,
               TrackMaterialFactory.make(this.asResource(name))
                  .lang(this.langName(name))
                  .block(() -> this.BLOCKS.get(name))
                  .particle(this.asResource("block/track/" + name + "/standard_track_crossing_" + name))
                  .sleeper(baseBlock.<Ingredient>map(xva$0 -> Ingredient.of(new ItemLike[]{xva$0})).orElse(Ingredient.EMPTY))
                  .rails(this.getIngredientForRail())
            );
            this.MATERIALS.put(name, standardMaterial);
            NonNullSupplier<TrackBlock> standardBlock = TrackCompatUtils.makeTrack(standardMaterial);
            this.BLOCKS.put(name, standardBlock);
            CRItems.ITEM_INCOMPLETE_TRACK
               .put(
                  standardMaterial,
                  Railways.registrate()
                     .item("track_incomplete_" + this.modid + "_" + standardMaterial.resourceName(), SequencedAssemblyItem::new)
                     .model(
                        (c, p) -> p.generated(
                           c, new ResourceLocation[]{this.asResource("item/track_incomplete/track_incomplete_" + standardMaterial.resourceName())}
                        )
                     )
                     .lang("Incomplete " + standardMaterial.langName + " Track")
                     .register()
               );
            TrackMaterial wideMaterial = this.wideVariant(standardMaterial);
            this.MATERIALS.put(name + "_wide", wideMaterial);
            CRTrackMaterials.WIDE_GAUGE.put(standardMaterial, wideMaterial);
            CRTrackMaterials.WIDE_GAUGE_REVERSE.put(wideMaterial, standardMaterial);
            NonNullSupplier<TrackBlock> wideBlock = TrackCompatUtils.makeTrack(
               wideMaterial, WideGaugeCompatTrackBlockStateGenerator.create()::generate, t -> {}, p -> p
            );
            CRBlocks.WIDE_GAUGE_TRACKS.put(wideMaterial, wideBlock);
            this.BLOCKS.put(name + "_wide", wideBlock);
            CRItems.ITEM_INCOMPLETE_TRACK
               .put(
                  wideMaterial,
                  Railways.registrate()
                     .item("track_incomplete_" + this.modid + "_" + wideMaterial.resourceName(), SequencedAssemblyItem::new)
                     .model(
                        (c, p) -> p.generated(
                           c, new ResourceLocation[]{this.asResource("item/track_incomplete/track_incomplete_" + wideMaterial.resourceName())}
                        )
                     )
                     .lang("Incomplete " + wideMaterial.langName + " Track")
                     .register()
               );
            TrackMaterial narrowMaterial = this.narrowVariant(standardMaterial);
            this.MATERIALS.put(name + "_narrow", narrowMaterial);
            CRTrackMaterials.NARROW_GAUGE.put(standardMaterial, narrowMaterial);
            CRTrackMaterials.NARROW_GAUGE_REVERSE.put(narrowMaterial, standardMaterial);
            NonNullSupplier<TrackBlock> narrowBlock = TrackCompatUtils.makeTrack(
               narrowMaterial, NarrowGaugeCompatTrackBlockStateGenerator.create()::generate, t -> {}, p -> p
            );
            CRBlocks.NARROW_GAUGE_TRACKS.put(narrowMaterial, narrowBlock);
            this.BLOCKS.put(name + "_narrow", narrowBlock);
            CRItems.ITEM_INCOMPLETE_TRACK
               .put(
                  narrowMaterial,
                  Railways.registrate()
                     .item("track_incomplete_" + this.modid + "_" + narrowMaterial.resourceName(), SequencedAssemblyItem::new)
                     .model(
                        (c, p) -> p.generated(
                           c, new ResourceLocation[]{this.asResource("item/track_incomplete/track_incomplete_" + narrowMaterial.resourceName())}
                        )
                     )
                     .lang("Incomplete " + narrowMaterial.langName + " Track")
                     .register()
               );
         }
      }
   }

   protected String langName(String name) {
      return TextUtils.titleCaseConversion(name.replace('_', ' '));
   }

   protected ResourceLocation asResource(String path) {
      return ResourceLocation.fromNamespaceAndPath(this.modid, path);
   }

   protected ResourceLocation getSlabLocation(String name) {
      return this.asResource(name + "_slab");
   }

   protected String getLang(String name) {
      return name;
   }

   protected Ingredient getIngredientForRail() {
      return Ingredient.fromValues(
         Stream.of(
            AccessorIngredient$TagValue.railways$create(CommonTags.IRON_NUGGETS.tag), AccessorIngredient$TagValue.railways$create(CommonTags.ZINC_NUGGETS.tag)
         )
      );
   }

   private TrackMaterial wideVariant(TrackMaterial material) {
      String path = material.id.getPath() + "_wide";
      return TrackCompatUtils.buildCompatModels(
         this,
         TrackMaterialFactory.make(this.asResource(path))
            .lang("Wide " + material.langName)
            .trackType(CRTrackMaterials.CRTrackType.WIDE_GAUGE)
            .block(() -> CRBlocks.WIDE_GAUGE_TRACKS.get(CRTrackMaterials.WIDE_GAUGE.get(material)))
            .particle(material.particle)
            .noRecipeGen()
      );
   }

   private TrackMaterial narrowVariant(TrackMaterial material) {
      String path = material.id.getPath() + "_narrow";
      return TrackCompatUtils.buildCompatModels(
         this,
         TrackMaterialFactory.make(this.asResource(path))
            .lang("Narrow " + material.langName)
            .trackType(CRTrackMaterials.CRTrackType.NARROW_GAUGE)
            .block(() -> CRBlocks.NARROW_GAUGE_TRACKS.get(CRTrackMaterials.NARROW_GAUGE.get(material)))
            .particle(material.particle)
            .noRecipeGen()
      );
   }

   static {
      ModSetup.useTracksTab();
   }
}

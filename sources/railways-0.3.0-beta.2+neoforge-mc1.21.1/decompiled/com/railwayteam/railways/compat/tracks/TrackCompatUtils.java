package com.railwayteam.railways.compat.tracks;

import com.google.common.collect.ImmutableSet;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.CRTagGen;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.mixin.AccessorTrackMaterialFactory;
import com.railwayteam.railways.multiloader.CommonTags;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockItem;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackMaterialFactory;
import com.simibubi.create.content.trains.track.TrackModel;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public abstract class TrackCompatUtils {
   public static final Set<String> TRACK_COMPAT_MODS = ImmutableSet.of(
      "biomesoplenty", "blue_skies", "byg", "create_dd", "hexcasting", "natures_spirit", new String[]{"quark", "tfc", "twilightforest"}
   );
   private static final CreateRegistrate REGISTRATE = Railways.registrate();

   public static boolean anyLoaded() {
      if (!GenericTrackCompat.isDataGen() && !CRConfigs.getRegisterMissingTracks()) {
         for (String mod : TRACK_COMPAT_MODS) {
            if (Mods.valueOf(mod.toUpperCase(Locale.ROOT)).isLoaded) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static BlockEntry<TrackBlock> makeTrack(TrackMaterial material) {
      return makeTrack(material, CompatTrackBlockStateGenerator.create()::generate);
   }

   public static BlockEntry<TrackBlock> makeTrack(
      TrackMaterial material, NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen
   ) {
      return makeTrack(material, blockstateGen, t -> {});
   }

   public static BlockEntry<TrackBlock> makeTrack(
      TrackMaterial material,
      NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen,
      NonNullConsumer<? super TrackBlock> onRegister
   ) {
      return makeTrack(material, blockstateGen, onRegister, p -> p);
   }

   public static BlockEntry<TrackBlock> makeTrack(
      TrackMaterial material,
      NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen,
      Function<Properties, Properties> collectProperties
   ) {
      return makeTrack(material, blockstateGen, t -> {}, collectProperties);
   }

   public static BlockEntry<TrackBlock> makeTrack(
      TrackMaterial material,
      NonNullBiConsumer<DataGenContext<Block, TrackBlock>, RegistrateBlockstateProvider> blockstateGen,
      NonNullConsumer<? super TrackBlock> onRegister,
      Function<Properties, Properties> collectProperties
   ) {
      String owningMod = material.id.getNamespace();
      String name = "track_" + owningMod + "_" + material.resourceName();
      CRTagGen.addOptionalTag(
         Railways.asResource(name),
         AllBlockTags.TRACKS.tag,
         CommonTags.RELOCATION_NOT_SUPPORTED.forge,
         CommonTags.RELOCATION_NOT_SUPPORTED.fabric,
         BlockTags.MINEABLE_WITH_PICKAXE
      );
      if (material.trackType != CRTrackMaterials.CRTrackType.MONORAIL) {
         CRTagGen.addOptionalTag(Railways.asResource(name), AllBlockTags.GIRDABLE_TRACKS.tag);
      }

      return ((BlockBuilder)((BlockBuilder)((BlockBuilder)((BlockBuilder)REGISTRATE.block(name, material::createBlock)
                     .initialProperties(SharedProperties::stone)
                     .properties(p -> collectProperties.apply(p).mapColor(MapColor.METAL).strength(0.8F).sound(SoundType.METAL).noOcclusion())
                     .addLayer(() -> RenderType::cutoutMipped)
                     .blockstate(blockstateGen)
                     .lang(material.langName + " Train Track")
                     .onRegister(onRegister))
                  .onRegister(CreateRegistrate.blockModel(() -> TrackModel::new)))
               .onRegister(CRTrackMaterials::addToBlockEntityType))
            .item(TrackBlockItem::new)
            .removeTab(null)
            .model(
               (c, p) -> p.generated(c, new ResourceLocation[]{ResourceLocation.fromNamespaceAndPath(owningMod, "item/track/track_" + material.resourceName())})
            )
            .build())
         .register();
   }

   public static TrackMaterial buildCompatModels(GenericTrackCompat trackCompat, TrackMaterialFactory factory) {
      String namespace = ((AccessorTrackMaterialFactory)factory).getId().getNamespace();
      String path = ((AccessorTrackMaterialFactory)factory).getId().getPath();
      String prefix = "block/track/compat/" + namespace + "/" + path + "/";
      TrackMaterialFactory materialFactory = factory.customModels(
         () -> () -> PartialModel.of(Railways.asResource(prefix + "tie")),
         () -> () -> PartialModel.of(Railways.asResource(prefix + "segment_left")),
         () -> () -> PartialModel.of(Railways.asResource(prefix + "segment_right"))
      );
      String customLang = trackCompat.getLang(path);
      if (!path.equals(customLang)) {
         materialFactory.lang(customLang);
      }

      return materialFactory.build();
   }
}

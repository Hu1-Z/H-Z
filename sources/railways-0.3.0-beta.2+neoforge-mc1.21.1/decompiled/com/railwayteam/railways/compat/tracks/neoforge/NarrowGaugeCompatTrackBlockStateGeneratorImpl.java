package com.railwayteam.railways.compat.tracks.neoforge;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.compat.tracks.NarrowGaugeCompatTrackBlockStateGenerator;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackShape;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public class NarrowGaugeCompatTrackBlockStateGeneratorImpl extends NarrowGaugeCompatTrackBlockStateGenerator {
   public <T extends Block> ModelFile getModel(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov, BlockState state) {
      TrackShape value = (TrackShape)state.getValue(TrackBlock.SHAPE);
      TrackMaterial material = ((TrackBlock)ctx.getEntry()).getMaterial();
      if (value == TrackShape.NONE) {
         return prov.models().getExistingFile(prov.mcLoc("block/air"));
      }

      String textureModId = material.id.getNamespace();
      String resName = material.resourceName().replaceFirst("_narrow", "");
      String texturePrefix = "block/track/" + resName + "/";
      String outputPrefix = "block/track/compat/" + material.id.getNamespace() + "/" + material.resourceName() + "/";
      Map<String, String> textureMap = new HashMap<>();
      switch (value) {
         case TE:
         case TN:
         case TS:
         case TW:
            textureMap.put("1", "portal_track_");
            textureMap.put("2", "portal_track_mip_");
            textureMap.put("3", "standard_track_");
            break;
         case AE:
         case AW:
         case AN:
         case AS:
            textureMap.put("0", "standard_track_");
            textureMap.put("1", "standard_track_mip_");
            break;
         case CR_O:
         case XO:
         case ZO:
         case ND:
         case PD:
         case CR_D:
         case CR_NDX:
         case CR_NDZ:
         case CR_PDX:
         case CR_PDZ:
            textureMap.put("1", "standard_track_");
            textureMap.put("2", "standard_track_mip_");
            textureMap.put("3", "standard_track_crossing_");
            break;
         default:
            textureMap.put("0", "standard_track_");
            textureMap.put("1", "standard_track_mip_");
            textureMap.put("2", "standard_track_crossing_");
      }

      BlockModelBuilder builder = (BlockModelBuilder)((BlockModelBuilder)prov.models()
            .withExistingParent(outputPrefix + value.getModel(), Railways.asResource("block/narrow_gauge_base/" + value.getModel())))
         .texture("particle", material.particle);

      for (String k : textureMap.keySet()) {
         builder = (BlockModelBuilder)builder.texture(k, ResourceLocation.fromNamespaceAndPath(textureModId, texturePrefix + textureMap.get(k) + resName));
      }

      for (String k : new String[]{"segment_left", "segment_right", "tie"}) {
         ((BlockModelBuilder)((BlockModelBuilder)((BlockModelBuilder)prov.models()
                     .withExistingParent(outputPrefix + k, Railways.asResource("block/narrow_gauge_base/" + k)))
                  .texture("0", ResourceLocation.fromNamespaceAndPath(textureModId, texturePrefix + "standard_track_" + resName)))
               .texture("1", ResourceLocation.fromNamespaceAndPath(textureModId, texturePrefix + "standard_track_mip_" + resName)))
            .texture("particle", material.particle);
      }

      return builder;
   }

   public static NarrowGaugeCompatTrackBlockStateGenerator create() {
      return new NarrowGaugeCompatTrackBlockStateGeneratorImpl();
   }
}

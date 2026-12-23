package com.railwayteam.railways.content.custom_tracks.neoforge;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.custom_tracks.CustomTrackBlockStateGenerator;
import com.railwayteam.railways.content.custom_tracks.TransparentSegmentTrackBlock;
import com.simibubi.create.Create;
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
import net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile;

public class CustomTrackBlockStateGeneratorImpl extends CustomTrackBlockStateGenerator {
   public static CustomTrackBlockStateGenerator create() {
      return new CustomTrackBlockStateGeneratorImpl();
   }

   public <T extends Block> ModelFile getModel(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov, BlockState state) {
      TrackShape value = (TrackShape)state.getValue(TrackBlock.SHAPE);
      TrackMaterial material = ((TrackBlock)ctx.getEntry()).getMaterial();
      if (value == TrackShape.NONE) {
         return prov.models().getExistingFile(prov.mcLoc("block/air"));
      }

      String prefix = "block/track/" + material.resourceName() + "/";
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
            textureMap.put("1", "standard_track_");
            textureMap.put("2", "standard_track_mip_");
            textureMap.put("3", "standard_track_crossing_");
            break;
         default:
            textureMap.put("0", "standard_track_");
            textureMap.put("1", "standard_track_mip_");
            textureMap.put("2", "standard_track_crossing_");
      }

      BlockModelBuilder builder = (BlockModelBuilder)((BlockModelBuilder)((BlockModelBuilder)prov.models().getBuilder(prefix + value.getModel()))
            .parent(new UncheckedModelFile(Create.asResource("block/track/" + value.getModel()))))
         .texture("particle", material.particle);

      for (String k : textureMap.keySet()) {
         builder = (BlockModelBuilder)builder.texture(k, Railways.asResource(prefix + textureMap.get(k) + material.resourceName()));
      }

      for (String k : new String[]{"segment_left", "segment_right", "tie"}) {
         BlockModelBuilder model = (BlockModelBuilder)((BlockModelBuilder)((BlockModelBuilder)((BlockModelBuilder)((BlockModelBuilder)prov.models()
                        .getBuilder(prefix + k))
                     .parent(new UncheckedModelFile(Create.asResource("block/track/" + k))))
                  .texture("0", prefix + "standard_track_" + material.resourceName()))
               .texture("1", prefix + "standard_track_mip_" + material.resourceName()))
            .texture("particle", material.particle);
         if (!k.equals("tie") && state.getBlock() instanceof TransparentSegmentTrackBlock) {
            model.renderType(ResourceLocation.withDefaultNamespace("cutout_mipped"));
         }
      }

      return builder;
   }
}

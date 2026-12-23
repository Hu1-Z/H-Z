package com.railwayteam.railways.content.custom_tracks.monorail.neoforge;

import com.railwayteam.railways.content.custom_tracks.monorail.MonorailBlockStateGenerator;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackShape;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public class MonorailBlockStateGeneratorImpl extends MonorailBlockStateGenerator {
   public static MonorailBlockStateGenerator create() {
      return new MonorailBlockStateGeneratorImpl();
   }

   public <T extends Block> ModelFile getModel(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov, BlockState state) {
      TrackShape value = (TrackShape)state.getValue(TrackBlock.SHAPE);
      return value == TrackShape.NONE
         ? prov.models().getExistingFile(prov.mcLoc("block/air"))
         : prov.models().getExistingFile(prov.modLoc("block/monorail/monorail/static_blocks/" + value.getModel()));
   }
}

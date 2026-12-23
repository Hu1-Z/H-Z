package com.railwayteam.railways.content.fuel.tank;

import com.railwayteam.railways.Railways;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public class FuelTankGenerator {
   public <T extends Block> void generate(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov) {
      prov.getVariantBuilder((Block)ctx.getEntry()).forAllStates(state -> {
         boolean top = (Boolean)state.getValue(FuelTankBlock.TOP);
         boolean bottom = (Boolean)state.getValue(FuelTankBlock.BOTTOM);
         FuelTankBlock.Shape shape = (FuelTankBlock.Shape)state.getValue(FuelTankBlock.SHAPE);
         String position = top && bottom ? "single" : (top ? "top" : (bottom ? "bottom" : "middle"));
         String suffix = shape == FuelTankBlock.Shape.PLAIN ? "" : "_" + shape.getSerializedName();
         ModelFile model = prov.models().getExistingFile(Railways.asResource("block/fuel_tank/block_" + position + suffix));
         return ConfiguredModel.builder().modelFile(model).build();
      });
   }
}

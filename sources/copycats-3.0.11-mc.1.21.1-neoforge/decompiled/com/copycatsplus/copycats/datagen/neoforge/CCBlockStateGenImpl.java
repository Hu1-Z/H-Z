package com.copycatsplus.copycats.datagen.neoforge;

import com.copycatsplus.copycats.CCBlockStateProperties;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatGlassFluidPipeBlock;
import com.copycatsplus.copycats.foundation.copycat.CopycatBaseBlock;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public class CCBlockStateGenImpl {
   public static void glassPipe(DataGenContext<Block, CopycatGlassFluidPipeBlock> c, RegistrateBlockstateProvider p) {
      p.getVariantBuilder((Block)c.getEntry())
         .forAllStatesExcept(
            state -> {
               Axis axis = (Axis)state.getValue(BlockStateProperties.AXIS);
               return ConfiguredModel.builder()
                  .modelFile(p.models().getExistingFile(p.modLoc("block/fluid_pipe/window")))
                  .uvLock(false)
                  .rotationX(axis == Axis.Y ? 0 : 90)
                  .rotationY(axis == Axis.X ? 90 : 0)
                  .build();
            },
            new Property[]{BlockStateProperties.WATERLOGGED}
         );
   }

   public static void base(DataGenContext<Block, CopycatBaseBlock> c, RegistrateBlockstateProvider p) {
      p.getVariantBuilder((Block)c.getEntry()).forAllStatesExcept(state -> {
         int baseType = (Integer)state.getValue(CCBlockStateProperties.BASE_TYPE);
         return ConfiguredModel.builder().modelFile(p.models().cubeAll(c.getName() + "_" + baseType, p.modLoc("block/copycat_base_" + baseType))).build();
      }, new Property[0]);
   }
}

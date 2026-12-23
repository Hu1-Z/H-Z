package com.copycatsplus.copycats.datagen;

import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatGlassFluidPipeBlock;
import com.copycatsplus.copycats.datagen.neoforge.CCBlockStateGenImpl;
import com.copycatsplus.copycats.foundation.copycat.CopycatBaseBlock;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.world.level.block.Block;

public class CCBlockStateGen {
   @ExpectPlatform
   @Transformed
   public static void glassPipe(DataGenContext<Block, CopycatGlassFluidPipeBlock> c, RegistrateBlockstateProvider p) {
      CCBlockStateGenImpl.glassPipe(c, p);
   }

   @ExpectPlatform
   @Transformed
   public static void base(DataGenContext<Block, CopycatBaseBlock> c, RegistrateBlockstateProvider p) {
      CCBlockStateGenImpl.base(c, p);
   }
}

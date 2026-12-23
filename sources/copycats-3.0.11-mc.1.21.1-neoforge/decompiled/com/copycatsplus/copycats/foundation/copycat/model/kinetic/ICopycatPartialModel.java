package com.copycatsplus.copycats.foundation.copycat.model.kinetic;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.Property;

public interface ICopycatPartialModel {
   BakedModel getModel();

   Property<?>[] getProperties();

   static BakedModel modelOf(CopycatModelCore core) {
      return CopycatModelCore.createKineticModel(Minecraft.getInstance().getBlockRenderer().getBlockModel(Blocks.AIR.defaultBlockState()), core);
   }
}

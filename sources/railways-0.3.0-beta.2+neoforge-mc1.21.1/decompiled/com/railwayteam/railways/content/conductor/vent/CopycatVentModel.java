package com.railwayteam.railways.content.conductor.vent;

import com.railwayteam.railways.content.conductor.vent.neoforge.CopycatVentModelImpl;
import com.simibubi.create.content.decoration.copycat.CopycatModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public abstract class CopycatVentModel extends CopycatModel {
   protected static final AABB CUBE_AABB = new AABB(BlockPos.ZERO);

   public CopycatVentModel(BakedModel originalModel) {
      super(originalModel);
   }

   public static CopycatVentModel create(BakedModel bakedModel) {
      return CopycatVentModelImpl.create(bakedModel);
   }
}

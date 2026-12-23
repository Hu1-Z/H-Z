package com.copycatsplus.copycats.utility.shape;

import com.copycatsplus.copycats.mixin.copycat.VoxelShapeAccessor;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.shapes.SliceShape;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class ExtensibleVoxelShape extends SliceShape {
   public ExtensibleVoxelShape(VoxelShape voxelProvider) {
      super(voxelProvider, Axis.X, 0);
      ((VoxelShapeAccessor)this).copycats$setShape(((VoxelShapeAccessor)voxelProvider).copycats$getShape());
   }

   public abstract DoubleList getCoords(Axis var1);
}

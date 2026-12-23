package com.copycatsplus.copycats.utility.shape;

import com.copycatsplus.copycats.mixin.copycat.VoxelShapeAccessor;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.List;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes.DoubleLineConsumer;

public class OutlinedVoxelShape extends ExtensibleVoxelShape {
   private final VoxelShape collisionShape;
   private final List<Pair<Vec3, Vec3>> outlineShapeEdges;

   public OutlinedVoxelShape(VoxelShape collisionShape, List<Pair<Vec3, Vec3>> outlineShapeEdges) {
      super(collisionShape);
      this.collisionShape = collisionShape;
      this.outlineShapeEdges = outlineShapeEdges;
   }

   @Override
   public DoubleList getCoords(Axis axis) {
      return ((VoxelShapeAccessor)this.collisionShape).copycats$callGetCoords(axis);
   }

   public void forAllEdges(DoubleLineConsumer boxConsumer) {
      for (Pair<Vec3, Vec3> edge : this.outlineShapeEdges) {
         boxConsumer.consume(
            ((Vec3)edge.getFirst()).x,
            ((Vec3)edge.getFirst()).y,
            ((Vec3)edge.getFirst()).z,
            ((Vec3)edge.getSecond()).x,
            ((Vec3)edge.getSecond()).y,
            ((Vec3)edge.getSecond()).z
         );
      }
   }
}

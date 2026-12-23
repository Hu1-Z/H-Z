package com.mrcrayfish.furniture.refurbished.electricity;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.Nullable;

public class NodeHitResult extends HitResult {
   private final BlockPos pos;
   private final IElectricityNode node;

   public NodeHitResult(Vec3 hit, @Nullable BlockPos pos, @Nullable IElectricityNode node) {
      super(hit);
      this.pos = pos;
      this.node = node;
   }

   @Nullable
   public BlockPos getPos() {
      return this.pos;
   }

   @Nullable
   public IElectricityNode getNode() {
      return this.node;
   }

   public Type getType() {
      return this.node != null ? Type.BLOCK : Type.MISS;
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         NodeHitResult that = (NodeHitResult)o;
         return Objects.equals(this.pos, that.pos);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.pos != null ? this.pos.hashCode() : 0;
   }
}

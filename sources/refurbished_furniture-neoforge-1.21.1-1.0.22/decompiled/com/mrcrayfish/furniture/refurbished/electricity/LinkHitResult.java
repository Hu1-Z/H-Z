package com.mrcrayfish.furniture.refurbished.electricity;

import java.util.Objects;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.Nullable;

public class LinkHitResult extends HitResult {
   private final Connection connection;

   public LinkHitResult(Vec3 hit, @Nullable Connection connection) {
      super(hit);
      this.connection = connection;
   }

   public Connection getConnection() {
      return this.connection;
   }

   public Type getType() {
      return this.connection == null ? Type.MISS : Type.BLOCK;
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         LinkHitResult that = (LinkHitResult)o;
         return Objects.equals(this.connection, that.connection);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.connection != null ? this.connection.hashCode() : 0;
   }
}

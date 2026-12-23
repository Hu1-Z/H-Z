package net.mcreator.createstuffadditions.procedures;

import java.util.Comparator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CopperMagnetItemInHandTickProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         Vec3 _center = new Vec3(entity.getX(), entity.getY() + 1.0, entity.getZ());

         for (Entity entityiterator : world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(4.0), e -> true)
            .stream()
            .sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
            .toList()) {
            if (entityiterator instanceof ItemEntity) {
               entityiterator.setDeltaMovement(
                  new Vec3(
                     (entity.getX() - entityiterator.getX()) * 0.2,
                     (entity.getY() + 1.0 - entityiterator.getY()) * 0.2,
                     (entity.getZ() - entityiterator.getZ()) * 0.2
                  )
               );
            } else if (entityiterator != entity) {
               entityiterator.setDeltaMovement(
                  new Vec3(
                     entityiterator.getDeltaMovement().x() + (entity.getX() - entityiterator.getX()) * 0.005,
                     entityiterator.getDeltaMovement().y() + (entity.getY() + 1.0 - entityiterator.getY()) * 0.005,
                     entityiterator.getDeltaMovement().z() + (entity.getZ() - entityiterator.getZ()) * 0.005
                  )
               );
            }
         }
      }
   }
}

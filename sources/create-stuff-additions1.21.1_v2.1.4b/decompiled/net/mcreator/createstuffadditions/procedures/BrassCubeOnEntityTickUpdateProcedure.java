package net.mcreator.createstuffadditions.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class BrassCubeOnEntityTickUpdateProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         Entity _ent = entity;
         _ent.setYRot(0.0F);
         _ent.setXRot(0.0F);
         _ent.setYBodyRot(_ent.getYRot());
         _ent.setYHeadRot(_ent.getYRot());
         _ent.yRotO = _ent.getYRot();
         _ent.xRotO = _ent.getXRot();
         if (_ent instanceof LivingEntity _entity) {
            _entity.yBodyRotO = _entity.getYRot();
            _entity.yHeadRotO = _entity.getYRot();
         }

         if (entity.getDisplayName().getString().equals("ball")) {
            entity.getPersistentData().putBoolean("tagBall", true);
            if (!entity.onGround()) {
               entity.getPersistentData().putDouble("tagBounce", entity.getDeltaMovement().y() * -1.0);
            }

            if (entity.isShiftKeyDown()) {
               entity.getPersistentData().putDouble("tagBounce", 0.0);
            }

            if (entity.onGround() && !entity.isShiftKeyDown() && entity.getPersistentData().getDouble("tagBounce") > 0.5) {
               entity.setDeltaMovement(
                  new Vec3(entity.getDeltaMovement().x(), entity.getPersistentData().getDouble("tagBounce") * 0.75, entity.getDeltaMovement().z())
               );
            }
         } else {
            entity.getPersistentData().putBoolean("tagBall", false);
         }

         entity.fallDistance = 0.0F;
      }
   }
}

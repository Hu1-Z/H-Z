package bin.cnpcplus.trail;

import java.lang.reflect.Field;
import net.minecraft.network.syncher.EntityDataAccessor;
import noppes.npcs.entity.EntityProjectile;

public final class ProjectileParticleAccess {
   private static EntityDataAccessor<Integer> accessor;

   private ProjectileParticleAccess() {
   }

   private static synchronized EntityDataAccessor<Integer> get() {
      if (accessor != null) {
         return accessor;
      }

      try {
         Field field = EntityProjectile.class.getDeclaredField("Particle");
         field.setAccessible(true);
         accessor = (EntityDataAccessor<Integer>)field.get(null);
      } catch (ReflectiveOperationException | ClassCastException ignored) {
         accessor = null;
      }

      return accessor;
   }

   public static int getParticle(EntityProjectile projectile) {
      EntityDataAccessor<Integer> key = get();
      if (key != null && projectile != null) {
         try {
            Integer value = (Integer)projectile.getEntityData().get(key);
            return value == null ? 0 : value;
         } catch (RuntimeException ignored) {
            return 0;
         }
      } else {
         return 0;
      }
   }
}

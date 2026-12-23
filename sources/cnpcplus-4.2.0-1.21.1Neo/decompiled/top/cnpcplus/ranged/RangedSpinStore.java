package top.cnpcplus.ranged;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.EntityProjectile;
import noppes.npcs.entity.data.DataRanged;

public final class RangedSpinStore {
   public static final int AXIS_X = 0;
   public static final int AXIS_Y = 1;
   public static final int AXIS_Z = 2;
   public static final String NBT_KEY_X = "CNPCPlusSpinSpeed";
   public static final String NBT_KEY_Y = "CNPCPlusSpinSpeedY";
   public static final String NBT_KEY_Z = "CNPCPlusSpinSpeedZ";
   public static final float MAX_SPIN = 1000.0F;
   private static final String[] NBT_KEYS = new String[]{"CNPCPlusSpinSpeed", "CNPCPlusSpinSpeedY", "CNPCPlusSpinSpeedZ"};
   private static final Map<DataRanged, float[]> SPINS = new WeakHashMap<>();
   private static final Map<EntityProjectile, float[]> ANGLES = new WeakHashMap<>();
   private static final Object LOCK = new Object();

   private RangedSpinStore() {
   }

   public static float get(DataRanged ranged, int axis) {
      if (ranged != null && validAxis(axis)) {
         synchronized (LOCK) {
            float[] values = SPINS.get(ranged);
            return values == null ? 0.0F : values[axis];
         }
      } else {
         return 0.0F;
      }
   }

   public static void put(DataRanged ranged, int axis, float factor) {
      if (ranged != null && validAxis(axis)) {
         if (!Float.isFinite(factor)) {
            factor = 0.0F;
         }

         factor = Math.max(-1000.0F, Math.min(1000.0F, factor));
         synchronized (LOCK) {
            float[] values = SPINS.computeIfAbsent(ranged, ignored -> new float[3]);
            values[axis] = factor;
            if (values[0] == 0.0F && values[1] == 0.0F && values[2] == 0.0F) {
               SPINS.remove(ranged);
            }
         }
      }
   }

   public static void clear(DataRanged ranged) {
      if (ranged != null) {
         synchronized (LOCK) {
            SPINS.remove(ranged);
         }
      }
   }

   public static void write(DataRanged ranged, CompoundTag compound) {
      if (compound != null) {
         float x = get(ranged, 0);
         float y = get(ranged, 1);
         float z = get(ranged, 2);
         writeAxis(compound, 0, x);
         writeAxis(compound, 1, y);
         writeAxis(compound, 2, z);
      }
   }

   public static void read(DataRanged ranged, CompoundTag compound) {
      if (ranged != null && compound != null) {
         float x = readAxis(compound, 0);
         float y = readAxis(compound, 1);
         float z = readAxis(compound, 2);
         put(ranged, 0, x);
         put(ranged, 1, y);
         put(ranged, 2, z);
      }
   }

   public static void advanceAngles(EntityProjectile projectile, float x, float y, float z) {
      if (projectile != null && Float.isFinite(x) && Float.isFinite(y) && Float.isFinite(z)) {
         synchronized (LOCK) {
            float[] angles = ANGLES.computeIfAbsent(projectile, ignored -> new float[6]);
            angles[3] = angles[0];
            angles[4] = angles[1];
            angles[5] = angles[2];
            angles[0] += x;
            angles[1] += y;
            angles[2] += z;
         }
      }
   }

   public static float angleOf(EntityProjectile projectile, int axis, float partialTicks) {
      if (projectile != null && validAxis(axis)) {
         synchronized (LOCK) {
            float[] angles = ANGLES.get(projectile);
            if (angles == null) {
               return 0.0F;
            }

            float partial = Math.max(0.0F, Math.min(1.0F, partialTicks));
            return angles[axis + 3] + (angles[axis] - angles[axis + 3]) * partial;
         }
      } else {
         return 0.0F;
      }
   }

   private static void writeAxis(CompoundTag compound, int axis, float value) {
      String key = NBT_KEYS[axis];
      if (value == 0.0F) {
         compound.remove(key);
      } else {
         compound.putFloat(key, value);
      }
   }

   private static float readAxis(CompoundTag compound, int axis) {
      String key = NBT_KEYS[axis];
      return compound.contains(key, 99) ? compound.getFloat(key) : 0.0F;
   }

   private static boolean validAxis(int axis) {
      return axis >= 0 && axis <= 2;
   }
}

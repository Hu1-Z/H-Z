package top.cnpcplus.model;

import net.minecraft.nbt.CompoundTag;

public final class PartTransform {
   private static final String KEY = "CNPCPlusTransform";
   private static final String[] AXES = new String[]{"ScaleX", "ScaleY", "ScaleZ", "OffsetX", "OffsetY", "OffsetZ"};
   private final float[] values = new float[]{1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F};

   public float get(int axis) {
      return this.values[axis];
   }

   public void set(int axis, float value) {
      float min = axis < 3 ? 0.05F : -64.0F;
      float max = axis < 3 ? 8.0F : 64.0F;
      this.values[axis] = Float.isFinite(value) ? Math.max(min, Math.min(max, value)) : (axis < 3 ? 1.0F : 0.0F);
   }

   public boolean isIdentity() {
      for (int i = 0; i < 6; i++) {
         if (this.values[i] != (i < 3 ? 1 : 0)) {
            return false;
         }
      }

      return true;
   }

   public void read(CompoundTag part) {
      CompoundTag tag = part.getCompound("CNPCPlusTransform");

      for (int i = 0; i < 6; i++) {
         this.set(i, tag.contains(AXES[i], 99) ? tag.getFloat(AXES[i]) : (i < 3 ? 1.0F : 0.0F));
      }
   }

   public void write(CompoundTag part) {
      if (!this.isIdentity()) {
         CompoundTag tag = new CompoundTag();

         for (int i = 0; i < 6; i++) {
            tag.putFloat(AXES[i], this.values[i]);
         }

         part.put("CNPCPlusTransform", tag);
      }
   }

   public interface Access {
      PartTransform cnpcplus$partTransform();
   }
}

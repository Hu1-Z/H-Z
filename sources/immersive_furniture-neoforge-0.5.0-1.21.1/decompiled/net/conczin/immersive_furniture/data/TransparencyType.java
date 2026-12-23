package net.conczin.immersive_furniture.data;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;

public enum TransparencyType implements StringRepresentable {
   SOLID,
   CUTOUT_MIPPED,
   CUTOUT,
   TRANSLUCENT;

   public String getSerializedName() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   @Override
   public String toString() {
      return this.getSerializedName();
   }
}

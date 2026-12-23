package com.moulberry.axiom.render.regions;

import java.util.function.BooleanSupplier;
import net.minecraft.class_1922;
import net.minecraft.class_2791;
import net.minecraft.class_2802;
import net.minecraft.class_2806;
import net.minecraft.class_3568;
import org.jetbrains.annotations.Nullable;

public class EmptyChunkSource extends class_2802 {
   private final class_1922 level;
   private final class_3568 lightEngine;

   public EmptyChunkSource(class_1922 level) {
      this.level = level;
      this.lightEngine = new class_3568(this, false, false);
   }

   @Nullable
   public class_2791 method_12121(int i, int j, class_2806 chunkStatus, boolean bl) {
      return null;
   }

   public void method_12127(BooleanSupplier booleanSupplier, boolean bl) {
   }

   public String method_12122() {
      return "0, 0";
   }

   public int method_14151() {
      return 0;
   }

   public class_3568 method_12130() {
      return this.lightEngine;
   }

   public class_1922 method_16399() {
      return this.level;
   }
}

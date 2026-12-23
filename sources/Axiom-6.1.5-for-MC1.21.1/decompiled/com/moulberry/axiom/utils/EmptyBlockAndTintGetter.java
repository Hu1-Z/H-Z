package com.moulberry.axiom.utils;

import net.fabricmc.fabric.api.blockview.v2.FabricBlockView;
import net.minecraft.class_1163;
import net.minecraft.class_1920;
import net.minecraft.class_1926;
import net.minecraft.class_1933;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3568;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import net.minecraft.class_6539;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum EmptyBlockAndTintGetter implements FabricBlockView, class_1920 {
   INSTANCE;

   @Nullable
   public class_2586 method_8321(class_2338 blockPos) {
      return null;
   }

   @NotNull
   public class_2680 method_8320(class_2338 blockPos) {
      return class_2246.field_10124.method_9564();
   }

   @NotNull
   public class_3610 method_8316(class_2338 blockPos) {
      return class_3612.field_15906.method_15785();
   }

   public int method_31607() {
      return 0;
   }

   public int method_31605() {
      return 0;
   }

   public float method_24852(class_2350 direction, boolean bl) {
      switch (direction) {
         case field_11033:
         case field_11036:
            return 0.9F;
         case field_11043:
         case field_11035:
            return 0.8F;
         case field_11039:
         case field_11034:
            return 0.6F;
         default:
            return 1.0F;
      }
   }

   public class_3568 method_22336() {
      throw new UnsupportedOperationException();
   }

   public int method_8314(class_1944 type, class_2338 pos) {
      return 12;
   }

   public int method_22335(class_2338 pos, int ambientDarkness) {
      return 12;
   }

   public boolean method_8311(class_2338 pos) {
      return false;
   }

   public int method_23752(class_2338 blockPos, class_6539 colorResolver) {
      if (colorResolver == class_1163.field_5666) {
         return -12618012;
      } else if (colorResolver == class_1163.field_5665) {
         return class_1933.method_8377(0.8F, 0.4F);
      } else {
         return colorResolver == class_1163.field_5664 ? class_1926.method_8344(0.8F, 0.4F) : -1;
      }
   }
}

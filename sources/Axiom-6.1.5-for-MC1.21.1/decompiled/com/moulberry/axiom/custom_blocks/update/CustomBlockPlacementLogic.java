package com.moulberry.axiom.custom_blocks.update;

import com.moulberry.axiom.custom_blocks.CustomBlockState;
import java.util.Collection;
import net.minecraft.class_1750;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2753;
import net.minecraft.class_2754;
import net.minecraft.class_2769;
import net.minecraft.class_4538;
import net.minecraft.class_2350.class_2351;
import org.jetbrains.annotations.Nullable;

public interface CustomBlockPlacementLogic {
   boolean hasRequiredProperties(Collection<class_2769<?>> var1);

   default CustomBlockState customShapeUpdate(CustomBlockState blockState, class_4538 levelReader, class_2338 blockPos) {
      return blockState;
   }

   @Nullable
   default CustomBlockState getStateForPlacement(CustomBlockState blockState, class_1750 blockPlaceContext) {
      return blockState;
   }

   @Nullable
   static class_2754<class_2350> findFacingProperty(Collection<class_2769<?>> collection) {
      for (class_2769<?> property : collection) {
         if (property.method_11899().equals("facing")) {
            if (property instanceof class_2753 directionProperty) {
               return directionProperty;
            }

            if (property instanceof class_2754<?> enumProperty && enumProperty.method_11902() == class_2350.class) {
               return (class_2754<class_2350>)enumProperty;
            }

            return null;
         }
      }

      return null;
   }

   @Nullable
   static class_2754<class_2351> findAxisProperty(Collection<class_2769<?>> collection) {
      for (class_2769<?> property : collection) {
         if (property.method_11899().equals("axis")) {
            if (property instanceof class_2754<?> enumProperty && enumProperty.method_11902() == class_2351.class) {
               return (class_2754<class_2351>)enumProperty;
            }

            return null;
         }
      }

      return null;
   }
}

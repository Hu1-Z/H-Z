package com.moulberry.axiom.custom_blocks.update;

import com.moulberry.axiom.custom_blocks.CustomBlockState;
import java.util.Collection;
import net.minecraft.class_1750;
import net.minecraft.class_2350;
import net.minecraft.class_2754;
import net.minecraft.class_2769;
import net.minecraft.class_2350.class_2351;
import org.jetbrains.annotations.Nullable;

public class FacingOppositeCustomBlockPlacementLogic implements CustomBlockPlacementLogic {
   @Override
   public boolean hasRequiredProperties(Collection<class_2769<?>> properties) {
      return CustomBlockPlacementLogic.findFacingProperty(properties) != null || CustomBlockPlacementLogic.findAxisProperty(properties) != null;
   }

   @Nullable
   @Override
   public CustomBlockState getStateForPlacement(CustomBlockState blockState, class_1750 blockPlaceContext) {
      if (blockPlaceContext.method_8036() == null) {
         return blockState;
      }

      class_2350[] nearestDirections = class_2350.method_10159(blockPlaceContext.method_8036());
      class_2754<class_2350> facingProperty = CustomBlockPlacementLogic.findFacingProperty(blockState.getProperties());
      if (facingProperty != null) {
         for (class_2350 nearest : nearestDirections) {
            if (facingProperty.method_11898().contains(nearest.method_10153())) {
               return blockState.setPropertyUnsafe(facingProperty, nearest.method_10153());
            }
         }
      }

      class_2754<class_2351> axisProperty = CustomBlockPlacementLogic.findAxisProperty(blockState.getProperties());
      if (axisProperty != null) {
         for (class_2350 nearest : nearestDirections) {
            if (axisProperty.method_11898().contains(nearest.method_10166())) {
               return blockState.setPropertyUnsafe(axisProperty, nearest.method_10166());
            }
         }
      }

      return null;
   }
}

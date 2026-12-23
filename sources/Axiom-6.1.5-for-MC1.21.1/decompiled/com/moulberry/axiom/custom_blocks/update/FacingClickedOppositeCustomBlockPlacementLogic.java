package com.moulberry.axiom.custom_blocks.update;

import com.moulberry.axiom.custom_blocks.CustomBlockState;
import java.util.Collection;
import net.minecraft.class_1750;
import net.minecraft.class_2350;
import net.minecraft.class_2754;
import net.minecraft.class_2769;
import net.minecraft.class_2350.class_2351;
import org.jetbrains.annotations.Nullable;

public class FacingClickedOppositeCustomBlockPlacementLogic implements CustomBlockPlacementLogic {
   @Override
   public boolean hasRequiredProperties(Collection<class_2769<?>> properties) {
      return CustomBlockPlacementLogic.findFacingProperty(properties) != null || CustomBlockPlacementLogic.findAxisProperty(properties) != null;
   }

   @Nullable
   @Override
   public CustomBlockState getStateForPlacement(CustomBlockState blockState, class_1750 blockPlaceContext) {
      class_2754<class_2350> facingProperty = CustomBlockPlacementLogic.findFacingProperty(blockState.getProperties());
      if (facingProperty != null) {
         class_2350 clicked = blockPlaceContext.method_8038();
         if (facingProperty.method_11898().contains(clicked.method_10153())) {
            return blockState.setPropertyUnsafe(facingProperty, clicked.method_10153());
         }

         for (class_2350 nearest : class_2350.method_10159(blockPlaceContext.method_8036())) {
            if (facingProperty.method_11898().contains(nearest)) {
               return blockState.setPropertyUnsafe(facingProperty, nearest);
            }
         }
      }

      class_2754<class_2351> axisProperty = CustomBlockPlacementLogic.findAxisProperty(blockState.getProperties());
      if (axisProperty != null) {
         class_2350 clicked = blockPlaceContext.method_8038();
         if (axisProperty.method_11898().contains(clicked.method_10166())) {
            return blockState.setPropertyUnsafe(axisProperty, clicked.method_10166());
         }

         for (class_2350 nearest : class_2350.method_10159(blockPlaceContext.method_8036())) {
            if (axisProperty.method_11898().contains(nearest.method_10166())) {
               return blockState.setPropertyUnsafe(axisProperty, nearest.method_10166());
            }
         }
      }

      return null;
   }
}

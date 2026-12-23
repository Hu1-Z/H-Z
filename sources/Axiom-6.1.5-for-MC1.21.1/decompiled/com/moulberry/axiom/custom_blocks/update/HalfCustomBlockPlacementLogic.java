package com.moulberry.axiom.custom_blocks.update;

import com.moulberry.axiom.custom_blocks.CustomBlockState;
import java.util.Collection;
import net.minecraft.class_1750;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2741;
import net.minecraft.class_2760;
import net.minecraft.class_2769;
import org.jetbrains.annotations.Nullable;

public class HalfCustomBlockPlacementLogic implements CustomBlockPlacementLogic {
   @Override
   public boolean hasRequiredProperties(Collection<class_2769<?>> properties) {
      return properties.contains(class_2741.field_12518);
   }

   @Nullable
   @Override
   public CustomBlockState getStateForPlacement(CustomBlockState blockState, class_1750 blockPlaceContext) {
      class_2350 direction = blockPlaceContext.method_8038();
      class_2338 blockPos = blockPlaceContext.method_8037();
      if (direction == class_2350.field_11033) {
         return blockState.setPropertyUnsafe(class_2741.field_12518, class_2760.field_12619);
      } else {
         return direction == class_2350.field_11036
            ? blockState.setPropertyUnsafe(class_2741.field_12518, class_2760.field_12617)
            : blockState.setPropertyUnsafe(
               class_2741.field_12518,
               blockPlaceContext.method_17698().field_1351 - blockPos.method_10264() > 0.5 ? class_2760.field_12619 : class_2760.field_12617
            );
      }
   }
}

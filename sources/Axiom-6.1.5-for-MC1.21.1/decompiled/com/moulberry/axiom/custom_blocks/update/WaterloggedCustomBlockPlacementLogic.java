package com.moulberry.axiom.custom_blocks.update;

import com.moulberry.axiom.custom_blocks.CustomBlockState;
import java.util.Collection;
import net.minecraft.class_1750;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import org.jetbrains.annotations.Nullable;

public class WaterloggedCustomBlockPlacementLogic implements CustomBlockPlacementLogic {
   @Override
   public boolean hasRequiredProperties(Collection<class_2769<?>> properties) {
      return properties.contains(class_2741.field_12508);
   }

   @Nullable
   @Override
   public CustomBlockState getStateForPlacement(CustomBlockState blockState, class_1750 blockPlaceContext) {
      class_3610 fluidState = blockPlaceContext.method_8045().method_8316(blockPlaceContext.method_8037());
      return blockState.setPropertyUnsafe(class_2741.field_12508, fluidState.method_15772() == class_3612.field_15910);
   }
}

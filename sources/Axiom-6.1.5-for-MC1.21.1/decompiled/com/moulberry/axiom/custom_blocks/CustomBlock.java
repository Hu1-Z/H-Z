package com.moulberry.axiom.custom_blocks;

import java.util.Collection;
import java.util.List;
import net.minecraft.class_1750;
import net.minecraft.class_1799;
import net.minecraft.class_2769;
import net.minecraft.class_2960;
import org.jetbrains.annotations.Nullable;

public interface CustomBlock {
   class_2960 axiom$getIdentifier();

   String axiom$translationKey();

   CustomBlockState axiom$defaultCustomState();

   Collection<class_2769<?>> axiom$getProperties();

   List<CustomBlockState> axiom$getPossibleCustomStates();

   @Nullable
   default class_1799 axiom$customPickBlockStack() {
      return null;
   }

   class_1799 axiom$asItemStack();

   default boolean axiom$sendServerPickBlockIfPossible() {
      return true;
   }

   default boolean axiom$preventRightClickInteraction() {
      return false;
   }

   default boolean axiom$preventShapeUpdates() {
      return false;
   }

   @Nullable
   default CustomBlockState getCustomStateForPlacement(class_1750 blockPlaceContext, boolean force) {
      return this.axiom$defaultCustomState();
   }
}

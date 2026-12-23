package com.moulberry.axiom.utils;

import com.google.common.collect.Iterables;
import com.moulberry.axiom.block_maps.FamilyMap;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.mask.MaskContext;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import java.util.Collection;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_310;
import net.minecraft.class_2338.class_2339;
import org.jetbrains.annotations.Nullable;

public class BlockManipulation {
   public static CustomBlockState applyRandomProperties(CustomBlockState blockState, @Nullable Set<class_2769<?>> randomizedProperties) {
      if (randomizedProperties != null && !randomizedProperties.isEmpty()) {
         Random random = ThreadLocalRandom.current();

         for (class_2769<?> randomizedProperty : randomizedProperties) {
            if (blockState.axiomHasProperty(randomizedProperty)) {
               Collection<? extends Comparable<?>> possibleValues = randomizedProperty.method_11898();
               Comparable<?> value = (Comparable<?>)Iterables.get(possibleValues, random.nextInt(possibleValues.size()));
               blockState = blockState.setPropertyUnsafe(randomizedProperty, value);
            }
         }
      }

      return blockState;
   }

   public static void setWithCopyPropertiesAndTypeReplace(
      ChunkedBlockRegion chunkedBlockRegion,
      int x,
      int y,
      int z,
      CustomBlockState blockState,
      boolean typeReplace,
      boolean copyProperties,
      @Nullable Set<class_2769<?>> randomizedProperties,
      MaskContext maskContext,
      class_2339 mutableBlockPos
   ) {
      maskContext.setPosition(x, y, z);
      FamilyMap.AxiomBlockFamily typeReplaceFamily = typeReplace ? FamilyMap.getFamilyForBase(blockState.getVanillaState().method_26204()) : null;
      if (typeReplaceFamily != null) {
         class_2680 existing = maskContext.getBlockState();
         class_2680 to = FamilyMap.typeReplace(existing, typeReplaceFamily, mutableBlockPos.method_10103(x, y, z), class_310.method_1551().field_1687);
         if (to != null) {
            chunkedBlockRegion.addBlock(x, y, z, to);
            return;
         }
      }

      blockState = applyRandomProperties(blockState, randomizedProperties);
      if (copyProperties) {
         class_2680 existing = maskContext.getBlockState();

         for (class_2769<?> property : existing.method_28501()) {
            if (blockState.axiomHasProperty(property)) {
               blockState = blockState.setPropertyUnsafe(property, existing.method_11654(property));
            }
         }
      }

      chunkedBlockRegion.addBlock(x, y, z, blockState.getVanillaState());
   }
}

package com.moulberry.axiom.render;

import com.moulberry.axiom.core_rendering.AxiomDrawBuffer;
import com.moulberry.axiom.hooks.BufferBuilderExt;
import net.minecraft.class_287;
import net.minecraft.class_8251;
import net.minecraft.class_9801;
import net.minecraft.class_9799.class_9800;
import net.minecraft.class_9801.class_9802;
import org.jetbrains.annotations.Nullable;

public class MeshDataHelper {
   public static void discard(@Nullable class_9801 meshData) {
      if (meshData != null) {
         meshData.close();
      }
   }

   @Nullable
   public static MeshDataHelper.MeshDataAndSortState buildAndSort(class_287 bufferBuilder, class_8251 vertexSorting) {
      class_9801 meshData = bufferBuilder.method_60794();
      if (meshData == null) {
         return null;
      }

      class_9802 sortState = meshData.method_60819(((BufferBuilderExt)bufferBuilder).axiom$getByteBufferBuilder(), vertexSorting);
      return new MeshDataHelper.MeshDataAndSortState(meshData, new SortStateWrapper(sortState));
   }

   public static SortStateWrapper resort(class_287 bufferBuilder, SortStateWrapper sortState, AxiomDrawBuffer drawBuffer, class_8251 vertexSorting) {
      if (sortState == null) {
         return null;
      }

      class_9800 result = sortState.inner().method_60824(((BufferBuilderExt)bufferBuilder).axiom$getByteBufferBuilder(), vertexSorting);
      if (result != null) {
         drawBuffer.setIndexBuffer(result);
      }

      return sortState;
   }

   public record MeshDataAndSortState(class_9801 meshData, SortStateWrapper sortStateWrapper) {
   }
}

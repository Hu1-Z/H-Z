package com.raiiiden.packengine.client.armor;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.renderer.MultiBufferSource;
import org.jetbrains.annotations.Nullable;

public final class ArmorLayerBuffers {
   private static final Deque<MultiBufferSource> LAYERS = new ArrayDeque<>();

   private ArmorLayerBuffers() {
   }

   public static void push(MultiBufferSource buffers) {
      if (LAYERS.size() >= 16) {
         LAYERS.clear();
      }

      LAYERS.push(buffers);
   }

   public static void pop() {
      LAYERS.poll();
   }

   @Nullable
   public static MultiBufferSource current() {
      return LAYERS.peek();
   }
}

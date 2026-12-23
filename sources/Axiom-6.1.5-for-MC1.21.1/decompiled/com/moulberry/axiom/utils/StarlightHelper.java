package com.moulberry.axiom.utils;

import ca.spottedleaf.starlight.common.light.StarLightLightingProvider;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.class_1923;
import net.minecraft.class_3227;

public class StarlightHelper {
   public static void relightChunks(class_3227 engine, Set<class_1923> chunks, Consumer<class_1923> chunkLightCallback, IntConsumer onComplete) {
      ((StarLightLightingProvider)engine).getLightEngine().relightChunks(chunks, chunkLightCallback, onComplete);
   }
}

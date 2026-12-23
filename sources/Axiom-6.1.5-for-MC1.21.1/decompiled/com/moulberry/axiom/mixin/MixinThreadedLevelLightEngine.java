package com.moulberry.axiom.mixin;

import com.moulberry.axiom.hooks.ThreadedLevelLightEngineExt;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_2791;
import net.minecraft.class_2823;
import net.minecraft.class_3227;
import net.minecraft.class_3568;
import net.minecraft.class_4076;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_3227.class_3901;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(class_3227.class)
public abstract class MixinThreadedLevelLightEngine extends class_3568 implements ThreadedLevelLightEngineExt {
   public MixinThreadedLevelLightEngine(class_2823 lightChunkGetter, boolean bl, boolean bl2) {
      super(lightChunkGetter, bl, bl2);
   }

   @Shadow
   protected abstract void method_17308(int var1, int var2, class_3901 var3, Runnable var4);

   @Shadow
   public abstract void method_15551(class_4076 var1, boolean var2);

   @Shadow
   public abstract CompletableFuture<class_2791> method_17310(class_2791 var1, boolean var2);

   @Shadow
   protected abstract void method_14277();

   @Override
   public void axiom$checkSectionBlocks(int cx, int cy, int cz, short[] array) {
      this.method_17308(cx, cz, class_3901.field_17261, () -> {
         class_2339 mutable = new class_2339();
         int baseX = cx * 16;
         int baseY = cy * 16;
         int baseZ = cz * 16;
         int index = 0;

         for (int z = 0; z < 16; z++) {
            for (int y = 0; y < 16; y++) {
               short v = array[index++];
               if (v != 0) {
                  for (int x = 0; x < 16; x++) {
                     if ((v & 1 << x) != 0) {
                        super.method_15513(mutable.method_10103(baseX + x, baseY + y, baseZ + z));
                     }
                  }
               }
            }
         }
      });
   }

   @Override
   public CompletableFuture<?> axiom$waitForPendingTasks(int cx, int cz) {
      return CompletableFuture.runAsync(() -> {}, runnable -> this.method_17308(cx, cz, class_3901.field_17262, runnable));
   }
}

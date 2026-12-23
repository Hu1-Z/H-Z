package com.moulberry.axiom.hooks;

import net.minecraft.class_1799;
import net.minecraft.class_2586;
import net.minecraft.class_276;
import net.minecraft.class_5455;

public interface MinecraftExt {
   void axiom$setRightClickDelay(int var1);

   int axiom$getRightClickDelay();

   void axiom$addCustomNbtData(class_1799 var1, class_2586 var2, class_5455 var3);

   void axiom$pushMainRenderTarget(class_276 var1);

   void axiom$popMainRenderTarget();
}

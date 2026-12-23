package com.moulberry.axiom.hooks;

import net.minecraft.class_1761;
import net.minecraft.class_332;

public interface CreativeModeInventoryScreenExt {
   void axiom$renderTabButton(class_332 var1, int var2, int var3, class_1761 var4, boolean var5);

   boolean axiom$checkTabHovering(class_332 var1, class_1761 var2, int var3, int var4);

   boolean axiom$checkTabClicked(class_1761 var1, double var2, double var4);

   void axiom$selectTab(class_1761 var1);
}

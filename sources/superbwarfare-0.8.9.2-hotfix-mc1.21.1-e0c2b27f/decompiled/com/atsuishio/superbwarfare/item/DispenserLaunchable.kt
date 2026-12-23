package com.atsuishio.superbwarfare.item

import net.minecraft.core.dispenser.DispenseItemBehavior

public interface DispenserLaunchable {
   public abstract fun getLaunchBehavior(): DispenseItemBehavior {
   }
}

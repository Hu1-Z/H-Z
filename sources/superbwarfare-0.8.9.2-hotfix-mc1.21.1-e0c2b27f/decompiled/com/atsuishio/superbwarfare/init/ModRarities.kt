package com.atsuishio.superbwarfare.init

import net.minecraft.world.item.Rarity
import org.jetbrains.annotations.NotNull

public object ModRarities {
   @JvmField
   @NotNull
   public final val LEGENDARY: Rarity = ModEnumExtensions.INSTANCE.legendary

   @JvmField
   @NotNull
   public final val SUPERB: Rarity = ModEnumExtensions.INSTANCE.superb

   @JvmField
   @NotNull
   public final val VIRTUAL: Rarity = ModEnumExtensions.INSTANCE.virtual
}

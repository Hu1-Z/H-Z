package com.atsuishio.superbwarfare.item

import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.component.Unbreakable

public class CustomDamageProperty : Properties {
   public constructor(maxDamage: Int) : super.durability(maxDamage)
   public constructor(showInTooltip: Boolean) : this.component(DataComponents.UNBREAKABLE, Unbreakable(showInTooltip))
   public open fun durability(maxDamage: Int): CustomDamageProperty {
      return this
   }
}

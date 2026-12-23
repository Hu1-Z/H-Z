package com.atsuishio.superbwarfare.client.tooltip.component

import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.ItemStack

public class DogTagImageComponent(width: Int, height: Int, stack: ItemStack) : TooltipComponent {
   public final var width: Int
      internal set

   public final var height: Int
      internal set

   public final var stack: ItemStack
      internal set

   init {
      this.width = width
      this.height = height
      this.stack = stack
   }

   public constructor(stack: ItemStack) : this(80, 80, stack)}

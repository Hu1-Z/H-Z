package com.atsuishio.superbwarfare.client.tooltip.component

import net.minecraft.world.item.ItemStack

public class ChargingStationImageComponent(width: Int, height: Int, stack: ItemStack) : GunImageComponent(width, height, stack) {
   public constructor(stack: ItemStack) : this(32, 16, stack)}

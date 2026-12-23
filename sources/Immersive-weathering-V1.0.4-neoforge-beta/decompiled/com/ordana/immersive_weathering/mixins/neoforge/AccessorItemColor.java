package com.ordana.immersive_weathering.mixins.neoforge;

import java.util.Map;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.core.Holder.Reference;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemColors.class)
public interface AccessorItemColor {
   @Accessor("itemColors")
   Map<Reference<Item>, ItemColor> getItemColors();
}

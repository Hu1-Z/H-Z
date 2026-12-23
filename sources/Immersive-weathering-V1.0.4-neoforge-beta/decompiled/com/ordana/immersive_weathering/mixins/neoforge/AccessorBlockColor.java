package com.ordana.immersive_weathering.mixins.neoforge;

import java.util.Map;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.core.Holder.Reference;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockColors.class)
public interface AccessorBlockColor {
   @Accessor("blockColors")
   Map<Reference<Block>, BlockColor> getBlockColors();
}

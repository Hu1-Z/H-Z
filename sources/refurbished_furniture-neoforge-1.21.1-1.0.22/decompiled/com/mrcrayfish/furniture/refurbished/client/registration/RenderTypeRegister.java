package com.mrcrayfish.furniture.refurbished.client.registration;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

@FunctionalInterface
public interface RenderTypeRegister {
   void apply(Block var1, RenderType var2);
}

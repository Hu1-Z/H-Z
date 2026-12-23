package com.mrcrayfish.furniture.refurbished.client.registration;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

@FunctionalInterface
public interface BlockEntityRendererRegister {
   <T extends BlockEntity> void apply(BlockEntityType<? extends T> var1, BlockEntityRendererProvider<T> var2);
}

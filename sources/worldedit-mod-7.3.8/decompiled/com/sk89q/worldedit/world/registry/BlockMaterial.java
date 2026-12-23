package com.sk89q.worldedit.world.registry;

public interface BlockMaterial {
   boolean isAir();

   boolean isFullCube();

   boolean isOpaque();

   boolean isPowerSource();

   boolean isLiquid();

   boolean isSolid();

   float getHardness();

   float getResistance();

   float getSlipperiness();

   int getLightValue();

   boolean isFragileWhenPushed();

   boolean isUnpushable();

   boolean isTicksRandomly();

   boolean isMovementBlocker();

   boolean isBurnable();

   boolean isToolRequired();

   boolean isReplacedDuringPlacement();

   boolean isTranslucent();

   boolean hasContainer();
}

package com.railwayteam.railways.mixin;

import net.minecraft.world.level.block.state.properties.BlockSetType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BlockSetType.class)
public interface AccessorBlockSetType {
   @Invoker
   static BlockSetType invokeRegister(BlockSetType value) {
      throw new AssertionError("Should have been replaced by Mixin!");
   }
}

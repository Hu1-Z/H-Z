package com.alcatrazescapee.primalwinter.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public final class Helpers {
   public static ResourceLocation identifier(String name) {
      return ResourceLocation.fromNamespaceAndPath("primalwinter", name);
   }

   public static BlockState copyProperties(BlockState oldState, BlockState newState) {
      return newState.getBlock().withPropertiesOf(oldState);
   }

   public static <E extends Throwable> void throwAsUnchecked(Throwable exception) throws E {
      throw exception;
   }
}

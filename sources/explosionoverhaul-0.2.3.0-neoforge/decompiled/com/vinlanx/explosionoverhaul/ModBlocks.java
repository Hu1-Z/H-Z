package com.vinlanx.explosionoverhaul;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
   public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, "explosionoverhaul");
   public static final Supplier<Block> VINLANX_THE_LIGHT = BLOCKS.register(
      "vinlanx_the_light", () -> new VinlanxTheLightBlock(VinlanxTheLightBlock.defaultProperties())
   );

   public static void register(IEventBus eventBus) {
      BLOCKS.register(eventBus);
   }
}

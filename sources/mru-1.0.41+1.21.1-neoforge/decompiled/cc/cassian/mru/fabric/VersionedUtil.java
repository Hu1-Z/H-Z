package cc.cassian.mru.fabric;

import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class VersionedUtil {
   public static void registerCompostable(ItemLike itemLike, float f) {
      CompostingChanceRegistry.INSTANCE.add(itemLike, f);
   }

   public static void registerStrippable(Block input, Block output) {
      StrippableBlockRegistry.register(input, output);
   }

   public static void registerWaxable(Block input, Block output) {
      OxidizableBlocksRegistry.registerWaxableBlockPair(input, output);
   }

   public static void registerOxidizable(Block input, Block output) {
      OxidizableBlocksRegistry.registerOxidizableBlockPair(input, output);
   }
}

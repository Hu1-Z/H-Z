package com.ordana.immersive_weathering.data.block_growths.growths.builtin;

import com.ordana.immersive_weathering.data.block_growths.TickSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.Block;

public class BuiltinGrowthsRegistry {
   static final Map<String, BuiltinGrowthsRegistry.BuiltinGrowthFactory> BUILTIN_GROWTHS = new HashMap<>();

   public static void register(String name, BuiltinGrowthsRegistry.BuiltinGrowthFactory factory) {
      BUILTIN_GROWTHS.put(name, factory);
   }

   static {
      register("no_op", NoOpBlockGrowth::new);
      register("campfire_soot", CampfireSootGrowth::new);
      register("fire_soot", FireSootGrowth::new);
      register("ice_icicle_and_melt", IceGrowth::new);
      register("leaf_piles_from_leaves", LeavesGrowth::new);
      register("icicle_from_snow", SnowIcicleGrowth::new);
      register("lightning_vitrified_sand", LightningGrowth::new);
      register("snowy_stones", SnowGrowth::new);
      register("sandy_stones", SandGrowth::new);
      register("sand_layer_seeping", SandLayerGrowth::new);
   }

   @FunctionalInterface
   public interface BuiltinGrowthFactory {
      BuiltinBlockGrowth create(String var1, HolderSet<Block> var2, List<TickSource> var3, float var4);
   }
}

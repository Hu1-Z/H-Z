package net.mehvahdjukaar.supplementaries.integration;

import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SconceBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.SconceWallBlock;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.RegUtils;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ArchitectsPalCompat {
   public static final Supplier<Block> SCONCE_NETHER_BRASS = RegUtils.<Block>regBlock(
      "sconce_nether_brass", () -> new SconceBlock(Properties.ofFullCopy((BlockBehaviour)ModRegistry.SCONCE.get()), 14, CompatObjects.NETHER_BRASS_FLAME)
   );
   public static final Supplier<Block> SCONCE_WALL_NETHER_BRASS = RegUtils.<Block>regBlock(
      "sconce_wall_nether_brass",
      () -> new SconceWallBlock(
         Properties.ofFullCopy((BlockBehaviour)ModRegistry.SCONCE.get()).dropsLike(SCONCE_NETHER_BRASS.get()), CompatObjects.NETHER_BRASS_FLAME
      )
   );
   public static final Supplier<Item> SCONCE_ITEM_NETHER_BRASS = RegUtils.regItem(
      "sconce_nether_brass",
      () -> new StandingAndWallBlockItem(
         SCONCE_NETHER_BRASS.get(), SCONCE_WALL_NETHER_BRASS.get(), new net.minecraft.world.item.Item.Properties(), Direction.DOWN
      )
   );

   public static void init() {
      ModRegistry.SCONCES.add(SCONCE_ITEM_NETHER_BRASS);
   }

   public static void setupClient() {
      ClientHelper.registerRenderType(SCONCE_NETHER_BRASS.get(), RenderType.cutout());
      ClientHelper.registerRenderType(SCONCE_WALL_NETHER_BRASS.get(), RenderType.cutout());
   }
}

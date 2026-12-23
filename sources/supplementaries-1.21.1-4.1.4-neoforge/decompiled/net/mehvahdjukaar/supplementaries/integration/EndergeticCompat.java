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

public class EndergeticCompat {
   public static final Supplier<Block> SCONCE_ENDER = RegUtils.<Block>regBlock(
      "sconce_ender", () -> new SconceBlock(Properties.ofFullCopy((BlockBehaviour)ModRegistry.SCONCE.get()), 13, CompatObjects.ENDER_FLAME)
   );
   public static final Supplier<Block> SCONCE_WALL_ENDER = RegUtils.<Block>regBlock(
      "sconce_wall_ender",
      () -> new SconceWallBlock(Properties.ofFullCopy((BlockBehaviour)SCONCE_ENDER.get()).dropsLike(SCONCE_ENDER.get()), CompatObjects.ENDER_FLAME)
   );
   public static final Supplier<Item> SCONCE_ITEM_ENDER = RegUtils.regItem(
      "sconce_ender",
      () -> new StandingAndWallBlockItem(SCONCE_ENDER.get(), SCONCE_WALL_ENDER.get(), new net.minecraft.world.item.Item.Properties(), Direction.DOWN)
   );

   public static void init() {
      ModRegistry.SCONCES.add(SCONCE_ITEM_ENDER);
   }

   public static void setupClient() {
      ClientHelper.registerRenderType(SCONCE_ENDER.get(), RenderType.cutout());
      ClientHelper.registerRenderType(SCONCE_WALL_ENDER.get(), RenderType.cutout());
   }
}

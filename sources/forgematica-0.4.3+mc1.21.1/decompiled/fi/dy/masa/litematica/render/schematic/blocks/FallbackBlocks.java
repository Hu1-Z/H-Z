package fi.dy.masa.litematica.render.schematic.blocks;

import fi.dy.masa.litematica.Litematica;
import java.util.HashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;

public class FallbackBlocks {
   public static HashMap<Block, ResourceLocation> BLOCK_TO_ID = new HashMap<>();
   public static HashMap<ResourceLocation, Block> ID_TO_BLOCK = new HashMap<>();
   public static HashMap<ResourceLocation, StateDefinition<Block, BlockState>> ID_TO_STATE_MANAGER = new HashMap<>();
   public static ResourceLocation BLACK_GLASS = registerBasic("black_glass_fallback", Blocks.BLACK_STAINED_GLASS);
   public static ResourceLocation BLUE_GLASS = registerBasic("blue_glass_fallback", Blocks.BLUE_STAINED_GLASS);
   public static ResourceLocation BROWN_GLASS = registerBasic("brown_glass_fallback", Blocks.BROWN_STAINED_GLASS);
   public static ResourceLocation CYAN_GLASS = registerBasic("cyan_glass_fallback", Blocks.CYAN_STAINED_GLASS);
   public static ResourceLocation GLASS = registerBasic("glass_fallback", Blocks.GLASS);
   public static ResourceLocation GRAY_GLASS = registerBasic("gray_glass_fallback", Blocks.GRAY_STAINED_GLASS);
   public static ResourceLocation GREEN_GLASS = registerBasic("green_glass_fallback", Blocks.GREEN_STAINED_GLASS);
   public static ResourceLocation LIME_GLASS = registerBasic("lime_glass_fallback", Blocks.LIME_STAINED_GLASS);
   public static ResourceLocation LT_BLUE_GLASS = registerBasic("lt_blue_glass_fallback", Blocks.LIGHT_BLUE_STAINED_GLASS);
   public static ResourceLocation LT_GRAY_GLASS = registerBasic("lt_gray_glass_fallback", Blocks.LIGHT_GRAY_STAINED_GLASS);
   public static ResourceLocation MAGENTA_GLASS = registerBasic("magenta_glass_fallback", Blocks.MAGENTA_STAINED_GLASS);
   public static ResourceLocation ORANGE_GLASS = registerBasic("orange_glass_fallback", Blocks.ORANGE_STAINED_GLASS);
   public static ResourceLocation PINK_GLASS = registerBasic("pink_glass_fallback", Blocks.PINK_STAINED_GLASS);
   public static ResourceLocation PURPLE_GLASS = registerBasic("purple_glass_fallback", Blocks.PURPLE_STAINED_GLASS);
   public static ResourceLocation RED_GLASS = registerBasic("red_glass_fallback", Blocks.RED_STAINED_GLASS);
   public static ResourceLocation TINTED_GLASS = registerBasic("tinted_glass_fallback", Blocks.TINTED_GLASS);
   public static ResourceLocation WHITE_GLASS = registerBasic("white_glass_fallback", Blocks.WHITE_STAINED_GLASS);
   public static ResourceLocation YELLOW_GLASS = registerBasic("yellow_glass_fallback", Blocks.YELLOW_STAINED_GLASS);
   public static ResourceLocation BLACK_GLASS_PANE = registerHorizontalConnecting("black_glass_pane_fallback", Blocks.BLACK_STAINED_GLASS_PANE);
   public static ResourceLocation BLUE_GLASS_PANE = registerHorizontalConnecting("blue_glass_pane_fallback", Blocks.BLUE_STAINED_GLASS_PANE);
   public static ResourceLocation BROWN_GLASS_PANE = registerHorizontalConnecting("brown_glass_pane_fallback", Blocks.BROWN_STAINED_GLASS_PANE);
   public static ResourceLocation CYAN_GLASS_PANE = registerHorizontalConnecting("cyan_glass_pane_fallback", Blocks.CYAN_STAINED_GLASS_PANE);
   public static ResourceLocation GLASS_PANE = registerHorizontalConnecting("glass_pane_fallback", Blocks.GLASS_PANE);
   public static ResourceLocation GRAY_GLASS_PANE = registerHorizontalConnecting("gray_glass_pane_fallback", Blocks.GRAY_STAINED_GLASS_PANE);
   public static ResourceLocation GREEN_GLASS_PANE = registerHorizontalConnecting("green_glass_pane_fallback", Blocks.GREEN_STAINED_GLASS_PANE);
   public static ResourceLocation LIME_GLASS_PANE = registerHorizontalConnecting("lime_glass_pane_fallback", Blocks.LIME_STAINED_GLASS_PANE);
   public static ResourceLocation LT_BLUE_GLASS_PANE = registerHorizontalConnecting("lt_blue_glass_pane_fallback", Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
   public static ResourceLocation LT_GRAY_GLASS_PANE = registerHorizontalConnecting("lt_gray_glass_pane_fallback", Blocks.LIGHT_GRAY_STAINED_GLASS_PANE);
   public static ResourceLocation MAGENTA_GLASS_PANE = registerHorizontalConnecting("magenta_glass_pane_fallback", Blocks.MAGENTA_STAINED_GLASS_PANE);
   public static ResourceLocation ORANGE_GLASS_PANE = registerHorizontalConnecting("orange_glass_pane_fallback", Blocks.ORANGE_STAINED_GLASS_PANE);
   public static ResourceLocation PINK_GLASS_PANE = registerHorizontalConnecting("pink_glass_pane_fallback", Blocks.PINK_STAINED_GLASS_PANE);
   public static ResourceLocation PURPLE_GLASS_PANE = registerHorizontalConnecting("purple_glass_pane_fallback", Blocks.PURPLE_STAINED_GLASS_PANE);
   public static ResourceLocation RED_GLASS_PANE = registerHorizontalConnecting("red_glass_pane_fallback", Blocks.RED_STAINED_GLASS_PANE);
   public static ResourceLocation WHITE_GLASS_PANE = registerHorizontalConnecting("white_glass_pane_fallback", Blocks.WHITE_STAINED_GLASS_PANE);
   public static ResourceLocation YELLOW_GLASS_PANE = registerHorizontalConnecting("yellow_glass_pane_fallback", Blocks.YELLOW_STAINED_GLASS_PANE);

   private static ResourceLocation registerBasic(String name, Block block) {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("litematica", name);
      BLOCK_TO_ID.put(block, id);
      ID_TO_BLOCK.put(id, block);
      ID_TO_STATE_MANAGER.put(id, new Builder(block).create(Block::defaultBlockState, BlockState::new));
      return id;
   }

   private static ResourceLocation registerHorizontalConnecting(String name, Block block) {
      Builder<Block, BlockState> builder = new Builder(block);
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("litematica", name);
      BLOCK_TO_ID.put(block, id);
      ID_TO_BLOCK.put(id, block);
      builder.add(new Property[]{CrossCollisionBlock.NORTH});
      builder.add(new Property[]{CrossCollisionBlock.EAST});
      builder.add(new Property[]{CrossCollisionBlock.SOUTH});
      builder.add(new Property[]{CrossCollisionBlock.WEST});
      builder.add(new Property[]{CrossCollisionBlock.WATERLOGGED});
      ID_TO_STATE_MANAGER.put(id, builder.create(FallbackBlocks::defaultHorizontalConnectingBlockState, BlockState::new));
      return id;
   }

   public static BlockState defaultHorizontalConnectingBlockState(Block block) {
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)block.defaultBlockState().setValue(CrossCollisionBlock.NORTH, false))
                  .setValue(CrossCollisionBlock.EAST, false))
               .setValue(CrossCollisionBlock.SOUTH, false))
            .setValue(CrossCollisionBlock.WEST, false))
         .setValue(CrossCollisionBlock.WATERLOGGED, false);
   }

   public static void register() {
      Litematica.debugLog("FallbackBlockModels: initialized.");
   }
}

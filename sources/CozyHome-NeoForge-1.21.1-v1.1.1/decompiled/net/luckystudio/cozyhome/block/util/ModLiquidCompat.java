package net.luckystudio.cozyhome.block.util;

import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public final class ModLiquidCompat {
   private ModLiquidCompat() {
   }

   private static ResourceLocation id(String namespace, String path) {
      return ResourceLocation.fromNamespaceAndPath(namespace, path);
   }

   public static ContainsBlock getLiquidFromBucket(Item item) {
      if (item == Items.WATER_BUCKET) {
         return ContainsBlock.WATER;
      } else if (item == Items.LAVA_BUCKET) {
         return ContainsBlock.LAVA;
      } else {
         String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
         if (itemId.equals("create:honey_bucket")) {
            return ContainsBlock.HONEY;
         } else {
            return itemId.equals("create:chocolate_bucket") ? ContainsBlock.CHOCOLATE : ContainsBlock.NONE;
         }
      }
   }

   public static boolean isFilledLiquidBucket(Item item) {
      return getLiquidFromBucket(item) != ContainsBlock.NONE;
   }

   public static ItemStack getFilledBucket(ContainsBlock contents) {
      return switch (contents) {
         case WATER -> new ItemStack(Items.WATER_BUCKET);
         case LAVA -> new ItemStack(Items.LAVA_BUCKET);
         case HONEY -> createBucketStack("honey_bucket");
         case CHOCOLATE -> createBucketStack("chocolate_bucket");
         default -> ItemStack.EMPTY;
      };
   }

   private static ItemStack createBucketStack(String path) {
      Item item = (Item)BuiltInRegistries.ITEM.get(id("create", path));
      return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
   }

   public static SoundEvent getBucketFillSound(ContainsBlock contents) {
      return contents == ContainsBlock.LAVA ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL;
   }

   public static SoundEvent getBucketEmptySound(ContainsBlock contents) {
      return contents == ContainsBlock.LAVA ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
   }

   public static ContainsBlock getLiquidFromSource(BlockState state) {
      if (state.getFluidState().is(FluidTags.WATER)
         || state.hasProperty(BlockStateProperties.WATERLOGGED) && (Boolean)state.getValue(BlockStateProperties.WATERLOGGED)
         || state.getBlock() == Blocks.WATER_CAULDRON) {
         return ContainsBlock.WATER;
      } else {
         return !state.getFluidState().is(FluidTags.LAVA) && state.getBlock() != Blocks.LAVA_CAULDRON
            ? getCreateLiquidFromFluid(state.getFluidState().getType())
            : ContainsBlock.LAVA;
      }
   }

   public static ContainsBlock getCreateLiquidFromSource(BlockState state) {
      return getCreateLiquidFromFluid(state.getFluidState().getType());
   }

   private static ContainsBlock getCreateLiquidFromFluid(Fluid fluid) {
      String fluidId = BuiltInRegistries.FLUID.getKey(fluid).toString();
      if (fluidId.equals("create:honey") || fluidId.equals("create:flowing_honey")) {
         return ContainsBlock.HONEY;
      } else {
         return !fluidId.equals("create:chocolate") && !fluidId.equals("create:flowing_chocolate") ? ContainsBlock.NONE : ContainsBlock.CHOCOLATE;
      }
   }

   public static boolean isValidLiquidSource(BlockState state) {
      return isValidLiquidSource(state, null);
   }

   public static boolean isValidLiquidSource(BlockState state, Level world) {
      ContainsBlock contents = getLiquidFromSource(state);
      if (contents == ContainsBlock.NONE) {
         return false;
      }

      if (contents == ContainsBlock.WATER) {
         return true;
      }

      if (contents == ContainsBlock.LAVA) {
         return state.getBlock() == Blocks.LAVA_CAULDRON ? true : state.getFluidState().isSource() || isLavaSourceConversionEnabled(world);
      }

      if (contents != ContainsBlock.HONEY && contents != ContainsBlock.CHOCOLATE) {
         return false;
      }

      Fluid fluid = state.getFluidState().getType();
      return fluid != Fluids.EMPTY && state.getFluidState().isSource();
   }

   private static boolean isLavaSourceConversionEnabled(Level world) {
      return world != null && world.getGameRules().getBoolean(GameRules.RULE_LAVA_SOURCE_CONVERSION);
   }

   public static boolean shouldConsumeSourceBlock(ContainsBlock contents) {
      return contents == ContainsBlock.LAVA || contents == ContainsBlock.HONEY || contents == ContainsBlock.CHOCOLATE;
   }

   public static boolean fillsSinkImmediately(ContainsBlock contents) {
      return contents == ContainsBlock.LAVA || contents == ContainsBlock.HONEY || contents == ContainsBlock.CHOCOLATE;
   }

   public static boolean canUseVanillaCauldron(ContainsBlock contents) {
      return contents == ContainsBlock.WATER || contents == ContainsBlock.LAVA;
   }

   public static ItemStack getSmallVisibleLiquidParticleStack(ContainsBlock contents) {
      if (contents == ContainsBlock.HONEY) {
         return new ItemStack(Blocks.HONEY_BLOCK);
      } else {
         return contents == ContainsBlock.CHOCOLATE ? new ItemStack(Blocks.RED_TERRACOTTA) : ItemStack.EMPTY;
      }
   }

   public static BlockState getVisibleLiquidParticleState(ContainsBlock contents) {
      if (contents == ContainsBlock.HONEY) {
         return Blocks.HONEY_BLOCK.defaultBlockState();
      } else {
         return contents == ContainsBlock.CHOCOLATE ? Blocks.RED_TERRACOTTA.defaultBlockState() : getSpilledFluidState(contents);
      }
   }

   public static BlockState getSpilledFluidState(ContainsBlock contents) {
      if (contents == ContainsBlock.WATER) {
         return ((FluidState)Fluids.FLOWING_WATER.defaultFluidState().setValue(BlockStateProperties.LEVEL_FLOWING, 4)).createLegacyBlock();
      } else if (contents == ContainsBlock.LAVA) {
         return ((FluidState)Fluids.FLOWING_LAVA.defaultFluidState().setValue(BlockStateProperties.LEVEL_FLOWING, 4)).createLegacyBlock();
      } else if (contents == ContainsBlock.HONEY) {
         Block block = (Block)BuiltInRegistries.BLOCK.get(id("create", "honey"));
         return block == Blocks.AIR ? Blocks.AIR.defaultBlockState() : block.defaultBlockState();
      } else if (contents == ContainsBlock.CHOCOLATE) {
         Block block = (Block)BuiltInRegistries.BLOCK.get(id("create", "chocolate"));
         return block == Blocks.AIR ? Blocks.AIR.defaultBlockState() : block.defaultBlockState();
      } else {
         return Blocks.AIR.defaultBlockState();
      }
   }
}

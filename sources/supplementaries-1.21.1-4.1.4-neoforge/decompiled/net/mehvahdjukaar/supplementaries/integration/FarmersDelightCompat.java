package net.mehvahdjukaar.supplementaries.integration;

import com.google.common.base.Suppliers;
import java.util.List;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.misc.ModSoundType;
import net.mehvahdjukaar.moonlight.api.platform.ClientHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PlanterBlock;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.Configuration;

public class FarmersDelightCompat {
   public static final ModSoundType STICK_TOMATO_SOUND = new ModSoundType(
      1.0F,
      1.0F,
      () -> SoundEvents.CROP_BREAK,
      () -> SoundEvents.GRASS_STEP,
      () -> SoundEvents.WOOD_PLACE,
      () -> SoundEvents.GRASS_HIT,
      () -> SoundEvents.GRASS_FALL
   );
   public static Supplier<Block> ROPE_TOMATO;
   public static Supplier<Block> STICK_TOMATOES;

   public static void init() {
      ROPE_TOMATO = RegHelper.registerBlock(
         Supplementaries.res("rope_tomatoes"), () -> new TomatoRopeBlock(Properties.ofFullCopy(Blocks.WHEAT).forceSolidOff())
      );
      STICK_TOMATOES = RegHelper.registerBlock(
         Supplementaries.res("stick_tomatoes"), () -> new TomatoStickBlock(Properties.ofFullCopy(Blocks.WHEAT).forceSolidOff().sound(STICK_TOMATO_SOUND))
      );
   }

   @Nullable
   public static BlockState getClimbReplacement(BlockState stateAbove) {
      if (isTomatoVineClimbingConfigOn()) {
         if (stateAbove.is((Block)ModRegistry.ROPE.get())) {
            return ROPE_TOMATO.get().defaultBlockState();
         }

         if (stateAbove.is(ModRegistry.STICK_BLOCK.get())) {
            return STICK_TOMATOES.get().defaultBlockState();
         }
      }

      return null;
   }

   public static boolean canClimbOurBlock(BlockState stateAbove) {
      return isTomatoVineClimbingConfigOn() && (stateAbove.is((Block)ModRegistry.ROPE.get()) || stateAbove.is(ModRegistry.STICK_BLOCK.get()));
   }

   public static boolean isTomatoVineClimbingConfigOn() {
      return (Boolean)Configuration.ENABLE_TOMATO_VINE_CLIMBING_TAGGED_ROPES.get();
   }

   public static Block getStickTomato() {
      return STICK_TOMATOES.get();
   }

   public static void setupClient() {
      ClientHelper.registerRenderType(ROPE_TOMATO.get(), RenderType.cutout());
      ClientHelper.registerRenderType(STICK_TOMATOES.get(), RenderType.cutout());
   }

   public static boolean canAddStickToTomato(BlockState blockstate, BooleanProperty axis) {
      return blockstate.getBlock() == getStickTomato() ? !(Boolean)blockstate.getValue(axis) : false;
   }

   public static PlanterBlock makePlanterRich() {
      return new FarmersDelightCompat.PlanterRichBlock(
         Properties.ofFullCopy(Blocks.RED_TERRACOTTA).strength(2.0F, 6.0F).requiresCorrectToolForDrops().randomTicks(), CompatObjects.RICH_SOIL
      );
   }

   public static class PlanterRichBlock extends PlanterBlock {
      private final Supplier<BlockState> richSoilDelegate;

      public PlanterRichBlock(Properties properties, Supplier<Block> mimic) {
         super(properties);
         this.richSoilDelegate = Suppliers.memoize(() -> mimic.get().defaultBlockState());
         this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, false)).setValue(EXTENDED, false));
      }

      public List<ItemStack> getDrops(BlockState blockState, Builder builder) {
         return super.getDrops(blockState, builder);
      }

      public void randomTick(BlockState state, ServerLevel worldIn, BlockPos pos, RandomSource rand) {
         if (CommonConfigs.Building.FD_PLANTER.get()) {
            this.richSoilDelegate.get().randomTick(worldIn, pos, rand);
         }
      }
   }
}

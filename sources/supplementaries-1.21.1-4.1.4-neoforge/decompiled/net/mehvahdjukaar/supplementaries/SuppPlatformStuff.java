package net.mehvahdjukaar.supplementaries;

import java.util.function.Predicate;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.IFireItemBehaviorRegistry;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.mehvahdjukaar.supplementaries.platform.SuppPlatformStuffImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab.Builder;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SuppPlatformStuff {
   public static InteractionResult placeBlockItem(BlockItem var0, BlockPlaceContext var1) {
      return SuppPlatformStuffImpl.placeBlockItem(var0, var1);
   }

   public static <T> T getForgeCap(Entity var0, Class<T> var1) {
      return SuppPlatformStuffImpl.getForgeCap(var0, var1);
   }

   public static <T> T getForgeCap(BlockEntity var0, Class<T> var1) {
      return SuppPlatformStuffImpl.getForgeCap(var0, var1);
   }

   public static <T> T getForgeCap(Level var0, BlockPos var1, Class<T> var2) {
      return SuppPlatformStuffImpl.getForgeCap(var0, var1, var2);
   }

   public static BlockState getUnoxidised(Level var0, BlockPos var1, BlockState var2) {
      return SuppPlatformStuffImpl.getUnoxidised(var0, var1, var2);
   }

   public static boolean isEndermanMask(EnderMan var0, Player var1, ItemStack var2) {
      return SuppPlatformStuffImpl.isEndermanMask(var0, var1, var2);
   }

   public static int getItemLifeSpawn(ItemEntity var0) {
      return SuppPlatformStuffImpl.getItemLifeSpawn(var0);
   }

   public static void fireItemPickupPost(Player var0, ItemEntity var1, ItemStack var2) {
      SuppPlatformStuffImpl.fireItemPickupPost(var0, var1, var2);
   }

   public static Builder searchBar(Builder var0) {
      return SuppPlatformStuffImpl.searchBar(var0);
   }

   public static float getDownfall(Biome var0) {
      return SuppPlatformStuffImpl.getDownfall(var0);
   }

   public static boolean canStickTo(BlockState var0, BlockState var1) {
      return SuppPlatformStuffImpl.canStickTo(var0, var1);
   }

   public static boolean isSticky(BlockState var0) {
      return SuppPlatformStuffImpl.isSticky(var0);
   }

   public static boolean canStickToEachOther(BlockState var0, BlockState var1) {
      return SuppPlatformStuffImpl.canStickToEachOther(var0, var1);
   }

   public static SlotReference getFirstInInventory(LivingEntity var0, Predicate<ItemStack> var1) {
      return SuppPlatformStuffImpl.getFirstInInventory(var0, var1);
   }

   public static FoodProperties getFoodProperties(ItemStack var0, LivingEntity var1) {
      return SuppPlatformStuffImpl.getFoodProperties(var0, var1);
   }

   public static SoundType getSoundType(BlockState var0, BlockPos var1, Level var2, Entity var3) {
      return SuppPlatformStuffImpl.getSoundType(var0, var1, var2, var3);
   }

   public static void setParticlePos(BlockParticleOption var0, BlockPos var1) {
      SuppPlatformStuffImpl.setParticlePos(var0, var1);
   }

   public static void tryBurningByFire(ServerLevel var0, BlockPos var1, int var2, RandomSource var3, int var4, Direction var5) {
      SuppPlatformStuffImpl.tryBurningByFire(var0, var1, var2, var3, var4, var5);
   }

   public static boolean canCatchFire(Level var0, BlockPos var1, Direction var2) {
      return SuppPlatformStuffImpl.canCatchFire(var0, var1, var2);
   }

   public static InteractionResultHolder<ItemStack> fireItemRightClickEvent(Player var0, InteractionHand var1) {
      return SuppPlatformStuffImpl.fireItemRightClickEvent(var0, var1);
   }

   public static ItemStack finishUsingItem(ItemStack var0, Level var1, LivingEntity var2) {
      return SuppPlatformStuffImpl.finishUsingItem(var0, var1, var2);
   }

   public static void dispenseContent(DispensibleContainerItem var0, ItemStack var1, BlockHitResult var2, Level var3, Player var4) {
      SuppPlatformStuffImpl.dispenseContent(var0, var1, var2, var3, var4);
   }

   public static float getGrowthSpeed(BlockState var0, ServerLevel var1, BlockPos var2) {
      return SuppPlatformStuffImpl.getGrowthSpeed(var0, var1, var2);
   }

   public static void releaseUsingItem(ItemStack var0, LivingEntity var1) {
      SuppPlatformStuffImpl.releaseUsingItem(var0, var1);
   }

   public static void registerFireBehaviors(RegistryAccess var0, IFireItemBehaviorRegistry var1) {
      SuppPlatformStuffImpl.registerFireBehaviors(var0, var1);
   }

   public static void onDestroyedByPushReaction(BlockState var0, Level var1, BlockPos var2, Direction var3) {
      SuppPlatformStuffImpl.onDestroyedByPushReaction(var0, var1, var2, var3);
   }
}

package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.common.items.JarItem;
import net.mehvahdjukaar.supplementaries.integration.platform.QuarkCompatImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;

public class QuarkCompat {
   public static void init() {
      QuarkCompatImpl.init();
   }

   public static boolean isFastSlideModuleEnabled() {
      return QuarkCompatImpl.isFastSlideModuleEnabled();
   }

   public static boolean isDoubleDoorEnabled() {
      return QuarkCompatImpl.isDoubleDoorEnabled();
   }

   public static boolean blacklistsBlockMovement(BlockState var0) {
      return QuarkCompatImpl.blacklistsBlockMovement(var0);
   }

   public static boolean isMovingTileEntitiesEnabled() {
      return QuarkCompatImpl.isMovingTileEntitiesEnabled();
   }

   public static int getPistonPushLimit() {
      return QuarkCompatImpl.getPistonPushLimit();
   }

   public static float getEncumbermentFromBackpack(ItemStack var0) {
      return QuarkCompatImpl.getEncumbermentFromBackpack(var0);
   }

   public static boolean shouldHideOverlay(ItemStack var0) {
      return QuarkCompatImpl.shouldHideOverlay(var0);
   }

   public static int getBannerPatternLimit(int var0) {
      return QuarkCompatImpl.getBannerPatternLimit(var0);
   }

   public static void tickPiston(Level var0, BlockPos var1, BlockState var2, AABB var3, boolean var4, BlockEntity var5) {
      QuarkCompatImpl.tickPiston(var0, var1, var2, var3, var4, var5);
   }

   public static BlockEntity getMovingBlockEntity(BlockPos var0, BlockState var1, Level var2) {
      return QuarkCompatImpl.getMovingBlockEntity(var0, var1, var2);
   }

   public static InteractionResult tryCaptureTater(JarItem var0, UseOnContext var1) {
      return QuarkCompatImpl.tryCaptureTater(var0, var1);
   }

   public static BlockState getMagnetStateForFlintBlock(BlockEntity var0, Direction var1) {
      return QuarkCompatImpl.getMagnetStateForFlintBlock(var0, var1);
   }

   public static ItemStack getSlimeBucket(Entity var0) {
      return QuarkCompatImpl.getSlimeBucket(var0);
   }

   public static boolean isShulkerDropInOn() {
      return QuarkCompatImpl.isShulkerDropInOn();
   }

   public static boolean tryRotateStool(Level var0, BlockState var1, BlockPos var2) {
      return QuarkCompatImpl.tryRotateStool(var0, var1, var2);
   }

   public static ItemStack makeAdventurerQuill(
      ServerLevel var0, TagKey<Structure> var1, int var2, boolean var3, int var4, ResourceLocation var5, String var6, int var7
   ) {
      return QuarkCompatImpl.makeAdventurerQuill(var0, var1, var2, var3, var4, var5, var6, var7);
   }

   public static ItemStack makeAdventurerQuill(
      ServerLevel var0, HolderSet<Structure> var1, int var2, boolean var3, int var4, ResourceLocation var5, String var6, int var7
   ) {
      return QuarkCompatImpl.makeAdventurerQuill(var0, var1, var2, var3, var4, var5, var6, var7);
   }

   public static void disableFenceGateStuff() {
      QuarkCompatImpl.disableFenceGateStuff();
   }

   public static void enableFenceGateStuff() {
      QuarkCompatImpl.enableFenceGateStuff();
   }

   public static boolean isGoldBarsOn() {
      return QuarkCompatImpl.isGoldBarsOn();
   }
}

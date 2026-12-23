package dev.rilith.swinginglanterns.util;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.registry.AddonPassThrough;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;

public final class LanternPlayerCollisionControl {
   private static volatile boolean clientServerSupportsPassThrough = false;
   private static final Map<Class<?>, Optional<Field>> VEHICLE_LEVEL_FIELDS = new ConcurrentHashMap<>();
   private static final ThreadLocal<Player> POSE_FIT_PLAYER = new ThreadLocal<>();
   private static final ClassValue<Boolean> CONTRAPTION_COLLISION_READERS = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> type) {
         for (Class<?> owner = type; owner != null && owner != Object.class; owner = owner.getSuperclass()) {
            String name = owner.getName();
            if ((name.startsWith("com.simibubi.create.") || name.startsWith("com.zurrtum.create.")) && name.endsWith(".ContraptionWorld")) {
               return true;
            }
         }

         return false;
      }
   };

   private LanternPlayerCollisionControl() {
   }

   public static void setClientServerSupportsPassThrough(boolean supported) {
      clientServerSupportsPassThrough = supported;
   }

   public static boolean shouldBypassPlayerCollision(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      if (state == null || world == null || pos == null || context == null) {
         return false;
      } else if (AddonPassThrough.anyActive() && shouldBypassAddonCollision(state, world, pos, context)) {
         return true;
      } else if (!isPassThroughEnabledInConfig()) {
         return false;
      } else if (context instanceof EntityCollisionContext entityContext && entityContext.getEntity() instanceof Player player) {
         Level playerWorld = player.getCommandSenderWorld();
         return !isSideAuthorized(playerWorld) ? false : isPassThroughAssemblyBlock(state, world, pos, playerWorld.isClientSide());
      } else {
         return shouldBypassContraptionCollision(state, world, pos);
      }
   }

   private static boolean shouldBypassAddonCollision(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      if (context instanceof EntityCollisionContext entityContext && entityContext.getEntity() instanceof Player player) {
         boolean var10 = player.getCommandSenderWorld().isClientSide();
         if (AddonPassThrough.letsPlayersThrough(state, var10)) {
            return true;
         }

         if (!LanternChainHelper.isVerticalChain(state)) {
            return false;
         }

         if (AddonPassThrough.letsPlayersThroughHangingChains(var10) && LanternChainHelper.isFreeHangingChain(world, pos)) {
            return true;
         }

         MutableBlockPos below = pos.mutable();

         for (int link = 0; link < 32; link++) {
            BlockState next = world.getBlockState(below.move(Direction.DOWN));
            if (!LanternChainHelper.isVerticalChain(next)) {
               return AddonPassThrough.letsPlayersThrough(next, var10);
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean shouldBypassContraptionCollision(BlockState state, BlockGetter world, BlockPos pos) {
      if (!(world instanceof Level contraptionLevel && CONTRAPTION_COLLISION_READERS.get(world.getClass()))) {
         return false;
      } else {
         return !isSideAuthorized(contraptionLevel) ? false : isPassThroughAssemblyBlock(state, world, pos, contraptionLevel.isClientSide());
      }
   }

   public static int contraptionColliderStamp() {
      return (isPassThroughEnabledInConfig() ? 1 : 0) | (clientServerSupportsPassThrough ? 2 : 0);
   }

   private static boolean isPassThroughAssemblyBlock(BlockState state, BlockGetter world, BlockPos pos, boolean clientSide) {
      return LanternChainHelper.isPassThroughLantern(state, clientSide)
         ? true
         : LanternChainHelper.isVerticalChain(state) && LanternChainHelper.isChainBelowConnectedToPassThroughLantern(world, pos, clientSide);
   }

   public static boolean isServerSupportingPassThrough() {
      return clientServerSupportsPassThrough;
   }

   public static boolean isPassThroughActiveForPlayers() {
      return isPassThroughEnabledInConfig() && clientServerSupportsPassThrough;
   }

   private static boolean isPassThroughEnabledInConfig() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg != null && cfg.playerPassThroughLanternColliders;
   }

   public static boolean shouldBypassSubLevelCollision(BlockState state, BlockGetter world, BlockPos pos) {
      if (state == null || world == null || pos == null) {
         return false;
      } else if (!isPassThroughEnabledInConfig()) {
         return false;
      } else {
         Level vehicleLevel = vehicleLevelBehind(world);
         if (vehicleLevel == null) {
            return shouldBypassPoseFitCollision(state, world, pos);
         } else {
            return !isSideAuthorized(vehicleLevel) ? false : isPassThroughAssemblyBlock(state, world, pos, vehicleLevel.isClientSide());
         }
      }
   }

   public static void beginPoseFit(Player player) {
      POSE_FIT_PLAYER.set(player);
   }

   public static void endPoseFit() {
      POSE_FIT_PLAYER.set(null);
   }

   private static boolean shouldBypassPoseFitCollision(BlockState state, BlockGetter world, BlockPos pos) {
      Player player = POSE_FIT_PLAYER.get();
      if (player == null) {
         return false;
      }

      Level playerWorld = player.getCommandSenderWorld();
      return !isSideAuthorized(playerWorld) ? false : isPassThroughAssemblyBlock(state, world, pos, playerWorld.isClientSide());
   }

   private static Level vehicleLevelBehind(BlockGetter world) {
      Class<?> type = world.getClass();
      if (!type.getName().startsWith("dev.ryanhcode.sable.")) {
         return null;
      } else if (world instanceof Level direct) {
         return direct;
      } else {
         Field field = VEHICLE_LEVEL_FIELDS.computeIfAbsent(type, LanternPlayerCollisionControl::findLevelField).orElse(null);
         if (field == null) {
            return null;
         }

         try {
            return field.get(world) instanceof Level level ? level : null;
         } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
         }
      }
   }

   private static Optional<Field> findLevelField(Class<?> type) {
      for (Class<?> owner = type; owner != null && owner != Object.class; owner = owner.getSuperclass()) {
         for (Field candidate : owner.getDeclaredFields()) {
            if (Level.class.isAssignableFrom(candidate.getType())) {
               try {
                  candidate.setAccessible(true);
                  return Optional.of(candidate);
               } catch (RuntimeException ignored) {
                  return Optional.empty();
               }
            }
         }
      }

      return Optional.empty();
   }

   private static boolean isSideAuthorized(BlockGetter world) {
      return world instanceof Level liveWorld && !liveWorld.isClientSide() ? true : clientServerSupportsPassThrough;
   }
}

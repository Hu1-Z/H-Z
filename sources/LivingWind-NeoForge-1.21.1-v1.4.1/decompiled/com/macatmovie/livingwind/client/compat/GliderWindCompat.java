package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class GliderWindCompat {
   private static final double PREVIOUS_AIR_FRICTION = 0.91;
   private static final double SMOOTHING = 0.18;
   private static boolean initialized;
   private static Method vcGliderActive;
   private static Method reliableWasGliding;
   private static Method paragliderMovementGet;
   private static Method paragliderMovementState;
   private static Method paragliderStateActive;
   private static Object paragliderFlag;
   private static boolean paragliderUsesFlag;
   private static Method skylandsPlayerData;
   private static final ResourceLocation SKYLANDS_GLIDER = ResourceLocation.tryParse("skylands:glider");
   private static Player lastPlayer;
   private static double lastDriftX;
   private static double lastDriftZ;

   private GliderWindCompat() {
   }

   public static void reset() {
      lastPlayer = null;
      lastDriftZ = 0.0;
      lastDriftX = 0.0;
   }

   public static boolean tickClientPlayer(Player player) {
      if (player != lastPlayer) {
         reset();
      }

      if (ClientWindState.gliderWindEnabled()
         && !(ClientWindState.gliderWindInfluence() <= 0.0F)
         && player.isAlive()
         && !player.isSpectator()
         && !player.getAbilities().flying
         && !player.isPassenger()
         && !player.onGround()
         && !player.isFallFlying()
         && !player.isInWaterOrBubble()
         && !player.isInLava()
         && !player.onClimbable()
         && isUsingSupportedGlider(player)) {
         lastPlayer = player;
         Vec3 velocity = player.getDeltaMovement();
         double baseX = velocity.x - lastDriftX * 0.91;
         double baseZ = velocity.z - lastDriftZ * 0.91;
         double baseSpeed = Math.hypot(baseX, baseZ);
         double windX = ClientWindState.localWindX();
         double windZ = ClientWindState.localWindZ();
         double windSpeed = Math.hypot(windX, windZ);
         double targetX = 0.0;
         double targetZ = 0.0;
         if (windSpeed > 1.0E-4) {
            double windUnitX = windX / windSpeed;
            double windUnitZ = windZ / windSpeed;
            double intensity = Math.min(1.0, windSpeed / 2.0) * ClientWindState.gliderWindInfluence();
            double referenceSpeed = Math.min(0.22, Math.max(0.1, baseSpeed));
            double alignment = baseSpeed > 0.015 ? Math.max(-1.0, Math.min(1.0, (baseX * windUnitX + baseZ * windUnitZ) / baseSpeed)) : 0.0;
            double speedFactor = 1.15 + 0.35 * alignment;
            double driftSpeed = Math.min(0.4, referenceSpeed * speedFactor * intensity);
            if (alignment < -0.25 && baseSpeed > 0.015) {
               driftSpeed = Math.min(driftSpeed, baseSpeed * 0.8 / Math.max(0.001, -alignment));
            }

            targetX = windUnitX * driftSpeed;
            targetZ = windUnitZ * driftSpeed;
         }

         double nextX = lastDriftX + (targetX - lastDriftX) * 0.18;
         double nextZ = lastDriftZ + (targetZ - lastDriftZ) * 0.18;
         player.setDeltaMovement(baseX + nextX, velocity.y, baseZ + nextZ);
         if (Math.abs(nextX - lastDriftX * 0.91) > 1.0E-4 || Math.abs(nextZ - lastDriftZ * 0.91) > 1.0E-4) {
            player.hasImpulse = true;
         }

         lastDriftX = nextX;
         lastDriftZ = nextZ;
         return true;
      } else {
         reset();
         return false;
      }
   }

   private static boolean isUsingSupportedGlider(Player player) {
      if (!initialized) {
         initialize();
      }

      if (skylandsPlayerData != null && SKYLANDS_GLIDER.equals(BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem()))) {
         try {
            if (skylandsPlayerData.invoke(player) instanceof CompoundTag data && data.getBoolean("skylands_glider_active")) {
               return true;
            }
         } catch (ReflectiveOperationException | LinkageError e) {
            skylandsPlayerData = null;
         }
      }

      if (vcGliderActive != null) {
         try {
            if (Boolean.TRUE.equals(vcGliderActive.invoke(null, player))) {
               return true;
            }
         } catch (ReflectiveOperationException | LinkageError e) {
            vcGliderActive = null;
         }
      }

      if (reliableWasGliding != null) {
         try {
            if (Boolean.TRUE.equals(reliableWasGliding.invoke(null, player))) {
               return true;
            }
         } catch (ReflectiveOperationException | LinkageError e) {
            reliableWasGliding = null;
         }
      }

      if (paragliderMovementGet != null) {
         try {
            Object movement = paragliderMovementGet.invoke(null, player);
            Object state = paragliderMovementState.invoke(movement);
            if (Boolean.TRUE.equals(paragliderUsesFlag ? paragliderStateActive.invoke(state, paragliderFlag) : paragliderStateActive.invoke(state))) {
               return true;
            }
         } catch (ReflectiveOperationException | LinkageError e) {
            paragliderMovementGet = null;
         }
      }

      return false;
   }

   private static void initialize() {
      initialized = true;

      try {
         skylandsPlayerData = Player.class.getMethod("getPersistentData");
      } catch (ReflectiveOperationException | LinkageError var14) {
      }

      try {
         vcGliderActive = Class.forName("net.venturecraft.gliders.util.GliderUtil").getMethod("isGlidingWithActiveGlider", LivingEntity.class);
      } catch (ReflectiveOperationException | LinkageError var13) {
      }

      try {
         reliableWasGliding = Class.forName("com.evandev.reliable_gliders.api.GlidingState").getMethod("wasGliding", Player.class);
      } catch (ReflectiveOperationException | LinkageError var12) {
      }

      try {
         Class<?> movement = Class.forName("tictim.paraglider.api.movement.Movement");
         Class<?> state = Class.forName("tictim.paraglider.api.movement.PlayerState");
         Method movementGet = movement.getMethod("get", Player.class);
         Method movementState = movement.getMethod("state");
         Object flag = null;
         boolean useFlag = false;

         Method stateActive;
         try {
            stateActive = state.getMethod("paragliding");
         } catch (NoSuchMethodException newerNotAvailable) {
            Class<?> flags = Class.forName("tictim.paraglider.api.movement.ParagliderPlayerStates$Flags");
            Field field = flags.getField("FLAG_PARAGLIDING");
            flag = field.get(null);
            stateActive = state.getMethod("has", flag.getClass());
            useFlag = true;
         }

         paragliderMovementGet = movementGet;
         paragliderMovementState = movementState;
         paragliderStateActive = stateActive;
         paragliderFlag = flag;
         paragliderUsesFlag = useFlag;
      } catch (ReflectiveOperationException | LinkageError var11) {
      }
   }
}

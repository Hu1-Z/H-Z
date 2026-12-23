package com.euphoriapatches.euphoria_patcher.integration.mace;

import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

public final class MaceTracker {
   private static final float SMASH_FALL_THRESHOLD = 1.5F;
   private static final float MAX_FALL_HEIGHT = 10.0F;
   private static final double WEAKEST_SMASH_SECONDS = 0.85;
   private static final double STRONGEST_SMASH_SECONDS = 0.5;
   private static final double NANOS_PER_SECOND = TimeUnit.SECONDS.toNanos(1L);
   private static final int WAVE_SLOTS = 2;
   private static final float OTHER_PLAYER_STRENGTH = 0.5F;
   private static final long OWN_SMASH_MATCH_NANOS = TimeUnit.MILLISECONDS.toNanos(1500L);
   private static final String[] FALL_DISTANCE_FIELDS = new String[]{"fallDistance", "field_6017", "f_19789_"};
   private static final String[] IS_FALL_FLYING_METHODS = new String[]{"isFallFlying", "method_6128", "m_21255_"};
   private static final String[] MAIN_HAND_METHODS = new String[]{"getMainHandItem", "getMainHandStack", "method_6047", "m_21205_"};
   private static final String[] GET_ITEM_METHODS = new String[]{"getItem", "method_7909", "m_41720_"};
   private static final String[] MACE_ITEM_CLASSES = new String[]{"net.minecraft.world.item.MaceItem", "net.minecraft.class_9362"};
   private static final String[] GET_X_METHODS = new String[]{"getX", "method_10263", "m_123341_"};
   private static final String[] GET_Y_METHODS = new String[]{"getY", "method_10264", "m_123342_"};
   private static final String[] GET_Z_METHODS = new String[]{"getZ", "method_10260", "m_123343_"};
   private static long pendingStrengthNanos = 0L;
   private static float pendingStrength = 0.0F;
   private static final int[] waveX = new int[2];
   private static final int[] waveY = new int[2];
   private static final int[] waveZ = new int[2];
   private static final long[] waveStartNanos = new long[2];
   private static final double[] waveSeconds = new double[2];
   private static final float[] waveStrength = new float[2];
   private static Class<?> maceItemClass;
   private static Method mainHandMethod;
   private static Method getItemMethod;
   private static Field fallDistanceField;
   private static Method isFallFlyingMethod;
   private static Method getXMethod;
   private static Method getYMethod;
   private static Method getZMethod;
   private static boolean reflectionUnsupported = false;
   private static boolean positionUnsupported = false;

   private MaceTracker() {
   }

   public static void onAttack(Object player) {
      if (player != null && !reflectionUnsupported) {
         try {
            if (!isHoldingMace(player)) {
               return;
            }

            float strength = smashStrength(player);
            if (strength < 0.0F) {
               return;
            }

            pendingStrength = strength;
            pendingStrengthNanos = System.nanoTime();
            debugLog("Mace smash click, strength = " + strength + ", animation = " + smashSeconds(strength) + "s");
         } catch (NoSuchFieldException | NoSuchMethodException | ClassNotFoundException | LinkageError e) {
            debugLog("Mace strength unsupported: " + e);
            reflectionUnsupported = true;
         } catch (Throwable t) {
            debugLog("Error calculating mace strength: " + t);
         }
      }
   }

   public static void onSmashEvent(Object blockPos) {
      if (blockPos != null && !positionUnsupported) {
         try {
            if (getXMethod == null) {
               Class<?> posClass = blockPos.getClass();
               getXMethod = ReflectionUtils.accessible(ReflectionUtils.tryMethods(posClass, GET_X_METHODS));
               getYMethod = ReflectionUtils.accessible(ReflectionUtils.tryMethods(posClass, GET_Y_METHODS));
               getZMethod = ReflectionUtils.accessible(ReflectionUtils.tryMethods(posClass, GET_Z_METHODS));
            }

            int x = (Integer)getXMethod.invoke(blockPos);
            int y = (Integer)getYMethod.invoke(blockPos);
            int z = (Integer)getZMethod.invoke(blockPos);
            long now = System.nanoTime();
            float strength = 0.5F;
            if (pendingStrengthNanos != 0L) {
               if (now - pendingStrengthNanos <= OWN_SMASH_MATCH_NANOS) {
                  strength = pendingStrength;
               }

               pendingStrengthNanos = 0L;
            }

            startWave(x, y, z, strength, now);
            debugLog("Mace shockwave at " + x + " " + y + " " + z + ", strength = " + strength);
         } catch (NoSuchMethodException | LinkageError e) {
            debugLog("Mace smash position unsupported: " + e);
            positionUnsupported = true;
         } catch (Throwable t) {
            debugLog("Error reading mace smash position: " + t);
         }
      }
   }

   private static void startWave(int x, int y, int z, float strength, long now) {
      int slot = 0;

      for (int i = 0; i < 2; i++) {
         if (waveStartNanos[i] == 0L) {
            slot = i;
            break;
         }

         if (waveStartNanos[i] < waveStartNanos[slot]) {
            slot = i;
         }
      }

      waveX[slot] = x;
      waveY[slot] = y;
      waveZ[slot] = z;
      waveSeconds[slot] = smashSeconds(strength);
      waveStrength[slot] = strength;
      waveStartNanos[slot] = now;
   }

   private static double smashSeconds(float strength) {
      return 0.85 + -0.35 * strength;
   }

   private static boolean isHoldingMace(Object player) throws Exception {
      if (maceItemClass == null) {
         maceItemClass = ReflectionUtils.firstClass(MACE_ITEM_CLASSES);
         if (maceItemClass == null) {
            throw new ClassNotFoundException(String.join(" / ", MACE_ITEM_CLASSES));
         }
      }

      if (mainHandMethod == null) {
         mainHandMethod = ReflectionUtils.tryMethods(player.getClass(), MAIN_HAND_METHODS);
      }

      Object stack = mainHandMethod.invoke(player);
      if (stack == null) {
         return false;
      }

      if (getItemMethod == null) {
         getItemMethod = ReflectionUtils.tryMethods(stack.getClass(), GET_ITEM_METHODS);
      }

      return maceItemClass.isInstance(getItemMethod.invoke(stack));
   }

   public static int getWaveX(int slot) {
      return waveX[slot];
   }

   public static int getWaveY(int slot) {
      return waveY[slot];
   }

   public static int getWaveZ(int slot) {
      return waveZ[slot];
   }

   public static float getWaveProgress(int slot) {
      long start = waveStartNanos[slot];
      if (start == 0L) {
         return -1.0F;
      } else {
         double progress = (System.nanoTime() - start) / NANOS_PER_SECOND / waveSeconds[slot];
         if (progress >= 1.0) {
            waveStartNanos[slot] = 0L;
            return -1.0F;
         } else {
            return (float)progress;
         }
      }
   }

   public static float getWaveStrength(int slot) {
      return waveStartNanos[slot] == 0L ? 0.0F : waveStrength[slot];
   }

   private static float smashStrength(Object player) throws Exception {
      if (fallDistanceField == null) {
         fallDistanceField = ReflectionUtils.tryFields(player.getClass(), FALL_DISTANCE_FIELDS);
      }

      double fallDistance = fallDistanceField.getDouble(player);
      if (fallDistance <= 1.5) {
         return -1.0F;
      }

      if (isFallFlyingMethod == null) {
         isFallFlyingMethod = ReflectionUtils.tryMethods(player.getClass(), IS_FALL_FLYING_METHODS);
      }

      if ((Boolean)isFallFlyingMethod.invoke(player)) {
         return -1.0F;
      }

      float clampedFall = (float)Math.min(fallDistance, 10.0);
      return (clampedFall - 1.5F) / 8.5F;
   }

   private static void debugLog(String message) {
      EuphoriaLogger.debugLog("[MaceTracker] " + message);
   }
}

package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.Config;
import com.vinlanx.explosionoverhaul.ModSounds;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "explosionoverhaul", value = Dist.CLIENT)
public class ConcussionAudioEffect {
   public static boolean debugSendDebugMessage = false;
   public static boolean TestingHudHeart = true;
   public static float currentBPM = 23.3F;
   private static double heartbeatCycleTimer = 0.0;
   private static float heartbeatVisualPulse = 0.0F;
   private static float explosionBPMMod = 0.0F;
   private static float jumpBPMMod = 0.0F;
   private static boolean wasOnGround = true;
   private static int idleTicks = 0;
   private static boolean lubTriggered = false;
   private static boolean dubTriggered = false;

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && !mc.player.isAlive()) {
         stopAll();
      }
   }

   public static void stopAll() {
      Blur.stop();
      DeafnessConcussionEffect.stop();
      LowPassConcussionEffect.stop();
      CameraShakeConcussionEffect.stop();
   }

   public static void start(float power, double distance, boolean hasDirectLineOfSight, boolean explosionInCave) {
      if (FMLEnvironment.dist.isClient()) {
         if ((Boolean)Config.CLIENT.enableConcussion.get()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.level != null && mc.player != null) {
               double rawPercent = computePercent(power, distance, explosionInCave);
               if (explosionInCave) {
                  rawPercent = Math.min(100.0, rawPercent * 1.5);
               }

               double effectivePercent = hasDirectLineOfSight ? rawPercent : applyOcclusion(rawPercent);
               double maxDistance = computeMaxDistance(power, explosionInCave);
               if (rawPercent <= 0.0) {
                  LocalPlayer player = mc.player;
                  if (player != null && debugSendDebugMessage) {
                     double metersToExplosion = distance;
                     double onePercentDistance = maxDistance * 0.99;
                     String outMessage = String.format(
                        "Поза зоною поразки. Відстань до вибуху: %.1f м. 1%% починається з: %.1f м.", metersToExplosion, onePercentDistance
                     );
                     player.displayClientMessage(Component.literal(outMessage).withStyle(ChatFormatting.GRAY), false);
                  }
               } else {
                  double normalized = Math.max(0.0, Math.min(1.0, effectivePercent / 100.0));
                  float intensity = (float)normalized;
                  if (!(intensity < 0.01F)) {
                     double baseSilentSeconds = computeBaseSilentSeconds(effectivePercent, explosionInCave);
                     double intensityPercent = computeBaseIntensityPercent(effectivePercent);
                     double multiplier = computePowerMultiplier(power);
                     double finalSilentSeconds = baseSilentSeconds * multiplier * (Double)Config.CLIENT.concussionDurationMultiplier.get();
                     double lowpassChance = computeLowpassPowerChance(power, explosionInCave)
                        * (Double)Config.CLIENT.concussionChanceMultiplier.get()
                        * (Double)Config.CLIENT.lowPassChanceMultiplier.get();
                     boolean lowpassRoll = ThreadLocalRandom.current().nextDouble() <= lowpassChance;
                     double chance = computePowerChance(power, explosionInCave)
                        * (Double)Config.CLIENT.concussionChanceMultiplier.get()
                        * (Double)Config.CLIENT.deafnessChanceMultiplier.get();
                     boolean roll = ThreadLocalRandom.current().nextDouble() <= chance;
                     boolean anyAudioEffectActive = roll || lowpassRoll;
                     double baseBlurSeconds = computeBaseBlurSilentSeconds(effectivePercent, explosionInCave);
                     double blurMultiplier = computeBlurPowerMultiplier(power);
                     double finalBlurSeconds = baseBlurSeconds * blurMultiplier * (Double)Config.CLIENT.concussionDurationMultiplier.get();
                     boolean lowpassReduced = false;
                     if (!lowpassRoll) {
                        if (roll) {
                           finalBlurSeconds = finalSilentSeconds;
                        } else {
                           finalBlurSeconds /= 3.0;
                        }

                        lowpassReduced = true;
                     }

                     int blurSeconds = Math.max(1, (int)Math.round(finalBlurSeconds));
                     double blurIntensityPercent = computeBaseBlurIntensityPercent(effectivePercent);
                     float blurIntensity = (float)(blurIntensityPercent / 100.0);
                     double swayIntensityPercent = computeBaseSwayIntensityPercent(effectivePercent) * (Double)Config.CLIENT.cameraSwayIntensity.get();
                     float swayIntensity = (float)(swayIntensityPercent / 100.0);
                     if (rawPercent > 0.0 && blurIntensity >= 0.01F && anyAudioEffectActive) {
                        float addedBPM = 0.0F;
                        if (rawPercent > 80.0) {
                           addedBPM = 60.0F;
                        } else if (rawPercent > 60.0) {
                           addedBPM = 40.0F;
                        } else if (rawPercent > 30.0) {
                           addedBPM = 20.0F;
                        }

                        explosionBPMMod = Math.min(200.0F, explosionBPMMod + addedBPM);

                        try {
                           Blur.start(blurSeconds, blurIntensity);
                           if ((Boolean)Config.CLIENT.enableCameraSway.get()) {
                              CameraShakeConcussionEffect.start(blurSeconds, swayIntensity);
                           }

                           if (debugSendDebugMessage) {
                              LocalPlayer player = mc.player;
                              if (player != null) {
                                 String reductionInfo = lowpassReduced ? " [LowPass reduced /3]" : "";
                                 String blurMsg = String.format(
                                    "Blur & Sway %.1f m — activated (Blur: %.2f, Sway: %.2f, Time: %ds%s)",
                                    distance,
                                    blurIntensity,
                                    swayIntensity,
                                    blurSeconds,
                                    reductionInfo
                                 );
                                 player.displayClientMessage(Component.literal(blurMsg).withStyle(ChatFormatting.BLUE), false);
                              }
                           }
                        } catch (Throwable var65) {
                        }
                     } else if (debugSendDebugMessage) {
                        LocalPlayer player = mc.player;
                        if (player != null) {
                           String reason = !anyAudioEffectActive ? "no audio effects" : "out of range";
                           String blurMsg = String.format("Blur %.1f m — not activated (%s)", distance, reason);
                           player.displayClientMessage(Component.literal(blurMsg).withStyle(ChatFormatting.GRAY), false);
                        }
                     }

                     int lowpassSeconds = blurSeconds;
                     double lowpassIntensityPercent = computeBaseLowpassIntensityPercent(effectivePercent);
                     float lowpassIntensity = (float)(lowpassIntensityPercent / 100.0);
                     if (lowpassIntensity < 0.01F) {
                        lowpassIntensity = 0.01F;
                     }

                     String lpVisibility = hasDirectLineOfSight ? "пряма видимість" : "перешкода";
                     int lowpassIntensityRound = (int)Math.round(lowpassIntensityPercent);
                     if (!(Boolean)Config.CLIENT.enableLowPass.get()
                        || !(rawPercent > 0.0)
                        || !(lowpassIntensity >= 0.01F)
                        || !lowpassRoll && !LowPassConcussionEffect.isActive()) {
                        if (debugSendDebugMessage) {
                           LocalPlayer player = mc.player;
                           if (player != null) {
                              String reason = !(rawPercent <= 0.0) && !(lowpassIntensity < 0.01F) ? "chance fail" : "out of range";
                              String lpMsg = String.format("Low pass %.1f m — not activated (%s)", distance, reason);
                              player.displayClientMessage(Component.literal(lpMsg).withStyle(ChatFormatting.GRAY), false);
                           }
                        }
                     } else {
                        try {
                           float finalLpIntensity = lowpassRoll ? lowpassIntensity : 0.0F;
                           int finalLpRound = lowpassRoll ? lowpassIntensityRound : 0;
                           LowPassConcussionEffect.start(lowpassSeconds, finalLpIntensity, effectivePercent, lpVisibility, finalLpRound);
                           if (debugSendDebugMessage) {
                              LocalPlayer player = mc.player;
                              if (player != null) {
                                 String status = lowpassRoll ? "activated" : "refreshed";
                                 String lpMsg = String.format(
                                    "Low pass %.1f m — %s (intensity=%.2f chance=%.1f%%)", distance, status, finalLpIntensity, lowpassChance * 100.0
                                 );
                                 player.displayClientMessage(Component.literal(lpMsg).withStyle(ChatFormatting.DARK_GREEN), false);
                              }
                           }
                        } catch (Throwable var64) {
                        }
                     }

                     if (debugSendDebugMessage) {
                        sendDebugMessage(mc, effectivePercent, rawPercent, hasDirectLineOfSight, distance, maxDistance);
                     }

                     if (debugSendDebugMessage) {
                        LocalPlayer player = mc.player;
                        if (player != null) {
                           String visibility = hasDirectLineOfSight ? "пряма видимість" : "перешкода";
                           visibility = visibility + (explosionInCave ? " | вибух у печері" : " | вибух не в печері");
                           visibility = visibility + String.format(" | фінальний %%: %.1f%%", effectivePercent);
                           player.displayClientMessage(Component.literal(visibility).withStyle(ChatFormatting.GRAY), false);
                           String chanceMsg = String.format("Шанс контузії: %.1f%%", chance * 100.0);
                           player.displayClientMessage(Component.literal(chanceMsg).withStyle(ChatFormatting.YELLOW), false);
                           double maxDistanceNormal = computeMaxDistance(power, false);
                           double maxDistanceUsed = computeMaxDistance(power, explosionInCave);
                           String distMsg = String.format(
                              "Макс дистанція (звичайна): %.1f м  |  (в печері): %.1f м  |  Відстань до вибуху: %.1f м",
                              maxDistanceNormal,
                              maxDistanceUsed,
                              distance
                           );
                           player.displayClientMessage(Component.literal(distMsg).withStyle(ChatFormatting.GRAY), false);
                           double baseSilentNormal = computeBaseSilentSeconds(effectivePercent, false);
                           double baseSilentCave = computeBaseSilentSeconds(effectivePercent, true);
                           String silentMsg = String.format(
                              "Час скручування (звичайний): %.1fs  |  (в печері): %.1fs  |  ВИКОРИСТАНО: %.1fs",
                              baseSilentNormal,
                              baseSilentCave,
                              baseSilentSeconds * multiplier
                           );
                           player.displayClientMessage(Component.literal(silentMsg).withStyle(ChatFormatting.GRAY), false);
                           if (roll) {
                              String deafnessMsg = String.format(
                                 "Deafness %.1f m — activated (intensity=%.1f%% chance=%.1f%%)", distance, intensityPercent, chance * 100.0
                              );
                              player.displayClientMessage(Component.literal(deafnessMsg).withStyle(ChatFormatting.RED), false);
                           } else {
                              String deafnessMsg = String.format("Deafness %.1f m — not activated (chance)", distance);
                              player.displayClientMessage(Component.literal(deafnessMsg).withStyle(ChatFormatting.GRAY), false);
                           }
                        }
                     }

                     if (roll) {
                        if ((Boolean)Config.CLIENT.enableDeafness.get()) {
                           int intensityRound = (int)Math.round(intensityPercent);
                           String visibility = hasDirectLineOfSight ? "пряма видимість" : "перешкода";
                           float intensityFromIntensityPercent = (float)(intensityPercent / 100.0);
                           DeafnessConcussionEffect.start(
                              intensityFromIntensityPercent, (float)finalSilentSeconds, effectivePercent, visibility, intensityRound
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static double computePercent(float power, double distance, boolean explosionInCave) {
      double maxDistance = computeMaxDistance(power, explosionInCave);
      if (maxDistance <= 0.0) {
         return 0.0;
      }

      double normalized = 1.0 - Math.max(0.0, distance) / maxDistance;
      return Math.max(0.0, Math.min(1.0, normalized)) * 100.0;
   }

   private static double computeMaxDistance(float power, boolean explosionInCave) {
      double[][] points;
      if (explosionInCave) {
         points = new double[][]{{1.0, 5.0}, {3.0, 10.0}, {10.0, 50.0}, {25.0, 90.0}, {50.0, 150.0}, {80.0, 200.0}, {120.0, 200.0}};
      } else {
         points = new double[][]{{1.0, 2.0}, {3.0, 5.0}, {10.0, 30.0}, {25.0, 70.0}, {50.0, 100.0}, {80.0, 150.0}, {120.0, 200.0}};
      }

      double clampedPower = Math.max(points[0][0], Math.min(points[points.length - 1][0], power));

      for (int i = 1; i < points.length; i++) {
         double lowerP = points[i - 1][0];
         double upperP = points[i][0];
         if (clampedPower <= upperP) {
            double lowerD = points[i - 1][1];
            double upperD = points[i][1];
            double t = (clampedPower - lowerP) / (upperP - lowerP);
            return lowerD + (upperD - lowerD) * t;
         }
      }

      return points[points.length - 1][1];
   }

   private static double applyOcclusion(double percent) {
      if (percent >= 80.0) {
         return percent / 1.2;
      } else if (percent >= 60.0) {
         return percent / 1.4;
      } else if (percent >= 40.0) {
         return percent / 1.6;
      } else if (percent >= 20.0) {
         return percent / 3.0;
      } else {
         return percent >= 1.0 ? 0.0 : 0.0;
      }
   }

   private static void sendDebugMessage(
      Minecraft mc, double effectivePercent, double rawPercent, boolean hasDirectLineOfSight, double distance, double maxDistance
   ) {
      LocalPlayer player = mc.player;
      if (player != null) {
         double clamped = Math.max(0.0, Math.min(100.0, effectivePercent));
         if (rawPercent <= 0.0) {
            double metersToExplosion = distance;
            double onePercentDistance = maxDistance * 0.99;
            String outMessage = String.format(
               "Поза зоною поразки. Відстань до вибуху: %.1f м. 1%% починається з: %.1f м.", metersToExplosion, onePercentDistance
            );
            player.displayClientMessage(Component.literal(outMessage).withStyle(ChatFormatting.GRAY), false);
         } else {
            ChatFormatting color = pickColor(clamped);
            String visibility = hasDirectLineOfSight ? "пряма видимість" : "перешкода";
            String message = String.format("Потужність контузії %.1f%% (%s)", clamped, visibility);
            player.displayClientMessage(Component.literal(message).withStyle(color), false);
            if (!hasDirectLineOfSight && rawPercent > 0.0) {
               String rawMessage = String.format("(до перешкоди: %.1f%%)", Math.max(0.0, Math.min(100.0, rawPercent)));
               player.displayClientMessage(Component.literal(rawMessage).withStyle(ChatFormatting.GRAY), false);
            }
         }
      }
   }

   private static ChatFormatting pickColor(double percent) {
      if (percent >= 80.0) {
         return ChatFormatting.RED;
      } else if (percent >= 60.0) {
         return ChatFormatting.GOLD;
      } else if (percent >= 40.0) {
         return ChatFormatting.YELLOW;
      } else if (percent >= 20.0) {
         return ChatFormatting.AQUA;
      } else {
         return percent > 0.0 ? ChatFormatting.BLUE : ChatFormatting.GRAY;
      }
   }

   private static double computeBaseSilentSeconds(double effectivePercent, boolean explosionInCave) {
      if (!explosionInCave) {
         if (effectivePercent <= 40.0) {
            return 0.0;
         } else if (effectivePercent > 80.0) {
            double t = (effectivePercent - 80.0) / 20.0;
            return 4.0 + 1.0 * t;
         } else if (effectivePercent > 60.0) {
            double t = (effectivePercent - 60.0) / 20.0;
            return 2.0 + 2.0 * t;
         } else {
            double t = (effectivePercent - 40.0) / 20.0;
            return 1.0 + 1.0 * t;
         }
      } else if (effectivePercent <= 20.0) {
         return 0.0;
      } else if (effectivePercent > 80.0) {
         double t = (effectivePercent - 80.0) / 20.0;
         return 7.0 + 3.0 * t;
      } else if (effectivePercent > 60.0) {
         double t = (effectivePercent - 60.0) / 20.0;
         return 4.0 + 1.0 * t;
      } else {
         double t = (effectivePercent - 20.0) / 40.0;
         if (effectivePercent <= 40.0) {
            double tt = (effectivePercent - 20.0) / 20.0;
            return 2.0 + 1.0 * tt;
         } else {
            double tt = (effectivePercent - 40.0) / 20.0;
            return 2.0 + 1.0 * tt;
         }
      }
   }

   private static double computeBaseIntensityPercent(double effectivePercent) {
      if (effectivePercent <= 60.0) {
         return 0.0;
      } else if (effectivePercent <= 70.0) {
         double t = (effectivePercent - 60.0) / 10.0;
         return 0.0 + 60.0 * t;
      } else if (effectivePercent <= 85.0) {
         double t = (effectivePercent - 70.0) / 15.0;
         return 60.0 + 20.0 * t;
      } else if (effectivePercent <= 90.0) {
         double t = (effectivePercent - 85.0) / 5.0;
         return 80.0 + 20.0 * t;
      } else {
         return 100.0;
      }
   }

   private static double computePowerMultiplier(double power) {
      double[][] points = new double[][]{
         {2.0, 1.0}, {5.0, 1.2}, {6.0, 1.4}, {12.0, 1.8}, {13.0, 2.0}, {22.0, 2.3}, {23.0, 2.7}, {50.0, 3.0}, {51.0, 3.2}, {80.0, 5.0}, {120.0, 7.0}
      };
      double clamped = Math.max(points[0][0], Math.min(points[points.length - 1][0], power));

      for (int i = 1; i < points.length; i++) {
         double lowerP = points[i - 1][0];
         double upperP = points[i][0];
         if (clamped <= upperP) {
            double lowerM = points[i - 1][1];
            double upperM = points[i][1];
            double t = (clamped - lowerP) / (upperP - lowerP);
            return lowerM + (upperM - lowerM) * t;
         }
      }

      return points[points.length - 1][1];
   }

   private static double computePowerChance(double power, boolean explosionInCave) {
      double[][] points;
      if (explosionInCave) {
         points = new double[][]{{1.0, 0.25}, {2.0, 0.3}, {3.0, 0.35}, {5.0, 0.4}, {6.0, 0.5}, {10.0, 0.75}, {15.0, 0.9}, {20.0, 1.0}, {120.0, 1.0}};
      } else {
         points = new double[][]{
            {1.0, 0.15},
            {2.0, 0.15},
            {3.0, 0.175},
            {5.0, 0.215},
            {6.0, 0.225},
            {10.0, 0.225},
            {11.0, 0.35},
            {25.0, 0.4},
            {26.0, 0.5},
            {34.0, 0.75},
            {42.0, 0.9},
            {50.0, 1.0},
            {120.0, 1.0}
         };
      }

      double clamped = Math.max(points[0][0], Math.min(points[points.length - 1][0], power));

      for (int i = 1; i < points.length; i++) {
         double lowerP = points[i - 1][0];
         double upperP = points[i][0];
         if (clamped <= upperP) {
            double lowerC = points[i - 1][1];
            double upperC = points[i][1];
            double t = (clamped - lowerP) / (upperP - lowerP);
            return lowerC + (upperC - lowerC) * t;
         }
      }

      return 1.0;
   }

   private static double computeBaseBlurSilentSeconds(double effectivePercent, boolean explosionInCave) {
      if (!explosionInCave) {
         if (effectivePercent <= 40.0) {
            return 0.0;
         } else if (effectivePercent > 80.0) {
            double t = (effectivePercent - 80.0) / 20.0;
            return 6.0 + 2.0 * t;
         } else if (effectivePercent > 60.0) {
            double t = (effectivePercent - 60.0) / 20.0;
            return 2.0 + 4.0 * t;
         } else {
            double t = (effectivePercent - 40.0) / 20.0;
            return 0.0 + 2.0 * t;
         }
      } else if (effectivePercent <= 20.0) {
         return 0.0;
      } else if (effectivePercent > 80.0) {
         double t = (effectivePercent - 80.0) / 20.0;
         return 12.0 + 6.0 * t;
      } else if (effectivePercent > 60.0) {
         double t = (effectivePercent - 60.0) / 20.0;
         return 6.0 + 2.0 * t;
      } else if (effectivePercent <= 40.0) {
         double tt = (effectivePercent - 20.0) / 20.0;
         return 2.0 + 2.0 * Math.max(0.0, Math.min(1.0, tt));
      } else {
         double tt = (effectivePercent - 40.0) / 20.0;
         return 2.0 + 2.0 * Math.max(0.0, Math.min(1.0, tt));
      }
   }

   private static double computeBaseBlurIntensityPercent(double effectivePercent) {
      if (effectivePercent < 60.0) {
         return 0.0;
      }

      double t = (effectivePercent - 60.0) / 40.0;
      return 1.0 + 49.0 * t;
   }

   private static double computeBaseSwayIntensityPercent(double effectivePercent) {
      if (effectivePercent < 50.0) {
         return 0.0;
      }

      double t = (effectivePercent - 50.0) / 50.0;
      return 100.0 * t;
   }

   private static double computeBlurPowerMultiplier(double power) {
      double[][] points = new double[][]{
         {2.0, 1.0}, {5.0, 1.2}, {6.0, 1.4}, {12.0, 1.8}, {13.0, 2.0}, {22.0, 2.3}, {23.0, 2.7}, {50.0, 3.0}, {51.0, 3.2}, {80.0, 5.0}, {120.0, 7.0}
      };
      double clamped = Math.max(points[0][0], Math.min(points[points.length - 1][0], power));

      for (int i = 1; i < points.length; i++) {
         double lowerP = points[i - 1][0];
         double upperP = points[i][0];
         if (clamped <= upperP) {
            double lowerM = points[i - 1][1];
            double upperM = points[i][1];
            double t = (clamped - lowerP) / (upperP - lowerP);
            return lowerM + (upperM - lowerM) * t;
         }
      }

      return points[points.length - 1][1];
   }

   public static void renderHeartbeatHUD(GuiGraphics ctx) {
      if ((Boolean)Config.CLIENT.showHeartbeatHUD.get() && Blur.isActive()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            float bps = currentBPM / 60.0F;
            String text = String.format("%.2f bps (%.1f BPM)", bps, currentBPM);
            int x = ctx.guiWidth() - 10;
            int y = 10;
            int color = -65536;
            if (currentBPM < 30.0F) {
               color = -11141291;
            } else if (currentBPM < 50.0F) {
               color = -171;
            }

            ctx.drawString(mc.font, text, x - mc.font.width(text), y, color, false);
         }
      }
   }

   public static float getCurrentHeartbeatVisual() {
      return heartbeatVisualPulse;
   }

   public static void updateHeartbeat(LocalPlayer player, float blurIntensity) {
      if (player != null) {
         if (!Blur.isActive()) {
            explosionBPMMod *= 0.98F;
            jumpBPMMod *= 0.98F;
            currentBPM = currentBPM + (23.3F - currentBPM) * 0.05F;
            if (currentBPM < 24.0F && explosionBPMMod < 0.1F && jumpBPMMod < 0.1F) {
               currentBPM = 23.3F;
               explosionBPMMod = 0.0F;
               jumpBPMMod = 0.0F;
               heartbeatVisualPulse = 0.0F;
               return;
            }
         }

         float baseBPM = 23.3F;
         boolean isMoving = player.getDeltaMovement().horizontalDistanceSqr() > 0.001;
         if (isMoving) {
            if (player.isSprinting()) {
               baseBPM = 50.0F;
               if (!player.onGround()) {
                  baseBPM = 60.0F;
               }
            } else {
               baseBPM = 35.0F;
            }
         }

         float healthPercent = player.getHealth() / player.getMaxHealth();
         if (healthPercent < 0.1F) {
            baseBPM += 63.3F;
         } else if (healthPercent < 0.3F) {
            baseBPM += 43.3F;
         }

         if (!player.onGround() && wasOnGround && isMoving) {
            jumpBPMMod = Math.min(13.3F, jumpBPMMod + 3.3F);
         }

         wasOnGround = player.onGround();
         jumpBPMMod *= 0.99F;
         explosionBPMMod *= 0.995F;
         if (player.fallDistance > 3.0F) {
            baseBPM += Math.min(16.6F, player.fallDistance * 1.6F);
         }

         if (player.getAirSupply() <= 0) {
            baseBPM += 5.0F;
         }

         if (player.isCrouching()) {
            baseBPM -= 3.3F;
         }

         if (!isMoving) {
            idleTicks++;
            if (idleTicks >= 60) {
               baseBPM -= 1.6F;
               idleTicks = 0;
            }
         } else {
            idleTicks = 0;
         }

         float finalTarget = baseBPM + jumpBPMMod + explosionBPMMod;
         finalTarget = Math.max(20.0F, Math.min(130.0F, finalTarget));
         if (finalTarget > currentBPM) {
            float rampSpeed = !(explosionBPMMod > 5.0F) && !Blur.isActive() ? 0.15F : 0.4F;
            currentBPM = currentBPM + (finalTarget - currentBPM) * rampSpeed;
         } else {
            currentBPM = currentBPM + (finalTarget - currentBPM) * 0.04F;
         }

         double cycleSeconds = 60.0 / Math.max(5.0F, currentBPM);
         heartbeatCycleTimer += 0.05;
         if (heartbeatCycleTimer >= cycleSeconds) {
            heartbeatCycleTimer -= cycleSeconds;
            lubTriggered = false;
            dubTriggered = false;
         }

         double t = heartbeatCycleTimer;
         float pulse = 0.0F;
         double lubEnd = cycleSeconds * 0.35;
         double pause1End = cycleSeconds * 0.45;
         double dubEnd = cycleSeconds * 0.7;
         if (t < lubEnd) {
            float s = (float)Math.sin(t / lubEnd * Math.PI);
            pulse = (float)Math.pow(s, 1.2);
            if (!lubTriggered) {
               lubTriggered = true;
               if (blurIntensity >= 0.1F && (Boolean)Config.CLIENT.enableHeartbeatPulse.get()) {
                  try {
                     Minecraft mc = Minecraft.getInstance();
                     if (mc != null) {
                        mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.HEART_LAB.get(), 1.0F, 100.0F));
                     }
                  } catch (Throwable var20) {
                  }
               }
            }
         } else if (t > pause1End && t < dubEnd) {
            float s = (float)Math.sin((t - pause1End) / (dubEnd - pause1End) * Math.PI);
            pulse = (float)Math.pow(s, 1.2) * 0.7F;
            if (!dubTriggered) {
               dubTriggered = true;
               if (blurIntensity >= 0.1F && (Boolean)Config.CLIENT.enableHeartbeatPulse.get()) {
                  try {
                     Minecraft mc = Minecraft.getInstance();
                     if (mc != null) {
                        mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.HEART_DAB.get(), 1.0F, 100.0F));
                     }
                  } catch (Throwable var19) {
                  }
               }
            }
         }

         if ((healthPercent < 0.05F || explosionBPMMod > 80.0F && t < 2.0) && ThreadLocalRandom.current().nextDouble() < 0.03) {
            heartbeatCycleTimer += 0.08;
         }

         float pulseScale = 0.3F + blurIntensity * 1.5F;
         heartbeatVisualPulse = pulse * pulseScale;
      }
   }

   private static double computeBaseLowpassSilentSeconds(double effectivePercent, boolean explosionInCave) {
      if (!explosionInCave) {
         if (effectivePercent <= 40.0) {
            return 0.0;
         } else if (effectivePercent > 80.0) {
            double t = (effectivePercent - 80.0) / 20.0;
            return 8.0 + 2.0 * t;
         } else if (effectivePercent > 60.0) {
            double t = (effectivePercent - 60.0) / 20.0;
            return 4.0 + 4.0 * t;
         } else {
            double t = (effectivePercent - 40.0) / 20.0;
            return 2.0 + 2.0 * t;
         }
      } else if (effectivePercent <= 20.0) {
         return 0.0;
      } else if (effectivePercent > 80.0) {
         double t = (effectivePercent - 80.0) / 20.0;
         return 14.0 + 6.0 * t;
      } else if (effectivePercent > 60.0) {
         double t = (effectivePercent - 60.0) / 20.0;
         return 8.0 + 2.0 * t;
      } else if (effectivePercent <= 40.0) {
         double tt = (effectivePercent - 20.0) / 20.0;
         return 4.0 + 2.0 * Math.max(0.0, Math.min(1.0, tt));
      } else {
         double tt = (effectivePercent - 40.0) / 20.0;
         return 4.0 + 2.0 * Math.max(0.0, Math.min(1.0, tt));
      }
   }

   private static double computeBaseLowpassIntensityPercent(double effectivePercent) {
      if (effectivePercent <= 40.0) {
         return 0.0;
      } else if (effectivePercent <= 50.0) {
         double t = (effectivePercent - 40.0) / 10.0;
         return 0.0 + 70.0 * t;
      } else if (effectivePercent <= 70.0) {
         double t = (effectivePercent - 50.0) / 20.0;
         return 70.0 + 30.0 * t;
      } else {
         return 100.0;
      }
   }

   private static double computeLowpassPowerMultiplier(double power) {
      double[][] points = new double[][]{
         {2.0, 1.0}, {5.0, 1.2}, {6.0, 1.4}, {12.0, 1.8}, {13.0, 2.0}, {22.0, 2.3}, {23.0, 2.7}, {50.0, 3.0}, {51.0, 3.2}, {80.0, 5.0}, {120.0, 7.0}
      };
      double clamped = Math.max(points[0][0], Math.min(points[points.length - 1][0], power));

      for (int i = 1; i < points.length; i++) {
         double lowerP = points[i - 1][0];
         double upperP = points[i][0];
         if (clamped <= upperP) {
            double lowerM = points[i - 1][1];
            double upperM = points[i][1];
            double t = (clamped - lowerP) / (upperP - lowerP);
            return lowerM + (upperM - lowerM) * t;
         }
      }

      return points[points.length - 1][1];
   }

   private static double computeLowpassPowerChance(double power, boolean explosionInCave) {
      double[][] points;
      if (explosionInCave) {
         points = new double[][]{{1.0, 0.5}, {2.0, 0.6}, {3.0, 0.7}, {5.0, 0.8}, {6.0, 0.95}, {120.0, 1.0}};
      } else {
         points = new double[][]{
            {1.0, 0.3}, {2.0, 0.3}, {3.0, 0.35}, {5.0, 0.43}, {6.0, 0.45}, {10.0, 0.45}, {11.0, 0.7}, {25.0, 0.8}, {26.0, 1.0}, {120.0, 1.0}
         };
      }

      double clamped = Math.max(points[0][0], Math.min(points[points.length - 1][0], power));

      for (int i = 1; i < points.length; i++) {
         double lowerP = points[i - 1][0];
         double upperP = points[i][0];
         if (clamped <= upperP) {
            double lowerC = points[i - 1][1];
            double upperC = points[i][1];
            double t = (clamped - lowerP) / (upperP - lowerP);
            return lowerC + (upperC - lowerC) * t;
         }
      }

      return 1.0;
   }
}

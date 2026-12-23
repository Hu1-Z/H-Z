package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.Config;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTEfx;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "explosionoverhaul", value = Dist.CLIENT)
public class LowPassConcussionEffect {
   private static final float HF_MIN = 0.01F;
   private static final float HF_MAX = 1.0F;
   private static final float GAIN_MIN = 0.1F;
   private static final int FADE_IN_TICKS = 40;
   private static final int FADE_OUT_TICKS = 100;
   private static volatile LowPassConcussionEffect.Phase phase = LowPassConcussionEffect.Phase.IDLE;
   private static volatile int holdTicks = 0;
   private static volatile int ticksInPhase = 0;
   private static final AtomicBoolean efxAvailable = new AtomicBoolean(false);
   private static volatile int filterId = 0;
   private static volatile float targetHfMin = 1.0F;
   private static volatile float targetGainMin = 1.0F;
   private static volatile float currentDeafnessGain = 1.0F;
   public static volatile boolean enabled = true;
   public static volatile boolean debugShowChat = false;
   private static volatile boolean compatibilityMode = false;
   private static volatile float lastAppliedHf = 1.0F;
   private static volatile float lastAppliedGain = 1.0F;

   public static void setDeafnessGain(float gain) {
      currentDeafnessGain = Math.max(0.0F, Math.min(1.0F, gain));
      if (phase == LowPassConcussionEffect.Phase.IDLE && currentDeafnessGain < 0.99F && !compatibilityMode) {
         SoundEngineAudioQueue.enqueueAudio(() -> ensureFilterExists());
      }
   }

   private static void ensureFilterExists() {
      if (!efxAvailable.get()) {
         long ctx = ALC10.alcGetCurrentContext();
         long dev = ALC10.alcGetContextsDevice(ctx);
         if (!ALC10.alcIsExtensionPresent(dev, "ALC_EXT_EFX")) {
            efxAvailable.set(false);
            return;
         }

         efxAvailable.set(true);
      }

      if (filterId == 0) {
         filterId = EXTEfx.alGenFilters();
         EXTEfx.alFilteri(filterId, 32769, 1);
         EXTEfx.alFilterf(filterId, 1, 1.0F);
         EXTEfx.alFilterf(filterId, 2, 1.0F);
      }
   }

   public static void start(int seconds, float intensity) {
      if (enabled) {
         if (seconds < 1) {
            seconds = 1;
         }

         if (seconds > 600) {
            seconds = 600;
         }

         float effectiveIntensity = Config.CLIENT.enableLowPass.get() ? intensity : 0.001F;
         float addedStrength = Math.max(0.0F, Math.min(1.0F, effectiveIntensity));
         if (phase != LowPassConcussionEffect.Phase.IDLE) {
            float currentStrength = (1.0F - targetHfMin) / 0.99F;
            float totalStrength = Math.min(1.0F, currentStrength + addedStrength);
            targetHfMin = 1.0F - totalStrength * 0.99F;
            holdTicks = Math.min(2000, holdTicks + seconds * 20);
            if (phase == LowPassConcussionEffect.Phase.FADE_OUT) {
               phase = LowPassConcussionEffect.Phase.HOLD;
               ticksInPhase = 0;
            }
         } else {
            float totalStrength = addedStrength;
            targetHfMin = 1.0F - totalStrength * 0.99F;
            targetGainMin = 0.1F;
            holdTicks = seconds * 20;
            ticksInPhase = 0;
            phase = LowPassConcussionEffect.Phase.FADE_IN;
         }

         if (!compatibilityMode) {
            SoundEngineAudioQueue.enqueueAudio(() -> {
               try {
                  ensureFilterExists();
               } catch (Throwable ex) {
                  efxAvailable.set(false);
               }
            });
            SoundEngineAudioQueue.drainNow();
         }

         if (debugShowChat) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.player != null) {
               mc.player.displayClientMessage(Component.literal("Low pass test queued for " + seconds + "s (strength=" + addedStrength + ")"), false);
            }
         }
      }
   }

   public static void start(int seconds, float intensity, double effectivePercent, String visibility, int intensityPercent) {
      if (debugShowChat) {
         Minecraft mc = Minecraft.getInstance();
         if (mc != null && mc.player != null) {
            mc.player.displayClientMessage(Component.literal("__________________________________________"), false);
            String msg = String.format(
               "Потужність контузії %.1f%% (%s) — Сила приглушення %d%%, Час приглушення %.1f сек",
               effectivePercent,
               visibility,
               intensityPercent,
               (double)seconds
            );
            mc.player.displayClientMessage(Component.literal(msg).withStyle(ChatFormatting.WHITE), false);
            mc.player.displayClientMessage(Component.literal("__________________________________________"), false);
         }
      }

      start(seconds, intensity);
   }

   public static void stop() {
      phase = LowPassConcussionEffect.Phase.IDLE;
      ticksInPhase = 0;
      lastAppliedHf = 1.0F;
      lastAppliedGain = 1.0F;
      targetGainMin = 1.0F;
      if (compatibilityMode) {
         SoundEngineAudioQueue.enqueueAudio(SoundPhysicsCompatibility::reapplyDirectFilterParameters);
      }

      SoundEngineAudioQueue.enqueueAudio(() -> {
         if (filterId != 0) {
            try {
               EXTEfx.alFilterf(filterId, 2, 1.0F);
               EXTEfx.alFilterf(filterId, 1, 1.0F);
            } catch (Throwable var1) {
            }
         }
      });
   }

   public static boolean isActive() {
      return phase != LowPassConcussionEffect.Phase.IDLE || currentDeafnessGain < 0.99F;
   }

   public static int getFilterId() {
      return filterId;
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      onClientTick();
   }

   public static void onClientTick() {
      Minecraft mc = Minecraft.getInstance();
      if (mc == null || !mc.isPaused()) {
         if (currentDeafnessGain < 0.99F || phase != LowPassConcussionEffect.Phase.IDLE) {
            float hf = 1.0F;
            float gainInterp = 1.0F;
            if (phase != LowPassConcussionEffect.Phase.IDLE) {
               ticksInPhase++;
               switch (phase) {
                  case FADE_IN:
                     float tx = Math.min(1.0F, ticksInPhase / 40.0F);
                     hf = lerp(1.0F, targetHfMin, easeOutQuad(tx));
                     gainInterp = lerp(1.0F, targetGainMin, easeOutQuad(tx));
                     if (ticksInPhase >= 40) {
                        phase = LowPassConcussionEffect.Phase.HOLD;
                        ticksInPhase = 0;
                        hf = targetHfMin;
                        gainInterp = targetGainMin;
                     }
                     break;
                  case HOLD:
                     hf = targetHfMin;
                     gainInterp = targetGainMin;
                     if (ticksInPhase >= holdTicks) {
                        phase = LowPassConcussionEffect.Phase.FADE_OUT;
                        ticksInPhase = 0;
                     }
                     break;
                  case FADE_OUT:
                     float t = Math.min(1.0F, ticksInPhase / 100.0F);
                     hf = lerp(targetHfMin, 1.0F, easeInQuad(t));
                     gainInterp = lerp(targetGainMin, 1.0F, easeInQuad(t));
                     if (ticksInPhase >= 100) {
                        stop();
                        hf = 1.0F;
                        gainInterp = 1.0F;
                     }
               }
            }

            float combinedGain = Math.max(0.0F, Math.min(1.0F, gainInterp * currentDeafnessGain));
            applyFilterParamsOnAudioThread(hf, combinedGain);
         }
      }
   }

   private static void applyFilterParamsOnAudioThread(float hf, float gain) {
      float clampedHf = Math.max(0.01F, Math.min(1.0F, hf));
      float clampedGain = Math.max(0.0F, Math.min(1.0F, gain));
      lastAppliedHf = clampedHf;
      lastAppliedGain = clampedGain;
      if (compatibilityMode) {
         SoundEngineAudioQueue.enqueueAudio(SoundPhysicsCompatibility::reapplyDirectFilterParameters);
      }

      if (efxAvailable.get()) {
         int fid = filterId;
         if (fid != 0) {
            SoundEngineAudioQueue.enqueueAudio(() -> {
               try {
                  EXTEfx.alFilterf(fid, 2, clampedHf);
                  EXTEfx.alFilterf(fid, 1, clampedGain);
               } catch (Throwable var4x) {
               }
            });
         }
      }
   }

   private static float lerp(float a, float b, float t) {
      return a + (b - a) * t;
   }

   private static float easeOutQuad(float t) {
      return 1.0F - (1.0F - t) * (1.0F - t);
   }

   private static float easeInQuad(float t) {
      return t * t;
   }

   private static String alErrorName(int err) {
      return switch (err) {
         case 0 -> "AL_NO_ERROR";
         case 40961 -> "AL_INVALID_NAME";
         case 40962 -> "AL_INVALID_ENUM";
         case 40963 -> "AL_INVALID_VALUE";
         case 40964 -> "AL_INVALID_OPERATION";
         case 40965 -> "AL_OUT_OF_MEMORY";
         default -> "AL_UNKNOWN_ERROR";
      };
   }

   public static void setCompatibilityMode(boolean compatibilityActive) {
      compatibilityMode = compatibilityActive;
   }

   public static float getCurrentHfMultiplier() {
      return Math.max(0.01F, Math.min(1.0F, lastAppliedHf));
   }

   public static float getCurrentGainMultiplier() {
      return Math.max(0.0F, Math.min(1.0F, lastAppliedGain));
   }

   public static void attachFilterToSource(int sourceId) {
      if (sourceId > 0) {
         if (efxAvailable.get() && filterId != 0) {
            try {
               if (!AL10.alIsSource(sourceId)) {
                  return;
               }

               if (AL10.alGetSourcei(sourceId, 514) == 1) {
                  return;
               }

               AL10.alSourcei(sourceId, 131077, filterId);
            } catch (Throwable var2) {
            }
         }
      }
   }

   public static void detachFilterFromSource(int sourceId) {
      try {
         if (AL10.alIsSource(sourceId)) {
            AL10.alSourcei(sourceId, 131077, 0);
         }
      } catch (Throwable var2) {
      }
   }

   private enum Phase {
      IDLE,
      FADE_IN,
      HOLD,
      FADE_OUT;
   }
}

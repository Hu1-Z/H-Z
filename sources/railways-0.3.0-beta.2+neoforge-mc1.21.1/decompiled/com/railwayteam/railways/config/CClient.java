package com.railwayteam.railways.config;

import com.railwayteam.railways.content.smokestack.SmokeType;
import com.railwayteam.railways.content.smokestack.particles.legacy.SmokeParticle;
import net.createmod.catnip.config.ConfigBase;
import net.createmod.catnip.config.ConfigBase.ConfigBool;
import net.createmod.catnip.config.ConfigBase.ConfigEnum;
import net.createmod.catnip.config.ConfigBase.ConfigFloat;
import net.createmod.catnip.config.ConfigBase.ConfigGroup;
import net.createmod.catnip.config.ConfigBase.ConfigInt;

public class CClient extends ConfigBase {
   public final ConfigGroup client = this.group(0, "client", new String[]{CClient.Comments.client});
   public final ConfigBool showExtendedCouplerDebug = this.b(false, "showExtendedCouplerDebug", new String[]{CClient.Comments.showExtendedCouplerDebug});
   public final ConfigBool skipClientDerailing = this.b(false, "skipClientDerailing", new String[]{CClient.Comments.skipClientDerailing});
   public final ConfigBool useConductorSpyShader = this.b(true, "useConductorSpyShader", new String[]{CClient.Comments.useConductorSpyShader});
   public final ConfigFloat trackOverlayOffset = this.f(0.0F, -256.0F, 256.0F, "trackOverlayOffset", new String[]{CClient.Comments.trackOverlayOffset});
   public final ConfigBool useDevCape = this.b(true, "useDevCape", new String[]{CClient.Comments.useDevCape, CClient.Comments.useDevCape2});
   public final ConfigBool renderNormalCap = this.b(true, "renderNormalCap", new String[]{CClient.Comments.renderNormalCap});
   public final ConfigBool animatedFlywheels = this.b(true, "animatedFlywheels", new String[]{CClient.Comments.animatedFlywheels});
   public final ConfigFloat flywheelSpeedMultiplier = this.f(
      0.5F, 0.0F, 1.0F, "flywheelSpeedMultiplier", new String[]{CClient.Comments.flywheelSpeedMultiplier}
   );
   public final ConfigBool nvidiaShutdownWatchdog = this.b(true, "nvidiaShutdownWatchdog", new String[]{CClient.Comments.nvidiaShutdownWatchdog});
   public final ConfigBool universalShadowWrench = this.b(false, "universalShadowWrench", new String[]{CClient.Comments.universalShadowWrench});
   public final ConfigGroup smoke = this.group(1, "smoke", new String[]{CClient.Comments.smoke});
   public final ConfigEnum<SmokeType> smokeType = this.e(SmokeType.CARTOON, "smokeType", new String[]{CClient.Comments.smokeType});
   public final ConfigGroup oldSmoke = this.group(2, "old", new String[]{CClient.Comments.oldSmoke});
   public final ConfigInt smokeLifetime = this.i(500, 20, 1000, "smokeLifetime", new String[]{CClient.Comments.inTicks, CClient.Comments.smokeLifetime});
   public final ConfigFloat smokePercentage = this.f(0.75F, 0.0F, 10.0F, "smokePercentage", new String[]{CClient.Comments.smokePercentage});
   public final ConfigEnum<SmokeParticle.SmokeQuality> smokeQuality = this.e(
      SmokeParticle.SmokeQuality.HIGH, "smokeQuality", new String[]{CClient.Comments.smokeQuality}
   );
   public final ConfigBool thickerSmoke = this.b(true, "thickerSmoke", new String[]{CClient.Comments.thickerSmoke});
   public final ConfigGroup cartoonSmoke = this.group(2, "cartoon", new String[]{CClient.Comments.cartoonSmoke});
   public final ConfigBool spawnFasterPuffs = this.b(true, "spawnFasterPuffs", new String[]{CClient.Comments.spawnFasterPuffs});
   public final ConfigBool spawnSteam = this.b(false, "spawnSteam", new String[]{CClient.Comments.spawnSteam});

   public String getName() {
      return "client";
   }

   private static class Comments {
      static String inTicks = "[in Ticks]";
      static String client = "Client-only settings - If you're looking for general settings, look inside your worlds serverconfig folder!";
      static String showExtendedCouplerDebug = "Show extended debug info in coupler goggle overlay";
      static String skipClientDerailing = "Skip clientside train derailing. This prevents stuttering when a train places tracks, but trains will not appear derailed when they crash";
      static String useConductorSpyShader = "Use a scanline shader when spying through a conductor";
      static String trackOverlayOffset = "Vertical offset for track overlays";
      static String useDevCape = "Whether to actually apply the dev cape (ignored for non-devs)";
      static String useDevCape2 = "This setting may require a relog to take effect";
      static String renderNormalCap = "Should the normal create conductor cap be rendered on top of the conductors existing hat?";
      static String animatedFlywheels = "Should flywheels and blocks extending the FlywheelBlock class be animated when apart of trains?";
      static String flywheelSpeedMultiplier = "Speed multiplier for flywheel animations on trains (0.1 = slow, 0.5 = default, 1.0 = fast)";
      static String nvidiaShutdownWatchdog = "Force-exit the game if it hangs on the NVIDIA Linux GL-teardown bug at shutdown (issue #267). Disable if a driver update fixes the hang for you";
      static String universalShadowWrench = "Allow all wrenches to auto-fill `/snr shadow_realm banish` when sneak-used, without requiring the tag ShadowHammer.";
      static String smoke = "Smoke Settings";
      static String oldSmoke = "Old-style Smoke Settings";
      static String smokeLifetime = "Lifetime of smoke particles emitted by contraptions";
      static String smokePercentage = "Smoke emission rate on contraptions";
      static String smokeQuality = "Smoke texture quality";
      static String thickerSmoke = "Thicker smoke (renders 2 extra layers per particle)";
      static String smokeType = "Smoke particle style";
      static String cartoonSmoke = "Cartoon-style Smoke Settings";
      static String spawnFasterPuffs = "Spawn faster-rising small puffs of smoke on an interval";
      static String spawnSteam = "Spawn steam on an interval";
   }
}

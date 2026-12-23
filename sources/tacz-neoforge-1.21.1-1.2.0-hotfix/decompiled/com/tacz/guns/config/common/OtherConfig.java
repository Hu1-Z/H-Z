package com.tacz.guns.config.common;

import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public class OtherConfig {
   public static BooleanValue DEFAULT_PACK_DEBUG;
   public static BooleanValue HIDE_GUN_PACK_COMPATIBILITY_WARNING;
   public static IntValue TARGET_SOUND_DISTANCE;
   public static DoubleValue SERVER_HITBOX_OFFSET;
   public static BooleanValue SERVER_HITBOX_LATENCY_FIX;
   public static DoubleValue SERVER_HITBOX_LATENCY_MAX_SAVE_MS;

   public static void init(Builder builder) {
      builder.push("other");
      builder.comment("Deprecated and ignored: use [gunpack].DefaultPackDebug in <game directory>/tacz/tacz-pre.toml.");
      DEFAULT_PACK_DEBUG = builder.define("DefaultPackDebug", false);
      builder.comment("Hide warnings about gun packs that may need conversion for this Minecraft version.");
      HIDE_GUN_PACK_COMPATIBILITY_WARNING = builder.define("HideGunPackCompatibilityWarning", false);
      builder.comment("The farthest sound distance of the target, including minecarts type");
      TARGET_SOUND_DISTANCE = builder.defineInRange("TargetSoundDistance", 128, 0, Integer.MAX_VALUE);
      serverConfig(builder);
      builder.pop();
   }

   private static void serverConfig(Builder builder) {
      builder.comment("DEV: Server hitbox offset (If the hitbox is ahead, fill in a negative number)");
      SERVER_HITBOX_OFFSET = builder.defineInRange("ServerHitboxOffset", 3.0, -Double.MAX_VALUE, Double.MAX_VALUE);
      builder.comment("Server hitbox latency fix");
      SERVER_HITBOX_LATENCY_FIX = builder.define("ServerHitboxLatencyFix", true);
      builder.comment("The maximum latency (in milliseconds) for the server hitbox latency fix saved");
      SERVER_HITBOX_LATENCY_MAX_SAVE_MS = builder.defineInRange("ServerHitboxLatencyMaxSaveMs", 1000.0, 250.0, Double.MAX_VALUE);
   }
}

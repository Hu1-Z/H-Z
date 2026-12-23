package com.atsuishio.superbwarfare.config.server

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nProjectileConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ProjectileConfig.kt\ncom/atsuishio/superbwarfare/config/server/ProjectileConfig\n+ 2 ServerConfig.kt\ncom/atsuishio/superbwarfare/config/ServerConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,44:1\n8#2:45\n8#2:46\n8#2:47\n8#2:48\n8#2:49\n1#3:50\n*S KotlinDebug\n*F\n+ 1 ProjectileConfig.kt\ncom/atsuishio/superbwarfare/config/server/ProjectileConfig\n*L\n7#1:45\n16#1:46\n23#1:47\n30#1:48\n37#1:49\n*E\n"])
public object ProjectileConfig {
   @JvmField
   @NotNull
   public final val PROJECTILE_DESTROY_BLOCKS: BooleanValue

   @JvmField
   @NotNull
   public final val PROJECTILE_CHUNK_LOADING: BooleanValue

   @JvmField
   @NotNull
   public final val PROJECTILE_MAX_CHUNKS_FORCE_LOADED: ConfigValue<Int>

   @JvmField
   @NotNull
   public final val PROJECTILE_MAX_CHUNKS_LOADED_EACH_TICK: ConfigValue<Int>

   @JvmField
   @NotNull
   public final val PROJECTILE_CHUNK_AGE: ConfigValue<Int>

   @JvmStatic
   fun {
      var `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`: Builder = SERVER_CONFIG_BUILDER
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.push("projectile")
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.comment("Set true to allow projectiles to destroy certain blocks")
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.comment("是否允许子弹破坏方块")
      var var10000: BooleanValue = `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.define("allow_projectile_destroy_blocks", false)
      PROJECTILE_DESTROY_BLOCKS = (var10000 as ConfigValue) as BooleanValue
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245` = SERVER_CONFIG_BUILDER
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.comment("Set true to allow projectiles to load chunks")
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.comment("是否允许投射物加载区块")
      var10000 = `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.define("projectile_chunk_loading", true)
      PROJECTILE_CHUNK_LOADING = (var10000 as ConfigValue) as BooleanValue
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245` = SERVER_CONFIG_BUILDER
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.comment("Maximum chunks force-loaded by projectiles at once. Set to 0 for unlimited.")
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.comment("投射物同时强制加载的最大区块数，设为0表示无限制")
      val var19: ConfigValue = `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.define("max_projectile_chunks_force_loaded", 256)
      PROJECTILE_MAX_CHUNKS_FORCE_LOADED = var19
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245` = SERVER_CONFIG_BUILDER
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.comment("Maximum new chunks loaded per tick for projectiles.")
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.comment("每tick最多为投射物加载的新区块数")
      val var20: ConfigValue = `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.define("max_projectile_chunks_loaded_each_tick", 32)
      PROJECTILE_MAX_CHUNKS_LOADED_EACH_TICK = var20
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245` = SERVER_CONFIG_BUILDER
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.comment("Ticks before a force-loaded projectile chunk expires without entity activity.")
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.comment("投射物强制加载的区块在无实体活动后的存活tick数")
      val var3: ConfigValue = `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.define("projectile_chunk_age", 20)
      `$this$PROJECTILE_CHUNK_AGE_u24lambda_u245`.pop()
      PROJECTILE_CHUNK_AGE = var3
   }
}

package com.atsuishio.superbwarfare.config.server

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import net.neoforged.neoforge.common.ModConfigSpec.IntValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nSyncConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SyncConfig.kt\ncom/atsuishio/superbwarfare/config/server/SyncConfig\n+ 2 ServerConfig.kt\ncom/atsuishio/superbwarfare/config/ServerConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,63:1\n8#2:64\n8#2:65\n8#2:66\n8#2:67\n8#2:68\n8#2:69\n8#2:70\n8#2:71\n1#3:72\n*S KotlinDebug\n*F\n+ 1 SyncConfig.kt\ncom/atsuishio/superbwarfare/config/server/SyncConfig\n*L\n7#1:64\n16#1:65\n23#1:66\n30#1:67\n37#1:68\n44#1:69\n51#1:70\n58#1:71\n*E\n"])
public object SyncConfig {
   @JvmField
   @NotNull
   public final val SYNC_ENTITY_OVER_RANGE: BooleanValue

   @JvmField
   @NotNull
   public final val SYNC_ENTITY_INTERVAL: IntValue

   @JvmField
   @NotNull
   public final val CLIENT_SYNC_EXPIRE_TIME: IntValue

   @JvmField
   @NotNull
   public final val SERVER_SYNC_EXPIRE_TIME: IntValue

   @JvmField
   @NotNull
   public final val SERVER_SYNC_CLEAN_INTERVAL: IntValue

   @JvmField
   @NotNull
   public final val ENABLE_RENDER_SYNCED_ENTITIES: BooleanValue

   @JvmField
   @NotNull
   public final val MAX_RENDER_DISTANCE: IntValue

   @JvmField
   @NotNull
   public final val MIN_RENDER_HEIGHT: IntValue

   @JvmStatic
   fun {
      var `$this$MIN_RENDER_HEIGHT_u24lambda_u248`: Builder = SERVER_CONFIG_BUILDER
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.push("sync")
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("Set true to enable synchronizing client entities with the server")
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("是否允许服务端同步超视距的客户端实体")
      var var10000: BooleanValue = `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.define("sync_entity_over_range", true)
      SYNC_ENTITY_OVER_RANGE = (var10000 as ConfigValue) as BooleanValue
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248` = SERVER_CONFIG_BUILDER
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("The interval for synchronizing client entities with the server (tick)")
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("服务端同步客户端实体的间隔（单位为刻）")
      val var27: IntValue = `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.defineInRange("sync_entity_interval", 1, 1, Integer.MAX_VALUE)
      SYNC_ENTITY_INTERVAL = (var27 as ConfigValue) as IntValue
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248` = SERVER_CONFIG_BUILDER
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("The expire time for synchronized client entities (ms)")
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("同步到客户端的实体的数据失效时间（单位为毫秒）")
      val var28: IntValue = `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.defineInRange("client_sync_expire_time", 1000, 1, Integer.MAX_VALUE)
      CLIENT_SYNC_EXPIRE_TIME = (var28 as ConfigValue) as IntValue
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248` = SERVER_CONFIG_BUILDER
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("The expire time for synchronized server entities (ms)")
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("需要同步的服务端实体的数据失效时间（单位为毫秒）")
      val var29: IntValue = `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.defineInRange("server_sync_expire_time", 10000, 1, Integer.MAX_VALUE)
      SERVER_SYNC_EXPIRE_TIME = (var29 as ConfigValue) as IntValue
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248` = SERVER_CONFIG_BUILDER
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("The interval for cleaning synchronized server entities (ms)")
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("清理需要同步的服务端的实体数据的间隔（单位为毫秒）")
      val var30: IntValue = `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.defineInRange("server_sync_clean_interval", 200, 1, Integer.MAX_VALUE)
      SERVER_SYNC_CLEAN_INTERVAL = (var30 as ConfigValue) as IntValue
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248` = SERVER_CONFIG_BUILDER
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("Set true to allow rendering synchronized entities")
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("是否允许渲染超视距同步实体")
      var10000 = `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.define("enable_render_synced_entities", false)
      ENABLE_RENDER_SYNCED_ENTITIES = (var10000 as ConfigValue) as BooleanValue
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248` = SERVER_CONFIG_BUILDER
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("The maximum distance for rendering synchronized entities")
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("允许渲染超视距同步实体的最大距离")
      val var32: IntValue = `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.defineInRange("max_render_distance", 2048, 1, Integer.MAX_VALUE)
      MAX_RENDER_DISTANCE = (var32 as ConfigValue) as IntValue
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248` = SERVER_CONFIG_BUILDER
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("The minimum height for rendering synchronized entities")
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.comment("允许渲染超视距同步实体的最小高度")
      val var3: IntValue = `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.defineInRange("min_render_height", 256, 1, Integer.MAX_VALUE)
      `$this$MIN_RENDER_HEIGHT_u24lambda_u248`.pop()
      MIN_RENDER_HEIGHT = (var3 as ConfigValue) as IntValue
   }
}

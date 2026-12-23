package com.atsuishio.superbwarfare.config.client

import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.neoforge.common.ModConfigSpec.Builder
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nEnvironmentChecksumConfig.kt\nKotlin\n*S Kotlin\n*F\n+ 1 EnvironmentChecksumConfig.kt\ncom/atsuishio/superbwarfare/config/client/EnvironmentChecksumConfig\n+ 2 ClientConfig.kt\ncom/atsuishio/superbwarfare/config/ClientConfigKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,17:1\n8#2:18\n1#3:19\n*S KotlinDebug\n*F\n+ 1 EnvironmentChecksumConfig.kt\ncom/atsuishio/superbwarfare/config/client/EnvironmentChecksumConfig\n*L\n8#1:18\n*E\n"])
public object EnvironmentChecksumConfig {
   @JvmField
   @NotNull
   public final val ENVIRONMENT_CHECKSUM: ConfigValue<String>

   @JvmStatic
   fun {
      val `$this$ENVIRONMENT_CHECKSUM_u24lambda_u241`: Builder = CLIENT_CONFIG_BUILDER
      `$this$ENVIRONMENT_CHECKSUM_u24lambda_u241`.push("checksum")
      `$this$ENVIRONMENT_CHECKSUM_u24lambda_u241`.comment("System environment checksum, do not edit")
      `$this$ENVIRONMENT_CHECKSUM_u24lambda_u241`.comment("校验码，别动")
      val var3: ConfigValue = `$this$ENVIRONMENT_CHECKSUM_u24lambda_u241`.define("environment_checksum", "")
      `$this$ENVIRONMENT_CHECKSUM_u24lambda_u241`.pop()
      ENVIRONMENT_CHECKSUM = var3
   }
}

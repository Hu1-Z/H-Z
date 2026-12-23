package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.capability.living.PhosphorusFireCapability
import com.atsuishio.superbwarfare.capability.player.PlayerVariable
import java.util.function.Supplier
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.NeoForgeRegistries
import org.jetbrains.annotations.NotNull

public object ModAttachments {
   public final val ATTACHMENT_TYPES: DeferredRegister<AttachmentType<*>>

   @JvmField
   @NotNull
   public final val PLAYER_VARIABLE: Supplier<AttachmentType<PlayerVariable>>

   @JvmField
   @NotNull
   public final val PHOSPHORUS_FIRE: Supplier<AttachmentType<PhosphorusFireCapability>>

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "superbwarfare")
      ATTACHMENT_TYPES = var10000
      val var0: DeferredHolder = ATTACHMENT_TYPES.register("player_variable", { 
         AttachmentType.serializable(com/atsuishio/superbwarfare/init/ModAttachments##Lambda_0_38()).build()
      })
      PLAYER_VARIABLE = var0 as Supplier<AttachmentType<PlayerVariable>>
      val var1: DeferredHolder = ATTACHMENT_TYPES.register("phosphorus_fire", { 
         AttachmentType.serializable(com/atsuishio/superbwarfare/init/ModAttachments##Lambda_1_38()).build()
      })
      PHOSPHORUS_FIRE = var1 as Supplier<AttachmentType<PhosphorusFireCapability>>
   }
}

package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.command.LowerCamelCaseEnumArgument
import net.minecraft.commands.synchronization.ArgumentTypeInfo
import net.minecraft.commands.synchronization.ArgumentTypeInfos
import net.minecraft.core.registries.Registries
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister

public object ModCommandArguments {
   @JvmStatic
   public final val COMMAND_ARGUMENT_TYPES: DeferredRegister<ArgumentTypeInfo<*, *>>

   @JvmStatic
   public final val LOWER_CAMEL_CASE_ENUM: DeferredHolder<ArgumentTypeInfo<*, *>, *>

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, "superbwarfare")
      COMMAND_ARGUMENT_TYPES = var10000
      val var0: DeferredHolder = COMMAND_ARGUMENT_TYPES.register("lower_camel_case_enum", { 
         ArgumentTypeInfos.registerByClass(LowerCamelCaseEnumArgument.class, LowerCamelCaseEnumArgument.Info()) as LowerCamelCaseEnumArgument.Info
      })
      LOWER_CAMEL_CASE_ENUM = var0
   }
}

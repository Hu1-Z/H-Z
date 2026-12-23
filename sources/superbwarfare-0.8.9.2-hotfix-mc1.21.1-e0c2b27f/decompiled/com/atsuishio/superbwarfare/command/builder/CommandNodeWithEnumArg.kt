package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import kotlin.reflect.KClass
import net.minecraft.commands.CommandSourceStack

public class CommandNodeWithEnumArg<T extends java.lang.Enum<T>>(builder: ArgumentBuilder<CommandSourceStack, *>, argName: String, type: KClass<Any>) : CommandNodeWithArg(
      builder, argName
   ) {
   public final val type: KClass<Any>

   init {
      this.type = type
   }

   public final val enumArg: Any
      public final get() {
         val var10000: Any = `$this$enumArg`.getArgument(this.getName(), JvmClassMappingKt.getJavaClass(this.type))
         return (T)var10000
      }


   public open fun CommandContext<CommandSourceStack>.getArg(ctx: CommandNodeWithArg<Any>): Any {
      val var10000: Any = `$this$getArg`.getArgument(ctx.getName(), JvmClassMappingKt.getJavaClass(this.type))
      return (T)var10000
   }
}

package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component

@SourceDebugExtension(["SMAP\nCommandBuilder.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CommandBuilder.kt\ncom/atsuishio/superbwarfare/command/builder/CommandNode\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,79:1\n1563#2:80\n1634#2,3:81\n1869#2,2:84\n1#3:86\n*S KotlinDebug\n*F\n+ 1 CommandBuilder.kt\ncom/atsuishio/superbwarfare/command/builder/CommandNode\n*L\n51#1:80\n51#1:81,3\n51#1:84,2\n*E\n"])
public open class CommandNode(argumentBuilder: ArgumentBuilder<CommandSourceStack, *>, name: String = "default") {
   public final val argumentBuilder: ArgumentBuilder<CommandSourceStack, *>
   public final val name: String
   public final val cmd: MutableList<CommandNode>

   init {
      this.argumentBuilder = argumentBuilder
      this.name = name
      this.cmd = ArrayList<>()
   }

   public fun execute(executor: (CommandContext<CommandSourceStack>) -> Int) {
      this.argumentBuilder.executes({ ctx: CommandContext ->
         var var2: Int
         try {
            var2 = (`$executor`(ctx) as java.lang.Number).intValue()
         } catch (var4: EarlyCommandReturn) {
            var2 = var4.result
         }

         var2
      })
   }

   public fun requires(executor: (CommandSourceStack) -> Boolean) {
      this.argumentBuilder.requires({ p0: CommandSourceStack ->
         `$tmp0`(p0)
      })
   }

   public fun requirePermission(level: Int) {
      this.requires({ $this$requires: CommandSourceStack ->
         `$this$requires`.hasPermission(`$level`)
      })
   }

   public inline operator fun String.invoke(builder: (CommandNode) -> Unit) {
      val var4: java.util.Collection = this.cmd
      val var10002: LiteralArgumentBuilder = Commands.literal(`$this$invoke`)
      val var5: CommandNode = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${this.name}.$`$this$invoke`")
      builder(var5)
      var4.add(var5)
   }

   public fun add(argument: ArgumentBuilder<CommandSourceStack, *>) {
      this.cmd.add(CommandNode(argument, "${this.name}.${this.cmd.size()}"))
   }

   public inline fun <A> arg(argName: String = "${this.name}.arg", type: ArgumentType<A>, builder: (CommandNode) -> Unit) {
      val var5: java.util.Collection = this.cmd
      val var10002: RequiredArgumentBuilder = Commands.argument(argName, type)
      val var6: CommandNode = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, argName)
      builder(var6)
      var5.add(var6)
   }

   public fun build(): ArgumentBuilder<CommandSourceStack, *> {
      val `$this$build_u24lambda_u245`: CommandNode = this
      val `$this$mapTo$iv$iv`: java.lang.Iterable = this.cmd
      val `element$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.cmd, 10))

      for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
         `element$iv`.add((`item$iv$iv` as CommandNode).build())
      }

      for (var16 in `element$iv` as java.util.List) {
         `$this$build_u24lambda_u245`.argumentBuilder.then(var16 as ArgumentBuilder)
      }

      return `$this$build_u24lambda_u245`.argumentBuilder
   }

   public fun CommandContext<CommandSourceStack>.success(result: Int = 0, allowLogging: Boolean = true, msg: (() -> Component)? = null): Nothing {
      if (msg != null) {
         (`$this$success`.getSource() as CommandSourceStack).sendSuccess({ 
            `$tmp0`() as Component
         }, allowLogging)
      }

      throw EarlyCommandReturn(result)
   }

   public fun CommandContext<CommandSourceStack>.fail(result: Int = 0, msg: (() -> Component)? = null): Nothing {
      if (msg != null) {
         (`$this$fail`.getSource() as CommandSourceStack).sendFailure(msg() as Component)
      }

      throw EarlyCommandReturn(result)
   }
}

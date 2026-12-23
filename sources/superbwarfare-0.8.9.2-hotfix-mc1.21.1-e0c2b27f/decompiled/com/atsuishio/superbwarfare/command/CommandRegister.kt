package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.command.builder.CommandBuilderKt
import com.atsuishio.superbwarfare.command.builder.CommandNode
import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.commands.Commands
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.RegisterCommandsEvent

@EventBusSubscriber(modid = "superbwarfare")
public object CommandRegister {
   @SubscribeEvent
   public fun registerCommand(event: RegisterCommandsEvent) {
      val command: ArgumentBuilder = CommandBuilderKt.buildCommand("sbw", { $this$buildCommand: CommandNode ->
         `$this$buildCommand`.add(AMMO_COMMAND)
         `$this$buildCommand`.add(CONFIG_COMMAND)
         `$this$buildCommand`.add(TDM_COMMAND)
         `$this$buildCommand`.add(RIDE_COMMAND)
         `$this$buildCommand`.add(DISMOUNT_COMMAND)
         `$this$buildCommand`.add(SKIN_COMMAND)
         `$this$buildCommand`.add(LOITER_COMMAND)
         Unit.INSTANCE
      })
      val var10000: CommandDispatcher = event.getDispatcher()
      event.getDispatcher()
         .register(
            Commands.literal("superbwarfare").redirect(var10000.register(command as LiteralArgumentBuilder) as com.mojang.brigadier.tree.CommandNode) as LiteralArgumentBuilder
         )
      }
}

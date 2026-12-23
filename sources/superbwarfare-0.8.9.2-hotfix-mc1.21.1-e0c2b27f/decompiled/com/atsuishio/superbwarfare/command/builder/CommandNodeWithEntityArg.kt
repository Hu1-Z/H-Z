package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.world.entity.Entity

public class CommandNodeWithEntityArg(builder: ArgumentBuilder<CommandSourceStack, *>, argName: String) : CommandNodeWithArg(builder, argName) {
   public final val entity: Entity
      public final get() {
         return this.getArg(`$this$entity`, this as CommandNodeWithArg<Entity>)
      }


   public open fun CommandContext<CommandSourceStack>.getArg(ctx: CommandNodeWithArg<Entity>): Entity {
      val var10000: Entity = EntityArgument.getEntity(`$this$getArg`, ctx.getName())
      return var10000
   }
}

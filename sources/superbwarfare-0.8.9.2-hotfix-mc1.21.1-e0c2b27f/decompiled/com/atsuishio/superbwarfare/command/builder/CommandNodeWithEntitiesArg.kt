package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.world.entity.Entity

public class CommandNodeWithEntitiesArg(builder: ArgumentBuilder<CommandSourceStack, *>, argName: String) : CommandNodeWithArg(builder, argName) {
   public final val entities: Collection<Entity>
      public final get() {
         return this.getArg(`$this$entities`, this as CommandNodeWithArg<java.util.Collection<Entity>>)
      }


   public open fun CommandContext<CommandSourceStack>.getArg(ctx: CommandNodeWithArg<Collection<Entity>>): Collection<Entity> {
      val var10000: java.util.Collection = EntityArgument.getEntities(`$this$getArg`, ctx.getName())
      return var10000
   }
}

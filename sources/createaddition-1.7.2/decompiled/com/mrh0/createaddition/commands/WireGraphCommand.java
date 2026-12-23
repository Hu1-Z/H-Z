package com.mrh0.createaddition.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mrh0.createaddition.energy.network.WireGraph;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class WireGraphCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("cca_wires")
                     .requires(source -> source.hasPermission(2)))
                  .then(action("stats", (source, graph) -> {
                     source.sendSuccess(graph::describe, false);
                     return 1;
                  })))
               .then(action("verify", (source, graph) -> {
                  int count = graph.verifyAll();
                  source.sendSuccess(() -> Component.literal("Checking " + count + " wire nodes against the world"), true);
                  return count;
               })))
            .then(action("rebuild", (source, graph) -> {
               graph.rebuild();
               source.sendSuccess(() -> Component.literal("Rebuilt the wire graph"), true);
               return 1;
            }))
      );
   }

   private static LiteralArgumentBuilder<CommandSourceStack> action(String name, WireGraphCommand.Action action) {
      return (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal(name).executes(context -> {
         CommandSourceStack source = (CommandSourceStack)context.getSource();
         WireGraph graph = WireGraph.get(source.getLevel());
         if (graph == null) {
            source.sendFailure(Component.literal("This dimension has no wire graph"));
            return 0;
         } else {
            return action.run(source, graph);
         }
      });
   }

   private interface Action {
      int run(CommandSourceStack var1, WireGraph var2);
   }
}

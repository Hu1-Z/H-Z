package com.railwayteam.railways.registry;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.railwayteam.railways.multiloader.ClientCommands;
import com.railwayteam.railways.registry.commands.ClearCapCacheCommand;
import com.railwayteam.railways.registry.commands.ClearCasingCacheCommand;
import com.railwayteam.railways.registry.commands.IdentifyTrainCommand;
import com.railwayteam.railways.registry.commands.ReloadDevCapesCommand;
import java.util.Collections;
import net.minecraft.commands.SharedSuggestionProvider;

public class CRCommandsClient {
   public static void register(CommandDispatcher<SharedSuggestionProvider> dispatcher) {
      LiteralCommandNode<SharedSuggestionProvider> railwaysRoot = dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommands.literal(
                           "railways_client"
                        )
                        .requires(cs -> cs.hasPermission(0)))
                     .then(ClearCasingCacheCommand.register()))
                  .then(ClearCapCacheCommand.register()))
               .then(ReloadDevCapesCommand.register()))
            .then(IdentifyTrainCommand.register())
      );
      CommandNode<SharedSuggestionProvider> snrc = dispatcher.findNode(Collections.singleton("snrc"));
      if (snrc == null) {
         dispatcher.getRoot().addChild(buildRedirect("snrc", railwaysRoot));
      }
   }

   public static <T> LiteralCommandNode<T> buildRedirect(String alias, LiteralCommandNode<T> destination) {
      LiteralArgumentBuilder<T> builder = (LiteralArgumentBuilder<T>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)LiteralArgumentBuilder.literal(alias)
               .requires(destination.getRequirement()))
            .forward(destination.getRedirect(), destination.getRedirectModifier(), destination.isFork()))
         .executes(destination.getCommand());

      for (CommandNode<T> child : destination.getChildren()) {
         builder.then(child);
      }

      return builder.build();
   }
}

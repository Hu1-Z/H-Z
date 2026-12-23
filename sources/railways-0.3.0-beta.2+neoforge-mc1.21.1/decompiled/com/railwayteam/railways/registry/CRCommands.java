package com.railwayteam.railways.registry;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.railwayteam.railways.registry.commands.ConductorDemoCommand;
import com.railwayteam.railways.registry.commands.CountPaintCommand;
import com.railwayteam.railways.registry.commands.FillPaintCommand;
import com.railwayteam.railways.registry.commands.PalettesDemoCommand;
import com.railwayteam.railways.registry.commands.ReloadCasingCollisionCommand;
import com.railwayteam.railways.registry.commands.ReloadCreativeTabsCommand;
import com.railwayteam.railways.registry.commands.ShadowRealmCommand;
import com.railwayteam.railways.registry.commands.SplitTrainCommand;
import com.railwayteam.railways.registry.commands.TrackDemoCommand;
import com.railwayteam.railways.util.Utils;
import java.util.Collections;
import net.createmod.catnip.command.CatnipCommands;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class CRCommands {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
      LiteralArgumentBuilder<CommandSourceStack> railwaysCommand = (LiteralArgumentBuilder<CommandSourceStack>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                        "railways"
                     )
                     .requires(cs -> cs.hasPermission(0)))
                  .then(SplitTrainCommand.register()))
               .then(ShadowRealmCommand.register()))
            .then(FillPaintCommand.register(context)))
         .then(CountPaintCommand.register(context));
      if (Utils.isDevEnv()) {
         railwaysCommand = (LiteralArgumentBuilder<CommandSourceStack>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)railwaysCommand.then(
                        TrackDemoCommand.register()
                     ))
                     .then(ConductorDemoCommand.register()))
                  .then(ReloadCasingCollisionCommand.register()))
               .then(ReloadCreativeTabsCommand.register()))
            .then(PalettesDemoCommand.register());
      }

      LiteralCommandNode<CommandSourceStack> railwaysRoot = dispatcher.register(railwaysCommand);
      CommandNode<CommandSourceStack> snr = dispatcher.findNode(Collections.singleton("snr"));
      if (snr == null) {
         CatnipCommands.createOrAddToShortcut(dispatcher, "snr", railwaysRoot);
      }
   }
}

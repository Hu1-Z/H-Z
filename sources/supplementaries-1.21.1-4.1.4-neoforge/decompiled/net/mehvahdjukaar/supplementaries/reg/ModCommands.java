package net.mehvahdjukaar.supplementaries.reg;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.supplementaries.common.commands.AddCageMobCommand;
import net.mehvahdjukaar.supplementaries.common.commands.ChangeGlobeSeedCommand;
import net.mehvahdjukaar.supplementaries.common.commands.OpenConfiguredCommand;
import net.mehvahdjukaar.supplementaries.common.commands.RecordSongCommand;
import net.mehvahdjukaar.supplementaries.common.commands.ReloadConfigsCommand;
import net.mehvahdjukaar.supplementaries.common.commands.ResetGlobeSeedCommand;
import net.mehvahdjukaar.supplementaries.common.commands.StructureMapCommand;
import net.mehvahdjukaar.supplementaries.reg.platform.ModCommandsImpl;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.Commands.CommandSelection;

public class ModCommands {
   public static void init() {
      RegHelper.addCommandRegistration(ModCommands::register);
      registerArguments();
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context, CommandSelection selection) {
      LiteralCommandNode<CommandSourceStack> node = dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                           "supplementaries"
                        )
                        .then(
                           ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("globe").requires(p -> p.hasPermission(2)))
                                 .then(ChangeGlobeSeedCommand.register(context)))
                              .then(ResetGlobeSeedCommand.register(context))
                        ))
                     .then(
                        ((LiteralArgumentBuilder)Commands.literal("configs").then(OpenConfiguredCommand.register(context)))
                           .then(ReloadConfigsCommand.register(context))
                     ))
                  .then(AddCageMobCommand.register(context)))
               .then(RecordSongCommand.register(context)))
            .then(StructureMapCommand.register(context))
      );
      dispatcher.register((LiteralArgumentBuilder)Commands.literal("supp").redirect(node));
   }

   public static void registerArguments() {
      ModCommandsImpl.registerArguments();
   }
}

package com.github.rinorsi.cadeditor.common;

import com.github.rinorsi.cadeditor.common.logic.ServerEditorCommandLogic;
import com.github.rinorsi.cadeditor.common.network.EditorCommandPacket;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ServerCommandHandler {
   private static final Logger LOGGER = LogManager.getLogger();

   public static void registerCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
      LOGGER.debug("Registering /cade command (with /ibe alias)");
      LiteralArgumentBuilder<CommandSourceStack> command = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("cade")
         .executes(
            createCommand(
               p -> ServerEditorCommandLogic.commandOpenEditor(
                  p, ServerCommandHandler.EditorTargetArgument.DEFAULT, ServerCommandHandler.EditorTypeArgument.DEFAULT
               )
            )
         );

      for (ServerCommandHandler.EditorTypeArgument typeArg : ServerCommandHandler.EditorTypeArgument.values()) {
         LiteralArgumentBuilder<CommandSourceStack> subCommand = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal(typeArg.literal)
            .executes(createCommand(p -> ServerEditorCommandLogic.commandOpenEditor(p, ServerCommandHandler.EditorTargetArgument.DEFAULT, typeArg.type)));

         for (ServerCommandHandler.EditorTargetArgument targetArg : ServerCommandHandler.EditorTargetArgument.values()) {
            subCommand.then(
               Commands.literal(targetArg.literal).executes(createCommand(p -> ServerEditorCommandLogic.commandOpenEditor(p, targetArg.target, typeArg.type)))
            );
         }

         command.then(subCommand);
      }

      for (ServerCommandHandler.EditorTargetArgument targetArg : ServerCommandHandler.EditorTargetArgument.values()) {
         LiteralArgumentBuilder<CommandSourceStack> subCommand = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal(targetArg.literal)
            .executes(createCommand(p -> ServerEditorCommandLogic.commandOpenEditor(p, targetArg.target, ServerCommandHandler.EditorTypeArgument.DEFAULT)));

         for (ServerCommandHandler.EditorTypeArgument typeArg : ServerCommandHandler.EditorTypeArgument.values()) {
            subCommand.then(
               Commands.literal(typeArg.literal).executes(createCommand(p -> ServerEditorCommandLogic.commandOpenEditor(p, targetArg.target, typeArg.type)))
            );
         }

         command.then(subCommand);
      }

      command.requires(source -> source.hasPermission(CommonConfiguration.INSTANCE.getPermissionLevel()));
      LiteralCommandNode<CommandSourceStack> commandNode = dispatcher.register(command);
      dispatcher.register((LiteralArgumentBuilder)Commands.literal("ibe").redirect(commandNode));
   }

   private static Command<CommandSourceStack> createCommand(Function<ServerPlayer, Integer> command) {
      return ctx -> command.apply(((CommandSourceStack)ctx.getSource()).getPlayerOrException());
   }

   private enum EditorTargetArgument {
      ITEM("item", EditorCommandPacket.Target.ITEM),
      BLOCK("block", EditorCommandPacket.Target.BLOCK),
      ENTITY("entity", EditorCommandPacket.Target.ENTITY),
      SELF("self", EditorCommandPacket.Target.SELF);

      private static final EditorCommandPacket.Target DEFAULT = EditorCommandPacket.Target.WORLD;
      private final String literal;
      private final EditorCommandPacket.Target target;

      EditorTargetArgument(String literal, EditorCommandPacket.Target target) {
         this.literal = literal;
         this.target = target;
      }
   }

   private enum EditorTypeArgument {
      NBT("nbt", EditorType.NBT),
      SNBT("snbt", EditorType.SNBT);

      private static final EditorType DEFAULT = EditorType.STANDARD;
      private final String literal;
      private final EditorType type;

      EditorTypeArgument(String literal, EditorType type) {
         this.literal = literal;
         this.type = type;
      }
   }
}

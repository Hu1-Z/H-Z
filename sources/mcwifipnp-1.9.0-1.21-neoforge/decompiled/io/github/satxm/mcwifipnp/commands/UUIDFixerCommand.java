package io.github.satxm.mcwifipnp.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.github.satxm.mcwifipnp.Config;
import io.github.satxm.mcwifipnp.UUIDFixer;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;

public class UUIDFixerCommand {
   private static final Component POLICY_ONLINE = Component.translatable("mcwifipnp.commands.uuidfixer.policy.online");
   private static final Component POLICY_OFFLINE = Component.translatable("mcwifipnp.commands.uuidfixer.policy.offline");
   private static final Component POLICY_INVALID = Component.translatable("mcwifipnp.commands.uuidfixer.policy.invalid");

   private static Component policyToComponent(String policy) {
      if (UUIDFixer.PolicyHolder.isUUID(policy)) {
         return Component.literal(policy);
      } else if (UUIDFixer.PolicyHolder.isOfflinePolicy(policy)) {
         return POLICY_OFFLINE;
      } else {
         return UUIDFixer.PolicyHolder.isOnlinePolicy(policy) ? POLICY_ONLINE : POLICY_INVALID;
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
      LiteralArgumentBuilder<CommandSourceStack> cmdBuilder = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("uuidfixer")
         .requires(cmdStack -> cmdStack.hasPermission(3));
      cmdBuilder = (LiteralArgumentBuilder<CommandSourceStack>)cmdBuilder.then(
         Commands.literal("list").executes(commandContext -> showList((CommandSourceStack)commandContext.getSource()))
      );
      RequiredArgumentBuilder<CommandSourceStack, String> anyKnownPlayerNameArg = Commands.argument("playerName", StringArgumentType.string())
         .suggests((commandContext, suggestionsBuilder) -> {
            MinecraftServer server = ((CommandSourceStack)commandContext.getSource()).getServer();
            Set<String> players = server.getPlayerList().getPlayers().stream().map(player -> player.getGameProfile().getName()).collect(Collectors.toSet());
            Set<String> hints = new LinkedHashSet<>();
            UUIDFixer.PolicyHolder policyHolder = new UUIDFixer.PolicyHolder();
            policyHolder.getUsers().stream().filter(playerName -> !players.contains(playerName)).forEach(hints::add);
            hints.addAll(players);
            return SharedSuggestionProvider.suggest(hints, suggestionsBuilder);
         });
      RequiredArgumentBuilder<CommandSourceStack, String> modeArg = Commands.argument("mode", StringArgumentType.string())
         .suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(List.of("online", "offline", "<UUID>"), suggestionsBuilder));
      cmdBuilder = (LiteralArgumentBuilder<CommandSourceStack>)cmdBuilder.then(
         Commands.literal("force")
            .then(
               modeArg.then(
                  anyKnownPlayerNameArg.executes(
                     commandContext -> setPolicy(
                        (CommandSourceStack)commandContext.getSource(),
                        StringArgumentType.getString(commandContext, "playerName"),
                        StringArgumentType.getString(commandContext, "mode")
                     )
                  )
               )
            )
      );
      cmdBuilder = (LiteralArgumentBuilder<CommandSourceStack>)cmdBuilder.then(
         ((LiteralArgumentBuilder)Commands.literal("default-online")
               .then(
                  Commands.argument("mode", BoolArgumentType.bool())
                     .executes(
                        commandContext -> setDefaultPolicy((CommandSourceStack)commandContext.getSource(), BoolArgumentType.getBool(commandContext, "mode"))
                     )
               ))
            .executes(commandContext -> showDefaultPolicy((CommandSourceStack)commandContext.getSource()))
      );
      RequiredArgumentBuilder<CommandSourceStack, String> playerNameArg = Commands.argument("playerName", StringArgumentType.string())
         .suggests((commandContext, suggestionsBuilder) -> {
            UUIDFixer.PolicyHolder policyHolder = new UUIDFixer.PolicyHolder();
            return SharedSuggestionProvider.suggest(policyHolder.getUsers(), suggestionsBuilder);
         });
      cmdBuilder = (LiteralArgumentBuilder<CommandSourceStack>)cmdBuilder.then(
         Commands.literal("remove")
            .then(
               playerNameArg.executes(
                  commandContext -> removePolicy((CommandSourceStack)commandContext.getSource(), StringArgumentType.getString(commandContext, "playerName"))
               )
            )
      );
      cmdBuilder = (LiteralArgumentBuilder<CommandSourceStack>)cmdBuilder.then(
         Commands.literal("test")
            .then(
               anyKnownPlayerNameArg.executes(
                  commandContext -> testPolicy((CommandSourceStack)commandContext.getSource(), StringArgumentType.getString(commandContext, "playerName"))
               )
            )
      );
      cmdBuilder = (LiteralArgumentBuilder<CommandSourceStack>)cmdBuilder.then(
         ((LiteralArgumentBuilder)Commands.literal("enabled")
               .then(
                  Commands.argument("enabled", BoolArgumentType.bool())
                     .executes(
                        commandContext -> setEnabled((CommandSourceStack)commandContext.getSource(), BoolArgumentType.getBool(commandContext, "enabled"))
                     )
               ))
            .executes(commandContext -> showEnabled((CommandSourceStack)commandContext.getSource()))
      );
      commandDispatcher.register(cmdBuilder);
   }

   private static int setEnabled(CommandSourceStack commandSourceStack, boolean enabled) {
      MinecraftServer server = commandSourceStack.getServer();
      Config cfg = Config.readFromPublishedServer(server);
      cfg.enableUUIDFixer = enabled;
      cfg.saveAndApply(server);
      return showEnabled(commandSourceStack);
   }

   private static int showEnabled(CommandSourceStack commandSourceStack) {
      MinecraftServer server = commandSourceStack.getServer();
      Config cfg = Config.readFromPublishedServer(server);
      Component status = Component.translatable("mcwifipnp.commands.uuidfixer.name")
         .append(": ")
         .append(cfg.enableUUIDFixer ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
      commandSourceStack.sendSuccess(() -> status, false);
      return 1;
   }

   private static int setPolicy(CommandSourceStack commandSourceStack, String playerName, String policy) throws CommandSyntaxException {
      UUIDFixer.PolicyHolder policyHolder = new UUIDFixer.PolicyHolder();
      if (!UUIDFixer.PolicyHolder.isValidPolicy(policy)) {
         throw new SimpleCommandExceptionType(Component.translatable("mcwifipnp.commands.uuidfixer.set.bad-policy", new Object[]{policy})).create();
      }

      policyHolder.set(playerName, policy);
      if (UUIDFixer.PolicyHolder.isUUID(policy)) {
         commandSourceStack.sendSuccess(() -> Component.translatable("mcwifipnp.commands.uuidfixer.set.override", new Object[]{playerName, policy}), true);
      } else {
         commandSourceStack.sendSuccess(
            () -> Component.translatable("mcwifipnp.commands.uuidfixer.set.success", new Object[]{playerName, policyToComponent(policy)}), true
         );
      }

      policyHolder.save();
      return 1;
   }

   private static int removePolicy(CommandSourceStack commandSourceStack, String playerName) throws CommandSyntaxException {
      UUIDFixer.PolicyHolder policyHolder = new UUIDFixer.PolicyHolder();
      if (policyHolder.getOrNull(playerName) == null) {
         throw new SimpleCommandExceptionType(Component.translatable("mcwifipnp.commands.uuidfixer.policy.not-exist", new Object[]{playerName})).create();
      }

      policyHolder.remove(playerName);
      commandSourceStack.sendSuccess(() -> Component.translatable("mcwifipnp.commands.uuidfixer.remove.success", new Object[]{playerName}), true);
      policyHolder.save();
      commandSourceStack.getServer().kickUnlistedPlayers(commandSourceStack);
      return 1;
   }

   private static int setDefaultPolicy(CommandSourceStack commandSourceStack, boolean defaultIsOnline) {
      UUIDFixer.PolicyHolder policyHolder = new UUIDFixer.PolicyHolder();
      policyHolder.setDefaultPolicy(defaultIsOnline);
      policyHolder.save();
      commandSourceStack.sendSuccess(
         () -> Component.translatable("mcwifipnp.commands.uuidfixer.default.set", new Object[]{defaultIsOnline ? POLICY_ONLINE : POLICY_OFFLINE}), false
      );
      return 1;
   }

   private static Supplier<Component> showDefaultPolicy(UUIDFixer.PolicyHolder policyHolder) {
      boolean defaultIsOnline = policyHolder.isOnlineByDefault();
      return () -> Component.translatable("mcwifipnp.commands.uuidfixer.default.show", new Object[]{defaultIsOnline ? POLICY_ONLINE : POLICY_OFFLINE});
   }

   private static int showDefaultPolicy(CommandSourceStack commandSourceStack) {
      UUIDFixer.PolicyHolder policyHolder = new UUIDFixer.PolicyHolder();
      commandSourceStack.sendSuccess(showDefaultPolicy(policyHolder), false);
      return 1;
   }

   private static Component showPolicy(UUIDFixer.PolicyHolder policyHolder, String playerName, boolean simulate) {
      MutableComponent policyStr = Component.empty();
      policyStr.append(playerName + ": ");
      String policy = policyHolder.getOrNull(playerName);
      if (simulate && policy == null) {
         policyStr.append(policyHolder.isOnlineByDefault() ? POLICY_ONLINE : POLICY_OFFLINE);
      } else {
         policyStr.append(policyToComponent(policy));
      }

      return policyStr;
   }

   private static int showList(CommandSourceStack commandSourceStack) {
      UUIDFixer.PolicyHolder policyHolder = new UUIDFixer.PolicyHolder();
      int count = policyHolder.count();
      MutableComponent list = (MutableComponent)showDefaultPolicy(policyHolder).get();
      if (count == 0) {
         list.append("\n");
         list.append(Component.translatable("mcwifipnp.commands.uuidfixer.none"));
      } else {
         list.append("\n");
         list.append(Component.translatable("mcwifipnp.commands.uuidfixer.list", new Object[]{policyHolder.count()}));

         for (String playerName : policyHolder.getUsers()) {
            list.append("\n");
            list.append(showPolicy(policyHolder, playerName, false));
         }
      }

      commandSourceStack.sendSuccess(() -> list, false);
      return count;
   }

   private static int testPolicy(CommandSourceStack commandSourceStack, String playerName) {
      UUIDFixer.PolicyHolder policyHolder = new UUIDFixer.PolicyHolder();
      Component component = showPolicy(policyHolder, playerName, true);
      commandSourceStack.sendSuccess(() -> component, false);
      return 1;
   }
}

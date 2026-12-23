package net.lionarius.skinrestorer.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import it.unimi.dsi.fastutil.Pair;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.config.CommandConfig;
import net.lionarius.skinrestorer.skin.SkinService;
import net.lionarius.skinrestorer.skin.SkinStorage;
import net.lionarius.skinrestorer.skin.SkinTarget;
import net.lionarius.skinrestorer.skin.SkinValue;
import net.lionarius.skinrestorer.skin.SkinVariant;
import net.lionarius.skinrestorer.skin.provider.SkinProvider;
import net.lionarius.skinrestorer.skin.provider.SkinProviderContext;
import net.lionarius.skinrestorer.skin.provider.SkinProviderParameterType;
import net.lionarius.skinrestorer.skin.provider.builtin.MojangSkinProvider;
import net.lionarius.skinrestorer.translation.Translation;
import net.lionarius.skinrestorer.util.PlayerUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.StringUtil;

public final class SkinCommand {
   private SkinCommand() {
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      LiteralArgumentBuilder<CommandSourceStack> base = (LiteralArgumentBuilder<CommandSourceStack>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                     "skin"
                  )
                  .requires(src -> canUseSkinCommand(src) || canUseConfigCommand(src)))
               .then(buildSetSubcommand("clear", SkinValue.EMPTY::toProviderContext).requires(SkinCommand::canUseSkinCommand)))
            .then(
               withTargets(
                  (LiteralArgumentBuilder & ArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("reset").requires(SkinCommand::canUseSkinCommand))
                     .executes(context -> resetSubcommand((CommandSourceStack)context.getSource())),
                  (context, targets) -> resetSubcommand((CommandSourceStack)context.getSource(), targets, true)
               )
            ))
         .then(
            ((LiteralArgumentBuilder)Commands.literal("refresh").requires(SkinCommand::canUseSkinCommand))
               .executes(context -> refreshSubcommand((CommandSourceStack)context.getSource()))
         );
      LiteralArgumentBuilder<CommandSourceStack> set = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("set")
         .requires(SkinCommand::canUseSkinCommand);
      Collection<Pair<String, SkinProvider>> providers = SkinRestorer.getProvidersRegistry().getPublicProviders();

      for (Pair<String, SkinProvider> entry : providers) {
         set.then(buildSetSubcommand((String)entry.first(), (SkinProvider)entry.second()));
      }

      if (!providers.isEmpty()) {
         base.then(set);
      }

      base.then(
         ((LiteralArgumentBuilder)Commands.literal("config").requires(SkinCommand::canUseConfigCommand))
            .then(Commands.literal("reload").executes(SkinCommand::configReloadSubcommand))
      );
      dispatcher.register(base);
   }

   private static boolean canUseSkinCommand(CommandSourceStack src) {
      CommandConfig config = SkinRestorer.getConfig().command();
      return config.enabled() && hasPermissionLevel(src, config.permissionLevel());
   }

   private static boolean canUseConfigCommand(CommandSourceStack src) {
      return src.hasPermission(4);
   }

   private static boolean canUseTargets(CommandSourceStack src) {
      return hasPermissionLevel(src, SkinRestorer.getConfig().command().targetsPermissionLevel());
   }

   private static boolean hasPermissionLevel(CommandSourceStack src, int level) {
      return src.hasPermission(level);
   }

   private static int refreshSubcommand(CommandSourceStack src) {
      ServerPlayer player = src.getPlayer();
      if (player == null) {
         return 0;
      }

      GameProfile profile = player.getGameProfile();
      SkinProviderContext context = null;
      boolean save = true;
      if (!SkinRestorer.getSkinStorage().hasSavedSkin(profile.getId())) {
         if (profile.getProperties().containsKey("textures")) {
            save = false;
            context = MojangSkinProvider.skinProviderContextFromProfile(profile);
         }
      } else {
         context = SkinRestorer.getSkinStorage().getSkin(profile.getId()).toProviderContext();
         Boolean refreshable = SkinRestorer.getProvider(context.name()).map(SkinProvider::isRefreshable).orElse(true);
         if (!refreshable) {
            return 0;
         }
      }

      return context == null ? 0 : setSubcommand(src, Collections.singleton(SkinTarget.of(player)), context, save, false);
   }

   private static int resetSubcommand(CommandSourceStack src, Collection<SkinTarget> targets, boolean setByOperator) {
      SkinStorage storage = SkinRestorer.getSkinStorage();
      HashSet<SkinTarget> updatedTargets = new HashSet<>();

      for (SkinTarget target : targets) {
         if (storage.hasSavedSkin(target.id())) {
            SkinValue skin = storage.getSkin(target.id()).replaceValueWithOriginal();
            SkinService.applySkin(src.getServer(), Collections.singleton(target), skin, false);
            storage.deleteSkin(target.id());
            updatedTargets.add(target);
         }
      }

      sendResponse(src, updatedTargets, setByOperator, "skinrestorer.command.skin.restored_players", "skinrestorer.command.skin.cleared_for_offline");
      return targets.size();
   }

   private static int resetSubcommand(CommandSourceStack src) {
      ServerPlayer player = src.getPlayer();
      return player == null ? 0 : resetSubcommand(src, Collections.singleton(SkinTarget.of(player)), false);
   }

   private static int setSubcommand(CommandSourceStack src, Collection<SkinTarget> targets, SkinProviderContext context, boolean save, boolean setByOperator) {
      src.sendSystemMessage(Translation.translatableWithFallback("skinrestorer.command.skin.loading"));
      SkinService.setSkinAsync(src.getServer(), targets, context, save)
         .thenAccept(
            result -> {
               if (result.isError()) {
                  src.sendFailure(Translation.translatableWithFallback("skinrestorer.command.skin.failed", result.getErrorValue()));
               } else {
                  sendResponse(
                     src, result.getSuccessValue(), setByOperator, "skinrestorer.command.skin.affected_players", "skinrestorer.command.skin.saved_for_offline"
                  );
               }
            }
         );
      return targets.size();
   }

   private static int setSubcommand(CommandSourceStack src, Collection<SkinTarget> targets, SkinProviderContext context, boolean setByOperator) {
      return setSubcommand(src, targets, context, true, setByOperator);
   }

   private static int setSubcommand(CommandSourceStack src, SkinProviderContext context) {
      ServerPlayer player = src.getPlayer();
      return player == null ? 0 : setSubcommand(src, Collections.singleton(SkinTarget.of(player)), context, false);
   }

   private static int configReloadSubcommand(CommandContext<CommandSourceStack> context) {
      SkinRestorer.reloadConfig();
      MinecraftServer server = ((CommandSourceStack)context.getSource()).getServer();

      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         server.getCommands().sendCommands(player);
      }

      ((CommandSourceStack)context.getSource()).sendSuccess(() -> Translation.translatableWithFallback("skinrestorer.command.skin.config_reloaded"), true);
      return 0;
   }

   private static void sendResponse(CommandSourceStack src, Collection<SkinTarget> updatedTargets, boolean setByOperator, String onlineKey, String offlineKey) {
      if (updatedTargets.isEmpty()) {
         src.sendSuccess(() -> Translation.translatableWithFallback("skinrestorer.command.skin.no_changes"), true);
      } else if (!setByOperator) {
         src.sendSuccess(() -> Translation.translatableWithFallback("skinrestorer.command.skin.ok"), true);
      } else {
         PlayerList playerList = src.getServer().getPlayerList();
         String key = updatedTargets.stream().anyMatch(target -> playerList.getPlayer(target.id()) != null) ? onlineKey : offlineKey;
         Component targetsComponent = PlayerUtils.createTargetListComponent(src.getServer(), updatedTargets);
         src.sendSuccess(() -> Translation.translatableWithFallback(key, targetsComponent), true);
      }
   }

   private static LiteralArgumentBuilder<CommandSourceStack> buildSetSubcommand(String name, SkinProvider provider) {
      LiteralArgumentBuilder<CommandSourceStack> action = Commands.literal(name);
      if (provider.hasVariantSupport()) {
         for (SkinVariant variant : SkinVariant.values()) {
            action.then(withProviderArgument(Commands.literal(variant.toString()), name, provider, variant));
         }
      } else {
         withProviderArgument(action, name, provider, null);
      }

      return action;
   }

   private static LiteralArgumentBuilder<CommandSourceStack> withProviderArgument(
      LiteralArgumentBuilder<CommandSourceStack> parent, String name, SkinProvider provider, SkinVariant variant
   ) {
      ArgumentCommandNode<CommandSourceStack, String> argument = ((RequiredArgumentBuilder)buildSetSubcommandArgument(
            makeProviderArgument(provider), context -> {
               String value = StringArgumentType.getString(context, provider.getArgumentName());
               return new SkinProviderContext(name, value, variant);
            }
         ))
         .build();
      return (LiteralArgumentBuilder<CommandSourceStack>)parent.then(
         provider.getParameterType() == SkinProviderParameterType.URL ? new UrlArgumentCommandNode(argument) : argument
      );
   }

   private static LiteralArgumentBuilder<CommandSourceStack> buildSetSubcommand(String name, Supplier<SkinProviderContext> supplier) {
      return buildSetSubcommandArgument(Commands.literal(name), context -> supplier.get());
   }

   private static <T extends ArgumentBuilder<CommandSourceStack, T>> T buildSetSubcommandArgument(
      T argument, Function<CommandContext<CommandSourceStack>, SkinProviderContext> provider
   ) {
      return withTargets(
         (T)argument.executes(context -> setSubcommand((CommandSourceStack)context.getSource(), provider.apply(context))),
         (context, targets) -> setSubcommand((CommandSourceStack)context.getSource(), targets, provider.apply(context), true)
      );
   }

   private static RequiredArgumentBuilder<CommandSourceStack, String> makeProviderArgument(SkinProvider provider) {
      return Commands.argument(provider.getArgumentName(), StringArgumentType.string())
         .suggests((context, builder) -> SharedSuggestionProvider.suggest(provider.getArgumentSuggestions(), builder));
   }

   private static <T extends ArgumentBuilder<CommandSourceStack, T>> T withTargets(
      T parent, BiFunction<CommandContext<CommandSourceStack>, Collection<SkinTarget>, Integer> consumer
   ) {
      return (T)parent.then(
         ((RequiredArgumentBuilder)Commands.argument("targets", GameProfileArgument.gameProfile()).requires(SkinCommand::canUseTargets))
            .executes(context -> consumer.apply(context, resolveTargets(context)))
      );
   }

   private static Collection<SkinTarget> resolveTargets(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      MinecraftServer server = ((CommandSourceStack)context.getSource()).getServer();
      String typed = argumentText(context, "targets");
      if (typed != null && typed.length() == 36) {
         try {
            UUID id = UUID.fromString(typed);
            if (id.toString().equalsIgnoreCase(typed)) {
               return Collections.singleton(SkinTarget.of(id));
            }
         } catch (IllegalArgumentException var4) {
         }
      }

      if (typed == null || typed.startsWith("@") || server.usesAuthentication()) {
         return GameProfileArgument.getGameProfiles(context, "targets").stream().map(SkinTarget::of).toList();
      } else if (!StringUtil.isValidPlayerName(typed)) {
         throw GameProfileArgument.ERROR_UNKNOWN_PLAYER.create();
      } else {
         return Collections.singleton(SkinTarget.byOfflineName(server, typed));
      }
   }

   private static String argumentText(CommandContext<CommandSourceStack> context, String name) {
      for (ParsedCommandNode<CommandSourceStack> node : context.getNodes()) {
         if (node.getNode().getName().equals(name)) {
            return node.getRange().get(context.getInput());
         }
      }

      return null;
   }
}

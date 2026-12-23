package com.sk89q.worldedit.neoforge;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.event.platform.CommandSuggestionEvent;
import com.sk89q.worldedit.extension.platform.Actor;
import com.sk89q.worldedit.internal.util.Substring;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.enginehub.piston.inject.InjectedValueStore;
import org.enginehub.piston.inject.Key;
import org.enginehub.piston.inject.MapBackedValueStore;

public final class CommandWrapper {
   public static final Command<CommandSourceStack> FAKE_COMMAND = ctx -> ((CommandSourceStack)ctx.getSource()).getLevel().isClientSide ? 0 : 1;

   private CommandWrapper() {
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher, org.enginehub.piston.Command command) {
      Builder<String> aliases = ImmutableList.builder();
      aliases.add(command.getName()).addAll(command.getAliases());
      UnmodifiableIterator var3 = aliases.build().iterator();

      while (var3.hasNext()) {
         String alias = (String)var3.next();
         LiteralArgumentBuilder<CommandSourceStack> base = (LiteralArgumentBuilder<CommandSourceStack>)((LiteralArgumentBuilder)Commands.literal(alias)
               .executes(FAKE_COMMAND))
            .then(Commands.argument("args", StringArgumentType.greedyString()).suggests(CommandWrapper::suggest).executes(FAKE_COMMAND));
         if (command.getCondition() != org.enginehub.piston.Command.Condition.TRUE) {
            base.requires(requirementsFor(command));
         }

         dispatcher.register(base);
      }
   }

   private static Predicate<CommandSourceStack> requirementsFor(org.enginehub.piston.Command mapping) {
      return ctx -> {
         Actor actor = NeoForgeAdapter.adaptCommandSource(ctx);
         InjectedValueStore store = MapBackedValueStore.create();
         store.injectValue(Key.of(Actor.class), context -> Optional.of(actor));
         return mapping.getCondition().satisfied(store);
      };
   }

   private static CompletableFuture<Suggestions> suggest(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {
      CommandSuggestionEvent event = new CommandSuggestionEvent(NeoForgeAdapter.adaptCommandSource((CommandSourceStack)context.getSource()), builder.getInput());
      WorldEdit.getInstance().getEventBus().post(event);
      List<Substring> suggestions = event.getSuggestions();
      Builder<Suggestion> result = ImmutableList.builder();

      for (Substring suggestion : suggestions) {
         String suggestionText = suggestion.getSubstring();
         if (suggestion.getStart() == suggestion.getEnd()
            && suggestion.getEnd() == builder.getInput().length()
            && !builder.getInput().endsWith(" ")
            && !builder.getInput().endsWith("\"")) {
            suggestionText = " " + suggestionText;
         }

         result.add(new Suggestion(StringRange.between(suggestion.getStart(), suggestion.getEnd()), suggestionText));
      }

      return CompletableFuture.completedFuture(Suggestions.create(builder.getInput(), result.build()));
   }
}

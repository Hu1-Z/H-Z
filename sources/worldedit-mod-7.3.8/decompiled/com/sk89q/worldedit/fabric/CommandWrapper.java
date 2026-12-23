package com.sk89q.worldedit.fabric;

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
import com.sk89q.worldedit.event.platform.CommandEvent;
import com.sk89q.worldedit.event.platform.CommandSuggestionEvent;
import com.sk89q.worldedit.extension.platform.Actor;
import com.sk89q.worldedit.internal.util.Substring;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import org.enginehub.piston.inject.InjectedValueStore;
import org.enginehub.piston.inject.Key;
import org.enginehub.piston.inject.MapBackedValueStore;

public final class CommandWrapper {
   private CommandWrapper() {
   }

   public static void register(CommandDispatcher<class_2168> dispatcher, org.enginehub.piston.Command command) {
      Builder<String> aliases = ImmutableList.builder();
      aliases.add(command.getName()).addAll(command.getAliases());
      Command<class_2168> commandRunner = ctx -> {
         WorldEdit.getInstance().getEventBus().post(new CommandEvent(FabricAdapter.adaptCommandSource((class_2168)ctx.getSource()), "/" + ctx.getInput()));
         return 0;
      };
      UnmodifiableIterator var4 = aliases.build().iterator();

      while (var4.hasNext()) {
         String alias = (String)var4.next();
         LiteralArgumentBuilder<class_2168> base = (LiteralArgumentBuilder<class_2168>)((LiteralArgumentBuilder)class_2170.method_9247(alias)
               .executes(commandRunner))
            .then(class_2170.method_9244("args", StringArgumentType.greedyString()).suggests(CommandWrapper::suggest).executes(commandRunner));
         if (command.getCondition() != org.enginehub.piston.Command.Condition.TRUE) {
            base.requires(requirementsFor(command));
         }

         dispatcher.register(base);
      }
   }

   private static Predicate<class_2168> requirementsFor(org.enginehub.piston.Command mapping) {
      return ctx -> {
         InjectedValueStore store = MapBackedValueStore.create();
         Actor actor = FabricAdapter.adaptCommandSource(ctx);
         store.injectValue(Key.of(Actor.class), context -> Optional.of(actor));
         return mapping.getCondition().satisfied(store);
      };
   }

   private static CompletableFuture<Suggestions> suggest(CommandContext<class_2168> context, SuggestionsBuilder builder) throws CommandSyntaxException {
      CommandSuggestionEvent event = new CommandSuggestionEvent(FabricAdapter.adaptCommandSource((class_2168)context.getSource()), builder.getInput());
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

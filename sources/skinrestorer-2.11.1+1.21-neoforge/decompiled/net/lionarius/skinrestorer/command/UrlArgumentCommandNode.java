package net.lionarius.skinrestorer.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import java.util.concurrent.CompletableFuture;

final class UrlArgumentCommandNode<S> extends ArgumentCommandNode<S, String> {
   UrlArgumentCommandNode(ArgumentCommandNode<S, String> argument) {
      super(
         argument.getName(),
         argument.getType(),
         argument.getCommand(),
         argument.getRequirement(),
         argument.getRedirect(),
         argument.getRedirectModifier(),
         argument.isFork(),
         (context, builder) -> suggestQuotedUrl(argument, context, builder)
      );
      argument.getChildren().forEach(this::addChild);
   }

   public void parse(StringReader reader, CommandContextBuilder<S> context) throws CommandSyntaxException {
      if (reader.canRead() && !StringReader.isQuotedStringStart(reader.peek())) {
         int start = reader.getCursor();
         String url = readUnquotedUrl(reader);
         context.withArgument(this.getName(), new ParsedArgument(start, reader.getCursor(), url));
         context.withNode(this, StringRange.between(start, reader.getCursor()));
      } else {
         super.parse(reader, context);
      }
   }

   private static <S> CompletableFuture<Suggestions> suggestQuotedUrl(
      ArgumentCommandNode<S, String> argument, CommandContext<S> context, SuggestionsBuilder builder
   ) throws CommandSyntaxException {
      StringReader reader = new StringReader(builder.getRemaining());
      if (reader.canRead() && !StringReader.isQuotedStringStart(reader.peek())) {
         String url = readUnquotedUrl(reader);
         String quoted = StringArgumentType.escapeIfRequired(url);
         if (!quoted.equals(url)) {
            return builder.suggest(quoted + reader.getRemaining()).buildFuture();
         }
      }

      return argument.listSuggestions(context, builder);
   }

   private static String readUnquotedUrl(StringReader reader) {
      int start = reader.getCursor();

      while (reader.canRead() && !Character.isWhitespace(reader.peek())) {
         reader.skip();
      }

      return reader.getString().substring(start, reader.getCursor());
   }
}

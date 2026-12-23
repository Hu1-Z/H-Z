package net.geforcemods.securitycraft.commands;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

public class LowercasedEnumArgument<T extends Enum<T>> implements ArgumentType<T> {
   private static final Dynamic2CommandExceptionType INVALID_ENUM = new Dynamic2CommandExceptionType(
      (found, constants) -> Component.translatable("commands.neoforge.arguments.enum.invalid", new Object[]{constants, found})
   );
   private final Class<T> enumClass;

   public static <R extends Enum<R>> LowercasedEnumArgument<R> enumArgument(Class<R> enumClass) {
      return new LowercasedEnumArgument<>(enumClass);
   }

   private LowercasedEnumArgument(Class<T> enumClass) {
      this.enumClass = enumClass;
   }

   public T parse(StringReader reader) throws CommandSyntaxException {
      String name = reader.readUnquotedString();

      try {
         return Enum.valueOf(this.enumClass, name.toUpperCase(Locale.ENGLISH));
      } catch (IllegalArgumentException e) {
         throw INVALID_ENUM.createWithContext(
            reader,
            name.toLowerCase(Locale.ENGLISH),
            Arrays.toString(Arrays.<Enum<?>>stream(this.enumClass.getEnumConstants()).map(this::toLowercasedEnumName).toArray())
         );
      }
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      return SharedSuggestionProvider.suggest(Stream.<Enum<?>>of(this.enumClass.getEnumConstants()).map(this::toLowercasedEnumName), builder);
   }

   public Collection<String> getExamples() {
      return Stream.<Enum<?>>of(this.enumClass.getEnumConstants()).map(this::toLowercasedEnumName).toList();
   }

   private String toLowercasedEnumName(Enum<?> theEnum) {
      return theEnum.name().toLowerCase(Locale.ENGLISH);
   }

   public static class Info<T extends Enum<T>> implements ArgumentTypeInfo<LowercasedEnumArgument<T>, LowercasedEnumArgument.Info<T>.Template> {
      public void serializeToNetwork(LowercasedEnumArgument.Info<T>.Template template, FriendlyByteBuf buffer) {
         buffer.writeUtf(template.enumClass.getName());
      }

      public LowercasedEnumArgument.Info<T>.Template deserializeFromNetwork(FriendlyByteBuf buffer) {
         try {
            return new LowercasedEnumArgument.Info.Template((Class<T>)Class.forName(buffer.readUtf()));
         } catch (ClassNotFoundException e) {
            return null;
         }
      }

      public void serializeToJson(LowercasedEnumArgument.Info<T>.Template template, JsonObject json) {
         json.addProperty("enum", template.enumClass.getName());
      }

      public LowercasedEnumArgument.Info<T>.Template unpack(LowercasedEnumArgument<T> argument) {
         return new LowercasedEnumArgument.Info.Template(argument.enumClass);
      }

      public class Template implements net.minecraft.commands.synchronization.ArgumentTypeInfo.Template<LowercasedEnumArgument<T>> {
         final Class<T> enumClass;

         Template(Class<T> enumClass) {
            this.enumClass = enumClass;
         }

         public LowercasedEnumArgument<T> instantiate(CommandBuildContext ctx) {
            return new LowercasedEnumArgument<>(this.enumClass);
         }

         public ArgumentTypeInfo<LowercasedEnumArgument<T>, ?> type() {
            return Info.this;
         }
      }
   }
}

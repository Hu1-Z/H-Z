package io.github.satxm.mcwifipnp.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.netty.channel.socket.InternetProtocolFamily;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class EnumArgument<T extends Enum<T>> {
   public static final EnumArgument<InternetProtocolFamily> IP_FAMILY = new EnumArgument((Class<T>)InternetProtocolFamily.class);
   private final Function<T, String> namingFunction;
   private final Map<String, T> mapping = new HashMap<>();

   public EnumArgument(Class<T> enumClass) {
      this(enumClass, t -> t.name().toLowerCase().replace('_', '-'));
   }

   public EnumArgument(Class<T> enumClass, Function<T, String> namingFunction) {
      this.namingFunction = namingFunction;

      for (T value : (Enum[])enumClass.getEnumConstants()) {
         String name = namingFunction.apply(value);
         T existing = this.mapping.get(name);
         if (existing != null) {
            throw new RuntimeException(existing + " and " + value + " has the same mapped key: " + name);
         }

         this.mapping.put(name, value);
      }
   }

   public String nameOf(T value) {
      return this.namingFunction.apply(value);
   }

   public T valueOf(String argVal) {
      return this.mapping.get(argVal);
   }

   public T valueOf(CommandContext<CommandSourceStack> context, int index) {
      return this.mapping.get(getArgValue(context, index));
   }

   public LiteralArgumentBuilder<CommandSourceStack> appendTo(
      LiteralArgumentBuilder<CommandSourceStack> parent, UnaryOperator<LiteralArgumentBuilder<CommandSourceStack>> operation
   ) {
      return literals(parent, this.mapping.keySet().toArray(new String[0])).apply(operation);
   }

   public static Function<UnaryOperator<LiteralArgumentBuilder<CommandSourceStack>>, LiteralArgumentBuilder<CommandSourceStack>> literals(
      LiteralArgumentBuilder<CommandSourceStack> parent, String... values
   ) {
      return operation -> {
         LiteralArgumentBuilder<CommandSourceStack> result = parent;

         for (String value : values) {
            result = (LiteralArgumentBuilder<CommandSourceStack>)result.then((ArgumentBuilder)operation.apply(Commands.literal(value)));
         }

         return result;
      };
   }

   public static String getArgValue(CommandContext<CommandSourceStack> context, int index) {
      List<ParsedCommandNode<CommandSourceStack>> nodes = context.getNodes();
      ParsedCommandNode<CommandSourceStack> node = nodes.get(nodes.size() - 1 - index);
      return node.getNode() instanceof LiteralCommandNode literal ? literal.getLiteral() : null;
   }
}

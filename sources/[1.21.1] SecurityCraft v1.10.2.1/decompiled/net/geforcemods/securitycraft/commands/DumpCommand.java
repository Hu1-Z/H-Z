package net.geforcemods.securitycraft.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import net.geforcemods.securitycraft.SCContent;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.HoverEvent.Action;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DumpCommand {
   private static final DynamicCommandExceptionType ERROR_REGISTRY_NOT_FOUND = new DynamicCommandExceptionType(
      registry -> Component.translatableWithFallback(
         "commands.securitycraft.dump.notFound", "SecurityCraft has nothing registered to \"%s\".", new Object[]{registry}
      )
   );
   private static final Map<String, DeferredRegister<?>> REGISTRIES = (Map<String, DeferredRegister<?>>)Util.make(() -> {
      Map<String, DeferredRegister<?>> map = new Object2ObjectArrayMap();

      for (Field field : SCContent.class.getFields()) {
         try {
            Object object = field.get(null);
            if (!(object instanceof DeferredRegister)) {
               return map;
            }

            map.put(field.getName().toLowerCase(Locale.ROOT), (DeferredRegister<?>)object);
         } catch (IllegalArgumentException | IllegalAccessException e) {
            e.printStackTrace();
         }
      }

      return map;
   });

   private DumpCommand() {
   }

   public static ArgumentBuilder<CommandSourceStack, ?> register() {
      return Commands.literal("dump")
         .then(
            Commands.argument("registry", StringArgumentType.word())
               .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(REGISTRIES.keySet(), builder))
               .executes(
                  ctx -> {
                     String registry = (String)ctx.getArgument("registry", String.class);
                     if (!REGISTRIES.containsKey(registry)) {
                        throw ERROR_REGISTRY_NOT_FOUND.create(registry);
                     }

                     CommandSourceStack source = (CommandSourceStack)ctx.getSource();
                     String lineSeparator = System.lineSeparator();
                     Collection<? extends DeferredHolder<?, ? extends Object>> registryObjects = REGISTRIES.get(registry).getEntries();
                     String result = "";

                     for (DeferredHolder<?, ?> ro : registryObjects) {
                        result = result + ro.getId().toString() + lineSeparator;
                     }

                     String finalResult = result.substring(0, result.lastIndexOf(lineSeparator));
                     if (source.isPlayer()) {
                        source.sendSuccess(
                           () -> Component.literal("[")
                              .append(Component.literal("SecurityCraft").withStyle(ChatFormatting.GOLD))
                              .append(Component.literal("] "))
                              .append(
                                 Component.translatable("commands.securitycraft.dump.result", new Object[]{registryObjects.size()})
                                    .withStyle(
                                       style -> style.withHoverEvent(new HoverEvent(Action.SHOW_TEXT, Component.literal(registry)))
                                          .withClickEvent(new ClickEvent(net.minecraft.network.chat.ClickEvent.Action.COPY_TO_CLIPBOARD, finalResult))
                                    )
                              ),
                           true
                        );
                     } else {
                        source.sendSuccess(() -> Component.literal(finalResult), true);
                     }

                     return 0;
                  }
               )
         );
   }
}

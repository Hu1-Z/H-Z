package sereneseasons.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import glitchcore.event.server.RegisterCommandsEvent;
import java.util.function.BiConsumer;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.resources.ResourceLocation;

public class SeasonCommands {
   public static void onRegisterCommands(RegisterCommandsEvent event) {
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)LiteralArgumentBuilder.literal("season")
                     .requires(cs -> cs.hasPermission(2)))
                  .then(CommandSetSeason.register()))
               .then(CommandGetSeason.register())
         );
   }

   public static void registerArguments(BiConsumer<ResourceLocation, ArgumentTypeInfo<?, ?>> func) {
      register(func, "season", SeasonArgument.class, SingletonArgumentInfo.contextFree(SeasonArgument::season));
   }

   private static ArgumentTypeInfo<?, ?> register(
      BiConsumer<ResourceLocation, ArgumentTypeInfo<?, ?>> func, String name, Class<?> clazz, ArgumentTypeInfo<?, ?> typeInfo
   ) {
      func.accept(ResourceLocation.fromNamespaceAndPath("sereneseasons", name), typeInfo);
      ArgumentTypeInfos.BY_CLASS.put(clazz, typeInfo);
      return typeInfo;
   }
}

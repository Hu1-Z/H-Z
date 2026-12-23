package tailorworks.betterbloodoverlay_1_20_1;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = "betterbloodoverlay_1_20_1")
public class BloodCommands {
   private static final SuggestionProvider<CommandSourceStack> LIMB_SUGGESTIONS = (ctx, builder) -> SharedSuggestionProvider.suggest(
      Arrays.stream(Limb.values()).map(l -> l.name().toLowerCase(Locale.ROOT)), builder
   );
   private static final SuggestionProvider<CommandSourceStack> CATEGORY_SUGGESTIONS = (ctx, builder) -> SharedSuggestionProvider.suggest(
      Arrays.stream(DamageCategory.values()).map(c -> c.name().toLowerCase(Locale.ROOT)), builder
   );
   private static final SimpleCommandExceptionType BAD_LIMB = new SimpleCommandExceptionType(
      Component.literal("Unknown limb — use head, torso, right_arm, left_arm, right_leg or left_leg")
   );
   private static final SimpleCommandExceptionType BAD_CATEGORY = new SimpleCommandExceptionType(
      Component.literal("Unknown category — use blood, burn or bruise")
   );

   @SubscribeEvent
   public static void onRegisterCommands(RegisterCommandsEvent event) {
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("betterblood").requires(src -> src.hasPermission(2)))
                  .then(
                     ((LiteralArgumentBuilder)Commands.literal("clear")
                           .executes(ctx -> clear(ctx, List.of(((CommandSourceStack)ctx.getSource()).getPlayerOrException()))))
                        .then(Commands.argument("targets", EntityArgument.players()).executes(ctx -> clear(ctx, EntityArgument.getPlayers(ctx, "targets"))))
                  ))
               .then(
                  Commands.literal("wound")
                     .then(
                        Commands.argument("limb", StringArgumentType.word())
                           .suggests(LIMB_SUGGESTIONS)
                           .then(
                              Commands.argument("category", StringArgumentType.word())
                                 .suggests(CATEGORY_SUGGESTIONS)
                                 .then(
                                    ((RequiredArgumentBuilder)Commands.argument("severity", FloatArgumentType.floatArg(0.01F, 1.0F))
                                          .executes(ctx -> wound(ctx, List.of(((CommandSourceStack)ctx.getSource()).getPlayerOrException()))))
                                       .then(
                                          Commands.argument("targets", EntityArgument.players())
                                             .executes(ctx -> wound(ctx, EntityArgument.getPlayers(ctx, "targets")))
                                       )
                                 )
                           )
                     )
               )
         );
   }

   private static int clear(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
      for (ServerPlayer p : targets) {
         BloodHitHandler.clearEntity(p);
      }

      ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Cleared wounds of " + targets.size() + " player(s)"), true);
      return targets.size();
   }

   private static int wound(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) throws CommandSyntaxException {
      Limb limb = parseEnum(Limb.values(), StringArgumentType.getString(ctx, "limb"), BAD_LIMB);
      DamageCategory category = parseEnum(DamageCategory.values(), StringArgumentType.getString(ctx, "category"), BAD_CATEGORY);
      float severity = FloatArgumentType.getFloat(ctx, "severity");
      Random rng = new Random();

      for (ServerPlayer p : targets) {
         int face = rng.nextInt(4);
         float normU = 0.2F + rng.nextFloat() * 0.6F;
         float normV = 0.1F + rng.nextFloat() * 0.5F;
         BloodHitHandler.createWound(p, limb, face, normU, normV, category, severity);
      }

      ((CommandSourceStack)ctx.getSource())
         .sendSuccess(() -> Component.literal("Created " + category + " wound on " + limb + " for " + targets.size() + " player(s)"), true);
      return targets.size();
   }

   private static <T extends Enum<T>> T parseEnum(T[] values, String input, SimpleCommandExceptionType error) throws CommandSyntaxException {
      for (T v : values) {
         if (v.name().equalsIgnoreCase(input)) {
            return v;
         }
      }

      throw error.create();
   }
}

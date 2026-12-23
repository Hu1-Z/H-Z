package com.macatmovie.livingwind.server;

import com.macatmovie.livingwind.api.WindApi;
import com.macatmovie.livingwind.network.WindNetworking;
import com.macatmovie.livingwind.wind.WindSnapshot;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class ServerWindCommands {
   private ServerWindCommands() {
   }

   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                    "livingwind"
                                 )
                                 .requires(source -> source.hasPermission(2)))
                              .then(Commands.literal("status").executes(context -> status((CommandSourceStack)context.getSource()))))
                           .then(
                              Commands.literal("strength")
                                 .then(
                                    Commands.argument("value", FloatArgumentType.floatArg(0.0F, 2.5F))
                                       .executes(context -> strength((CommandSourceStack)context.getSource(), FloatArgumentType.getFloat(context, "value")))
                                 )
                           ))
                        .then(
                           Commands.literal("direction")
                              .then(
                                 Commands.argument("degrees", FloatArgumentType.floatArg(0.0F, 360.0F))
                                    .executes(context -> direction((CommandSourceStack)context.getSource(), FloatArgumentType.getFloat(context, "degrees")))
                              )
                        ))
                     .then(
                        ((LiteralArgumentBuilder)Commands.literal("gust").executes(context -> gust((CommandSourceStack)context.getSource(), 0.45F, 7)))
                           .then(
                              ((RequiredArgumentBuilder)Commands.argument("strength", FloatArgumentType.floatArg(0.0F, 2.0F))
                                    .executes(context -> gust((CommandSourceStack)context.getSource(), FloatArgumentType.getFloat(context, "strength"), 7)))
                                 .then(
                                    Commands.argument("seconds", IntegerArgumentType.integer(1, 120))
                                       .executes(
                                          context -> gust(
                                             (CommandSourceStack)context.getSource(),
                                             FloatArgumentType.getFloat(context, "strength"),
                                             IntegerArgumentType.getInteger(context, "seconds")
                                          )
                                       )
                                 )
                           )
                     ))
                  .then(
                     ((LiteralArgumentBuilder)Commands.literal("windyperiod")
                           .then(
                              ((LiteralArgumentBuilder)Commands.literal("start")
                                    .executes(context -> windyPeriod((CommandSourceStack)context.getSource(), 0.38F, 180)))
                                 .then(
                                    ((RequiredArgumentBuilder)Commands.argument("boost", FloatArgumentType.floatArg(0.0F, 2.0F))
                                          .executes(
                                             context -> windyPeriod((CommandSourceStack)context.getSource(), FloatArgumentType.getFloat(context, "boost"), 180)
                                          ))
                                       .then(
                                          Commands.argument("seconds", IntegerArgumentType.integer(5, 1200))
                                             .executes(
                                                context -> windyPeriod(
                                                   (CommandSourceStack)context.getSource(),
                                                   FloatArgumentType.getFloat(context, "boost"),
                                                   IntegerArgumentType.getInteger(context, "seconds")
                                                )
                                             )
                                       )
                                 )
                           ))
                        .then(Commands.literal("stop").executes(context -> stopWindyPeriod((CommandSourceStack)context.getSource())))
                  ))
               .then(Commands.literal("natural").executes(context -> natural((CommandSourceStack)context.getSource())))
         );
   }

   private static int strength(CommandSourceStack source, float value) {
      ServerLevel level = source.getLevel();
      WindSavedData data = WindSavedData.get(level);
      data.commandPushStrength(value, level.getGameTime());
      refreshAndSync(level, data);
      source.sendSuccess(
         () -> Component.literal(
            String.format(Locale.ROOT, "Living Wind strength forced to %.2f for 30 seconds. Gusts, windy periods and weather cannot override it.", value)
         ),
         false
      );
      return 1;
   }

   private static int direction(CommandSourceStack source, float degrees) {
      ServerLevel level = source.getLevel();
      WindSavedData data = WindSavedData.get(level);
      data.commandPushDirection(degrees, level.getGameTime());
      refreshAndSync(level, data);
      source.sendSuccess(
         () -> Component.literal(String.format(Locale.ROOT, "Living Wind direction pushed to %.1f degrees. Natural direction changes resume in ~30s.", degrees)),
         false
      );
      return 1;
   }

   private static int gust(CommandSourceStack source, float strength, int seconds) {
      ServerLevel level = source.getLevel();
      WindSavedData data = WindSavedData.get(level);
      data.commandStartGust(strength, seconds * 20, level.getGameTime());
      refreshAndSync(level, data);
      source.sendSuccess(() -> Component.literal(String.format(Locale.ROOT, "Started Living Wind gust: +%.2f for %ds.", strength, seconds)), false);
      return 1;
   }

   private static int windyPeriod(CommandSourceStack source, float boost, int seconds) {
      ServerLevel level = source.getLevel();
      WindSavedData data = WindSavedData.get(level);
      data.commandStartWindyPeriod(boost, seconds * 20, level.getGameTime());
      refreshAndSync(level, data);
      source.sendSuccess(
         () -> Component.literal(
            String.format(Locale.ROOT, "Started Living Wind windy period: +%.2f for %ds. Normal variation, weather and gusts continue.", boost, seconds)
         ),
         false
      );
      return 1;
   }

   private static int stopWindyPeriod(CommandSourceStack source) {
      ServerLevel level = source.getLevel();
      WindSavedData data = WindSavedData.get(level);
      data.commandStopWindyPeriod();
      refreshAndSync(level, data);
      source.sendSuccess(() -> Component.literal("Stopped the current Living Wind windy period for this day."), false);
      return 1;
   }

   private static int natural(CommandSourceStack source) {
      ServerLevel level = source.getLevel();
      WindSavedData data = WindSavedData.get(level);
      data.commandReturnToNatural(level.getGameTime());
      refreshAndSync(level, data);
      source.sendSuccess(() -> Component.literal("Living Wind returned to natural simulation and requested a fresh random target."), false);
      return 1;
   }

   private static int status(CommandSourceStack source) {
      ServerLevel level = source.getLevel();
      WindSavedData data = WindSavedData.get(level);
      WindSnapshot snapshot = WindApi.get(level);
      long manualTicks = data.commandManualWindyTicksRemaining(level.getGameTime());
      long forcedTicks = data.commandForcedStrengthTicksRemaining(level.getGameTime());
      source.sendSuccess(
         () -> Component.literal(
            String.format(
               Locale.ROOT,
               "Living Wind | final %.2f @ %.1f° | base %.2f -> %.2f | turbulence %.2f | gust %.2f | windy %s | front %s | forced windy %.1fs | strength lock %s",
               snapshot.strength(),
               snapshot.directionDegrees(),
               data.commandBaseStrength(),
               data.commandTargetBaseStrength(),
               snapshot.turbulence(),
               snapshot.gustStrength(),
               snapshot.windyPeriod(),
               snapshot.stormFront(),
               (float)manualTicks / 20.0F,
               forcedTicks > 0L ? String.format(Locale.ROOT, "%.2f (%.1fs remaining)", data.commandForcedStrength(), (float)forcedTicks / 20.0F) : "OFF"
            )
         ),
         false
      );
      return 1;
   }

   private static void refreshAndSync(ServerLevel level, WindSavedData data) {
      data.tick(level);
      WindNetworking.sendToLevel(level, WindApi.get(level));
   }
}

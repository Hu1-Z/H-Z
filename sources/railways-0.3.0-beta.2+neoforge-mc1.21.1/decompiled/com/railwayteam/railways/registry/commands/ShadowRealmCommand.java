package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.railwayteam.railways.content.shadow_realm.ShadowRealm;
import com.railwayteam.railways.mixin.AccessorGlobalRailwayManager;
import com.railwayteam.railways.mixin_interfaces.IShadowTrain;
import com.railwayteam.railways.mixin_interfaces.RailwaySavedDataDuck;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.util.packet.ShadowTrainRestorePacket;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.RailwaySavedData;
import com.simibubi.create.content.trains.entity.AddTrainPacket;
import com.simibubi.create.content.trains.entity.Train;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class ShadowRealmCommand {
   public static ArgumentBuilder<CommandSourceStack, ?> register() {
      return ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("shadow_realm").requires(cs -> cs.hasPermission(2)))
               .then(banish()))
            .then(restore()))
         .then(kill());
   }

   private static ArgumentBuilder<CommandSourceStack, ?> banish() {
      return Commands.literal("banish")
         .then(
            Commands.argument("train", UuidArgument.uuid())
               .then(
                  Commands.argument("key", ResourceLocationArgument.id())
                     .executes(
                        ctx -> $banish((CommandSourceStack)ctx.getSource(), UuidArgument.getUuid(ctx, "train"), ResourceLocationArgument.getId(ctx, "key"))
                     )
               )
         );
   }

   private static int $banish(CommandSourceStack source, UUID trainId, ResourceLocation shadowKey) throws CommandSyntaxException {
      Train train = (Train)Create.RAILWAYS.trains.get(trainId);
      if (train == null) {
         source.sendFailure(Component.literal("No Train with id " + trainId.toString().substring(0, 5) + "[...] was found"));
         return 0;
      } else {
         IShadowTrain shadowTrain = (IShadowTrain)train;
         if (shadowTrain.railways$isShadow()) {
            source.sendFailure(Component.literal("Train '").append(train.name).append("' is already a shadow train"));
            return 0;
         } else {
            ShadowRealm.banishTrain(train, shadowKey);
            source.sendSuccess(() -> Component.literal("Train '").append(train.name).append("' banished to the shadow realm"), true);
            return 1;
         }
      }
   }

   private static ArgumentBuilder<CommandSourceStack, ?> restore() {
      return Commands.literal("restore")
         .then(
            Commands.argument("key", ResourceLocationArgument.id())
               .suggests(ShadowRealmCommand::suggestKeys)
               .executes(ctx -> $restore((CommandSourceStack)ctx.getSource(), ResourceLocationArgument.getId(ctx, "key")))
         );
   }

   private static int $restore(CommandSourceStack source, ResourceLocation shadowKey) throws CommandSyntaxException {
      ServerPlayer player = source.getPlayerOrException();
      RailwaySavedData savedData = ((AccessorGlobalRailwayManager)Create.RAILWAYS).railways$getSavedData();
      UUID trainId = ((RailwaySavedDataDuck)savedData).railways$getShadowKeys().get(shadowKey);
      if (trainId == null) {
         source.sendFailure(Component.literal("No shadow train with key '" + shadowKey + "' was found"));
         return 0;
      } else {
         Train train = ((RailwaySavedDataDuck)savedData).railway$getShadowTrains().get(trainId);
         if (train == null) {
            source.sendFailure(Component.literal("Shadow train with key '" + shadowKey + "' has disappeared"));
            return 0;
         } else {
            CatnipServices.NETWORK.sendToAllClients(new AddTrainPacket(train));
            CRPackets.PACKETS.sendTo(player, new ShadowTrainRestorePacket(train.id));
            source.sendSuccess(() -> Component.literal("Use a wrench on a track to restore '").append(train.name).append("'"), true);
            return 1;
         }
      }
   }

   private static ArgumentBuilder<CommandSourceStack, ?> kill() {
      return Commands.literal("kill")
         .then(
            Commands.argument("key", ResourceLocationArgument.id())
               .suggests(ShadowRealmCommand::suggestKeys)
               .executes(ctx -> $kill((CommandSourceStack)ctx.getSource(), ResourceLocationArgument.getId(ctx, "key")))
         );
   }

   private static int $kill(CommandSourceStack source, ResourceLocation shadowKey) {
      RailwaySavedData savedData = ((AccessorGlobalRailwayManager)Create.RAILWAYS).railways$getSavedData();
      UUID trainId = ((RailwaySavedDataDuck)savedData).railways$getShadowKeys().get(shadowKey);
      if (trainId == null) {
         source.sendFailure(Component.literal("No shadow train with key '" + shadowKey + "' was found"));
         return 0;
      } else {
         Train train = ((RailwaySavedDataDuck)savedData).railway$getShadowTrains().get(trainId);
         if (train == null) {
            source.sendFailure(Component.literal("Shadow train with key '" + shadowKey + "' has disappeared"));
            return 0;
         } else {
            ((RailwaySavedDataDuck)savedData).railway$getShadowTrains().remove(trainId);
            ((RailwaySavedDataDuck)savedData).railways$getShadowKeys().remove(shadowKey);
            savedData.setDirty();
            source.sendSuccess(() -> Component.literal("Shadow train '").append(train.name).append("' has been permanently removed"), true);
            return 1;
         }
      }
   }

   private static CompletableFuture<Suggestions> suggestKeys(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder suggestionsBuilder) {
      RailwaySavedData savedData = ((AccessorGlobalRailwayManager)Create.RAILWAYS).railways$getSavedData();
      if (savedData == null) {
         return Suggestions.empty();
      }

      Map<ResourceLocation, UUID> shadowKeys = ((RailwaySavedDataDuck)savedData).railways$getShadowKeys();
      return SharedSuggestionProvider.suggestResource(shadowKeys.keySet(), suggestionsBuilder);
   }
}

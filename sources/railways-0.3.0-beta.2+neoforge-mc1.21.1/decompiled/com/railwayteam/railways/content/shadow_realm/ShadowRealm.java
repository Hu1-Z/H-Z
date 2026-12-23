package com.railwayteam.railways.content.shadow_realm;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.railwayteam.railways.mixin.AccessorGlobalRailwayManager;
import com.railwayteam.railways.mixin_interfaces.IShadowTrain;
import com.railwayteam.railways.mixin_interfaces.RailwaySavedDataDuck;
import com.simibubi.create.Create;
import com.simibubi.create.content.contraptions.ContraptionRelocationPacket;
import com.simibubi.create.content.trains.RailwaySavedData;
import com.simibubi.create.content.trains.entity.AddTrainPacket;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainRelocator;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.foundation.utility.CreateLang;
import java.util.Map;
import java.util.UUID;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class ShadowRealm {
   public static final Logger LOGGER = LoggerFactory.getLogger("Railways/ShadowRealm");
   @Internal
   public static final UUID MARKER = UUID.fromString("b9347f13-e5b2-4519-b7a4-f34017e7080e");
   @Internal
   public static Train clientShadowRestoringTrain;
   @Internal
   public static UUID clientShadowRestoringTrainId;
   private static final DynamicCommandExceptionType DUPLICATE_KEY = new DynamicCommandExceptionType(key -> () -> "Shadow key '" + key + "' is already in use");

   public static void banishTrain(Train train, ResourceLocation shadowKey) throws CommandSyntaxException {
      IShadowTrain shadowTrain = (IShadowTrain)train;
      if (!shadowTrain.railways$isShadow()) {
         RailwaySavedData savedData = ((AccessorGlobalRailwayManager)Create.RAILWAYS).railways$getSavedData();
         if (((RailwaySavedDataDuck)savedData).railways$getShadowKeys().containsKey(shadowKey)) {
            throw DUPLICATE_KEY.create(shadowKey);
         }

         shadowTrain.railways$setShadow(shadowKey);

         for (Carriage carriage : train.carriages) {
            carriage.forEachPresentEntity(e -> e.ejectPassengers());
         }

         train.navigation.cancelNavigation();
         train.speed = 0.0;
         train.derailed = true;
         train.graph = null;
         train.status.displayInformation("railways.shadow_realm.banished", true, new Object[0]);
      }
   }

   public static void handleTrainRelocationPacket(ServerPlayer sender, UUID trainId, ShadowRealm.RestorationTarget target, CallbackInfo ci) {
      RailwaySavedData savedData = ((AccessorGlobalRailwayManager)Create.RAILWAYS).railways$getSavedData();
      if (savedData == null) {
         LOGGER.warn("Received TrainRelocationPacket but saved data was null");
      } else {
         Map<UUID, Train> shadowTrains = ((RailwaySavedDataDuck)savedData).railway$getShadowTrains();
         Train shadowTrain = shadowTrains.get(trainId);
         if (shadowTrain == null) {
            LOGGER.warn("Received TrainRelocationPacket for train id {} but no shadow train was found", trainId);
            Train train = (Train)Create.RAILWAYS.trains.get(trainId);
            if (train == null) {
               LOGGER.warn("No non-shadow train with id {} was found either", trainId);
            } else {
               LOGGER.warn(
                  "However, a train with id {} and shadow key [{}] was found: '{}'",
                  new Object[]{trainId, ((IShadowTrain)train).railways$getShadowKey(), train.name.getString()}
               );
            }
         } else {
            ci.cancel();
            String messagePrefix = sender.getName().getString() + " could not restore Train " + shadowTrain.name.getString();
            if (!sender.hasPermissions(2)) {
               LOGGER.warn("{}: player has insufficient permissions", messagePrefix);
            } else {
               int verifyDistance = 200;
               if (!sender.position().closerThan(Vec3.atCenterOf(target.pos), verifyDistance)) {
                  LOGGER.warn("{}: player too far from clicked pos", messagePrefix);
               } else if (restoreTrain(savedData, shadowTrain, target)) {
                  sender.displayClientMessage(CreateLang.translateDirect("train.relocate.success", new Object[0]).withStyle(ChatFormatting.GREEN), false);
                  LOGGER.info("{} successfully restored '{}' from the shadow realm", sender.getName().getString(), shadowTrain.name.getString());
               } else {
                  LOGGER.warn("{}: restoration failed server-side", messagePrefix);
               }
            }
         }
      }
   }

   public static boolean restoreTrain(RailwaySavedData savedData, Train train, ShadowRealm.RestorationTarget target) {
      IShadowTrain shadowTrain = (IShadowTrain)train;
      if (!shadowTrain.railways$isShadow()) {
         return true;
      }

      if (!target.apply(train)) {
         return false;
      }

      ((RailwaySavedDataDuck)savedData).railway$getShadowTrains().remove(train.id);
      ((RailwaySavedDataDuck)savedData).railways$getShadowKeys().remove(shadowTrain.railways$getShadowKey());
      shadowTrain.railways$clearShadow();
      Create.RAILWAYS.addTrain(train);
      savedData.setDirty();
      CatnipServices.NETWORK.sendToAllClients(new AddTrainPacket(train));
      train.status.displayInformation("railways.shadow_realm.restored", true, new Object[0]);
      return true;
   }

   public record RestorationTarget(Level level, BlockPos pos, BezierTrackPointLocation bezier, boolean bezierDirection, Vec3 lookAngle) {
      public boolean apply(Train train) {
         if (!TrainRelocator.relocate(train, this.level, this.pos, this.bezier, this.bezierDirection, this.lookAngle, false)) {
            return false;
         }

         train.carriages.forEach(c -> c.forEachPresentEntity(e -> {
            e.nonDamageTicks = 10;
            CatnipServices.NETWORK.sendToAllClients(new ContraptionRelocationPacket(e.getId()));
         }));
         return true;
      }
   }
}

package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.railwayteam.railways.compat.journeymap.UsernameUtils;
import com.railwayteam.railways.multiloader.ClientCommands;
import com.simibubi.create.content.contraptions.ContraptionHandlerClient;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import net.createmod.catnip.data.Couple;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.Action;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class IdentifyTrainCommand {
   public static ArgumentBuilder<SharedSuggestionProvider, ?> register() {
      return ((LiteralArgumentBuilder)ClientCommands.literal("identify_train").requires(cs -> cs.hasPermission(0)))
         .executes(ctx -> identify((SharedSuggestionProvider)ctx.getSource()));
   }

   private static int identify(SharedSuggestionProvider source) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null) {
         Couple<Vec3> rayInputs = ContraptionHandlerClient.getRayInputs(mc.player);
         Vec3 origin = (Vec3)rayInputs.getFirst();
         Vec3 target = (Vec3)rayInputs.getSecond();
         AABB aabb = new AABB(origin, target);

         for (CarriageContraptionEntity contraptionEntity : mc.level.getEntitiesOfClass(CarriageContraptionEntity.class, aabb)) {
            if (ContraptionHandlerClient.rayTraceContraption(origin, target, contraptionEntity) != null) {
               Train train = contraptionEntity.getCarriage().train;
               MutableComponent msg = Component.literal("Targeted train: '")
                  .append(train.name)
                  .append("' ")
                  .append(
                     Component.literal(train.id.toString().substring(0, 5) + "[...]")
                        .withStyle(
                           Style.EMPTY.withColor(ChatFormatting.GRAY).withHoverEvent(new HoverEvent(Action.SHOW_TEXT, Component.literal(train.id.toString())))
                        )
                  );
               if (train.owner != null) {
                  msg.append(" (owned by '" + UsernameUtils.INSTANCE.getName(train.owner) + "')");
               }

               msg.append(
                  Component.literal(" [Copy ID]")
                     .withStyle(
                        Style.EMPTY
                           .withColor(ChatFormatting.GOLD)
                           .withClickEvent(new ClickEvent(net.minecraft.network.chat.ClickEvent.Action.COPY_TO_CLIPBOARD, train.id.toString()))
                     )
               );
               ClientCommands.sendSuccess(source, msg);
               return 1;
            }
         }

         ClientCommands.sendFailure(source, Component.literal("No train found at your crosshair"));
         return 0;
      } else {
         return 0;
      }
   }
}

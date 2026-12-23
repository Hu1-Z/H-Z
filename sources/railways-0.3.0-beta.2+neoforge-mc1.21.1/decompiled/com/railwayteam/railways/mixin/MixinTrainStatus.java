package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainStatus;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.Action;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TrainStatus.class)
public class MixinTrainStatus {
   @Shadow(remap = false)
   Train train;

   @WrapOperation(
      method = "displayInformation",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/chat/MutableComponent;withStyle(Lnet/minecraft/ChatFormatting;)Lnet/minecraft/network/chat/MutableComponent;"
      )
   )
   private MutableComponent addPositionInfo(MutableComponent instance, ChatFormatting format, Operation<MutableComponent> original) {
      CarriageBogey bogey = ((Carriage)this.train.carriages.get(0)).leadingBogey();
      Vec3 pos = bogey.getAnchorPosition();
      if (pos != null) {
         pos = pos.scale(10.0);
         pos = new Vec3(Math.round(pos.x()), Math.round(pos.y()), Math.round(pos.z())).scale(0.1);
      }

      ResourceKey<Level> dimension = bogey.getDimension();
      instance = (MutableComponent)original.call(new Object[]{instance, format});
      Style style = instance.getStyle()
         .withHoverEvent(
            new HoverEvent(Action.SHOW_TEXT, Component.literal((pos == null ? "???" : pos) + " [" + (dimension == null ? "???" : dimension.location()) + "]"))
         );
      return instance.setStyle(style);
   }
}

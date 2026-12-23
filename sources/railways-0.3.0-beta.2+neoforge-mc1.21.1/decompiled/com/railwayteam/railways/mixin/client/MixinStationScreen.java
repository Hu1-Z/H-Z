package com.railwayteam.railways.mixin.client;

import com.google.common.collect.ImmutableList;
import com.railwayteam.railways.mixin_interfaces.ILimited;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.util.packet.StationLimitPacket;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainIconType;
import com.simibubi.create.content.trains.station.AbstractStationScreen;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.content.trains.station.StationScreen;
import com.simibubi.create.content.trains.station.TrainEditPacket.Serverbound;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import com.simibubi.create.foundation.gui.widget.TooltipArea;
import java.util.ArrayList;
import java.util.List;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = StationScreen.class, remap = false)
public abstract class MixinStationScreen extends AbstractStationScreen {
   @Shadow
   private EditBox trainNameBox;
   @Unique
   private Checkbox railways$limitCheckbox;
   @Unique
   private List<ResourceLocation> railways$iconTypes;
   @Unique
   private ScrollInput railways$iconTypeScroll;

   private MixinStationScreen(StationBlockEntity te, GlobalStation station) {
      super(te, station);
   }

   @Inject(method = "init", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/station/StationScreen;tickTrainDisplay()V"), remap = true)
   private void railways$initCheckbox(CallbackInfo ci) {
      int x = this.guiLeft;
      int y = this.guiTop;
      boolean limitEnabled = this.station != null && ((ILimited)this.station).isLimitEnabled();
      int checkboxX = x + 100;
      int checkboxY = y + 103;
      this.railways$limitCheckbox = Checkbox.builder(
            Component.translatable("railways.station.train_limit").withStyle(ChatFormatting.WHITE), Minecraft.getInstance().font
         )
         .pos(checkboxX, checkboxY)
         .selected(limitEnabled)
         .onValueChange((checkbox, selected) -> CRPackets.PACKETS.send(new StationLimitPacket(this.blockEntity.getBlockPos(), selected)))
         .build();
      this.addRenderableWidget(this.railways$limitCheckbox);
      this.addRenderableOnly(
         new TooltipArea(checkboxX, checkboxY, 55, 16)
            .withTooltip(
               ImmutableList.of(
                  Component.translatable("railways.station.train_limit.tooltip.1").withStyle(ChatFormatting.GRAY),
                  Component.translatable("railways.station.train_limit.tooltip.2").withStyle(ChatFormatting.GRAY)
               )
            )
      );
      this.railways$iconTypes = new ArrayList<>(TrainIconType.REGISTRY.keySet());
      this.railways$iconTypeScroll = new ScrollInput(x + 4, y + 17, 160, 14)
         .withRange(0, this.railways$iconTypes.size())
         .inverted()
         .titled(Component.literal("Train Icon").withStyle(s -> s.withColor(16777215)))
         .calling(idx -> {
            Train imminentTrain = this.getImminent();
            if (imminentTrain != null) {
               ResourceLocation iconId = this.railways$iconTypes.get(idx);
               TrainIconType iconType = TrainIconType.byId(iconId);
               imminentTrain.icon = iconType;
               CatnipServices.NETWORK.sendToServer(new Serverbound(imminentTrain.id, imminentTrain.name.getString(), iconId, imminentTrain.mapColorIndex));
            }
         });
      this.railways$iconTypeScroll.active = false;
   }

   @Inject(method = "tickTrainDisplay", at = @At("HEAD"))
   private void railways$tickIconScroll(CallbackInfo ci) {
      if (this.railways$iconTypeScroll != null) {
         Train train = (Train)this.displayedTrain.get();
         if (train == null) {
            if (this.railways$iconTypeScroll.active) {
               this.railways$iconTypeScroll.active = false;
               this.removeWidget(this.railways$iconTypeScroll);
            }

            Train imminentTrain = this.getImminent();
            if (imminentTrain != null) {
               this.railways$iconTypeScroll.active = true;
               int idx = this.railways$iconTypes.indexOf(imminentTrain.icon.getId());
               if (idx >= 0) {
                  this.railways$iconTypeScroll.setState(idx);
               }

               this.addRenderableWidget(this.railways$iconTypeScroll);
            }
         }
      }
   }
}

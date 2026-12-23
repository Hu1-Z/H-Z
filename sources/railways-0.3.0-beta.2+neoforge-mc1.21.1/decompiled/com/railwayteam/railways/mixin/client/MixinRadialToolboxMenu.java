package com.railwayteam.railways.mixin.client;

import com.railwayteam.railways.content.conductor.toolbox.MountedToolbox;
import com.railwayteam.railways.content.conductor.toolbox.MountedToolboxDisposeAllPacket;
import com.railwayteam.railways.content.conductor.toolbox.MountedToolboxEquipPacket;
import com.railwayteam.railways.registry.CRPackets;
import com.simibubi.create.content.equipment.toolbox.RadialToolboxMenu;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import com.simibubi.create.content.equipment.toolbox.RadialToolboxMenu.State;
import net.createmod.catnip.gui.AbstractSimiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RadialToolboxMenu.class, remap = false)
public abstract class MixinRadialToolboxMenu extends AbstractSimiScreen {
   @Shadow
   private ToolboxBlockEntity selectedBox;
   @Shadow
   private boolean scrollMode;
   @Shadow
   private int scrollSlot;
   @Shadow
   private int hoveredSlot;
   @Shadow
   private State state;

   @Inject(method = "lambda$removed$0", at = @At("HEAD"), cancellable = true)
   private static void railways$sendConductorToolboxDisposeAllPacketsToAll(ToolboxBlockEntity te, CallbackInfo ci) {
      if (te instanceof MountedToolbox mounted) {
         CRPackets.PACKETS.send(new MountedToolboxDisposeAllPacket(mounted.getParent()));
         ci.cancel();
      }
   }

   @Inject(
      method = "removed",
      remap = true,
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/equipment/toolbox/ToolboxDisposeAllPacket;<init>(Lnet/minecraft/core/BlockPos;)V",
         remap = true
      ),
      cancellable = true
   )
   private void railways$sendConductorToolboxDisposeAllPacket(CallbackInfo ci) {
      if (this.selectedBox instanceof MountedToolbox mounted) {
         CRPackets.PACKETS.send(new MountedToolboxDisposeAllPacket(mounted.getParent()));
         ci.cancel();
      }
   }

   @Inject(
      method = "removed",
      remap = true,
      at = {
            @At(
               value = "INVOKE",
               target = "Lcom/simibubi/create/content/equipment/toolbox/ToolboxEquipPacket;<init>(Lnet/minecraft/core/BlockPos;II)V",
               ordinal = 1,
               remap = true
            ),
            @At(
               value = "INVOKE",
               target = "Lcom/simibubi/create/content/equipment/toolbox/ToolboxEquipPacket;<init>(Lnet/minecraft/core/BlockPos;II)V",
               ordinal = 2,
               remap = true
            )
      },
      cancellable = true
   )
   private void railways$sendConductorToolboxEquipPacketOnRemove(CallbackInfo ci) {
      if (this.selectedBox instanceof MountedToolbox mounted) {
         int selected = this.scrollMode ? this.scrollSlot : this.hoveredSlot;
         int hotbarSlot = this.minecraft.player.getInventory().selected;
         CRPackets.PACKETS.send(new MountedToolboxEquipPacket(mounted.getParent(), selected, hotbarSlot));
         ci.cancel();
      }
   }

   @Inject(
      method = "mouseClicked",
      remap = true,
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/equipment/toolbox/ToolboxEquipPacket;<init>(Lnet/minecraft/core/BlockPos;II)V",
         remap = true
      ),
      cancellable = true
   )
   private void railways$sendConductorToolboxEquipPacketOnClick(CallbackInfoReturnable<Boolean> cir) {
      if (this.selectedBox instanceof MountedToolbox mounted) {
         int selected = this.scrollMode ? this.scrollSlot : this.hoveredSlot;
         int hotbarSlot = this.minecraft.player.getInventory().selected;
         CRPackets.PACKETS.send(new MountedToolboxEquipPacket(mounted.getParent(), selected, hotbarSlot));
         this.state = State.SELECT_BOX;
         cir.setReturnValue(true);
      }
   }
}

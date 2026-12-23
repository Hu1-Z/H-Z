package com.tacz.guns.client.gameplay;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.animation.statemachine.AnimationStateMachine;
import com.tacz.guns.api.event.common.GunFireSelectEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.client.sound.SoundPlayManager;
import com.tacz.guns.network.message.ClientMessagePlayerFireSelect;
import com.tacz.guns.resource.modifier.AttachmentPropertyManager;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public class LocalPlayerFireSelect {
   private final LocalPlayerDataHolder data;
   private final LocalPlayer player;

   public LocalPlayerFireSelect(LocalPlayerDataHolder data, LocalPlayer player) {
      this.data = data;
      this.player = player;
   }

   public void fireSelect() {
      if (!this.data.clientStateLock && !this.data.isCharging) {
         ItemStack mainHandItem = this.player.getMainHandItem();
         if (mainHandItem.getItem() instanceof IGun iGun) {
            if (!((GunFireSelectEvent)NeoForge.EVENT_BUS.post(new GunFireSelectEvent(this.player, this.player.getMainHandItem(), LogicalSide.CLIENT)))
               .isCanceled()) {
               TimelessAPI.getGunDisplay(mainHandItem).ifPresent(gunIndex -> {
                  SoundPlayManager.playFireSelectSound(this.player, gunIndex);
                  PacketDistributor.sendToServer(ClientMessagePlayerFireSelect.INSTANCE, new CustomPacketPayload[0]);
                  if (iGun instanceof AbstractGunItem logicGun) {
                     logicGun.fireSelect(null, mainHandItem);
                  }

                  AttachmentPropertyManager.postChangeEvent(this.player, mainHandItem);
                  AnimationStateMachine<?> animationStateMachine = gunIndex.getAnimationStateMachine();
                  if (animationStateMachine != null) {
                     animationStateMachine.trigger("fire_select");
                  }
               });
            }
         }
      }
   }
}

package com.raiiiden.fracturepoint.client;

import com.raiiiden.fracturepoint.client.gui.PlateHitFeedback;
import com.raiiiden.fracturepoint.client.gui.VisorWeather;
import com.raiiiden.fracturepoint.client.hand.PhantomHand;
import com.raiiiden.fracturepoint.client.hand.VisorAnimations;
import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.packengine.client.PackEngineRig;
import com.raiiiden.packengine.client.anim.ThirdPersonAnimations;
import com.raiiiden.packengine.common.item.PackEngineItem;
import net.minecraft.client.Minecraft;

public final class ClientPackets {
   private ClientPackets() {
   }

   public static void handle(Object message) {
      if (message instanceof FPNetwork.BatteryLevel level) {
         VisionClient.setLiveEnergy(level.energy());
      } else if (message instanceof FPNetwork.VisionOff) {
         VisionClient.forceOff();
      } else if (message instanceof FPNetwork.PlateHit hit) {
         PlateHitFeedback.hit(hit.front(), hit.strength(), hit.broke());
      } else if (message instanceof FPNetwork.VisionState state) {
         VisionClient.setGlowing(state.entityId(), state.on());
      } else if (message instanceof FPNetwork.VisorWiped wiped) {
         VisorWeather.playWipe(wiped.entityId());
      } else if (message instanceof FPNetwork.VisorAnimation animation) {
         VisorAnimations.start(animation.entityId(), animation.open(), animation.toggleTick());
      } else if (message instanceof FPNetwork.Phantom phantom) {
         boolean local = Minecraft.getInstance().player != null && Minecraft.getInstance().player.getId() == phantom.entityId();
         if (phantom.stack().isEmpty()) {
            if (local) {
               PhantomHand.clear();
            }

            ThirdPersonAnimations.stop(phantom.entityId());
            PackEngineRig.stopOn(phantom.entityId());
         } else {
            if (local) {
               PhantomHand.start(phantom.stack(), phantom.animation(), phantom.duration());
            }

            if (phantom.stack().getItem() instanceof PackEngineItem item) {
               if (item.getDefinition().autoThirdPerson() != null) {
                  PackEngineRig.playOn(phantom.entityId(), item, phantom.animation(), 2);
               } else {
                  ThirdPersonAnimations.play(phantom.entityId(), item, phantom.animation());
               }
            }
         }
      }
   }
}

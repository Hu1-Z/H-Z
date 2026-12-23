package com.tacz.guns.api.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.bus.api.Event;

public class BeforeRenderHandEvent extends Event {
   private final PoseStack poseStack;

   public BeforeRenderHandEvent(PoseStack poseStack) {
      this.poseStack = poseStack;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }
}

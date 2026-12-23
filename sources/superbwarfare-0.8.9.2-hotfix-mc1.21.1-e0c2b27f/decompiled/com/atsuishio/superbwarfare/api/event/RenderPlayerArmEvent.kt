package com.atsuishio.superbwarfare.api.event

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.item.ItemDisplayContext
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.ICancellableEvent
import org.jetbrains.annotations.ApiStatus.AvailableSince
import software.bernie.geckolib.cache.object.GeoBone

@AvailableSince("0.8.7.1")
public class RenderPlayerArmEvent(localPlayer: LocalPlayer,
      transformType: ItemDisplayContext,
      stack: PoseStack,
      arm: HumanoidArm,
      bone: GeoBone,
      currentBuffer: MultiBufferSource,
      renderType: RenderType,
      packedLightIn: Int,
      useOldHandRender: Boolean
   )
   : Event,
   ICancellableEvent {
   public final val localPlayer: LocalPlayer
   public final val transformType: ItemDisplayContext
   public final val stack: PoseStack
   public final val arm: HumanoidArm
   public final val bone: GeoBone
   public final val currentBuffer: MultiBufferSource
   public final val renderType: RenderType
   public final val packedLightIn: Int

   public final val useOldHandRender: Boolean
      public final get() {
         return this.useOldHandRender
      }


   init {
      this.localPlayer = localPlayer
      this.transformType = transformType
      this.stack = stack
      this.arm = arm
      this.bone = bone
      this.currentBuffer = currentBuffer
      this.renderType = renderType
      this.packedLightIn = packedLightIn
      this.useOldHandRender = useOldHandRender
   }
}

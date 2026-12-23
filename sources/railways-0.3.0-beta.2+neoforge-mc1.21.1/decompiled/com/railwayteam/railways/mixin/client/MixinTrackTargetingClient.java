package com.railwayteam.railways.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.switches.TrackSwitchDebugVisualizer;
import com.railwayteam.railways.util.CustomTrackOverlayRendering;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import com.simibubi.create.content.trains.track.TrackTargetingClient;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TrackTargetingClient.class, remap = false)
public abstract class MixinTrackTargetingClient {
   @Shadow
   static EdgePointType<?> lastType;
   @Shadow
   static BlockPos lastHovered;
   @Shadow
   static boolean lastDirection;
   @Shadow
   static BezierTrackPointLocation lastHoveredBezierSegment;

   @Inject(
      method = "render",
      at = @At(
         value = "FIELD",
         opcode = 178,
         target = "Lcom/simibubi/create/content/trains/track/TrackTargetingClient;lastType:Lcom/simibubi/create/content/trains/graph/EdgePointType;",
         ordinal = 0
      ),
      cancellable = true
   )
   private static void renderCustom(PoseStack ms, SuperRenderTypeBuffer buffer, Vec3 camera, CallbackInfo ci) {
      if (CustomTrackOverlayRendering.CUSTOM_OVERLAYS.containsKey(lastType)) {
         Minecraft mc = Minecraft.getInstance();
         BlockPos pos = lastHovered;
         int light = LevelRenderer.getLightColor(mc.level, pos);
         AxisDirection direction = lastDirection ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE;
         ms.pushPose();
         TransformStack.of(ms).translate(Vec3.atLowerCornerOf(pos).subtract(camera));
         CustomTrackOverlayRendering.renderOverlay(
            mc.level, pos, direction, lastHoveredBezierSegment, ms, buffer, light, OverlayTexture.NO_OVERLAY, lastType, 1.0625F
         );
         ms.popPose();
         ci.cancel();
      }
   }

   @Inject(method = "render", at = @At("HEAD"))
   private static void renderSwitchHints(PoseStack ms, SuperRenderTypeBuffer buffer, Vec3 camera, CallbackInfo ci) {
      TrackSwitchDebugVisualizer.visualizePotentialLocations();
   }
}

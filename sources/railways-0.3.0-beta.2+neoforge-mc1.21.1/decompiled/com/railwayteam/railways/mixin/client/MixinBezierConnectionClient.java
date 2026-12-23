package com.railwayteam.railways.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.mixin_interfaces.IMonorailBezier;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackRenderer;
import com.simibubi.create.content.trains.track.BezierConnection.Segment;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = BezierConnection.class, remap = false)
public abstract class MixinBezierConnectionClient implements IMonorailBezier {
   private IMonorailBezier.MonorailAngles[] bakedMonorails;

   @Shadow
   public abstract int getSegmentCount();

   @OnlyIn(Dist.CLIENT)
   @Override
   public IMonorailBezier.MonorailAngles[] getBakedMonorails() {
      if (this.bakedMonorails != null) {
         return this.bakedMonorails;
      }

      int segmentCount = this.getSegmentCount();
      this.bakedMonorails = new IMonorailBezier.MonorailAngles[segmentCount + 1];
      Couple<Vec3> previousOffsets = null;

      for (Segment segment : (BezierConnection)this) {
         int i = segment.index;
         boolean end = i == 0 || i == segmentCount;
         IMonorailBezier.MonorailAngles angles = this.bakedMonorails[i] = new IMonorailBezier.MonorailAngles();
         Vec3 mainGirder = segment.position;
         Vec3 upNormal = segment.derivative.normalize().cross(segment.normal);
         Vec3 firstGirderOffset = upNormal.scale(0.5);
         Vec3 secondGirderOffset = upNormal.scale(-0.625);
         Vec3 mainTop = segment.position.add(firstGirderOffset);
         Vec3 mainBottom = mainTop.add(secondGirderOffset);
         angles.lightPosition = BlockPos.containing(mainGirder);
         Couple<Vec3> offsets = Couple.create(mainTop, mainBottom);
         if (previousOffsets == null) {
            previousOffsets = offsets;
         } else {
            angles.beam = null;
            angles.beamCaps = Couple.create(null, null);
            float scale = end ? 2.3F : 2.2F;
            Vec3 currentBeam = ((Vec3)offsets.getFirst()).add((Vec3)offsets.getSecond()).scale(0.5);
            Vec3 previousBeam = ((Vec3)previousOffsets.getFirst()).add((Vec3)previousOffsets.getSecond()).scale(0.5);
            Vec3 beamDiff = currentBeam.subtract(previousBeam);
            Vec3 beamAngles = TrackRenderer.getModelAngles(segment.normal, beamDiff);
            PoseStack poseStack = new PoseStack();
            ((PoseTransformStack)((PoseTransformStack)((PoseTransformStack)((PoseTransformStack)TransformStack.of(poseStack).translate(previousBeam))
                        .rotateY((float)beamAngles.y))
                     .rotateX((float)beamAngles.x))
                  .rotateZ((float)beamAngles.z))
               .translate(0.0F, 0.125F + (segment.index % 2 == 0 ? 1 : -1) / 2048.0F - 9.765625E-4F, -0.03125F)
               .scale(1.0F, 1.0F, (float)beamDiff.length() * scale);
            angles.beam = poseStack.last();

            for (boolean top : Iterate.trueAndFalse) {
               Vec3 current = (Vec3)offsets.get(top);
               Vec3 previous = (Vec3)previousOffsets.get(top);
               Vec3 diff = current.subtract(previous);
               Vec3 capAngles = TrackRenderer.getModelAngles(segment.normal, diff);
               poseStack = new PoseStack();
               ((PoseTransformStack)((PoseTransformStack)((PoseTransformStack)((PoseTransformStack)((PoseTransformStack)TransformStack.of(poseStack)
                                 .translate(previous))
                              .rotateY((float)capAngles.y))
                           .rotateX((float)capAngles.x))
                        .rotateZ((float)capAngles.z))
                     .translate(0.0F, 0.125F + (segment.index % 2 == 0 ? 1 : -1) / 2048.0F - 9.765625E-4F, -0.03125F)
                     .rotateZ(0.0F))
                  .scale(1.0F, 1.0F, (float)diff.length() * scale);
               angles.beamCaps.set(top, poseStack.last());
            }

            previousOffsets = offsets;
         }
      }

      return this.bakedMonorails;
   }
}

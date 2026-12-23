package com.railwayteam.railways.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.railwayteam.railways.mixin_interfaces.IMonorailBezier;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackVisual;
import com.simibubi.create.foundation.render.SpecialModels;
import dev.engine_room.flywheel.api.instance.InstancerProvider;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(targets = "com.simibubi.create.content.trains.track.TrackVisual$BezierTrackVisual", remap = false)
public abstract class MixinTrackVisual$BezierTrackVisual {
   @Mutable
   @Shadow(remap = false)
   @Final
   private TransformedInstance[] ties;
   @Shadow(remap = false)
   @Final
   @Mutable
   private TransformedInstance[] right;
   @Shadow(remap = false)
   @Final
   @Mutable
   private TransformedInstance[] left;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void addActualMonorail(TrackVisual trackInstance, BezierConnection bc, CallbackInfo ci) {
      if (bc.getMaterial().trackType == CRTrackMaterials.CRTrackType.MONORAIL) {
         for (TransformedInstance instance : this.right) {
            instance.delete();
         }

         for (TransformedInstance instance : this.ties) {
            instance.delete();
         }

         for (TransformedInstance instance : this.left) {
            instance.delete();
         }

         BlockPos visualPos = ((AccessorTrackVisual)trackInstance).railways$getVisualPos();
         PoseStack pose = new PoseStack();
         ((PoseTransformStack)TransformStack.of(pose).translate(visualPos)).nudge((int)((BlockPos)bc.bePositions.getFirst()).asLong());
         IMonorailBezier.MonorailAngles[] monorails = ((IMonorailBezier)bc).getBakedMonorails();
         this.right = new TransformedInstance[monorails.length - 1];
         this.ties = new TransformedInstance[monorails.length - 1];
         this.left = new TransformedInstance[monorails.length - 1];
         TransformedInstance[] top = this.right;
         TransformedInstance[] middle = this.ties;
         TransformedInstance[] bottom = this.left;
         InstancerProvider provider = ((AccessorAbstractVisual)trackInstance).railways$getInstancerProvider();
         provider.instancer(InstanceTypes.TRANSFORMED, SpecialModels.smoothLit(CRBlockPartials.MONORAIL_SEGMENT_TOP)).createInstances(top);
         provider.instancer(InstanceTypes.TRANSFORMED, SpecialModels.smoothLit(CRBlockPartials.MONORAIL_SEGMENT_MIDDLE)).createInstances(middle);
         provider.instancer(InstanceTypes.TRANSFORMED, SpecialModels.smoothLit(CRBlockPartials.MONORAIL_SEGMENT_BOTTOM)).createInstances(bottom);

         for (int i = 1; i < monorails.length; i++) {
            IMonorailBezier.MonorailAngles segment = monorails[i];
            int modelIndex = i - 1;
            Pose beamTransform = segment.beam;
            middle[modelIndex].setTransform(pose).mul(beamTransform).setChanged();

            for (boolean isTop : Iterate.trueAndFalse) {
               Pose beamCapTransform = (Pose)segment.beamCaps.get(isTop);
               (isTop ? top : bottom)[modelIndex].setTransform(pose).mul(beamCapTransform).setChanged();
            }
         }
      }
   }
}

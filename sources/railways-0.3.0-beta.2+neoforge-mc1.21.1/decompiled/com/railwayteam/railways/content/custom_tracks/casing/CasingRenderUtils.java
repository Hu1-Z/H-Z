package com.railwayteam.railways.content.custom_tracks.casing;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.railwayteam.railways.util.MathUtils;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.BezierConnection.Segment;
import com.simibubi.create.content.trains.track.BezierConnection.SegmentAngles;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import com.simibubi.create.foundation.render.SpecialModels;
import dev.engine_room.flywheel.api.instance.InstancerProvider;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public abstract class CasingRenderUtils {
   private static final HashMap<Pair<PartialModel, Block>, PartialModel> reTexturedModels = new HashMap<>();

   public static void clearModelCache() {
      reTexturedModels.clear();
      CRBlockPartials.registerCasingSpecs();
      Minecraft.getInstance().levelRenderer.allChanged();
   }

   public static PartialModel reTexture(PartialModel model, Block block) {
      Pair<PartialModel, Block> key = Pair.of(model, block);
      if (!reTexturedModels.containsKey(key)) {
         BlockState slabState = block.defaultBlockState();
         BakedModel slabModel = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(slabState);
         BakedModel texturedCasing = new SpriteCopyingBakedModel(model.get(), slabModel, slabState);
         PartialModel texturedPartial = RuntimeFakePartialModel.make(Railways.asResource("runtime_casing"), texturedCasing);
         reTexturedModels.put(key, texturedPartial);
         return texturedPartial;
      } else {
         return reTexturedModels.get(key);
      }
   }

   public static void renderBezierCasings(PoseStack ms, Level level, PartialModel texturedPartial, BlockState state, VertexConsumer vb, BezierConnection bc) {
      int heightDiff = Math.abs(((BlockPos)bc.bePositions.get(false)).getY() - ((BlockPos)bc.bePositions.get(true)).getY());
      double shiftDown = ((IHasTrackCasing)bc).isAlternate() && heightDiff > 0 ? -0.25 : 0.0;
      if (heightDiff / bc.getLength() <= 0.13333333333333333) {
         for (Vec3 pos : casingPositions(bc)) {
            ms.pushPose();
            BlockPos tePosition = (BlockPos)bc.bePositions.getFirst();
            int light = LevelRenderer.getLightColor(level, BlockPos.containing(pos).offset(tePosition));
            ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(texturedPartial, state).translate(pos.x, pos.y, pos.z))
                     .translate(0.0, shiftDown, 0.0))
                  .scale(1.001F))
               .light(light)
               .renderInto(ms, vb);
            ms.popPose();
         }
      } else {
         ms.pushPose();
         BlockPos tePosition = (BlockPos)bc.bePositions.getFirst();
         SegmentAngles segment = bc.getBakedSegments();
         int len = segment.tieTransform.length;
         TransformStack.of(ms).nudge((int)tePosition.asLong());

         for (int i = 1; i < len; i++) {
            if (i % 2 != 0) {
               BlockPos lightPos = segment.lightPosition[i];
               int light = LevelRenderer.getLightColor(level, lightPos.offset(tePosition));
               Pose tiePose = segment.tieTransform[i];
               Matrix4f pose = MathUtils.copy(tiePose.pose());
               pose.translate(new Vector3f(0.0F, i % 4 * 0.001F, 0.0F));
               ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(texturedPartial, state).mulPose(pose))
                           .mulNormal(tiePose.normal()))
                        .translate(0.0, shiftDown, 0.0))
                     .scale(1.02F))
                  .light(light)
                  .renderInto(ms, vb);
               TrackType trackType = bc.getMaterial().trackType;
               if (trackType != CRTrackMaterials.CRTrackType.WIDE_GAUGE) {
                  for (boolean first : Iterate.trueAndFalse) {
                     Pose transform = (Pose)segment.railTransforms[i].get(first);
                     Matrix4f pose2 = MathUtils.copy(transform.pose());
                     pose2.translate(new Vector3f(0.0F, i % 4 * 0.001F, 0.0F));
                     ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(texturedPartial, state).mulPose(pose2))
                              .mulNormal(transform.normal()))
                           .translate(-0.5 + (trackType == CRTrackMaterials.CRTrackType.NARROW_GAUGE ? (first ? 0.5 : -0.5) : 0.0), shiftDown, 0.0))
                        .light(light)
                        .renderInto(ms, vb);
                  }
               } else {
                  for (boolean first : Iterate.trueAndFalse) {
                     for (boolean inner : Iterate.trueAndFalse) {
                        Pose transform = (Pose)segment.railTransforms[i].get(first);
                        Matrix4f pose2 = MathUtils.copy(transform.pose());
                        pose2.translate(new Vector3f(0.0F, i % 4 * 0.001F, 0.0F));
                        ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(texturedPartial, state).mulPose(pose2))
                                 .mulNormal(transform.normal()))
                              .translate((first ? -0.953125 : -0.03125) + (inner ? 0 : (first ? 1 : -1)), shiftDown, 0.0))
                           .light(light)
                           .renderInto(ms, vb);
                     }
                  }
               }
            }
         }

         ms.popPose();
      }
   }

   public static List<Vec3> casingPositions(BezierConnection bc) {
      List<Vec3> positions = new ArrayList<>();
      List<int[]> takenPositions = new ArrayList<>();

      for (Segment segment : bc) {
         double factor = 1.3;
         if (bc.getMaterial().trackType == CRTrackMaterials.CRTrackType.WIDE_GAUGE) {
            factor += 0.5;
         } else if (bc.getMaterial().trackType == CRTrackMaterials.CRTrackType.NARROW_GAUGE) {
            factor -= 0.4375;
         }

         Vec3 pos1 = segment.position.add(segment.normal.scale(factor));
         Vec3 pos2 = segment.position.add(segment.normal.scale(-factor));
         float steps = 4.0F;
         Vec3 stepVec = pos1.vectorTo(pos2).scale(1.0F / steps);
         Vec3 curPos = pos1;

         for (int i = 0; i <= steps; i++) {
            int x = (int)Math.floor(curPos.x);
            int z = (int)Math.floor(curPos.z);
            if (takenPositions.stream().noneMatch(pos -> pos[0] == x && pos[1] == z)) {
               takenPositions.add(new int[]{x, z});
               positions.add(new Vec3(x, curPos.y - 0.1875, z));
            }

            curPos = curPos.add(stepVec);
         }
      }

      return positions.stream().toList();
   }

   public static TransformedInstance makeCasingInstance(PartialModel baseModel, Block casingBlock, InstancerProvider instancerProvider) {
      PartialModel texturedPartial = reTexture(baseModel, casingBlock);
      return (TransformedInstance)instancerProvider.instancer(InstanceTypes.TRANSFORMED, SpecialModels.smoothLit(texturedPartial)).createInstance();
   }
}

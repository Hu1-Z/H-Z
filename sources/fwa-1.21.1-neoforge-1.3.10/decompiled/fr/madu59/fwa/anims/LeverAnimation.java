package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import fr.madu59.fwa.compat.ModCompat;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.rendering.AnimationRenderer;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Backport;
import fr.madu59.fwa.utils.Curves;
import fr.madu59.fwa.utils.ModelSplitHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class LeverAnimation extends Animation {
   private RandomSource random;
   private BakedModel model;
   private ModelSplitHelper.Lever lever;
   private Direction facing;
   private AttachFace face;

   public LeverAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
   }

   @Override
   public void updateModel() {
      this.random = RandomSource.create(this.defaultState.getSeed(this.position));
      this.model = Minecraft.getInstance().getBlockRenderer().getBlockModel(this.defaultState);
      this.facing = (Direction)this.defaultState.getValue(BlockStateProperties.HORIZONTAL_FACING);
      this.face = (AttachFace)this.defaultState.getValue(BlockStateProperties.ATTACH_FACE);
      List<BakedQuad> quads = new ArrayList<>();

      for (Direction dir : Direction.values()) {
         quads.addAll(this.model.getQuads(this.defaultState, dir, this.random));
      }

      quads.addAll(this.model.getQuads(this.defaultState, null, this.random));
      this.lever = this.splitLeverQuads(quads, this.facing, this.face);
   }

   @Override
   public double getAnimDuration() {
      return 5.0 / SettingsManager.LEVER_SPEED.getValue();
   }

   @Override
   public <T extends Enum<T>> T getCurve() {
      return (T)SettingsManager.LEVER_EASING.getValue();
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.LEVER_STATE.getValue();
   }

   @Override
   public BlockState getDefaultState(BlockState state) {
      return (BlockState)state.setValue(BlockStateProperties.POWERED, false);
   }

   public boolean shouldReverseAnimation() {
      return ModCompat.isCopperativeLoaded();
   }

   private double getStartAngle(boolean isOpen) {
      if (!isOpen) {
         return 0.0;
      } else {
         return this.shouldReverseAnimation() ? -90.0 : 90.0;
      }
   }

   private double getAngle(double nowTick, Direction facing) {
      double angle1 = this.getStartAngle(this.oldIsOpen);
      double angle2 = this.getStartAngle(this.newIsOpen);
      double finalAngle = angle1 + (angle2 - angle1) * Curves.ease(this.getProgress(nowTick), this.getCurve());
      if (facing == Direction.NORTH || facing == Direction.EAST) {
         finalAngle = -finalAngle;
      }

      return finalAngle;
   }

   @Override
   public void render(AnimationRenderingContext context) {
      PoseStack poseStack = context.getPoseStack();
      int light = this.getLight();
      Pose pose = poseStack.last().copy();

      for (int i = 0; i < this.lever.baseQuadList().size(); i++) {
         AnimationRenderer.renderQuad(pose, this.lever.baseQuadList().get(i), 1.0F, 1.0F, 1.0F, 1.0F, light, this.getAnimationBlockData());
      }

      double angle = this.getAngle(context.getNowTick(), this.facing);
      float pivotX = 0.5F;
      float pivotY = this.lever.pivot();
      float pivotZ = 0.5F;
      Axis axis = Axis.XP;
      if (this.face == AttachFace.FLOOR) {
         switch (this.facing) {
            case EAST:
            case WEST:
               axis = Axis.ZP;
         }
      } else if (this.face == AttachFace.CEILING) {
         pivotY = 1.0F - pivotY;
         switch (this.facing) {
            case EAST:
            case WEST:
               axis = Axis.ZN;
               break;
            default:
               axis = Axis.XN;
         }
      } else if (this.face == AttachFace.WALL) {
         switch (this.facing) {
            case EAST:
            case WEST:
               axis = Axis.ZP;
               pivotX = this.facing == Direction.WEST ? 1.0F - pivotY : pivotY;
               pivotZ = 0.5F;
               break;
            default:
               axis = Axis.XP;
               pivotX = 0.5F;
               pivotZ = this.facing == Direction.NORTH ? 1.0F - pivotY : pivotY;
         }

         pivotY = 0.5F;
      }

      poseStack.translate(pivotX, pivotY, pivotZ);
      poseStack.mulPose(axis.rotationDegrees((float)angle));
      poseStack.translate(-pivotX, -pivotY, -pivotZ);
      pose = poseStack.last().copy();

      for (int i = 0; i < this.lever.handleQuadList().size(); i++) {
         AnimationRenderer.renderQuad(pose, this.lever.handleQuadList().get(i), 1.0F, 1.0F, 1.0F, 1.0F, light, this.getAnimationBlockData());
      }
   }

   public ModelSplitHelper.Lever splitLeverQuads(List<BakedQuad> quads, Direction facing, AttachFace face) {
      List<BakedQuad> base = new ArrayList<>();
      List<BakedQuad> handle = new ArrayList<>();
      if (SettingsManager.LEVER_SPLIT.getValue() == ModelSplitHelper.splitMethod.MODEL) {
         for (BakedQuad quad : quads) {
            Vector3fc pos1 = Backport.getPos(quad, 0);
            Vector3fc pos2 = Backport.getPos(quad, 1);
            Vector3f edge1 = new Vector3f();
            pos2.sub(pos1, edge1);
            edge1.normalize();
            if (ModelSplitHelper.isAxisAligned(edge1)) {
               base.add(quad);
            } else {
               handle.add(quad);
            }
         }
      } else {
         for (BakedQuad quad : quads) {
            String path = quad.getSprite().contents().name().getPath();
            if ((!path.contains("lever") || path.contains("base") || path.contains("cobblestone") || path.contains("side")) && !path.contains("handle")) {
               base.add(quad);
            } else {
               handle.add(quad);
            }
         }
      }

      float pivot = 0.0625F;
      if (handle.size() > 4) {
         Vector3f middlePoint = null;
         Vector3f handleVector = null;

         for (BakedQuad quad : handle) {
            Vector3f edge1 = new Vector3f();
            Vector3f edge2 = new Vector3f();
            Backport.getPos(quad, 1).sub(Backport.getPos(quad, 0), edge1);
            Backport.getPos(quad, 2).sub(Backport.getPos(quad, 1), edge2);
            if (Math.abs(edge1.lengthSquared() - edge2.lengthSquared()) < 0.001F) {
               middlePoint = ModelSplitHelper.middlePoint(quad);
            } else if (Math.abs(edge1.lengthSquared() - edge2.lengthSquared()) > 0.001F) {
               if (edge1.lengthSquared() > edge2.lengthSquared()) {
                  handleVector = edge1;
               } else {
                  handleVector = edge2;
               }
            }
         }

         if (handleVector != null && middlePoint != null) {
            if (face == AttachFace.FLOOR) {
               float t;
               if (Math.abs(handleVector.z()) < 0.001F) {
                  t = (0.5F - middlePoint.x()) / handleVector.x();
               } else {
                  t = (0.5F - middlePoint.z()) / handleVector.z();
               }

               handleVector.mul(t).add(middlePoint);
               pivot = handleVector.y;
            } else if (face == AttachFace.CEILING) {
               float t;
               if (Math.abs(handleVector.z()) < 0.001F) {
                  t = (0.5F - middlePoint.x()) / handleVector.x();
               } else {
                  t = (0.5F - middlePoint.z()) / handleVector.z();
               }

               handleVector.mul(t).add(middlePoint);
               pivot = 1.0F - handleVector.y;
            } else if (facing.getAxis() == net.minecraft.core.Direction.Axis.X) {
               float t;
               if (Math.abs(handleVector.z()) < 0.001F) {
                  t = (0.5F - middlePoint.y()) / handleVector.y();
               } else {
                  t = (0.5F - middlePoint.z()) / handleVector.z();
               }

               handleVector.mul(t).add(middlePoint);
               if (facing == Direction.WEST) {
                  pivot = 1.0F - handleVector.x;
               } else {
                  pivot = handleVector.x;
               }
            } else {
               float t;
               if (Math.abs(handleVector.y()) < 0.001F) {
                  t = (0.5F - middlePoint.x()) / handleVector.x();
               } else {
                  t = (0.5F - middlePoint.y()) / handleVector.y();
               }

               handleVector.mul(t).add(middlePoint);
               if (facing == Direction.NORTH) {
                  pivot = 1.0F - handleVector.z;
               } else {
                  pivot = handleVector.z;
               }
            }
         }
      }

      return new ModelSplitHelper.Lever(base, handle, pivot);
   }

   public static Vector3f[] getFurthestPair(List<Vector3f> centers) {
      Vector3f point1 = null;
      Vector3f point2 = null;
      float maxDistSq = 0.0F;

      for (int i = 0; i < centers.size(); i++) {
         for (int j = i + 1; j < centers.size(); j++) {
            Vector3f pA = centers.get(i);
            Vector3f pB = centers.get(j);
            float distSq = pA.distanceSquared(pB);
            if (distSq > maxDistSq) {
               maxDistSq = distSq;
               point1 = pA;
               point2 = pB;
            }
         }
      }

      return new Vector3f[]{point1, point2};
   }
}

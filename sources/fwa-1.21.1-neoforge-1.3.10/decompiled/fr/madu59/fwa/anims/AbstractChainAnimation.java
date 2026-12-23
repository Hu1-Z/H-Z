package fr.madu59.fwa.anims;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import fr.madu59.fwa.api.animations.HangingSwing;
import fr.madu59.fwa.api.animations.SwingDrivers;
import fr.madu59.fwa.rendering.AnimationBlockData;
import fr.madu59.fwa.rendering.AnimationRenderer;
import fr.madu59.fwa.rendering.AnimationRenderingContext;
import fr.madu59.fwa.utils.Curves;
import fr.madu59.fwa.utils.SwingingBlockHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public abstract class AbstractChainAnimation extends Animation {
   protected static final float DEG_TO_RAD = (float) (Math.PI / 180.0);
   private int positionHash = 0;
   protected Boolean isLast;
   protected boolean needUpdate = true;
   protected float tiltX = 0.0F;
   protected float tiltZ = 0.0F;
   protected float spin = 0.0F;
   protected final HangingSwing swing = new HangingSwing();
   protected int chainCount = 0;
   protected boolean updateLights = true;
   protected boolean updatePoses = true;
   protected boolean updateModels = true;
   protected long lastFrame = -1L;
   protected int[] lightValues;
   protected Pose[] poses;
   protected BlockState[] states;
   protected BakedQuad[][] quads;
   protected final Quaternionf combined = new Quaternionf();

   public AbstractChainAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
      this.positionHash = position.hashCode();
   }

   public boolean isLast() {
      return Boolean.TRUE.equals(this.isLast);
   }

   @Override
   public boolean isRendering() {
      return this.isLast();
   }

   @Override
   public void updateBoundingBox() {
      this.boundingBox = new AABB(
         Vec3.atCenterOf(this.position).add(-0.5, -0.5, -0.5), Vec3.atCenterOf(this.position.above(this.chainCount)).add(0.5, 0.5, 0.5)
      );
   }

   @Override
   public void updateModel() {
      this.updateModels = true;
   }

   @Override
   public boolean isFinished(double nowTick) {
      return false;
   }

   public void needUpdate() {
      this.needUpdate = true;
   }

   public void update() {
      this.updateChainCount();
      this.updateBoundingBox();
      this.lightValues = new int[this.chainCount];
      this.poses = new Pose[this.chainCount];
      this.states = new BlockState[this.chainCount];
      this.quads = new BakedQuad[this.chainCount][];
      this.updateLights = true;
      this.updatePoses = true;
      this.updateModels = true;
      this.needUpdate = false;
   }

   public void setLast(boolean isLast) {
      if (this.isLast == null || this.isLast != isLast) {
         this.isLast = isLast;
         if (isLast) {
            this.needUpdate();
         }
      }
   }

   protected void updateChainCount() {
      this.chainCount = SwingingBlockHelper.getChainCount(this.position);
   }

   public void updateCache(long frameCount) {
      if (frameCount != this.lastFrame) {
         this.lastFrame = frameCount;
         long random = frameCount + this.positionHash;
         double distance = this.distanceToPlayer();
         if (distance > 16384.0) {
            if (random % 8L == 0L) {
               this.updateLights = true;
            }
         } else if (distance > 4096.0) {
            if (random % 4L == 0L) {
               this.updateLights = true;
            }
         } else if (distance > 256.0) {
            if (random % 2L == 0L) {
               this.updateLights = true;
            }
         } else {
            this.updateLights = true;
         }

         if (distance > 4096.0) {
            if (random % 4L == 0L) {
               this.updatePoses = true;
            }
         } else if (distance > 1024.0) {
            if (random % 2L == 0L) {
               this.updatePoses = true;
            }
         } else {
            this.updatePoses = true;
         }
      }
   }

   public void animate(AnimationRenderingContext context) {
      if (SwingDrivers.getSwing(this.position, this.defaultState, context.getNowTick(), this.swing)) {
         this.tiltX = this.swing.tiltX;
         this.tiltZ = this.swing.tiltZ;
         this.spin = this.swing.spin;
      }
   }

   @Override
   public void render(AnimationRenderingContext context) {
      if (!this.isLast()) {
         if (this.isLast == null) {
            this.update();
         }
      } else {
         if (this.needUpdate) {
            this.update();
         }

         this.updateCache(context.getFrameCount());
         if (this.updatePoses) {
            PoseStack poseStack = new PoseStack();
            float swingScale = 0.7F / (float)Math.sqrt(Math.max(4, this.chainCount) - 3);
            float prevFactor = 0.0F;
            this.animate(context);
            float tiltX = this.tiltX * swingScale * (float) (Math.PI / 180.0);
            float tiltZ = this.tiltZ * swingScale * (float) (Math.PI / 180.0);
            float spin = this.spin * Math.max(0.55F, swingScale) * (float) (Math.PI / 180.0);
            poseStack.pushPose();
            poseStack.translate(0.5F, this.chainCount, 0.5F);

            for (int index = this.chainCount - 1; index >= 0; index--) {
               float t = (float)(this.chainCount - index) / this.chainCount;
               t = Mth.clamp(t, 0.0F, 1.0F);
               float targetFactor = Curves.smooth(t);
               float deltaFactor = targetFactor - prevFactor;
               prevFactor = targetFactor;
               if (deltaFactor != 0.0F) {
                  this.combined.identity().rotateZ(tiltZ * deltaFactor).rotateX(tiltX * deltaFactor).rotateY(spin * deltaFactor);
                  poseStack.mulPose(this.combined);
               }

               poseStack.pushPose();
               poseStack.translate(-0.5F, -1.0F, -0.5F);
               this.poses[index] = poseStack.last().copy();
               poseStack.popPose();
               poseStack.translate(0.0F, -1.0F, 0.0F);
            }

            poseStack.popPose();
         }

         PoseStack poseStack = context.getPoseStack();
         ClientLevel level = Minecraft.getInstance().level;
         MutableBlockPos mutable = this.position.mutable().move(0, this.chainCount - 1, 0);

         for (int index = this.chainCount - 1; index >= 0; index--) {
            BlockState state = level.getBlockState(mutable);
            if (this.updateLights) {
               this.lightValues[index] = this.getLight(mutable, state);
            }

            int light = this.lightValues[index];
            if (this.updateModels || this.states[index] == null || this.states[index] != state) {
               RandomSource random = RandomSource.create();
               random.setSeed(state.getSeed(mutable));
               BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
               this.quads[index] = AnimationRenderer.flattenModel(model, state, random);
               this.states[index] = state;
            }

            poseStack.pushPose();
            poseStack.mulPose(this.poses[index].pose());
            Pose pose = poseStack.last().copy();
            poseStack.popPose();
            AnimationRenderer.renderQuads(pose, this.quads[index], 1.0F, 1.0F, 1.0F, 1.0F, light, new AnimationBlockData(state, mutable, light));
            mutable.move(0, -1, 0);
         }

         this.updateLights = false;
         this.updatePoses = false;
         this.updateModels = false;
      }
   }
}

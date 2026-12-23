package com.mrh0.createaddition.blocks.liquid_blaze_burner;

import com.mrh0.createaddition.index.CAPartials;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.processing.burner.ScrollInstance;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.TickableVisual.Context;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import dev.engine_room.flywheel.lib.visual.SimpleTickableVisual;
import java.util.function.Consumer;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class LiquidBlazeBurnerVisual extends AbstractBlockEntityVisual<LiquidBlazeBurnerBlockEntity> implements SimpleDynamicVisual, SimpleTickableVisual {
   private HeatLevel heatLevel = HeatLevel.SMOULDERING;
   private final TransformedInstance head;
   private final boolean isInert;
   @Nullable
   private TransformedInstance smallRods;
   @Nullable
   private TransformedInstance largeRods;
   @Nullable
   private ScrollInstance flame;
   @Nullable
   private TransformedInstance goggles;
   @Nullable
   private TransformedInstance hat;
   private boolean validBlockAbove;

   public LiquidBlazeBurnerVisual(VisualizationContext ctx, LiquidBlazeBurnerBlockEntity blockEntity, float partialTick) {
      super(ctx, blockEntity, partialTick);
      this.validBlockAbove = blockEntity.isValidBlockAbove();
      PartialModel blazeModel = LiquidBlazeBurnerRenderer.getBlazeModel(this.heatLevel, this.validBlockAbove);
      this.isInert = blazeModel == AllPartialModels.BLAZE_INERT;
      this.head = (TransformedInstance)this.instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(blazeModel)).createInstance();
      this.head.light(15728880);
      this.animate(partialTick);
   }

   public void tick(Context context) {
      ((LiquidBlazeBurnerBlockEntity)this.blockEntity).tickAnimation();
   }

   public void beginFrame(dev.engine_room.flywheel.api.visual.DynamicVisual.Context ctx) {
      if (this.isVisible(ctx.frustum()) && !this.doDistanceLimitThisFrame(ctx)) {
         this.animate(ctx.partialTick());
      }
   }

   private void animate(float partialTicks) {
      float animation = ((LiquidBlazeBurnerBlockEntity)this.blockEntity).headAnimation.getValue(partialTicks) * 0.175F;
      boolean validBlockAbove = animation > 0.125F;
      HeatLevel heatLevel = ((LiquidBlazeBurnerBlockEntity)this.blockEntity).getHeatLevelForRender();
      if (validBlockAbove != this.validBlockAbove || heatLevel != this.heatLevel) {
         this.validBlockAbove = validBlockAbove;
         PartialModel blazeModel = LiquidBlazeBurnerRenderer.getBlazeModel(heatLevel, validBlockAbove);
         this.instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(blazeModel)).stealInstance(this.head);
         boolean needsRods = heatLevel.isAtLeast(HeatLevel.FADING);
         boolean hasRods = this.heatLevel.isAtLeast(HeatLevel.FADING);
         if (needsRods && !hasRods) {
            PartialModel rodsModel = heatLevel == HeatLevel.SEETHING ? AllPartialModels.BLAZE_BURNER_SUPER_RODS : AllPartialModels.BLAZE_BURNER_RODS;
            PartialModel rodsModel2 = heatLevel == HeatLevel.SEETHING ? AllPartialModels.BLAZE_BURNER_SUPER_RODS_2 : AllPartialModels.BLAZE_BURNER_RODS_2;
            this.smallRods = (TransformedInstance)this.instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(rodsModel)).createInstance();
            this.largeRods = (TransformedInstance)this.instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(rodsModel2)).createInstance();
            this.smallRods.light(15728880);
            this.largeRods.light(15728880);
         } else if (!needsRods && hasRods) {
            if (this.smallRods != null) {
               this.smallRods.delete();
            }

            if (this.largeRods != null) {
               this.largeRods.delete();
            }

            this.smallRods = null;
            this.largeRods = null;
         }

         this.heatLevel = heatLevel;
      }

      if (validBlockAbove && this.flame == null) {
         this.setupFlameInstance();
      } else if (!validBlockAbove && this.flame != null) {
         this.flame.delete();
         this.flame = null;
      }

      if (((LiquidBlazeBurnerBlockEntity)this.blockEntity).goggles && this.goggles == null) {
         this.goggles = (TransformedInstance)this.instancerProvider()
            .instancer(InstanceTypes.TRANSFORMED, Models.partial(this.isInert ? AllPartialModels.BLAZE_GOGGLES_SMALL : AllPartialModels.BLAZE_GOGGLES))
            .createInstance();
         this.goggles.light(15728880);
      } else if (!((LiquidBlazeBurnerBlockEntity)this.blockEntity).goggles && this.goggles != null) {
         this.goggles.delete();
         this.goggles = null;
      }

      if (this.hat == null) {
         this.hat = (TransformedInstance)this.instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(CAPartials.LIQUID_HAT)).createInstance();
         this.hat.light(15728880);
      }

      int hashCode = ((LiquidBlazeBurnerBlockEntity)this.blockEntity).hashCode();
      float time = AnimationTickHolder.getRenderTime(this.level);
      float renderTick = time + hashCode % 13 * 16.0F;
      float offsetMult = heatLevel.isAtLeast(HeatLevel.FADING) ? 64.0F : 16.0F;
      float offset = Mth.sin((float)(renderTick / 16.0F % (Math.PI * 2))) / offsetMult;
      float headY = offset - animation * 0.75F;
      float horizontalAngle = AngleHelper.rad(((LiquidBlazeBurnerBlockEntity)this.blockEntity).headAngle.getValue(partialTicks));
      ((TransformedInstance)((TransformedInstance)((TransformedInstance)((TransformedInstance)this.head
                     .setIdentityTransform()
                     .translate(this.getVisualPosition()))
                  .translateY(headY))
               .translate(0.5F))
            .rotateY(horizontalAngle)
            .translateBack(0.5F))
         .setChanged();
      if (this.goggles != null) {
         ((TransformedInstance)((TransformedInstance)((TransformedInstance)((TransformedInstance)this.goggles
                        .setIdentityTransform()
                        .translate(this.getVisualPosition()))
                     .translateY(headY + 0.5F))
                  .translate(0.5F))
               .rotateY(horizontalAngle)
               .translateBack(0.5F))
            .setChanged();
      }

      if (this.hat != null) {
         ((TransformedInstance)((TransformedInstance)this.hat.setIdentityTransform().translate(this.getVisualPosition())).translateY(headY)).translateY(0.75F);
         ((TransformedInstance)this.hat.rotateCentered(horizontalAngle + (float) Math.PI, Direction.UP)).translate(0.5F, 0.0F, 0.5F).light(15728880);
         this.hat.setChanged();
      }

      if (this.smallRods != null) {
         float offset1 = Mth.sin((float)((renderTick / 16.0F + Math.PI) % (Math.PI * 2))) / offsetMult;
         ((TransformedInstance)((TransformedInstance)this.smallRods.setIdentityTransform().translate(this.getVisualPosition()))
               .translateY(offset1 + animation + 0.125F))
            .setChanged();
      }

      if (this.largeRods != null) {
         float offset2 = Mth.sin((float)((renderTick / 16.0F + (Math.PI / 2)) % (Math.PI * 2))) / offsetMult;
         ((TransformedInstance)((TransformedInstance)this.largeRods.setIdentityTransform().translate(this.getVisualPosition()))
               .translateY(offset2 + animation - 0.1875F))
            .setChanged();
      }
   }

   private void setupFlameInstance() {
      this.flame = (ScrollInstance)this.instancerProvider()
         .instancer(AllInstanceTypes.SCROLLING, Models.partial(AllPartialModels.BLAZE_BURNER_FLAME))
         .createInstance();
      this.flame.position(this.getVisualPosition()).light(15728880);
      SpriteShiftEntry spriteShift = this.heatLevel == HeatLevel.SEETHING ? AllSpriteShifts.SUPER_BURNER_FLAME : AllSpriteShifts.BURNER_FLAME;
      float spriteWidth = spriteShift.getTarget().getU1() - spriteShift.getTarget().getU0();
      float spriteHeight = spriteShift.getTarget().getV1() - spriteShift.getTarget().getV0();
      float speed = 0.03125F + 0.015625F * this.heatLevel.ordinal();
      this.flame.speedU = speed / 2.0F;
      this.flame.speedV = speed;
      this.flame.scaleU = spriteWidth / 2.0F;
      this.flame.scaleV = spriteHeight / 2.0F;
      this.flame.diffU = spriteShift.getTarget().getU0() - spriteShift.getOriginal().getU0();
      this.flame.diffV = spriteShift.getTarget().getV0() - spriteShift.getOriginal().getV0();
   }

   public void updateLight(float partialTick) {
   }

   public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
   }

   protected void _delete() {
      this.head.delete();
      if (this.smallRods != null) {
         this.smallRods.delete();
      }

      if (this.largeRods != null) {
         this.largeRods.delete();
      }

      if (this.flame != null) {
         this.flame.delete();
      }

      if (this.goggles != null) {
         this.goggles.delete();
      }

      if (this.hat != null) {
         this.hat.delete();
      }
   }
}

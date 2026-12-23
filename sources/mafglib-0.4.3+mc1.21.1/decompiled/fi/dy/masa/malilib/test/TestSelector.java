package fi.dy.masa.malilib.test;

import com.mojang.blaze3d.systems.RenderSystem;
import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.interfaces.IClientTickHandler;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.Color4f;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.BlockHitResult;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

public class TestSelector implements IClientTickHandler {
   public static final TestSelector INSTANCE = new TestSelector();
   public TestSelector.Selection AREA_SELECTION = new TestSelector.Selection();
   public BlockPos posLookingAt = null;
   private final Color4f colorPos1 = new Color4f(1.0F, 0.0625F, 0.0625F);
   private final Color4f colorPos2 = new Color4f(0.0625F, 0.0625F, 1.0F);
   private final Color4f sideColor = Color4f.fromColor(822083583);
   private final Color4f colorOverlapping = new Color4f(1.0F, 0.0625F, 1.0F);
   private final Color4f colorX = new Color4f(1.0F, 0.25F, 0.25F);
   private final Color4f colorY = new Color4f(0.25F, 1.0F, 0.25F);
   private final Color4f colorZ = new Color4f(0.25F, 0.25F, 1.0F);
   private final Color4f colorLooking = new Color4f(1.0F, 1.0F, 1.0F, 0.6F);

   @Override
   public void onClientTick(Minecraft mc) {
      if (MaLiLibConfigs.Test.TEST_CONFIG_BOOLEAN.getBooleanValue() && ConfigTestEnum.TEST_SELECTOR_HOTKEY.getBooleanValue()) {
         if (mc.options.keyAttack.isDown()) {
            this.select(false);
         }

         if (mc.options.keyUse.isDown()) {
            this.select(true);
         }
      }
   }

   public void updateLookingAt(Minecraft mc) {
      if (mc.hitResult instanceof BlockHitResult) {
         this.posLookingAt = ((BlockHitResult)mc.hitResult).getBlockPos();
      } else {
         this.posLookingAt = null;
      }
   }

   public void select(boolean pos2) {
      if (this.posLookingAt != null) {
         if (pos2) {
            this.AREA_SELECTION.pos2 = this.posLookingAt;
         } else {
            this.AREA_SELECTION.pos1 = this.posLookingAt;
         }
      }
   }

   public boolean shouldRender() {
      return this.AREA_SELECTION.pos1 != null || this.AREA_SELECTION.pos2 != null || this.posLookingAt == null;
   }

   public void render(Matrix4f posMatrix, Matrix4f projMatrix, ProfilerFiller profiler, Minecraft mc) {
      float expand = 0.001F;
      float lineWidthBlockBox = 2.2F;
      if (ConfigTestEnum.TEST_SELECTOR_HOTKEY.getBooleanValue()) {
         this.updateLookingAt(mc);
         profiler.push("malilib_selector");
         Matrix4fStack globalStack = RenderSystem.getModelViewStack();
         globalStack.pushMatrix();
         if (this.posLookingAt != null) {
            RenderUtils.renderBlockOutline(this.posLookingAt, expand, lineWidthBlockBox, this.colorLooking, mc);
         }

         this.renderSelection(posMatrix, projMatrix, profiler, this.AREA_SELECTION, mc);
         globalStack.popMatrix();
         profiler.pop();
      }
   }

   public void renderSelection(Matrix4f posMatrix, Matrix4f projMatrix, ProfilerFiller profiler, TestSelector.Selection selection, Minecraft mc) {
      BlockPos pos1 = selection.pos1;
      BlockPos pos2 = selection.pos2;
      if (pos1 != null || pos2 != null) {
         float expand = 0.001F;
         float lineWidthBlockBox = 2.2F;
         float lineWidthArea = 2.0F;
         profiler.push("selection");
         if (pos1 != null && pos2 != null) {
            if (!pos1.equals(pos2)) {
               RenderUtils.renderAreaOutlineNoCorners(pos1, pos2, lineWidthArea, this.colorX, this.colorY, this.colorZ, mc);
               RenderUtils.renderAreaSides(pos1, pos2, this.sideColor, posMatrix, mc);
               RenderUtils.renderBlockOutline(pos1, expand, lineWidthBlockBox, this.colorPos1, mc);
               RenderUtils.renderBlockOutline(pos2, expand, lineWidthBlockBox, this.colorPos2, mc);
            } else {
               RenderUtils.renderBlockOutlineOverlapping(pos1, expand, lineWidthBlockBox, this.colorPos1, this.colorPos2, this.colorOverlapping, posMatrix, mc);
            }
         } else {
            if (pos1 != null) {
               RenderUtils.renderBlockOutline(pos1, expand, lineWidthBlockBox, this.colorPos1, mc);
            }

            if (pos2 != null) {
               RenderUtils.renderBlockOutline(pos2, expand, lineWidthBlockBox, this.colorPos2, mc);
            }
         }

         profiler.pop();
      }
   }

   public static class Selection {
      public BlockPos pos1 = null;
      public BlockPos pos2 = null;
   }
}

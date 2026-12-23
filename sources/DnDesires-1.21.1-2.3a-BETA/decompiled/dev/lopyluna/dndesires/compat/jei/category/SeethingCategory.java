package dev.lopyluna.dndesires.compat.jei.category;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory.Info;
import com.simibubi.create.compat.jei.category.ProcessingViaFanCategory.MultiOutput;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import dev.lopyluna.dndesires.content.recipes.SeethingRecipe;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;

public class SeethingCategory extends MultiOutput<SeethingRecipe> {
   public SeethingCategory(Info<SeethingRecipe> info) {
      super(info);
   }

   protected AllGuiTextures getBlockShadow() {
      return AllGuiTextures.JEI_LIGHT;
   }

   protected void renderAttachedBlock(@NotNull GuiGraphics graphics) {
      float offsetMain = (Mth.sin(AnimationTickHolder.getRenderTime() / 16.0F) + 0.5F) / 16.0F;
      float offset1 = offsetMain * 0.5F;
      float offset2 = offsetMain * -0.5F;
      float offsetHead = offsetMain * 0.25F;
      GuiGameElement.of(AllBlocks.BLAZE_BURNER.getDefaultState())
         .scale(24.0)
         .atLocal(0.0, 0.0, 2.0)
         .lighting(AnimatedKinetics.DEFAULT_LIGHTING)
         .render(graphics);
      GuiGameElement.of(AllPartialModels.BLAZE_SUPER)
         .rotate(0.0, 180.0, 0.0)
         .scale(26.400000000000002)
         .atLocal(1.0, 0.1 + offsetHead, 2.65)
         .lighting(AnimatedKinetics.DEFAULT_LIGHTING)
         .render(graphics);
      GuiGameElement.of(AllPartialModels.BLAZE_BURNER_SUPER_RODS).rotate(0.0, 180.0, 0.0).scale(24.0).atLocal(1.0, 0.0F + offset1, 3.0).render(graphics);
      GuiGameElement.of(AllPartialModels.BLAZE_BURNER_SUPER_RODS_2).rotate(0.0, 180.0, 0.0).scale(24.0).atLocal(1.0, 0.2 + offset2, 3.0).render(graphics);
      SpriteShiftEntry spriteShift = AllSpriteShifts.SUPER_BURNER_FLAME;
      float spriteWidth = spriteShift.getTarget().getU1() - spriteShift.getTarget().getU0();
      float spriteHeight = spriteShift.getTarget().getV1() - spriteShift.getTarget().getV0();
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      float time = AnimationTickHolder.getRenderTime(level);
      double speed = 0.0390625;
      double vScroll = speed * time;
      vScroll -= Math.floor(vScroll);
      vScroll = vScroll * spriteHeight / 2.0;
      double uScroll = speed * time / 2.0;
      uScroll -= Math.floor(uScroll);
      uScroll = uScroll * spriteWidth / 2.0;
      BufferSource buffer = mc.renderBuffers().bufferSource();
      VertexConsumer vb = buffer.getBuffer(RenderType.cutoutMipped());
      CachedBuffers.partial(AllPartialModels.BLAZE_BURNER_FLAME, Blocks.AIR.defaultBlockState())
         .shiftUVScrolling(spriteShift, (float)uScroll, (float)vScroll)
         .light(15728880)
         .renderInto(graphics.pose(), vb);
   }
}

package dev.lopyluna.dndesires.compat.jei.category;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory.Info;
import com.simibubi.create.compat.jei.category.ProcessingViaFanCategory.MultiOutput;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import dev.lopyluna.dndesires.content.recipes.DragonBreathingRecipe;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import javax.annotation.ParametersAreNonnullByDefault;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.dragon.DragonHeadModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import org.jetbrains.annotations.NotNull;

@ParametersAreNonnullByDefault
public class DragonBreathingCategory extends MultiOutput<DragonBreathingRecipe> {
   private static final ResourceLocation DRAGON_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon.png");
   private float animationTickCount = 0.0F;

   public DragonBreathingCategory(Info<DragonBreathingRecipe> info) {
      super(info);
   }

   public void draw(DragonBreathingRecipe recipe, IRecipeSlotsView iRecipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
      this.renderWidgets(graphics, recipe, mouseX, mouseY);
      PoseStack matrixStack = graphics.pose();
      matrixStack.pushPose();
      this.translateFan(matrixStack);
      matrixStack.mulPose(Axis.XP.rotationDegrees(-12.5F));
      matrixStack.mulPose(Axis.YP.rotationDegrees(22.5F));
      AnimatedKinetics.defaultBlockElement(DesiresPartialModels.INDUSTRIAL_FAN_INNER)
         .rotateBlock(180.0, 0.0, AnimatedKinetics.getCurrentAngle() * 16.0F)
         .scale(24.0)
         .render(graphics);
      AnimatedKinetics.defaultBlockElement(DesiresPartialModels.INDUSTRIAL_FAN_POWER)
         .rotateBlock(180.0, 0.0, AnimatedKinetics.getCurrentAngle())
         .scale(24.0)
         .render(graphics);
      AnimatedKinetics.defaultBlockElement(DesiresBlocks.INDUSTRIAL_FAN.getDefaultState())
         .rotateBlock(0.0, 180.0, 0.0)
         .atLocal(0.0, 0.0, 0.0)
         .scale(24.0)
         .render(graphics);
      this.renderAttachedBlock(graphics);
      matrixStack.popPose();
   }

   protected void renderAttachedBlock(@NotNull GuiGraphics graphics) {
      BlockState lever = Blocks.LEVER.defaultBlockState();
      lever = (BlockState)lever.setValue(LeverBlock.FACE, AttachFace.WALL);
      lever = (BlockState)lever.setValue(LeverBlock.FACING, Direction.WEST);
      lever = (BlockState)lever.setValue(LeverBlock.POWERED, true);
      GuiGameElement.of(lever).scale(24.0).atLocal(-1.0, 0.0, 0.0).lighting(AnimatedKinetics.DEFAULT_LIGHTING).render(graphics);
      PoseStack pose = graphics.pose();
      pose.pushPose();
      pose.scale(24.0F, 24.0F, 24.0F);
      pose.translate(0.4, -0.2, 2.5);
      pose.mulPose(Axis.YP.rotationDegrees(180.0F));
      Minecraft mc = Minecraft.getInstance();
      DragonHeadModel head = new DragonHeadModel(mc.getEntityModels().bakeLayer(ModelLayers.DRAGON_SKULL));
      BufferSource buffer = graphics.bufferSource();
      VertexConsumer vb = buffer.getBuffer(RenderType.entityCutoutNoCull(DRAGON_LOCATION));
      this.animationTickCount += 0.04F;
      head.setupAnim(this.animationTickCount, RotationSegment.convertToDegrees(RotationSegment.convertToSegment(Direction.SOUTH)), 0.0F);
      head.renderToBuffer(pose, vb, 15728880, OverlayTexture.NO_OVERLAY);
      pose.popPose();
      buffer.endBatch();
   }
}

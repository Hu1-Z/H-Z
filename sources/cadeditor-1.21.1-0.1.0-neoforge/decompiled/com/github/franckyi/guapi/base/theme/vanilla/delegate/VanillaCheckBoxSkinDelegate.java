package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.node.CheckBox;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class VanillaCheckBoxSkinDelegate extends AbstractButton implements VanillaWidgetSkinDelegate {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("cadeditor", "textures/gui/checkbox.png");
   protected final CheckBox node;
   private boolean selected;

   public VanillaCheckBoxSkinDelegate(CheckBox node) {
      super(node.getX(), node.getY(), node.getWidth(), 16, node.getLabel());
      this.node = node;
      this.selected = node.isChecked();
      this.initLabeledWidget(node);
      node.checkedProperty().addListener(this::onModelChange);
   }

   private void onModelChange() {
      if (this.node.isChecked() != this.selected) {
         this.setSelected(this.node.isChecked());
      }
   }

   private void setSelected(boolean selected) {
      this.selected = selected;
   }

   private boolean isSelected() {
      return this.selected;
   }

   public void onPress() {
      this.setSelected(!this.isSelected());
      this.node.setChecked(this.isSelected());
   }

   protected void updateWidgetNarration(NarrationElementOutput output) {
      this.defaultButtonNarrationText(output);
   }

   public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
      Minecraft mc = Minecraft.getInstance();
      RenderSystem.setShaderTexture(0, TEXTURE);
      RenderSystem.enableDepthTest();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, this.alpha);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
      guiGraphics.blit(TEXTURE, this.getX(), this.getY(), this.isHoveredOrFocused() ? 16.0F : 0.0F, this.isSelected() ? 16.0F : 0.0F, 16, 16, 32, 32);
      guiGraphics.drawString(
         mc.font, this.getMessage(), this.getX() + 20, this.getY() + (this.height - 9 - 1) / 2, 14737632 | Mth.ceil(this.alpha * 255.0F) << 24
      );
   }
}

package com.tacz.guns.client.tooltip;

import com.google.common.collect.Lists;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.ClientAssetsManager;
import com.tacz.guns.client.resource.pojo.PackInfo;
import com.tacz.guns.inventory.tooltip.BlockItemTooltip;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class ClientBlockItemTooltip implements ClientTooltipComponent {
   private final ResourceLocation blockId;
   private final List<Component> components = Lists.newArrayList();
   @Nullable
   private MutableComponent packInfo;

   public ClientBlockItemTooltip(BlockItemTooltip tooltip) {
      this.blockId = tooltip.getBlockId();
      this.addText();
      this.addPackInfo();
   }

   private void addPackInfo() {
      PackInfo packInfoObject = ClientAssetsManager.INSTANCE.getPackInfo(this.blockId);
      if (packInfoObject != null) {
         this.packInfo = Component.translatable(packInfoObject.getName()).withStyle(ChatFormatting.BLUE).withStyle(ChatFormatting.ITALIC);
      }
   }

   public int getHeight() {
      return this.components.size() * 10 + (this.packInfo != null ? 16 : 0);
   }

   public int getWidth(Font font) {
      int[] width = new int[]{0};
      if (this.packInfo != null) {
         width[0] = Math.max(width[0], font.width(this.packInfo) + 4);
      }

      this.components.forEach(c -> width[0] = Math.max(width[0], font.width(c)));
      return width[0];
   }

   public void renderText(Font font, int pX, int pY, Matrix4f matrix4f, BufferSource bufferSource) {
      int yOffset = pY;

      for (Component component : this.components) {
         font.drawInBatch(component, pX, yOffset, 16755200, false, matrix4f, bufferSource, DisplayMode.NORMAL, 0, 15728880);
         yOffset += 10;
      }

      if (this.packInfo != null) {
         font.drawInBatch(this.packInfo, pX, yOffset + 6, 16777215, false, matrix4f, bufferSource, DisplayMode.NORMAL, 0, 15728880);
      }
   }

   public void renderImage(Font font, int mouseX, int mouseY, GuiGraphics gui) {
   }

   private void addText() {
      TimelessAPI.getClientBlockIndex(this.blockId).ifPresent(index -> {
         String tooltipKey = index.getTooltipKey();
         if (tooltipKey != null) {
            String text = I18n.get(tooltipKey, new Object[0]);
            String[] split = text.split("\n");
            Arrays.stream(split).forEach(s -> this.components.add(Component.literal(s).withStyle(ChatFormatting.GRAY)));
         }
      });
   }
}

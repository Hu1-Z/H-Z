package net.geforcemods.securitycraft.screen.components;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.util.IToggleableEntries;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.gui.widget.ScrollPanel;

public class ToggleScrollList<T> extends ScrollPanel {
   private static final ResourceLocation CONFIRM_SPRITE = SecurityCraft.mcResLoc("container/beacon/confirm");
   private static final ResourceLocation CANCEL_SPRITE = SecurityCraft.mcResLoc("container/beacon/cancel");
   private static final int SLOT_HEIGHT = 12;
   private final int listLength;
   private final List<T> orderedFilterList;
   private final Map<T, Component> typeNames = new HashMap<>();
   private final Minecraft mc;
   private final IToggleableEntries<T> be;
   private final boolean hasSmartModule;
   private final boolean hasRedstoneModule;

   public ToggleScrollList(IToggleableEntries<T> be, boolean hasSmartModule, boolean hasRedstoneModule, Minecraft mc, int width, int height, int top, int left) {
      super(mc, width, height, top, left);
      this.mc = mc;
      this.be = be;
      this.hasSmartModule = hasSmartModule;
      this.hasRedstoneModule = hasRedstoneModule;
      this.orderedFilterList = new ArrayList<>(be.getFilters().keySet());
      this.orderedFilterList.sort((e1, e2) -> {
         if (e1 == be.getDefaultType()) {
            return 1;
         } else {
            return e2 == be.getDefaultType() ? -1 : Utils.localize(e1.toString()).getString().compareTo(Utils.localize(e2.toString()).getString());
         }
      });
      this.listLength = this.orderedFilterList.size();
   }

   protected int getContentHeight() {
      int height = this.listLength * (9 + 3);
      if (height < this.bottom - this.top - 4) {
         height = this.bottom - this.top - 4;
      }

      return height;
   }

   protected boolean clickPanel(double mouseX, double mouseY, int button) {
      if (this.hasSmartModule) {
         int slotIndex = (int)(mouseY + this.border / 2) / 12;
         if (slotIndex >= 0 && slotIndex < this.listLength) {
            double relativeMouseY = this.mc.mouseHandler.ypos() * this.mc.getWindow().getGuiScaledHeight() / this.mc.getWindow().getScreenHeight();
            if (relativeMouseY >= this.top && relativeMouseY <= this.bottom) {
               this.be.toggleFilter(this.orderedFilterList.get(slotIndex));
               Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
               return true;
            }
         }
      }

      return false;
   }

   protected void drawBackground(GuiGraphics guiGraphics, Tesselator tess, float partialTick) {
      this.drawGradientRect(guiGraphics, this.left, this.top, this.right, this.bottom, -1072689136, -804253680);
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      int baseY = this.top + this.border - (int)this.scrollDistance;
      int mouseListY = (int)(mouseY - this.top + this.scrollDistance - this.border / 2);
      int slotIndex = mouseListY / 12;
      int slotBottom = baseY + (slotIndex + 1) * 12;
      if (this.hasRedstoneModule
         && mouseX >= this.left
         && mouseX <= this.right - 7
         && slotIndex >= 0
         && mouseListY >= 0
         && slotIndex < this.listLength
         && mouseY >= this.top
         && mouseY <= this.bottom) {
         int comparatorOutput = this.be.getComparatorOutputFunction().applyAsInt(this.orderedFilterList.get(slotIndex));
         if (comparatorOutput > 0) {
            guiGraphics.renderTooltip(
               this.mc.font,
               Component.translatable("gui.securitycraft:toggleList.comparatorOutput", new Object[]{comparatorOutput}),
               this.right - 8,
               slotBottom
            );
         }
      }
   }

   protected void drawPanel(GuiGraphics guiGraphics, int entryRight, int relativeY, Tesselator tesselator, int mouseX, int mouseY) {
      Font font = Minecraft.getInstance().font;
      int baseY = this.top + this.border - (int)this.scrollDistance;
      int slotBuffer = 8;
      int mouseListY = (int)(mouseY - this.top + this.scrollDistance - this.border / 2);
      int slotIndex = mouseListY / 12;
      if (this.hasSmartModule
         && mouseX >= this.left
         && mouseX <= this.right - 7
         && slotIndex >= 0
         && mouseListY >= 0
         && slotIndex < this.listLength
         && mouseY >= this.top
         && mouseY <= this.bottom) {
         int min = this.left;
         int max = entryRight - 6;
         int slotTop = baseY + slotIndex * 12;
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         BufferBuilder bufferBuilder = tesselator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
         bufferBuilder.addVertex(min, slotTop + slotBuffer + 2, 0.0F).setColor(128, 128, 128, 255);
         bufferBuilder.addVertex(max, slotTop + slotBuffer + 2, 0.0F).setColor(128, 128, 128, 255);
         bufferBuilder.addVertex(max, slotTop - 2, 0.0F).setColor(128, 128, 128, 255);
         bufferBuilder.addVertex(min, slotTop - 2, 0.0F).setColor(128, 128, 128, 255);
         bufferBuilder.addVertex(min + 1, slotTop + slotBuffer + 1, 0.0F).setColor(0, 0, 0, 255);
         bufferBuilder.addVertex(max - 1, slotTop + slotBuffer + 1, 0.0F).setColor(0, 0, 0, 255);
         bufferBuilder.addVertex(max - 1, slotTop - 1, 0.0F).setColor(0, 0, 0, 255);
         bufferBuilder.addVertex(min + 1, slotTop - 1, 0.0F).setColor(0, 0, 0, 255);
         BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
         RenderSystem.disableBlend();
      }

      int i = 0;

      for (T type : this.orderedFilterList) {
         Component name = this.typeNames
            .computeIfAbsent(type, t -> Utils.localize(t == this.be.getDefaultType() ? this.be.getDefaultTypeName() : t.toString()));
         int yStart = relativeY + 12 * i;
         guiGraphics.drawString(font, name, this.left + this.width / 2 - font.width(name) / 2, yStart, 13027014, false);
         guiGraphics.blitSprite(this.be.getFilter(type) ? CONFIRM_SPRITE : CANCEL_SPRITE, this.left + 1, yStart - 3, 12, 12);
         i++;
      }
   }

   public NarrationPriority narrationPriority() {
      return NarrationPriority.NONE;
   }

   public void updateNarration(NarrationElementOutput narrationElementOutput) {
   }
}

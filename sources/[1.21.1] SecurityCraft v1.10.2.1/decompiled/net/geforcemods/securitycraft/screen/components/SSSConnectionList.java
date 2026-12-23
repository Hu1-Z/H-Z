package net.geforcemods.securitycraft.screen.components;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.gui.widget.ScrollPanel;

public class SSSConnectionList<T extends Screen & SSSConnectionList.ConnectionAccessor> extends ScrollPanel {
   private static final ResourceLocation CANCEL_SPRITE = SecurityCraft.mcResLoc("container/beacon/cancel");
   private static final int SLOT_HEIGHT = 12;
   private final T parent;
   private final List<SSSConnectionList.ConnectionInfo> connectionInfo = new ArrayList<>();
   private final Font font;

   public SSSConnectionList(T parent, Minecraft client, int width, int height, int top, int left) {
      super(client, width, height, top, left);
      this.parent = parent;
      this.font = client.font;
      this.refreshPositions();
   }

   public void refreshPositions() {
      Level level = Minecraft.getInstance().level;
      this.connectionInfo.clear();

      for (GlobalPos globalPos : this.parent.getPositions()) {
         if (globalPos != null) {
            BlockEntity be = level.getBlockEntity(globalPos.pos());
            Component blockName;
            if (be instanceof Nameable nameable) {
               blockName = nameable.getDisplayName();
            } else if (be != null) {
               blockName = Utils.localize(be.getBlockState().getBlock().getDescriptionId());
            } else {
               blockName = Component.literal("????");
            }

            this.connectionInfo.add(new SSSConnectionList.ConnectionInfo(globalPos, blockName));
         }
      }
   }

   protected int getContentHeight() {
      int height = this.connectionInfo.size() * 12;
      if (height < this.bottom - this.top - 4) {
         height = this.bottom - this.top - 4;
      }

      return height;
   }

   protected void drawBackground(GuiGraphics guiGraphics, Tesselator tess, float partialTick) {
      this.drawGradientRect(guiGraphics, this.left, this.top, this.right, this.bottom, -1072689136, -804253680);
   }

   protected void drawPanel(GuiGraphics guiGraphics, int entryRight, int relativeY, Tesselator tesselator, int mouseX, int mouseY) {
      int baseY = this.top + this.border - (int)this.scrollDistance;
      int slotBuffer = 8;
      int mouseListY = (int)(mouseY - this.top + this.scrollDistance - this.border / 2);
      int slotIndex = mouseListY / 12;
      if (mouseX >= this.left
         && mouseX <= this.right - 7
         && slotIndex >= 0
         && mouseListY >= 0
         && slotIndex < this.connectionInfo.size()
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
         guiGraphics.blitSprite(CANCEL_SPRITE, this.left + 2, slotTop - 2, 11, 11);
      }

      int i = 0;

      for (SSSConnectionList.ConnectionInfo info : this.connectionInfo) {
         int yStart = relativeY + 12 * i++;
         guiGraphics.drawString(this.font, info.blockName, this.left + 13, yStart, 13027014, false);
      }
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      int mouseListY = (int)(mouseY - this.top + this.scrollDistance - this.border / 2);
      int slotIndex = mouseListY / 12;
      if (slotIndex >= 0
         && slotIndex < this.connectionInfo.size()
         && mouseListY >= 0
         && mouseX >= this.left
         && mouseX < this.right - 6
         && mouseY >= this.top
         && mouseY <= this.bottom) {
         Component blockName = this.connectionInfo.get(slotIndex).blockName;
         int length = this.font.width(blockName);
         int baseY = this.top + this.border - (int)this.scrollDistance;
         if (length + 13 >= this.width - 6) {
            guiGraphics.renderTooltip(this.font, List.of(blockName), Optional.empty(), this.left + 1, baseY + 12 * slotIndex + 12);
         }

         guiGraphics.drawString(
            this.font,
            Utils.getFormattedCoordinates(this.connectionInfo.get(slotIndex).globalPos.pos()),
            this.left + 13,
            this.top + this.height + 5,
            4210752,
            false
         );
      }
   }

   protected boolean clickPanel(double mouseX, double mouseY, int button) {
      int slotIndex = (int)(mouseY + this.border / 2) / 12;
      if (slotIndex >= 0 && slotIndex < this.connectionInfo.size()) {
         Minecraft mc = Minecraft.getInstance();
         double relativeMouseY = mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight();
         if (relativeMouseY >= this.top && relativeMouseY <= this.bottom && mouseX < 13.0) {
            this.parent.removePosition(this.connectionInfo.get(slotIndex).globalPos);
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
         }
      }

      return false;
   }

   public NarrationPriority narrationPriority() {
      return NarrationPriority.NONE;
   }

   public void updateNarration(NarrationElementOutput narrationElementOutput) {
   }

   public interface ConnectionAccessor {
      List<GlobalPos> getPositions();

      void removePosition(GlobalPos var1);
   }

   private record ConnectionInfo(GlobalPos globalPos, Component blockName) {
   }
}

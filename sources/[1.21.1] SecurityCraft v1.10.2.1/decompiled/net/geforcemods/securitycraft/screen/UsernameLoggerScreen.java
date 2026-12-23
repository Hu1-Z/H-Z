package net.geforcemods.securitycraft.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.UsernameLoggerBlockEntity;
import net.geforcemods.securitycraft.network.server.ClearLoggerServer;
import net.geforcemods.securitycraft.screen.components.SmallButton;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.gui.widget.ScrollPanel;
import net.neoforged.neoforge.network.PacketDistributor;

public class UsernameLoggerScreen extends Screen {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/gui/container/blank.png");
   private final Component logged = Utils.localize("gui.securitycraft:logger.logged");
   private int imageWidth = 176;
   private int imageHeight = 166;
   private int leftPos;
   private int topPos;
   private UsernameLoggerBlockEntity be;
   private UsernameLoggerScreen.PlayerList playerList;

   public UsernameLoggerScreen(UsernameLoggerBlockEntity be) {
      super(be.getDisplayName());
      this.be = be;
   }

   protected void init() {
      super.init();
      this.leftPos = (this.width - this.imageWidth) / 2;
      this.topPos = (this.height - this.imageHeight) / 2;
      Button clearButton = (Button)this.addRenderableWidget(SmallButton.createWithX(this.leftPos + 4, this.topPos + 4, b -> {
         this.be.clearEntries();
         PacketDistributor.sendToServer(new ClearLoggerServer(this.be.getBlockPos()), new CustomPacketPayload[0]);
      }));
      clearButton.active = this.be.isOwnedBy(this.minecraft.player);
      clearButton.setTooltip(Tooltip.create(Utils.localize("gui.securitycraft:editModule.clear")));
      this.playerList = (UsernameLoggerScreen.PlayerList)this.addRenderableWidget(
         new UsernameLoggerScreen.PlayerList(this.minecraft, this.imageWidth - 24, this.imageHeight - 40, this.topPos + 20, this.leftPos + 12)
      );
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      guiGraphics.drawString(this.font, this.logged, this.width / 2 - this.font.width(this.logged) / 2, this.topPos + 6, 4210752, false);
   }

   public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderTransparentBackground(guiGraphics);
      guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.playerList != null) {
         this.playerList.mouseClicked(mouseX, mouseY, button);
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (this.playerList != null) {
         this.playerList.mouseReleased(mouseX, mouseY, button);
      }

      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   class PlayerList extends ScrollPanel {
      private final DateFormat dateFormat = DateFormat.getDateTimeInstance(2, 2, Locale.getDefault());
      private static final int SLOT_HEIGHT = 12;

      public PlayerList(Minecraft client, int width, int height, int top, int left) {
         super(client, width, height, top, left);
      }

      protected int getContentHeight() {
         int height = 128 * (9 + 3);
         if (height < this.bottom - this.top - 4) {
            height = this.bottom - this.top - 4;
         }

         return height;
      }

      protected void drawBackground(GuiGraphics guiGraphics, Tesselator tess, float partialTick) {
         this.drawGradientRect(guiGraphics, this.left, this.top, this.right, this.bottom, -1072689136, -804253680);
      }

      public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
         super.render(guiGraphics, mouseX, mouseY, partialTicks);
         if (UsernameLoggerScreen.this.be.isOwnedBy(UsernameLoggerScreen.this.minecraft.player)) {
            int mouseListY = (int)(mouseY - this.top + this.scrollDistance - this.border);
            int slotIndex = mouseListY / 12;
            if (mouseX >= this.left && mouseX < this.right - 6 && slotIndex >= 0 && mouseListY >= 0 && mouseY >= this.top && mouseY <= this.bottom) {
               UsernameLoggerBlockEntity.UsernameLoggerEntry entry = UsernameLoggerScreen.this.be.getEntry(slotIndex);
               if (entry != null) {
                  Component localized = Utils.localize("gui.securitycraft:logger.date", this.dateFormat.format(new Date(entry.timestamp())));
                  guiGraphics.renderTooltip(UsernameLoggerScreen.this.font, Component.literal(entry.uuid().toString()), mouseX, mouseY);
                  guiGraphics.drawString(
                     UsernameLoggerScreen.this.font,
                     localized,
                     UsernameLoggerScreen.this.leftPos + (UsernameLoggerScreen.this.imageWidth / 2 - UsernameLoggerScreen.this.font.width(localized) / 2),
                     this.bottom + 5,
                     4210752,
                     false
                  );
               }
            }
         }
      }

      protected void drawPanel(GuiGraphics guiGraphics, int entryRight, int relativeY, Tesselator tesselator, int mouseX, int mouseY) {
         int baseY = this.top + this.border - (int)this.scrollDistance;
         int slotBuffer = 8;
         int mouseListY = (int)(mouseY - this.top + this.scrollDistance - this.border);
         int slotIndex = mouseListY / 12;
         if (mouseX >= this.left && mouseX <= this.right - 6 && slotIndex >= 0 && mouseListY >= 0 && mouseY >= this.top && mouseY <= this.bottom) {
            UsernameLoggerBlockEntity.UsernameLoggerEntry entry = UsernameLoggerScreen.this.be.getEntry(slotIndex);
            if (entry != null) {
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
         }

         for (int i = 0; i < UsernameLoggerScreen.this.be.getEntries().length; i++) {
            UsernameLoggerBlockEntity.UsernameLoggerEntry entry = UsernameLoggerScreen.this.be.getEntry(i);
            if (entry != null) {
               guiGraphics.drawString(
                  UsernameLoggerScreen.this.font,
                  entry.playerName(),
                  this.left + this.width / 2 - UsernameLoggerScreen.this.font.width(entry.playerName()) / 2,
                  relativeY + 12 * i,
                  -3750202,
                  false
               );
            }
         }
      }

      public NarrationPriority narrationPriority() {
         return NarrationPriority.NONE;
      }

      public void updateNarration(NarrationElementOutput narrationElementOutput) {
      }
   }
}

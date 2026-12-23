package net.geforcemods.securitycraft.screen;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.components.GlobalPositions;
import net.geforcemods.securitycraft.items.SonicSecuritySystemItem;
import net.geforcemods.securitycraft.network.server.RemovePositionFromSSS;
import net.geforcemods.securitycraft.screen.components.SSSConnectionList;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class SSSItemScreen extends Screen implements SSSConnectionList.ConnectionAccessor {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/gui/container/blank.png");
   private final ItemStack stack;
   private int imageWidth = 176;
   private int imageHeight = 166;
   private int leftPos;
   private int topPos;
   private SSSConnectionList<SSSItemScreen> connectionList;

   public SSSItemScreen(ItemStack stack) {
      super(Utils.localize(((SonicSecuritySystemItem)SCContent.SONIC_SECURITY_SYSTEM_ITEM.get()).getDescriptionId()));
      if (stack.getItem() instanceof SonicSecuritySystemItem) {
         this.stack = stack;
      } else {
         this.stack = ItemStack.EMPTY;
      }
   }

   protected void init() {
      super.init();
      this.leftPos = (this.width - this.imageWidth) / 2;
      this.topPos = (this.height - this.imageHeight) / 2;
      this.connectionList = (SSSConnectionList<SSSItemScreen>)this.addRenderableWidget(
         new SSSConnectionList<SSSItemScreen>(this, this.minecraft, this.imageWidth - 24, this.imageHeight - 40, this.topPos + 20, this.leftPos + 12)
      );
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      int textWidth = this.font.width(this.title);
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      guiGraphics.drawString(this.font, this.title, this.leftPos + this.imageWidth / 2 - textWidth / 2, this.topPos + 6, 4210752, false);
   }

   public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderTransparentBackground(guiGraphics);
      guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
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

   @Override
   public List<GlobalPos> getPositions() {
      return ((GlobalPositions)this.stack.getOrDefault(SCContent.SSS_LINKED_BLOCKS, GlobalPositions.sized(30))).positions().stream().toList();
   }

   @Override
   public void removePosition(GlobalPos globalPos) {
      GlobalPositions sssLinkedBlocks = (GlobalPositions)this.stack.get(SCContent.SSS_LINKED_BLOCKS);
      if (sssLinkedBlocks != null) {
         sssLinkedBlocks.remove(SCContent.SSS_LINKED_BLOCKS, this.stack, globalPos);
      }

      PacketDistributor.sendToServer(new RemovePositionFromSSS(globalPos), new CustomPacketPayload[0]);
      this.connectionList.refreshPositions();
   }
}

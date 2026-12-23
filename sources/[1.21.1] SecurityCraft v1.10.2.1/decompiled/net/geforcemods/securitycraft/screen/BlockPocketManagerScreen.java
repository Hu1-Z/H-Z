package net.geforcemods.securitycraft.screen;

import java.util.List;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.BlockPocketManagerBlockEntity;
import net.geforcemods.securitycraft.inventory.BlockPocketManagerMenu;
import net.geforcemods.securitycraft.network.server.SyncBlockPocketManager;
import net.geforcemods.securitycraft.network.server.ToggleBlockPocketManager;
import net.geforcemods.securitycraft.screen.components.CallbackSlider;
import net.geforcemods.securitycraft.screen.components.ColorChooser;
import net.geforcemods.securitycraft.screen.components.ColorChooserButton;
import net.geforcemods.securitycraft.screen.components.StackHoverChecker;
import net.geforcemods.securitycraft.screen.components.ToggleComponentButton;
import net.geforcemods.securitycraft.util.IHasExtraAreas;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.commons.lang3.ArrayUtils;

public class BlockPocketManagerScreen extends AbstractContainerScreen<BlockPocketManagerMenu> implements IHasExtraAreas {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/gui/container/block_pocket_manager.png");
   private static final ResourceLocation TEXTURE_STORAGE = SecurityCraft.resLoc("textures/gui/container/block_pocket_manager_storage.png");
   private static final ItemStack BLOCK_POCKET_WALL = new ItemStack((ItemLike)SCContent.BLOCK_POCKET_WALL.get());
   private static final ItemStack REINFORCED_CHISELED_CRYSTAL_QUARTZ = new ItemStack((ItemLike)SCContent.REINFORCED_CHISELED_CRYSTAL_QUARTZ.get());
   private static final ItemStack REINFORCED_CRYSTAL_QUARTZ_PILLAR = new ItemStack((ItemLike)SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get());
   private static final int CHISELED_NEEDED_OVERALL = 8;
   private final Component youNeed = Utils.localize("gui.securitycraft:blockPocketManager.youNeed");
   private final boolean hasStorageModule;
   private final boolean isOwner;
   private final int[] materialCounts = new int[3];
   public final BlockPocketManagerBlockEntity be;
   private int size = 5;
   private final int[] allowedSizes = new int[]{5, 9, 13, 17, 21, 25};
   private Button manageStructureButton;
   private Button outlineButton;
   private CallbackSlider offsetSlider;
   private StackHoverChecker[] hoverCheckers = new StackHoverChecker[3];
   private ColorChooser colorChooser;
   private int wallsNeededOverall = (this.size - 2) * (this.size - 2) * 6;
   private int pillarsNeededOverall = (this.size - 2) * 12 - 1;
   private int wallsStillNeeded;
   private int pillarsStillNeeded;
   private int chiseledStillNeeded;
   private final int previousColor;

   public BlockPocketManagerScreen(BlockPocketManagerMenu menu, Inventory inv, Component title) {
      super(menu, inv, title);
      this.be = menu.be;
      this.size = this.be.getSize();
      this.isOwner = menu.isOwner;
      this.hasStorageModule = menu.hasStorageModule;
      if (this.hasStorageModule) {
         this.imageWidth = 256;
      }

      this.imageHeight = !this.hasStorageModule ? 194 : 240;
      this.previousColor = this.be.getColor();
   }

   public void init() {
      super.init();
      int guiWidth = this.hasStorageModule ? 123 : this.imageWidth;
      int widgetWidth = this.hasStorageModule ? 110 : 120;
      int widgetOffset = widgetWidth / 2;
      int[] yOffset = this.hasStorageModule ? new int[]{-76, -100, -52, -28, -4} : new int[]{-40, -70, 23, 47, 71};
      int outlineY = this.topPos + this.imageHeight / 2 + yOffset[2];
      int colorChooserButtonX = this.leftPos + guiWidth / 2 - widgetOffset + (this.hasStorageModule ? 0 : widgetWidth + 3);
      int outlineButtonX = colorChooserButtonX + (this.hasStorageModule ? 23 : -widgetWidth - 3);
      int outlineButtonWidth = widgetWidth - (this.hasStorageModule ? 23 : 0);
      int colorChooserX = colorChooserButtonX + (this.hasStorageModule ? -145 : 20);
      boolean enabled = this.be.isEnabled();
      Button toggleButton = (Button)this.addRenderableWidget(
         new Button(
            this.leftPos + guiWidth / 2 - widgetOffset,
            this.topPos + this.imageHeight / 2 + yOffset[0],
            widgetWidth,
            20,
            Utils.localize("gui.securitycraft:blockPocketManager." + (!enabled ? "activate" : "deactivate")),
            this::toggleButtonClicked,
            Button.DEFAULT_NARRATION
         )
      );
      Button sizeButton = (Button)this.addRenderableWidget(
         new ToggleComponentButton(
            this.leftPos + guiWidth / 2 - widgetOffset,
            this.topPos + this.imageHeight / 2 + yOffset[1],
            widgetWidth,
            20,
            this::updateSizeButtonText,
            ArrayUtils.indexOf(this.allowedSizes, this.size),
            this.allowedSizes.length,
            this::sizeButtonClicked
         )
      );
      this.outlineButton = (Button)this.addRenderableWidget(
         new Button(
            outlineButtonX,
            outlineY,
            outlineButtonWidth,
            20,
            Utils.localize("gui.securitycraft:blockPocketManager.outline." + (!this.be.showsOutline() ? "show" : "hide")),
            this::outlineButtonClicked,
            Button.DEFAULT_NARRATION
         )
      );
      this.manageStructureButton = (Button)this.addRenderableWidget(
         new Button(
            this.leftPos + guiWidth / 2 - widgetOffset,
            this.topPos + this.imageHeight / 2 + yOffset[3],
            widgetWidth,
            20,
            enabled ? Utils.localize("gui.securitycraft:blockPocketManager.disassemble") : Utils.localize("gui.securitycraft:blockPocketManager.assemble"),
            enabled ? b -> Minecraft.getInstance().pushGuiLayer(new BlockPocketManagerConfirmScreen(this.be)) : this::assembleButtonClicked,
            Button.DEFAULT_NARRATION
         )
      );
      this.offsetSlider = (CallbackSlider)this.addRenderableWidget(
         new CallbackSlider(
            this.leftPos + guiWidth / 2 - widgetOffset,
            this.topPos + this.imageHeight / 2 + yOffset[4],
            widgetWidth,
            20,
            Utils.localize("gui.securitycraft:projector.offset", ""),
            Component.empty(),
            (-this.size + 2) / 2,
            (this.size - 2) / 2,
            this.be.getAutoBuildOffset(),
            true,
            this::offsetSliderReleased
         )
      );
      this.colorChooser = new ColorChooser(Component.empty(), colorChooserX, outlineY, this.be.getColor(), this.be::setColor);
      Button colorChooserButton = (Button)this.addRenderableWidget(new ColorChooserButton(colorChooserButtonX, outlineY, 20, 20, this.colorChooser));
      if (!this.be.isOwnedBy(Minecraft.getInstance().player)) {
         sizeButton.active = toggleButton.active = this.manageStructureButton.active = this.outlineButton.active = this.offsetSlider.active = colorChooserButton.active = false;
      } else {
         this.updateMaterialInformation(true);
         sizeButton.active = this.offsetSlider.active = !enabled;
      }

      if (!this.hasStorageModule) {
         this.hoverCheckers[0] = new StackHoverChecker(BLOCK_POCKET_WALL, this.topPos + 93, this.topPos + 113, this.leftPos + 23, this.leftPos + 43);
         this.hoverCheckers[1] = new StackHoverChecker(
            REINFORCED_CRYSTAL_QUARTZ_PILLAR, this.topPos + 93, this.topPos + 113, this.leftPos + 75, this.leftPos + 95
         );
         this.hoverCheckers[2] = new StackHoverChecker(
            REINFORCED_CHISELED_CRYSTAL_QUARTZ, this.topPos + 93, this.topPos + 113, this.leftPos + 128, this.leftPos + 148
         );
      } else {
         this.hoverCheckers[0] = new StackHoverChecker(
            BLOCK_POCKET_WALL, this.topPos + this.imageHeight - 73, this.topPos + this.imageHeight - 54, this.leftPos + 174, this.leftPos + 191
         );
         this.hoverCheckers[1] = new StackHoverChecker(
            REINFORCED_CRYSTAL_QUARTZ_PILLAR, this.topPos + this.imageHeight - 50, this.topPos + this.imageHeight - 31, this.leftPos + 174, this.leftPos + 191
         );
         this.hoverCheckers[2] = new StackHoverChecker(
            REINFORCED_CHISELED_CRYSTAL_QUARTZ, this.topPos + this.imageHeight - 27, this.topPos + this.imageHeight - 9, this.leftPos + 174, this.leftPos + 191
         );
      }

      this.updateStructureButtonTooltip();
      colorChooserButton.setTooltip(Tooltip.create(Utils.localize("gui.securitycraft:choose_outline_color_tooltip")));
   }

   protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      guiGraphics.drawString(this.font, this.title, (this.hasStorageModule ? 123 : this.imageWidth) / 2 - this.font.width(this.title) / 2, 6, 4210752, false);
      if (this.hasStorageModule) {
         guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, 4210752, false);
      }

      if (!this.be.isEnabled() && this.isOwner) {
         if (!this.hasStorageModule) {
            guiGraphics.drawString(this.font, this.youNeed, this.imageWidth / 2 - this.font.width(this.youNeed) / 2, 83, 4210752, false);
            guiGraphics.drawString(this.font, this.wallsNeededOverall + "", 42, 100, 4210752, false);
            guiGraphics.renderItem(BLOCK_POCKET_WALL, 25, 96);
            guiGraphics.drawString(this.font, this.pillarsNeededOverall + "", 94, 100, 4210752, false);
            guiGraphics.renderItem(REINFORCED_CRYSTAL_QUARTZ_PILLAR, 77, 96);
            guiGraphics.drawString(this.font, "8", 147, 100, 4210752, false);
            guiGraphics.renderItem(REINFORCED_CHISELED_CRYSTAL_QUARTZ, 130, 96);
         } else {
            guiGraphics.drawString(this.font, this.youNeed, 212 - this.font.width(this.youNeed) / 2, this.imageHeight - 83, 4210752, false);
            guiGraphics.drawString(this.font, Math.max(0, this.wallsStillNeeded) + "", 192, this.imageHeight - 66, 4210752, false);
            guiGraphics.renderItem(BLOCK_POCKET_WALL, 175, this.imageHeight - 70);
            guiGraphics.drawString(this.font, Math.max(0, this.pillarsStillNeeded) + "", 192, this.imageHeight - 44, 4210752, false);
            guiGraphics.renderItem(REINFORCED_CRYSTAL_QUARTZ_PILLAR, 175, this.imageHeight - 48);
            guiGraphics.drawString(this.font, Math.max(0, this.chiseledStillNeeded) + "", 192, this.imageHeight - 22, 4210752, false);
            guiGraphics.renderItem(REINFORCED_CHISELED_CRYSTAL_QUARTZ, 175, this.imageHeight - 26);
         }
      }
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      if (this.hasStorageModule) {
         this.renderTooltip(guiGraphics, mouseX, mouseY);
      }

      if (!this.be.isEnabled() && this.isOwner) {
         for (StackHoverChecker shc : this.hoverCheckers) {
            if (shc.checkHover(mouseX, mouseY)) {
               guiGraphics.renderTooltip(this.font, shc.getStack(), mouseX, mouseY);
               break;
            }
         }
      }
   }

   protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
      guiGraphics.blit(this.hasStorageModule ? TEXTURE_STORAGE : TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      return this.minecraft.player.isSpectator() ? false : super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      return this.getFocused() != null && this.isDragging() && button == 0 && this.getFocused().mouseDragged(mouseX, mouseY, button, dragX, dragY)
         || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
   }

   protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
      super.slotClicked(slot, slotId, mouseButton, type);
      this.updateMaterialInformation(true);
   }

   @Override
   public List<Rect2i> getExtraAreas() {
      return this.colorChooser != null ? this.colorChooser.getGuiExtraAreas() : List.of();
   }

   public void onClose() {
      super.onClose();
      if (this.previousColor != this.be.getColor()) {
         this.sync();
      }
   }

   private void updateMaterialInformation(boolean recalculateStoredStacks) {
      if (recalculateStoredStacks) {
         NonNullList<ItemStack> storage = this.be.getStorage();
         this.materialCounts[0] = this.materialCounts[1] = this.materialCounts[2] = 0;

         for (int i = 0; i < storage.size(); i++) {
            ItemStack stack = (ItemStack)storage.get(i);
            if (stack.getItem() instanceof BlockItem blockItem) {
               Block block = blockItem.getBlock();
               if (block == SCContent.BLOCK_POCKET_WALL.get()) {
                  this.materialCounts[0] = this.materialCounts[0] + stack.getCount();
               } else if (block == SCContent.REINFORCED_CRYSTAL_QUARTZ_PILLAR.get()) {
                  this.materialCounts[1] = this.materialCounts[1] + stack.getCount();
               } else if (block == SCContent.REINFORCED_CHISELED_CRYSTAL_QUARTZ.get()) {
                  this.materialCounts[2] = this.materialCounts[2] + stack.getCount();
               }
            }
         }
      }

      this.wallsNeededOverall = (this.size - 2) * (this.size - 2) * 6;
      this.pillarsNeededOverall = (this.size - 2) * 12 - 1;
      this.wallsStillNeeded = this.wallsNeededOverall - this.materialCounts[0];
      this.pillarsStillNeeded = this.pillarsNeededOverall - this.materialCounts[1];
      this.chiseledStillNeeded = 8 - this.materialCounts[2];
      this.manageStructureButton.active = this.isOwner
         && (
            this.minecraft.player.isCreative()
               || this.be.isEnabled()
               || !this.be.isEnabled() && this.hasStorageModule && this.wallsStillNeeded <= 0 && this.pillarsStillNeeded <= 0 && this.chiseledStillNeeded <= 0
         );
      this.updateStructureButtonTooltip();
   }

   public void toggleButtonClicked(Button button) {
      PacketDistributor.sendToServer(
         new ToggleBlockPocketManager(
            this.be.getBlockPos(), this.be.getSize(), this.be.isEnabled() ? ToggleBlockPocketManager.Action.DISABLE : ToggleBlockPocketManager.Action.ENABLE
         ),
         new CustomPacketPayload[0]
      );
      Minecraft.getInstance().player.closeContainer();
   }

   public void sizeButtonClicked(Button button) {
      this.size = this.allowedSizes[((ToggleComponentButton)button).getCurrentIndex()];
      int newMin = (-this.size + 2) / 2;
      int newMax = (this.size - 2) / 2;
      int newOffset;
      if (this.be.getAutoBuildOffset() > 0) {
         newOffset = Math.min(this.be.getAutoBuildOffset(), newMax);
      } else {
         newOffset = Math.max(this.be.getAutoBuildOffset(), newMin);
      }

      this.updateMaterialInformation(false);
      this.be.setSize(this.size);
      this.offsetSlider.setMinValue(newMin);
      this.offsetSlider.setMaxValue(newMax);
      this.be.setAutoBuildOffset(newOffset);
      this.offsetSlider.setValue(newOffset);
      this.sync();
      ((ToggleComponentButton)button).onValueChange();
   }

   public Component updateSizeButtonText(int index) {
      return Utils.localize("gui.securitycraft:blockPocketManager.size", this.size, this.size, this.size);
   }

   public void assembleButtonClicked(Button button) {
      this.be.setSize(this.size);
      PacketDistributor.sendToServer(
         new ToggleBlockPocketManager(this.be.getBlockPos(), this.be.getSize(), ToggleBlockPocketManager.Action.ASSEMBLE), new CustomPacketPayload[0]
      );
      Minecraft.getInstance().player.closeContainer();
   }

   public void updateStructureButtonTooltip() {
      if (!this.be.isEnabled() && !this.manageStructureButton.isActive()) {
         this.manageStructureButton
            .setTooltip(
               Tooltip.create(
                  !this.hasStorageModule
                     ? Utils.localize("gui.securitycraft:blockPocketManager.needStorageModule")
                     : Utils.localize("messages.securitycraft:blockpocket.notEnoughItems")
               )
            );
      } else {
         this.manageStructureButton.setTooltip(null);
      }
   }

   public void outlineButtonClicked(Button button) {
      this.be.toggleOutline();
      this.outlineButton.setMessage(Utils.localize("gui.securitycraft:blockPocketManager.outline." + (!this.be.showsOutline() ? "show" : "hide")));
      this.sync();
   }

   public void offsetSliderReleased(CallbackSlider slider) {
      this.be.setAutoBuildOffset(slider.getValueInt());
      this.sync();
   }

   private void sync() {
      PacketDistributor.sendToServer(
         new SyncBlockPocketManager(this.be.getBlockPos(), this.be.getSize(), this.be.showsOutline(), this.be.getAutoBuildOffset(), this.be.getColor()),
         new CustomPacketPayload[0]
      );
   }
}

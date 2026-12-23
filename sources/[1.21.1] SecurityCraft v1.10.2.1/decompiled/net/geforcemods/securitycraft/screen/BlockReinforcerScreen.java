package net.geforcemods.securitycraft.screen;

import java.util.List;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.inventory.BlockReinforcerMenu;
import net.geforcemods.securitycraft.misc.TintMode;
import net.geforcemods.securitycraft.network.server.SyncBlockReinforcer;
import net.geforcemods.securitycraft.screen.components.ActiveBasedTextureButton;
import net.geforcemods.securitycraft.screen.components.ColorChooser;
import net.geforcemods.securitycraft.screen.components.ColorChooserButton;
import net.geforcemods.securitycraft.screen.components.ToggleComponentButton;
import net.geforcemods.securitycraft.util.ClientUtils;
import net.geforcemods.securitycraft.util.IHasExtraAreas;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class BlockReinforcerScreen extends AbstractContainerScreen<BlockReinforcerMenu> implements IHasExtraAreas {
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/gui/container/universal_block_reinforcer.png");
   private static final ResourceLocation SAVE_SPRITE = SecurityCraft.resLoc("widget/save");
   private static final ResourceLocation SAVE_INACTIVE_SPRITE = SecurityCraft.resLoc("widget/save_inactive");
   private final Component output = Utils.localize("gui.securitycraft:blockReinforcer.output");
   private final Component mode = Utils.localize("gui.securitycraft:blockReinforcer.mode");
   private final Component tint = Utils.localize("gui.securitycraft:blockReinforcer.tint");
   private ToggleComponentButton reinforcingModeButton;
   private ToggleComponentButton tintModeButton;
   private ColorChooser tintColorChooser;
   private ActiveBasedTextureButton saveToConfigButton;
   private int oldTintColor;
   private TintMode oldTintMode;

   public BlockReinforcerScreen(BlockReinforcerMenu menu, Inventory inv, Component title) {
      super(menu, inv, title);
      this.imageHeight = 186;
   }

   protected void init() {
      super.init();
      int tintRowY = this.topPos + 67;
      this.oldTintColor = TintMode.color();
      this.oldTintMode = TintMode.mode();
      this.reinforcingModeButton = (ToggleComponentButton)this.addRenderableWidget(
         new ToggleComponentButton(
            this.leftPos + 89,
            this.topPos + 42,
            80,
            20,
            this::updateReinforcingModeButtonText,
            ((BlockReinforcerMenu)this.menu).isReinforcing ? 0 : 1,
            2,
            this::reinforcingModeButtonClicked
         )
      );
      this.tintModeButton = (ToggleComponentButton)this.addRenderableWidget(
         new ToggleComponentButton(
            this.leftPos + 44, tintRowY, 75, 20, i -> TintMode.values()[i].translate(), this.oldTintMode.ordinal(), 4, this::tintModeButtonClicked
         )
      );
      this.tintColorChooser = new ColorChooser(Component.empty(), this.leftPos + 124, tintRowY, this.oldTintColor, this::colorChanged);
      Button colorChooserButton = (Button)this.addRenderableWidget(new ColorChooserButton(this.leftPos + 124, tintRowY, 20, 20, this.tintColorChooser));
      this.saveToConfigButton = (ActiveBasedTextureButton)this.addRenderableWidget(
         new ActiveBasedTextureButton(this.leftPos + 149, tintRowY, 20, 20, SAVE_SPRITE, SAVE_INACTIVE_SPRITE, 2, 2, 16, 16, this::saveButtonClicked)
      );
      this.updateReinforcingTooltip(((BlockReinforcerMenu)this.menu).isReinforcing);
      this.updateTintTooltip(TintMode.mode());
      colorChooserButton.setTooltip(Tooltip.create(Component.translatable("gui.securitycraft:blockReinforcer.chooseTintColorTooltip")));
      this.updateSaveButton();
      if (((BlockReinforcerMenu)this.menu).isLvl1) {
         this.reinforcingModeButton.active = false;
      }
   }

   private void updateReinforcingTooltip(boolean isReinforcing) {
      this.reinforcingModeButton
         .setTooltip(
            Tooltip.create(
               Component.translatable(
                  isReinforcing ? "gui.securitycraft:blockReinforcer.reinforcing.tooltip" : "gui.securitycraft:blockReinforcer.unreinforcing.tooltip"
               )
            )
         );
   }

   private void updateTintTooltip(TintMode tintMode) {
      this.tintModeButton.setTooltip(Tooltip.create(tintMode.tooltip()));
   }

   private void updateSaveButton() {
      if (TintMode.mode() == ConfigHandler.CLIENT.reinforcedBlockTintMode.get() && TintMode.color() == ConfigHandler.CLIENT.reinforcedBlockTintColor.getAsInt()
         )
       {
         this.saveToConfigButton.active = false;
         this.saveToConfigButton.setTooltip(null);
      } else {
         this.saveToConfigButton.active = true;
         this.saveToConfigButton.setTooltip(Tooltip.create(Component.translatable("gui.securitycraft:blockReinforcer.saveToConfigTooltip")));
      }
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      this.renderTooltip(guiGraphics, mouseX, mouseY);
   }

   protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      guiGraphics.drawString(this.font, this.title, (this.imageWidth - this.font.width(this.title)) / 2, 5, 4210752, false);
      guiGraphics.drawString(this.font, Utils.INVENTORY_TEXT, 8, this.imageHeight - 96 + 2, 4210752, false);
      if (!((BlockReinforcerMenu)this.menu).getResult().isEmpty()) {
         guiGraphics.drawString(this.font, this.output, 128 - this.font.width(this.output), 25, 4210752, false);
      }

      guiGraphics.drawString(this.font, this.mode, 8, 48, 4210752, false);
      guiGraphics.drawString(this.font, this.tint, 8, 73, 4210752, false);
   }

   public void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
      guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
   }

   private Component updateReinforcingModeButtonText(int index) {
      return index == 1 ? Utils.localize("gui.securitycraft:blockReinforcer.unreinforcing") : Utils.localize("gui.securitycraft:blockReinforcer.reinforcing");
   }

   private void reinforcingModeButtonClicked(Button button) {
      if (button instanceof ToggleComponentButton toggleButton) {
         boolean isReinforcing = toggleButton.getCurrentIndex() == 0;
         this.updateReinforcingTooltip(isReinforcing);
         PacketDistributor.sendToServer(new SyncBlockReinforcer(isReinforcing), new CustomPacketPayload[0]);
      }
   }

   private void tintModeButtonClicked(Button button) {
      if (button instanceof ToggleComponentButton toggleButton) {
         TintMode newMode = TintMode.values()[toggleButton.getCurrentIndex()];
         TintMode.setMode(newMode);
         this.updateTintTooltip(newMode);
         this.updateSaveButton();
      }
   }

   private void colorChanged(int newColor) {
      TintMode.setColor(newColor);
      this.updateSaveButton();
   }

   private void saveButtonClicked(Button button) {
      ConfigHandler.CLIENT.reinforcedBlockTintColor.set(TintMode.color());
      ConfigHandler.CLIENT.reinforcedBlockTintMode.set(TintMode.mode());
      ConfigHandler.CLIENT.reinforcedBlockTintColor.save();
      ConfigHandler.CLIENT.reinforcedBlockTintMode.save();
      this.updateSaveButton();
   }

   public void onClose() {
      super.onClose();
      if (TintMode.mode() != this.oldTintMode || TintMode.color() != this.oldTintColor) {
         ClientUtils.recompileAllChunksInRange();
      }
   }

   @Override
   public List<Rect2i> getExtraAreas() {
      return this.tintColorChooser != null ? this.tintColorChooser.getGuiExtraAreas() : List.of();
   }
}

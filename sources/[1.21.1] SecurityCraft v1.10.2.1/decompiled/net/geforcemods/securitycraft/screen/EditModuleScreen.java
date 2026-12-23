package net.geforcemods.securitycraft.screen;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.InputConstants;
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
import java.util.function.IntFunction;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.components.ListModuleData;
import net.geforcemods.securitycraft.network.server.SetListModuleData;
import net.geforcemods.securitycraft.screen.components.CallbackCheckbox;
import net.geforcemods.securitycraft.screen.components.ToggleComponentButton;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.neoforge.client.gui.widget.ScrollPanel;
import net.neoforged.neoforge.network.PacketDistributor;

public class EditModuleScreen extends Screen {
   private static ListModuleData savedData;
   private static final ResourceLocation TEXTURE = SecurityCraft.resLoc("textures/gui/container/edit_module.png");
   private static final ResourceLocation CONFIRM_SPRITE = SecurityCraft.mcResLoc("container/beacon/confirm");
   private static final ResourceLocation CANCEL_SPRITE = SecurityCraft.mcResLoc("container/beacon/cancel");
   private final Component editModule = Utils.localize("gui.securitycraft:editModule");
   private final ItemStack module;
   private final List<PlayerTeam> availableTeams;
   private final Map<PlayerTeam, Boolean> teamsListedStatus = new HashMap<>();
   private EditBox inputField;
   private Button addPlayerButton;
   private Button removePlayerButton;
   private Button copyButton;
   private Button pasteButton;
   private Button clearButton;
   private CallbackCheckbox affectEveryPlayerCheckbox;
   private int xSize = 247;
   private int ySize = 211;
   private int leftPos;
   private int topPos;
   private EditModuleScreen.PlayerList playerList;
   private EditModuleScreen.TeamList teamList;

   public EditModuleScreen(ItemStack item) {
      super(Component.translatable(item.getDescriptionId()));
      this.availableTeams = new ArrayList<>(Minecraft.getInstance().player.getScoreboard().getPlayerTeams());
      this.module = item;
   }

   public void init() {
      super.init();
      this.leftPos = (this.width - this.xSize) / 2;
      this.topPos = (this.height - this.ySize) / 2;
      int guiLeft = (this.width - this.xSize) / 2;
      int guiTop = (this.height - this.ySize) / 2;
      int controlsStartX = (int)(guiLeft + this.xSize * 0.75F) - 57;
      int controlsWidth = 107;
      Component checkboxText = Utils.localize("gui.securitycraft:editModule.affectEveryone");
      int length = this.font.width(checkboxText) + 24;
      this.inputField = (EditBox)this.addRenderableWidget(new EditBox(this.font, controlsStartX, this.height / 2 - 88, 107, 15, Component.empty()) {
         public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (!this.isFocused() || keyCode != 257 && keyCode != 335) {
               return super.keyPressed(keyCode, scanCode, modifiers);
            }

            EditModuleScreen.this.addPlayerButtonClicked(EditModuleScreen.this.addPlayerButton);
            return true;
         }
      });
      this.addPlayerButton = (Button)this.addRenderableWidget(
         new Button(
            controlsStartX,
            this.height / 2 - 68,
            controlsWidth,
            20,
            Utils.localize("gui.securitycraft:editModule.add_player"),
            this::addPlayerButtonClicked,
            Button.DEFAULT_NARRATION
         )
      );
      this.removePlayerButton = (Button)this.addRenderableWidget(
         new Button(
            controlsStartX,
            this.height / 2 - 43,
            controlsWidth,
            20,
            Utils.localize("gui.securitycraft:editModule.remove_player"),
            this::removePlayerButtonClicked,
            Button.DEFAULT_NARRATION
         )
      );
      Button editTeamsButton = (Button)this.addRenderableWidget(
         new EditModuleScreen.NonScrollableToggleComponentButton(
            controlsStartX,
            this.height / 2 - 18,
            controlsWidth,
            20,
            i -> Utils.localize("gui.securitycraft:editModule.edit_teams"),
            0,
            2,
            this::editTeamsButtonClicked
         )
      );
      this.copyButton = (Button)this.addRenderableWidget(
         new Button(
            controlsStartX,
            this.height / 2 + 7,
            controlsWidth,
            20,
            Utils.localize("gui.securitycraft:editModule.copy"),
            this::copyButtonClicked,
            Button.DEFAULT_NARRATION
         )
      );
      this.pasteButton = (Button)this.addRenderableWidget(
         new Button(
            controlsStartX,
            this.height / 2 + 32,
            controlsWidth,
            20,
            Utils.localize("gui.securitycraft:editModule.paste"),
            this::pasteButtonClicked,
            Button.DEFAULT_NARRATION
         )
      );
      this.clearButton = (Button)this.addRenderableWidget(
         new Button(
            controlsStartX,
            this.height / 2 + 57,
            controlsWidth,
            20,
            Utils.localize("gui.securitycraft:editModule.clear"),
            this::clearButtonClicked,
            Button.DEFAULT_NARRATION
         )
      );
      this.playerList = (EditModuleScreen.PlayerList)this.addRenderableWidget(
         new EditModuleScreen.PlayerList(this.minecraft, 110, 165, this.height / 2 - 88, guiLeft + 10)
      );
      this.teamList = (EditModuleScreen.TeamList)this.addRenderableWidget(
         new EditModuleScreen.TeamList(
            this.minecraft, editTeamsButton.getWidth(), 75, editTeamsButton.getY() + editTeamsButton.getHeight(), editTeamsButton.getX()
         )
      );
      this.affectEveryPlayerCheckbox = (CallbackCheckbox)this.addRenderableWidget(
         new CallbackCheckbox(
            guiLeft + this.xSize / 2 - length / 2,
            guiTop + this.ySize - 25,
            20,
            20,
            checkboxText,
            ((ListModuleData)this.module.getOrDefault(SCContent.LIST_MODULE_DATA, ListModuleData.EMPTY)).affectEveryone(),
            newState -> ((ListModuleData)this.module.getOrDefault(SCContent.LIST_MODULE_DATA, ListModuleData.EMPTY))
               .updateAffectEveryone(this.module, newState),
            4210752
         )
      );
      this.teamList.active = false;
      editTeamsButton.active = !this.availableTeams.isEmpty();
      this.refreshFromComponent();
      this.updateButtonStates();
      this.inputField.setMaxLength(16);
      this.inputField.setFilter(s -> !s.contains(" "));
      this.inputField.setResponder(s -> {
         if (s.isEmpty()) {
            this.addPlayerButton.active = false;
         } else {
            ListModuleData listModuleData = (ListModuleData)this.module.get(SCContent.LIST_MODULE_DATA);
            if (listModuleData != null && listModuleData.isPlayerOnList(s)) {
               this.addPlayerButton.active = false;
               this.removePlayerButton.active = true;
               this.playerList.setSelectedIndex(listModuleData.players().indexOf(s));
               return;
            }

            this.addPlayerButton.active = true;
         }

         this.removePlayerButton.active = false;
         this.playerList.setSelectedIndex(-1);
      });
      this.setInitialFocus(this.inputField);
   }

   public void onClose() {
      super.onClose();
      PacketDistributor.sendToServer(
         new SetListModuleData((ListModuleData)this.module.getOrDefault(SCContent.LIST_MODULE_DATA, ListModuleData.EMPTY)), new CustomPacketPayload[0]
      );
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      guiGraphics.drawWordWrap(
         this.font, this.editModule, this.leftPos + this.xSize / 2 - this.font.width(this.editModule) / 2, this.topPos + 6, this.width, 4210752
      );
   }

   public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderTransparentBackground(guiGraphics);
      guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.xSize, this.ySize);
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

      if (this.teamList != null) {
         this.teamList.mouseReleased(mouseX, mouseY, button);
      }

      return super.mouseReleased(mouseX, mouseY, button);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.inputField.isFocused() && this.minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(keyCode, scanCode))) {
         this.onClose();
         return true;
      } else {
         return super.keyPressed(keyCode, scanCode, modifiers);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void addPlayerButtonClicked(Button button) {
      if (!this.inputField.getValue().isEmpty()) {
         ListModuleData listModuleData = (ListModuleData)this.module.getOrDefault(SCContent.LIST_MODULE_DATA, ListModuleData.EMPTY);
         listModuleData = listModuleData.addPlayer(this.module, this.inputField.getValue());
         if (listModuleData.players().size() == 50) {
            this.addPlayerButton.active = false;
         }

         this.inputField.setValue("");
         this.updateButtonStates();
      }
   }

   private void editTeamsButtonClicked(Button button) {
      boolean buttonState = ((ToggleComponentButton)button).getCurrentIndex() == 0;
      this.copyButton.visible = this.pasteButton.visible = this.clearButton.visible = buttonState;
      this.teamList.active = !buttonState;
   }

   private void removePlayerButtonClicked(Button button) {
      if (!this.inputField.getValue().isEmpty()) {
         ((ListModuleData)this.module.getOrDefault(SCContent.LIST_MODULE_DATA, ListModuleData.EMPTY)).removePlayer(this.module, this.inputField.getValue());
         this.inputField.setValue("");
         this.updateButtonStates();
      }
   }

   private void copyButtonClicked(Button button) {
      savedData = (ListModuleData)this.module.get(SCContent.LIST_MODULE_DATA);
      this.copyButton.active = false;
      this.updateButtonStates();
   }

   private void pasteButtonClicked(Button button) {
      if (savedData != null) {
         this.module
            .set(
               SCContent.LIST_MODULE_DATA,
               new ListModuleData(ImmutableList.copyOf(savedData.players()), ImmutableList.copyOf(savedData.teams()), savedData.affectEveryone())
            );
         this.updateButtonStates();
         this.refreshFromComponent();
      }
   }

   private void clearButtonClicked(Button button) {
      this.module.set(SCContent.LIST_MODULE_DATA, ListModuleData.EMPTY);
      this.inputField.setValue("");
      this.updateButtonStates(true);
      this.refreshFromComponent();
   }

   private void updateButtonStates() {
      this.updateButtonStates(false);
   }

   private void updateButtonStates(boolean cleared) {
      ListModuleData listModuleData = (ListModuleData)this.module.getOrDefault(SCContent.LIST_MODULE_DATA, ListModuleData.EMPTY);
      boolean hasNoData = listModuleData.equals(ListModuleData.EMPTY)
         || listModuleData.affectEveryone() && listModuleData.players().isEmpty() && listModuleData.teams().isEmpty();
      if (!cleared && hasNoData) {
         this.addPlayerButton.active = false;
         this.removePlayerButton.active = false;
      } else {
         this.addPlayerButton.active = listModuleData.players().size() < 50 && !this.inputField.getValue().isEmpty();
         this.removePlayerButton.active = !this.inputField.getValue().isEmpty();
      }

      boolean isSameTag = !hasNoData && listModuleData.equals(savedData);
      this.copyButton.active = !isSameTag;
      this.pasteButton.active = savedData != null && !savedData.equals(ListModuleData.EMPTY) && !isSameTag;
      this.clearButton.active = !hasNoData;
   }

   private void refreshFromComponent() {
      ListModuleData listModuleData = (ListModuleData)this.module.get(SCContent.LIST_MODULE_DATA);
      if (listModuleData != null && !listModuleData.equals(ListModuleData.EMPTY)) {
         this.availableTeams.forEach(team -> this.teamsListedStatus.put(team, listModuleData.teams().contains(team.getName())));
         this.affectEveryPlayerCheckbox.setSelected(listModuleData.affectEveryone());
      } else {
         this.availableTeams.forEach(team -> this.teamsListedStatus.put(team, false));
         this.affectEveryPlayerCheckbox.setSelected(false);
      }
   }

   private void renderBox(Tesselator tesselator, int min, int max, int slotTop, int slotBuffer, int borderColor) {
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      BufferBuilder bufferBuilder = tesselator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      bufferBuilder.addVertex(min, slotTop + slotBuffer + 2, 0.0F).setColor(borderColor, borderColor, borderColor, 255);
      bufferBuilder.addVertex(max, slotTop + slotBuffer + 2, 0.0F).setColor(borderColor, borderColor, borderColor, 255);
      bufferBuilder.addVertex(max, slotTop - 2, 0.0F).setColor(borderColor, borderColor, borderColor, 255);
      bufferBuilder.addVertex(min, slotTop - 2, 0.0F).setColor(borderColor, borderColor, borderColor, 255);
      bufferBuilder.addVertex(min + 1, slotTop + slotBuffer + 1, 0.0F).setColor(0, 0, 0, 255);
      bufferBuilder.addVertex(max - 1, slotTop + slotBuffer + 1, 0.0F).setColor(0, 0, 0, 255);
      bufferBuilder.addVertex(max - 1, slotTop - 1, 0.0F).setColor(0, 0, 0, 255);
      bufferBuilder.addVertex(min + 1, slotTop - 1, 0.0F).setColor(0, 0, 0, 255);
      BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
      RenderSystem.disableBlend();
   }

   class NonScrollableToggleComponentButton extends ToggleComponentButton {
      public NonScrollableToggleComponentButton(
         int xPos, int yPos, int width, int height, IntFunction<Component> onValueChange, int initialValue, int toggleCount, OnPress onPress
      ) {
         super(xPos, yPos, width, height, onValueChange, initialValue, toggleCount, onPress);
      }

      @Override
      public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
         return false;
      }
   }

   class PlayerList extends ScrollPanel {
      private static final int SLOT_HEIGHT = 12;
      private static final int LIST_LENGTH = 50;
      private int selectedIndex = -1;

      public PlayerList(Minecraft client, int width, int height, int top, int left) {
         super(client, width, height, top, left);
      }

      protected int getContentHeight() {
         int height = 50 * (9 + 3);
         if (height < this.bottom - this.top - 4) {
            height = this.bottom - this.top - 4;
         }

         return height;
      }

      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         if (this.isMouseOver(mouseX, mouseY) && mouseX < this.left + this.width - 6) {
            int clickedIndex = (int)(mouseY - this.top + this.scrollDistance - this.border) / 12;
            ListModuleData listModuleData = (ListModuleData)EditModuleScreen.this.module.getOrDefault(SCContent.LIST_MODULE_DATA, ListModuleData.EMPTY);
            if (clickedIndex < listModuleData.players().size()) {
               this.selectedIndex = clickedIndex;
               EditModuleScreen.this.inputField.setValue(listModuleData.players().get(clickedIndex));
            }
         }

         return super.mouseClicked(mouseX, mouseY, button);
      }

      protected void drawBackground(GuiGraphics guiGraphics, Tesselator tess, float partialTick) {
         this.drawGradientRect(guiGraphics, this.left, this.top, this.right, this.bottom, -1072689136, -804253680);
      }

      protected void drawPanel(GuiGraphics guiGraphics, int entryRight, int relativeY, Tesselator tessellator, int mouseX, int mouseY) {
         ListModuleData listModuleData = (ListModuleData)EditModuleScreen.this.module.get(SCContent.LIST_MODULE_DATA);
         if (listModuleData != null) {
            int baseY = this.top + this.border - (int)this.scrollDistance;
            int mouseListY = (int)(mouseY - this.top + this.scrollDistance - this.border);
            int slotIndex = mouseListY / 12;
            List<String> players = listModuleData.players();
            if (slotIndex != this.selectedIndex
               && mouseX >= this.left
               && mouseX < this.right - 6
               && slotIndex >= 0
               && mouseListY >= 0
               && slotIndex < 50
               && mouseY >= this.top
               && mouseY <= this.bottom
               && slotIndex < players.size()
               && !players.get(slotIndex).isBlank()) {
               EditModuleScreen.this.renderBox(tessellator, this.left, entryRight - 6, baseY + slotIndex * 12, 8, 128);
            }

            if (this.selectedIndex >= 0) {
               EditModuleScreen.this.renderBox(tessellator, this.left, entryRight - 6, baseY + this.selectedIndex * 12, 8, 255);
            }

            for (int i = 0; i < players.size(); i++) {
               String name = players.get(i);
               if (!name.isEmpty()) {
                  guiGraphics.drawString(
                     EditModuleScreen.this.font,
                     name,
                     this.left - 2 + this.width / 2 - EditModuleScreen.this.font.width(name) / 2,
                     relativeY + 12 * i,
                     13027014,
                     false
                  );
               }
            }
         }
      }

      public void setSelectedIndex(int selectedIndex) {
         this.selectedIndex = selectedIndex;
      }

      public NarrationPriority narrationPriority() {
         return NarrationPriority.NONE;
      }

      public void updateNarration(NarrationElementOutput narrationElementOutput) {
      }
   }

   class TeamList extends ScrollPanel {
      private static final int SLOT_HEIGHT = 12;
      private final int listLength;
      private int selectedIndex = -1;
      private boolean active = true;

      public TeamList(Minecraft client, int width, int height, int top, int left) {
         super(client, width, height, top, left);
         this.listLength = EditModuleScreen.this.availableTeams.size();
      }

      protected int getContentHeight() {
         int height = this.listLength * (9 + 3);
         if (height < this.bottom - this.top - 4) {
            height = this.bottom - this.top - 4;
         }

         return height;
      }

      protected boolean clickPanel(double mouseX, double mouseY, int button) {
         if (this.active) {
            int slotIndex = (int)(mouseY + this.border / 2) / 12;
            if (slotIndex >= 0 && slotIndex < this.listLength) {
               Minecraft mc = Minecraft.getInstance();
               double relativeMouseY = mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight();
               if (relativeMouseY >= this.top && relativeMouseY <= this.bottom) {
                  this.toggleTeam(EditModuleScreen.this.availableTeams.get(slotIndex));
                  EditModuleScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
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
         if (this.active) {
            super.render(guiGraphics, mouseX, mouseY, partialTick);
            int mouseListY = (int)(mouseY - this.top + this.scrollDistance - this.border / 2);
            int slotIndex = mouseListY / 12;
            if (slotIndex >= 0
               && slotIndex < this.listLength
               && mouseX >= this.left
               && mouseX < this.right - 6
               && mouseListY >= 0
               && mouseY >= this.top
               && mouseY <= this.bottom) {
               Component name = EditModuleScreen.this.availableTeams.get(slotIndex).getDisplayName();
               int length = EditModuleScreen.this.font.width(name);
               int baseY = this.top + this.border - (int)this.scrollDistance;
               if (length >= this.width - 6) {
                  guiGraphics.renderTooltip(EditModuleScreen.this.font, name, this.left + 3, baseY + 12 * slotIndex + 12);
               }
            }
         }
      }

      protected void drawPanel(GuiGraphics guiGraphics, int entryRight, int relativeY, Tesselator tessellator, int mouseX, int mouseY) {
         int baseY = this.top + this.border - (int)this.scrollDistance;
         int mouseListY = (int)(mouseY - this.top + this.scrollDistance - this.border / 2);
         int slotIndex = mouseListY / 12;
         if (slotIndex != this.selectedIndex
            && mouseX >= this.left
            && mouseX < this.right - 6
            && slotIndex >= 0
            && mouseListY >= 0
            && slotIndex < this.listLength
            && mouseY >= this.top
            && mouseY <= this.bottom) {
            EditModuleScreen.this.renderBox(tessellator, this.left, entryRight - 6, baseY + slotIndex * 12, 8, 128);
         }

         for (int i = 0; i < this.listLength; i++) {
            int yStart = relativeY + 12 * i;
            PlayerTeam team = EditModuleScreen.this.availableTeams.get(i);
            guiGraphics.drawString(EditModuleScreen.this.font, team.getDisplayName(), this.left + 15, yStart, 13027014, false);
            guiGraphics.blitSprite(
               EditModuleScreen.this.teamsListedStatus.get(team) ? EditModuleScreen.CONFIRM_SPRITE : EditModuleScreen.CANCEL_SPRITE,
               this.left + 1,
               yStart - 3,
               12,
               12
            );
         }
      }

      private void toggleTeam(PlayerTeam teamToToggle) {
         EditModuleScreen.this.teamsListedStatus.put(teamToToggle, !EditModuleScreen.this.teamsListedStatus.get(teamToToggle));
         ((ListModuleData)EditModuleScreen.this.module.getOrDefault(SCContent.LIST_MODULE_DATA, ListModuleData.EMPTY))
            .toggleTeam(EditModuleScreen.this.module, teamToToggle.getName());
         EditModuleScreen.this.updateButtonStates();
      }

      public NarrationPriority narrationPriority() {
         return NarrationPriority.NONE;
      }

      public void updateNarration(NarrationElementOutput narrationElementOutput) {
      }
   }
}

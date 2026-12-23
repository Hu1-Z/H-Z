package top.npcpathfindinglegacy.client.gui;

import java.util.Arrays;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import noppes.npcs.constants.EnumMenuType;
import noppes.npcs.entity.data.DataAI;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketMenuGet;
import noppes.npcs.packets.server.SPacketMenuSave;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import noppes.npcs.shared.client.gui.listeners.IGuiData;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;
import top.npcpathfindinglegacy.pathfinding.IDataAIPathfinding;

public final class SubGuiNpcPathfinding extends SettingsPanel implements ITextfieldListener, ICustomScrollListener, IGuiData {
   public static final String[] MODES = new String[]{"vanilla", "enhanced", "wall", "optimal", "combat", "theta", "jps", "segmented"};
   private final IDataAIPathfinding settings;
   private int mode;
   private GuiCustomScrollNop modes;
   private boolean firstInit = true;
   private int defaultMode;
   private boolean defaultKnown;
   private boolean savingDefault;

   public SubGuiNpcPathfinding(DataAI ai) {
      this.settings = (IDataAIPathfinding)ai;
      this.mode = this.settings.npcpathfindinglegacy$getMode();
   }

   @Override
   public void init() {
      super.init();
      this.modes = this.list(
         this.modes,
         this.guiTop + 36,
         Arrays.stream(MODES).map(m -> "npcpathfindinglegacy.gui.mode." + m).toList(),
         "npcpathfindinglegacy.gui.mode." + MODES[this.mode]
      );
      if (this.firstInit) {
         this.modes.scrollTo(this.modes.getSelected());
         this.firstInit = false;
         Packets.sendServer(new SPacketMenuGet(EnumMenuType.AI));
      }

      int y = this.controlsTop();
      if (this.mode == 1) {
         this.number(1, this.guiLeft + this.imageWidth - 66, y, this.settings.npcpathfindinglegacy$getWalkTendency(), 0, 100);
         this.number(2, this.guiLeft + this.imageWidth - 66, y + 23, this.settings.npcpathfindinglegacy$getJumpTendency(), 0, 100);
         this.number(3, this.guiLeft + this.imageWidth - 66, y + 46, this.settings.npcpathfindinglegacy$getParkourMaxDist(), 0, 5);
         this.number(4, this.guiLeft + this.imageWidth - 66, y + 69, this.settings.npcpathfindinglegacy$getChaseJumpInterval(), 0, 200);
      } else if (this.mode == 4) {
         this.number(3, this.guiLeft + this.imageWidth - 66, y, this.settings.npcpathfindinglegacy$getParkourMaxDist(), 0, 5);
      } else if (this.mode == 3 || this.mode >= 5) {
         this.button(5, this.guiLeft + this.imageWidth - 76, y, 58, this.settings.npcpathfindinglegacy$getAllowSprint() ? "gui.yes" : "gui.no", false);
      }

      this.comfortDistance(6, this.guiTop + this.imageHeight - 58, this.settings.npcpathfindinglegacy$getComfortDistance());
      this.addButton(
         new GuiButtonNop(this, 67, this.guiLeft + 12, this.guiTop + this.imageHeight - 25, this.split() - 20, 20, "npcpathfindinglegacy.gui.set_default") {
            public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
               if (this.active) {
                  super.renderWidget(graphics, mouseX, mouseY, partialTicks);
               } else {
                  graphics.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), -16250872);
                  graphics.drawCenteredString(SubGuiNpcPathfinding.this.font, this.getMessage(), this.getX() + this.getWidth() / 2, this.getY() + 6, 12105912);
               }
            }
         }
      );
      this.updateDefaultButton();
      this.button(66, this.guiLeft + this.imageWidth - 76, this.guiTop + this.imageHeight - 25, 64, "npcpathfindinglegacy.gui.done", false);
   }

   private void updateDefaultButton() {
      GuiButtonNop button = this.getButton(67);
      if (button != null) {
         boolean isDefault = this.mode == this.defaultMode;
         button.setMessage(Component.translatable(isDefault ? "npcpathfindinglegacy.gui.is_default" : "npcpathfindinglegacy.gui.set_default"));
         button.setEnabled(this.defaultKnown && !this.savingDefault && !isDefault);
      }
   }

   public void setGuiData(CompoundTag data) {
      if (data.contains("NPC_DefaultPathfindingMode", 3)) {
         int synced = data.getInt("NPC_DefaultPathfindingMode");
         if (synced >= 0 && synced <= 7) {
            this.defaultMode = synced;
            this.defaultKnown = true;
            this.savingDefault = false;
            this.updateDefaultButton();
         }
      }
   }

   private int controlsTop() {
      return this.guiTop + this.imageHeight - 61 - (this.mode == 1 ? 92 : (this.mode != 4 && this.mode != 3 && this.mode < 5 ? 0 : 23));
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      this.panel(graphics, "npcpathfindinglegacy.gui.title");
      int x = this.right();
      int y = this.guiTop + 40;
      this.text(graphics, "npcpathfindinglegacy.gui.mode." + MODES[this.mode], x, y, 14730858);
      this.description(
         graphics,
         y + 19,
         this.controlsTop() - 6,
         "npcpathfindinglegacy.gui.scene." + MODES[this.mode],
         "npcpathfindinglegacy.gui.limit." + MODES[this.mode],
         "npcpathfindinglegacy.gui.traffic_hint",
         "npcpathfindinglegacy.gui.default_hint"
      );
      y = this.controlsTop() + 5;
      if (this.mode == 1) {
         this.text(graphics, "npcpathfindinglegacy.gui.walkTendency", x, y, 15395562);
         this.text(graphics, "npcpathfindinglegacy.gui.jumpTendency", x, y + 23, 15395562);
         this.text(graphics, "npcpathfindinglegacy.gui.parkourMaxDist", x, y + 46, 15395562);
         this.text(graphics, "npcpathfindinglegacy.gui.chaseJumpInterval", x, y + 69, 15395562);
      } else if (this.mode == 4) {
         this.text(graphics, "npcpathfindinglegacy.gui.parkourMaxDist", x, y, 15395562);
      } else if (this.mode == 3 || this.mode >= 5) {
         this.text(graphics, "npcpathfindinglegacy.gui.allowSprint", x, y, 15395562);
      }

      this.text(graphics, "npcpathfindinglegacy.gui.comfortDistance", x, this.guiTop + this.imageHeight - 54, 15395562);
      super.render(graphics, mouseX, mouseY, partialTicks);
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 5) {
         this.settings.npcpathfindinglegacy$setAllowSprint(!this.settings.npcpathfindinglegacy$getAllowSprint());
         this.init();
      } else if (button.id == 67) {
         if (!this.defaultKnown || this.savingDefault || this.mode == this.defaultMode) {
            return;
         }

         GuiTextFieldNop.unfocus();
         this.savingDefault = true;
         this.updateDefaultButton();
         CompoundTag request = new CompoundTag();
         request.putInt("NPC_SetDefaultPathfinding", this.mode);
         Packets.sendServer(new SPacketMenuSave(EnumMenuType.AI, request));
      } else if (button.id == 66) {
         GuiTextFieldNop.unfocus();
         this.close();
      }
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      int index = scroll.getSelectedIndex();
      if (index >= 0 && index < MODES.length) {
         GuiTextFieldNop.unfocus();
         this.mode = index;
         this.descriptionScroll = 0;
         this.settings.npcpathfindinglegacy$setMode(this.mode);
         this.init();
      }
   }

   public void scrollDoubleClicked(String selected, GuiCustomScrollNop scroll) {
   }

   public void unFocused(GuiTextFieldNop field) {
      switch (field.id) {
         case 1:
            this.settings.npcpathfindinglegacy$setWalkTendency(field.getInteger());
            break;
         case 2:
            this.settings.npcpathfindinglegacy$setJumpTendency(field.getInteger());
            break;
         case 3:
            this.settings.npcpathfindinglegacy$setParkourMaxDist(field.getInteger());
            break;
         case 4:
            this.settings.npcpathfindinglegacy$setChaseJumpInterval(field.getInteger());
         case 5:
         default:
            break;
         case 6:
            this.settings.npcpathfindinglegacy$setComfortDistance(field.getFloat());
      }
   }
}

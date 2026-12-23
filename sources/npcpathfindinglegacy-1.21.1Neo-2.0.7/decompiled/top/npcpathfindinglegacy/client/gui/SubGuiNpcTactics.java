package top.npcpathfindinglegacy.client.gui;

import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import noppes.npcs.entity.data.DataAI;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;
import top.npcpathfindinglegacy.pathfinding.IDataAIPathfinding;
import top.npcpathfindinglegacy.tactics.ITacticsData;
import top.npcpathfindinglegacy.tactics.TacticType;

public final class SubGuiNpcTactics extends SettingsPanel implements ITextfieldListener, ICustomScrollListener {
   private final ITacticsData data;
   private final IDataAIPathfinding pathfinding;
   private TacticType selected;
   private TacticType preview;
   private int tab;
   private GuiCustomScrollNop tactics;

   public SubGuiNpcTactics(DataAI ai) {
      this.data = (ITacticsData)ai;
      this.pathfinding = (IDataAIPathfinding)ai;
      this.selected = TacticType.byId(this.data.npcpathfindinglegacy$getTactic());
      this.preview = this.selected;
      this.tab = !this.selected.group() && this.selected.maneuvers() ? 2 : 1;
   }

   private List<TacticType> choices() {
      return Arrays.stream(TacticType.values()).filter(t -> t.maneuvers() && (this.tab == 1 ? t.group() : !t.group())).toList();
   }

   @Override
   public void init() {
      super.init();
      int tabWidth = (this.split() - 20) / 2;
      this.button(0, this.guiLeft + 12, this.guiTop + 36, tabWidth - 1, "npcpathfindinglegacy.tactics.default", this.selected == TacticType.ASSAULT);
      this.button(
         20,
         this.guiLeft + 12 + tabWidth,
         this.guiTop + 36,
         this.split() - 20 - tabWidth,
         "npcpathfindinglegacy.tactics.none",
         this.selected == TacticType.NONE
      );

      for (int i = 1; i <= 2; i++) {
         this.button(10 + i, this.guiLeft + 12 + (i - 1) * tabWidth, this.guiTop + 62, tabWidth - 2, "npcpathfindinglegacy.tactics.tab." + i, i == this.tab);
      }

      this.tactics = this.list(this.tactics, this.guiTop + 88, this.choices().stream().map(TacticType::key).toList(), this.selected.key());
      if (this.preview.maneuvers()) {
         this.number(2, this.guiLeft + this.imageWidth - 66, this.guiTop + this.imageHeight - 88, this.data.npcpathfindinglegacy$getTacticRadius(), 3, 24);
         if (this.preview.group()) {
            this.number(1, this.guiLeft + this.imageWidth - 66, this.guiTop + this.imageHeight - 111, this.data.npcpathfindinglegacy$getSquad(), 0, 9999);
         }
      }

      this.comfortDistance(3, this.guiTop + this.imageHeight - 58, this.pathfinding.npcpathfindinglegacy$getComfortDistance());
      this.button(66, this.guiLeft + this.imageWidth - 76, this.guiTop + this.imageHeight - 25, 64, "npcpathfindinglegacy.gui.done", false);
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      this.panel(graphics, "ai.tacticalvariant");
      int x = this.right();
      int y = this.guiTop + 40;
      this.text(graphics, this.preview.key(), x, y, 14730858);
      int bottom = this.guiTop + this.imageHeight - (!this.preview.maneuvers() ? 66 : (this.preview.group() ? 119 : 96));
      if (this.preview == TacticType.FORMATION) {
         this.description(
            graphics,
            y + 19,
            bottom,
            this.preview.key() + ".hint",
            "npcpathfindinglegacy.tactics.weapon_hint",
            "npcpathfindinglegacy.tactics.formation_hint",
            "npcpathfindinglegacy.gui.traffic_hint"
         );
      } else {
         this.description(
            graphics, y + 19, bottom, this.preview.key() + ".hint", "npcpathfindinglegacy.tactics.weapon_hint", "npcpathfindinglegacy.gui.traffic_hint"
         );
      }

      if (this.preview.maneuvers()) {
         this.text(graphics, "npcpathfindinglegacy.tactics.radius", x, this.guiTop + this.imageHeight - 84, 15395562);
         if (this.preview.group()) {
            this.text(graphics, "npcpathfindinglegacy.tactics.squad", x, this.guiTop + this.imageHeight - 107, 15395562);
         }
      }

      this.text(graphics, "npcpathfindinglegacy.gui.comfortDistance", x, this.guiTop + this.imageHeight - 54, 15395562);
      graphics.drawString(
         this.font,
         Component.translatable("npcpathfindinglegacy.tactics.current", new Object[]{Component.translatable(this.selected.key())}),
         this.guiLeft + 12,
         this.guiTop + this.imageHeight - 19,
         12105912,
         false
      );
      super.render(graphics, mouseX, mouseY, partialTicks);
   }

   private void select(TacticType type) {
      GuiTextFieldNop.unfocus();
      this.selected = this.preview = type;
      this.descriptionScroll = 0;
      this.data.npcpathfindinglegacy$setTactic(type.id());
      this.init();
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 0) {
         this.select(TacticType.ASSAULT);
      } else if (button.id == 20) {
         this.select(TacticType.NONE);
      } else if (button.id == 11 || button.id == 12) {
         GuiTextFieldNop.unfocus();
         this.tab = button.id - 10;
         this.preview = this.choices().contains(this.selected) ? this.selected : this.choices().get(0);
         this.descriptionScroll = 0;
         this.init();
      } else if (button.id == 66) {
         GuiTextFieldNop.unfocus();
         this.close();
      }
   }

   public void scrollClicked(double x, double y, int button, GuiCustomScrollNop scroll) {
      int index = scroll.getSelectedIndex();
      List<TacticType> choices = this.choices();
      if (index >= 0 && index < choices.size()) {
         this.select(choices.get(index));
      }
   }

   public void scrollDoubleClicked(String selected, GuiCustomScrollNop scroll) {
   }

   public void unFocused(GuiTextFieldNop field) {
      if (field.id == 1) {
         this.data.npcpathfindinglegacy$setSquad(field.getInteger());
      }

      if (field.id == 2) {
         this.data.npcpathfindinglegacy$setTacticRadius(field.getInteger());
      }

      if (field.id == 3) {
         this.pathfinding.npcpathfindinglegacy$setComfortDistance(field.getFloat());
      }
   }
}

package top.cnpcplus.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import noppes.npcs.client.gui.util.GuiNPCInterface;
import noppes.npcs.constants.EnumQuestRepeat;
import noppes.npcs.controllers.data.Quest;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import top.cnpcplus.quest.QuestAreaKill;
import top.cnpcplus.quest.QuestCraft;
import top.cnpcplus.quest.QuestExplore;

public final class SubGuiQuestPicker extends GuiQuestPanel {
   private static final String[] TYPES = new String[]{
      "quest.item", "quest.dialog", "quest.kill", "quest.location", "quest.areakill", "quest.manual", "cnpcplus.quest.craft", "cnpcplus.quest.explore"
   };
   private static final String[] REPEATS = new String[]{"gui.no", "gui.yes", "quest.mcdaily", "quest.mcweekly", "quest.rldaily", "quest.rlweekly"};
   private final GuiNPCInterface parent;
   private final Quest quest;
   private final boolean repeat;

   public SubGuiQuestPicker(GuiNPCInterface parent, Quest quest, boolean repeat) {
      this.parent = parent;
      this.quest = quest;
      this.repeat = repeat;
      this.imageWidth = 320;
      this.imageHeight = repeat ? 208 : 240;
   }

   @Override
   public void init() {
      super.init();
      String[] choices = this.repeat ? REPEATS : TYPES;

      for (int i = 0; i < choices.length; i++) {
         int y = this.guiTop + 30 + i * 23;
         GuiButtonNop choice = new GuiButtonNop(this, i, this.guiLeft + 12, y, this.imageWidth - 24, 20, choices[i]);
         if (!this.repeat) {
            choice.setTooltip(Tooltip.create(Component.translatable("cnpcplus.quest.type." + i + ".help")));
         }

         this.addButton(choice);
      }
   }

   public void buttonEvent(GuiButtonNop button) {
      if (this.repeat) {
         if (button.id >= 0 && button.id < EnumQuestRepeat.values().length) {
            this.quest.repeat = EnumQuestRepeat.values()[button.id];
            GuiButtonNop display = this.parent.getButton(108);
            if (display != null) {
               display.setDisplayText(REPEATS[button.id]);
            }
         }
      } else if (button.id >= 0 && button.id < TYPES.length) {
         this.quest.setType(button.id);
         if (button.id == 4) {
            this.quest.questInterface = new QuestAreaKill();
         } else if (button.id == 6) {
            this.quest.questInterface = new QuestCraft();
         } else if (button.id == 7) {
            this.quest.questInterface = new QuestExplore();
         }

         this.quest.questInterface.questId = this.quest.id;
         GuiButtonNop display = this.parent.getButton(106);
         if (display != null) {
            display.setDisplayText(TYPES[button.id]);
         }
      }

      this.close();
   }

   @Override
   protected void renderPanel(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderPanel(graphics, mouseX, mouseY, partialTick);
      graphics.drawCenteredString(
         this.font,
         I18n.get(this.repeat ? "cnpcplus.quest.repeat.title" : "cnpcplus.quest.type.title", new Object[0]),
         this.guiLeft + this.imageWidth / 2,
         this.guiTop + 10,
         2105376
      );
      graphics.drawCenteredString(
         this.font,
         I18n.get(this.repeat ? "cnpcplus.quest.repeat.help" : "cnpcplus.quest.type.help", new Object[0]),
         this.guiLeft + this.imageWidth / 2,
         this.guiTop + 20,
         6842472
      );
   }
}

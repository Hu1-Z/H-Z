package bin.cnpcplus.melee.client;

import bin.cnpcplus.melee.BuffTable;
import bin.cnpcplus.melee.MeleeBuff;
import bin.cnpcplus.melee.MeleeBuffUtil;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import noppes.npcs.entity.data.DataMelee;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;

public class SubGuiMeleeBuffs extends GuiBasic implements ITextfieldListener, ICustomScrollListener {
   private static final int SCROLL_AVAILABLE = 0;
   private static final int SCROLL_SELECTED = 1;
   private static final int FIELD_AMP = 2;
   private static final int FIELD_SECONDS = 3;
   private static final int BTN_ADD = 11;
   private static final int BTN_REMOVE = 12;
   private static final int BTN_CLEAR = 14;
   private static final int BTN_DONE = 66;
   private final BuffTable table;
   private GuiCustomScrollNop available;
   private GuiCustomScrollNop chosen;
   private final Map<String, String> availableNames = new LinkedHashMap<>();
   private final Map<String, String> chosenNames = new LinkedHashMap<>();
   private int amplifier = 0;
   private int seconds = 5;

   public SubGuiMeleeBuffs(DataMelee stats) {
      this(MeleeBuffUtil.tableFor(stats));
   }

   public SubGuiMeleeBuffs(BuffTable table) {
      this.table = table;
      this.setBackground("menubg.png");
      this.imageWidth = 420;
      this.imageHeight = 240;
      this.closeOnEsc = true;
   }

   private List<MeleeBuff> buffs() {
      List<MeleeBuff> result = new ArrayList<>();
      this.table.get().forEach((id, value) -> result.add(new MeleeBuff(id, value[0], value[1])));
      return result;
   }

   public void init() {
      super.init();
      this.addLabel(new GuiLabel(0, I18n.get("cnpcplus.melee.buffs", new Object[0]), this.guiLeft + 4, this.guiTop + 6));
      this.addLabel(new GuiLabel(1, "stats.amplify", this.guiLeft + 150, this.guiTop + 11));
      GuiTextFieldNop ampField = new GuiTextFieldNop(2, this, this.guiLeft + 210, this.guiTop + 6, 40, 18, this.amplifier + "");
      this.addTextField(ampField);
      ampField.numbersOnly = true;
      ampField.setMinMaxDefault(0, 255, 0);
      this.addLabel(new GuiLabel(2, "gui.time", this.guiLeft + 262, this.guiTop + 11));
      GuiTextFieldNop timeField = new GuiTextFieldNop(3, this, this.guiLeft + 310, this.guiTop + 6, 50, 18, this.seconds + "");
      this.addTextField(timeField);
      timeField.numbersOnly = true;
      timeField.setMinMaxDefault(1, 99999, 5);
      if (this.available == null) {
         this.available = new GuiCustomScrollNop(this, 0);
         this.available.setSize(150, 170);
      }

      this.available.guiLeft = this.guiLeft + 4;
      this.available.guiTop = this.guiTop + 40;
      this.addScroll(this.available);
      this.addLabel(new GuiLabel(11, "beacon.availableEffects", this.guiLeft + 4, this.guiTop + 30));
      if (this.chosen == null) {
         this.chosen = new GuiCustomScrollNop(this, 1);
         this.chosen.setSize(190, 170);
      }

      this.chosen.guiLeft = this.guiLeft + 226;
      this.chosen.guiTop = this.guiTop + 40;
      this.addScroll(this.chosen);
      this.addLabel(new GuiLabel(12, "beacon.currentEffects", this.guiLeft + 226, this.guiTop + 30));
      this.cnpcplus$rebuildLists();
      this.addButton(new GuiButtonNop(this, 11, this.guiLeft + 158, this.guiTop + 60, 60, 20, ">"));
      this.addButton(new GuiButtonNop(this, 12, this.guiLeft + 158, this.guiTop + 84, 60, 20, "<"));
      this.addButton(new GuiButtonNop(this, 14, this.guiLeft + 158, this.guiTop + 112, 60, 20, "<<"));
      this.addButton(new GuiButtonNop(this, 66, this.guiLeft + 330, this.guiTop + 216, 84, 20, "gui.done"));
   }

   private void cnpcplus$rebuildLists() {
      this.availableNames.clear();
      this.chosenNames.clear();
      List<MeleeBuff> current = this.buffs();
      List<String> chosenIds = new ArrayList<>();

      for (MeleeBuff b : current) {
         if (b != null && b.effectId != null) {
            chosenIds.add(b.effectId);
         }
      }

      List<String> availableList = new ArrayList<>();

      for (String id : MeleeBuffUtil.allEffectIds()) {
         if (!chosenIds.contains(id)) {
            String display = cnpcplus$displayName(id);
            if (this.availableNames.containsKey(display)) {
               display = display + " [" + id + "]";
            }

            this.availableNames.put(display, id);
            availableList.add(display);
         }
      }

      this.available.setUnsortedList(availableList);
      List<String> chosenList = new ArrayList<>();

      for (MeleeBuff b : current) {
         if (b != null && b.effectId != null) {
            String display = cnpcplus$displayName(b.effectId)
               + ("cnpcplus:fire".equals(b.effectId) ? "" : " " + I18n.get("enchantment.level." + (b.amp + 1), new Object[0]))
               + " ("
               + b.seconds
               + "s)";
            if (this.chosenNames.containsKey(display)) {
               display = display + " [" + b.effectId + "]";
            }

            this.chosenNames.put(display, b.effectId);
            chosenList.add(display);
         }
      }

      this.chosen.setUnsortedList(chosenList);
   }

   private static String cnpcplus$displayName(String id) {
      String key = MeleeBuffUtil.descriptionIdOf(id);
      if (key == null) {
         return id;
      }

      String name = I18n.get(key, new Object[0]);
      return name.equals(key) ? id : name;
   }

   private MeleeBuff cnpcplus$find(String id) {
      for (MeleeBuff b : this.buffs()) {
         if (b != null && id.equals(b.effectId)) {
            return b;
         }
      }

      return null;
   }

   private void cnpcplus$put(String id) {
      this.table.put(id, this.amplifier, this.seconds);
   }

   private void cnpcplus$remove(String id) {
      this.table.remove(id);
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button != null) {
         this.cnpcplus$readFields();
         if (button.id == 11) {
            if (this.available.hasSelected()) {
               String id = this.availableNames.get(this.available.getSelected());
               if (id != null) {
                  this.cnpcplus$put(id);
               }
            }

            this.cnpcplus$refresh();
         } else if (button.id == 12) {
            if (this.chosen.hasSelected()) {
               String id = this.chosenNames.get(this.chosen.getSelected());
               if (id != null) {
                  this.cnpcplus$remove(id);
               }
            }

            this.cnpcplus$refresh();
         } else if (button.id == 14) {
            this.table.clear();
            this.cnpcplus$refresh();
         } else if (button.id == 66) {
            this.close();
         }
      }
   }

   private void cnpcplus$refresh() {
      this.available.setSelectedIndex(-1);
      this.chosen.setSelectedIndex(-1);
      this.init();
   }

   public void scrollClicked(double mouseX, double mouseY, int button, GuiCustomScrollNop scroll) {
      if (scroll == this.chosen && this.chosen.hasSelected()) {
         String id = this.chosenNames.get(this.chosen.getSelected());
         if (id != null) {
            MeleeBuff buff = this.cnpcplus$find(id);
            if (buff != null) {
               this.amplifier = buff.amp;
               this.seconds = buff.seconds;
               GuiTextFieldNop amp = this.getTextField(2);
               if (amp != null) {
                  amp.setValue(String.valueOf(this.amplifier));
               }

               GuiTextFieldNop time = this.getTextField(3);
               if (time != null) {
                  time.setValue(String.valueOf(this.seconds));
               }
            }
         }
      }
   }

   public void scrollDoubleClicked(String selection, GuiCustomScrollNop scroll) {
      if (selection != null) {
         this.cnpcplus$readFields();
         if (scroll == this.available) {
            String id = this.availableNames.get(selection);
            if (id != null) {
               this.cnpcplus$put(id);
               this.cnpcplus$refresh();
            }
         } else if (scroll == this.chosen) {
            String id = this.chosenNames.get(selection);
            if (id != null) {
               this.cnpcplus$put(id);
               this.cnpcplus$refresh();
            }
         }
      }
   }

   private void cnpcplus$readFields() {
      GuiTextFieldNop amp = this.getTextField(2);
      if (amp != null) {
         this.amplifier = MeleeBuff.clampAmp(amp.getInteger());
      }

      GuiTextFieldNop time = this.getTextField(3);
      if (time != null) {
         this.seconds = MeleeBuff.clampSeconds(time.getInteger());
      }
   }

   public void unFocused(GuiTextFieldNop textfield) {
      if (textfield != null) {
         if (textfield.id == 2) {
            this.amplifier = MeleeBuff.clampAmp(textfield.getInteger());
         } else if (textfield.id == 3) {
            this.seconds = MeleeBuff.clampSeconds(textfield.getInteger());
         }
      }
   }

   public void save() {
      this.cnpcplus$readFields();
   }

   public void elementClicked() {
   }

   public Screen getSubGui() {
      return super.getSubGui();
   }
}

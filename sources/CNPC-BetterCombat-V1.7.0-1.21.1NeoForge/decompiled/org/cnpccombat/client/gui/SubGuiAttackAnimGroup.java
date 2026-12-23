package org.cnpccombat.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import noppes.npcs.shared.client.gui.components.GuiBasic;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiLabel;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import org.cnpccombat.api.NpcAnimGroupData;
import org.cnpccombat.logic.AnimationGroupRegistry;

@OnlyIn(Dist.CLIENT)
public class SubGuiAttackAnimGroup extends GuiBasic implements ICustomScrollListener {
   private static final int ID_SCROLL = 0;
   private static final int ID_CLEAR = 60;
   private static final int ID_DONE = 66;
   private final NpcAnimGroupData data;
   private GuiCustomScrollNop scroll;

   public SubGuiAttackAnimGroup(NpcAnimGroupData data) {
      this.data = data;
      this.setBackground("menubg.png");
      this.imageWidth = 256;
      this.imageHeight = 216;
   }

   public void init() {
      super.init();
      this.addLabel(new GuiLabel(0, "cnpccombat.gui.attackAnimGroup", this.guiLeft + 6, this.guiTop + 6));
      String current = this.data.cnpc$getAttackAnimGroup();
      this.addLabel(new GuiLabel(1, current != null && !current.isBlank() ? current : "cnpccombat.gui.groupNone", this.guiLeft + 6, this.guiTop + 20));
      if (this.scroll == null) {
         this.scroll = new GuiCustomScrollNop(this, 0);
         this.scroll.setSize(244, 156);
      }

      this.scroll.guiLeft = this.guiLeft + 6;
      this.scroll.guiTop = this.guiTop + 32;
      List<String> options = new ArrayList<>(AnimationGroupRegistry.available());
      this.scroll.setList(options);
      if (current != null && !current.isBlank()) {
         this.scroll.setSelected(current);
         this.scroll.scrollTo(current);
      }

      this.addScroll(this.scroll);
      this.addButton(new GuiButtonNop(this, 60, this.guiLeft + 6, this.guiTop + 192, 90, 20, "cnpccombat.gui.clearGroup"));
      this.addButton(new GuiButtonNop(this, 66, this.guiLeft + 190, this.guiTop + 192, 60, 20, "gui.done"));
   }

   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 60) {
         this.data.cnpc$setAttackAnimGroup(null);
         if (this.scroll != null) {
            this.scroll.setSelectedIndex(-1);
         }

         this.init();
      } else {
         if (button.id == 66) {
            this.close();
         }
      }
   }

   public void scrollClicked(double mouseX, double mouseY, int button, GuiCustomScrollNop scrolled) {
      String selected = scrolled.getSelected();
      if (selected != null && !selected.isBlank()) {
         this.data.cnpc$setAttackAnimGroup(selected);
         this.init();
      }
   }

   public void scrollDoubleClicked(String selection, GuiCustomScrollNop scrolled) {
      if (selection != null && !selection.isBlank()) {
         this.data.cnpc$setAttackAnimGroup(selection);
         this.close();
      }
   }
}

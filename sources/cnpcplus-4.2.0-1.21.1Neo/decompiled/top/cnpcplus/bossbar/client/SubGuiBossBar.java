package top.cnpcplus.bossbar.client;

import noppes.npcs.client.gui.mainmenu.GuiNpcDisplay;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import top.cnpcplus.bossbar.BossBarData;
import top.cnpcplus.bossbar.BossBarSettings;
import top.cnpcplus.client.gui.SubGuiColorWheel;

public final class SubGuiBossBar extends SubGuiColorWheel {
   private final GuiNpcDisplay parent;
   private int mode;

   public SubGuiBossBar(GuiNpcDisplay parent) {
      super(BossBarData.get(parent.npc.display).rgb(), null);
      this.parent = parent;
      this.mode = BossBarData.get(parent.npc.display).mode();
   }

   @Override
   public void init() {
      super.init();
      this.addButton(
         new GuiButtonNop(
            this,
            0,
            this.guiLeft + 154,
            this.guiTop + 34,
            128,
            20,
            new String[]{"cnpcplus.bossbar.off", "cnpcplus.bossbar.always", "cnpcplus.bossbar.attacking"},
            this.mode
         )
      );
   }

   @Override
   public void buttonEvent(GuiButtonNop button) {
      if (button.id == 0) {
         this.mode = button.getValue();
      } else {
         super.buttonEvent(button);
      }
   }

   @Override
   public void save() {
      try {
         BossBarData.put(this.parent.npc, new BossBarSettings(this.mode, this.rgb));
         this.parent.save();
      } finally {
         super.save();
      }
   }
}

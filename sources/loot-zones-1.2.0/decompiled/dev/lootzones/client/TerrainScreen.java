package dev.lootzones.client;

import dev.lootzones.Zone;
import net.minecraft.network.chat.Component;

final class TerrainScreen extends AdminScreen {
   private static final String[] SKY = new String[]{"Любое место", "Только под открытым небом", "Только под крышей"};
   private final ChestScreen parent;
   private final Zone zone;

   TerrainScreen(ChestScreen var1, Zone var2) {
      super(Component.literal("Условия размещения"));
      this.parent = var1;
      this.zone = var2;
   }

   private Component floor(String var1, boolean var2) {
      return Component.literal(var1 + (var2 ? "  §cВыкл." : "  §aВкл."));
   }

   protected void init() {
      this.sizePanel(292, 176);
      int var1 = this.panelWidth - 24;
      this.button(this.x + 12, this.y + 30, var1, Component.literal(SKY[this.zone.sky]), var1x -> {
         this.zone.sky = (this.zone.sky + 1) % SKY.length;
         var1x.setMessage(Component.literal(SKY[this.zone.sky]));
      });
      this.button(this.x + 12, this.y + 56, var1, this.floor("Земля", this.zone.denyDirt), var1x -> {
         this.zone.denyDirt = !this.zone.denyDirt;
         var1x.setMessage(this.floor("Земля", this.zone.denyDirt));
      });
      this.button(this.x + 12, this.y + 82, var1, this.floor("Трава", this.zone.denyGrass), var1x -> {
         this.zone.denyGrass = !this.zone.denyGrass;
         var1x.setMessage(this.floor("Трава", this.zone.denyGrass));
      });
      this.button(this.x + 12, this.y + 108, var1, this.floor("Песок", this.zone.denySand), var1x -> {
         this.zone.denySand = !this.zone.denySand;
         var1x.setMessage(this.floor("Песок", this.zone.denySand));
      });
      this.button(this.x + 12, this.y + 142, var1, Component.literal("Готово"), var1x -> this.onClose());
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}

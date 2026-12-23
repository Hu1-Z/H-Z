package dev.lootzones.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

final class PresetsScreen extends AdminScreen {
   private final ZoneScreen parent;
   private final ListTag zones;
   private final boolean ready;
   private int source;
   private int choice;
   private String name = "";

   PresetsScreen(ZoneScreen var1, ListTag var2, boolean var3) {
      super(Component.literal("Пресеты LootZone"));
      this.parent = var1;
      this.zones = var2;
      this.ready = var3;
   }

   protected void init() {
      this.sizePanel(406, 228);
      int var1 = this.x + 12;
      int var2 = this.panelWidth - 24;
      if (!this.zones.isEmpty()) {
         CompoundTag var3 = this.zones.getCompound(this.source);
         String var4 = BlockPos.of(var3.getLong("a")).toShortString() + " → " + BlockPos.of(var3.getLong("b")).toShortString();
         this.button(var1, this.y + 44, var2, Component.literal(this.source + 1 + "  " + var4 + "  ›"), var1x -> {
            this.source = (this.source + 1) % this.zones.size();
            this.rebuildWidgets();
         });
         EditBox var5 = this.field(var1, this.y + 70, var2 - 102, Component.literal("Имя"), this.name, 32);
         var5.setHint(Component.literal("Имя пресета"));
         Button var6 = this.button(var1 + var2 - 96, this.y + 70, 96, Component.literal("Сохранить"), var2x -> {
            CompoundTag var3x = var3.copy();
            var3x.putString("name", this.name);
            LootClient.send("preset", var3x);
            var2x.active = false;
         });
         var6.active = !this.name.isBlank();
         var5.setResponder(var2x -> {
            this.name = var2x;
            var6.active = !var2x.isBlank();
         });
      }

      ListTag var7 = LootClient.names;
      this.button(var1, this.y + 138, var2, Component.literal(var7.isEmpty() ? "Нет пресетов" : var7.getString(this.choice) + "   ›"), var2x -> {
         this.choice = (this.choice + 1) % var7.size();
         this.rebuildWidgets();
      }).active = var7.size() > 1;
      this.button(var1, this.y + 164, var2, Component.literal("Сохранить для выделенной области"), var2x -> {
         CompoundTag var3x = new CompoundTag();
         var3x.putLong("a", LootClient.first().asLong());
         var3x.putLong("b", LootClient.second().asLong());
         var3x.putString("name", var7.getString(this.choice));
         LootClient.send("apply", var3x);
         var2x.active = false;
      }).active = this.ready && !var7.isEmpty();
      int var8 = (var2 - 8) / 3;
      this.button(var1, this.y + 196, var8, Component.literal("Изменить"), var1x -> this.confirm(false)).active = !this.zones.isEmpty() && !var7.isEmpty();
      this.button(var1 + var8 + 4, this.y + 196, var8, Component.literal("Удалить"), var1x -> this.confirm(true)).active = !var7.isEmpty();
      this.button(var1 + var2 - var8, this.y + 196, var8, Component.literal("Назад"), var1x -> this.onClose());
   }

   private void confirm(boolean var1) {
      String var2 = LootClient.names.getString(this.choice);
      String var3 = var1 ? "Удалить пресет области?" : "Заменить пресет правилами выбранной области?";
      this.minecraft.setScreen(new ConfirmScreen(var3x -> {
         this.minecraft.setScreen(this);
         if (var3x) {
            CompoundTag var4 = var1 ? new CompoundTag() : this.zones.getCompound(this.source).copy();
            var4.putString("name", var2);
            LootClient.send(var1 ? "erase_preset" : "replace_preset", var4);
         }
      }, Component.literal(var3), Component.literal(var2)));
   }

   @Override
   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      var1.drawString(this.font, this.zones.isEmpty() ? "Сначала создайте правило" : "Все правила выбранной области", this.x + 12, this.y + 30, -856345);
      var1.drawString(this.font, "Применить к новой области", this.x + 12, this.y + 106, -1065113);
      var1.drawString(this.font, this.font.plainSubstrByWidth(LootClient.description(), this.panelWidth - 24), this.x + 12, this.y + 120, -4739682);
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}

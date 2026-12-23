package dev.lootchest.admin.client;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

public final class PresetScreen extends AdminScreen {
   private final Screen parent;
   private final Supplier<CompoundTag> draft;
   private final Consumer<CompoundTag> apply;
   private final long session = ThreadLocalRandom.current().nextLong();
   private ListTag names = new ListTag();
   private int choice;
   private long revision;
   private String input = "";
   private String message = "";
   private boolean waiting;

   private PresetScreen(Screen var1, Supplier<CompoundTag> var2, Consumer<CompoundTag> var3) {
      super(Component.literal("Пресеты лута"));
      this.parent = var1;
      this.draft = var2;
      this.apply = var3;
   }

   public static void open(Screen var0, Supplier<CompoundTag> var1, Consumer<CompoundTag> var2) {
      PresetScreen var3 = new PresetScreen(var0, var1, var2);
      Minecraft.getInstance().setScreen(var3);
      var3.request("list", "");
   }

   private void request(String var1, String var2) {
      if (!this.waiting) {
         CompoundTag var3 = new CompoundTag();
         if (var1.equals("create") || var1.equals("replace")) {
            CompoundTag var4 = this.draft.get();
            if (var4 == null) {
               this.minecraft.setScreen(this.parent);
               return;
            }

            var3.put("rule", var4);
         }

         var3.putString("op", var1);
         var3.putString("name", var2);
         var3.putLong("revision", this.revision);
         var3.putLong("session", this.session);
         this.waiting = true;
         LootClient.send("loot_presets", var3);
      }
   }

   void receive(CompoundTag var1) {
      if (var1.getLong("session") == this.session) {
         this.waiting = false;
         this.revision = var1.getLong("revision");
         if (var1.contains("rule")) {
            this.apply.accept(var1.getCompound("rule"));
            this.onClose();
         } else {
            this.names = var1.getList("names", 8);
            this.choice = Math.clamp(this.choice, 0, Math.max(0, this.names.size() - 1));

            for (int var2 = 0; var2 < this.names.size(); var2++) {
               if (this.names.getString(var2).equals(var1.getString("selected"))) {
                  this.choice = var2;
               }
            }

            this.message = var1.getString("message");
            this.rebuildWidgets();
         }
      }
   }

   private void confirm(String var1, String var2) {
      if (!this.waiting) {
         String var3 = var1.equals("delete") ? "Удалить пресет?" : "Заменить текущими настройками лута?";
         this.minecraft.setScreen(new ConfirmScreen(var3x -> {
            this.minecraft.setScreen(this);
            if (var3x) {
               this.request(var1, var2);
            }
         }, Component.literal(var3), Component.literal(var2)));
      }
   }

   private void move(int var1) {
      this.choice = Math.floorMod(this.choice + var1, this.names.size());
      this.rebuildWidgets();
   }

   protected void init() {
      this.sizePanel(370, 220);
      int var1 = this.x + 12;
      int var2 = this.panelWidth - 24;
      EditBox var3 = this.field(var1, this.y + 44, var2 - 92, Component.literal("Имя"), this.input, 32);
      var3.setHint(Component.literal("Название пресета"));
      var3.setResponder(var1x -> this.input = var1x);
      this.button(var1 + var2 - 86, this.y + 44, 86, Component.literal("Сохранить"), var1x -> this.request("create", this.input));
      String var4 = this.names.isEmpty() ? "" : this.names.getString(this.choice);
      this.button(var1, this.y + 93, 24, Component.literal("‹"), var1x -> this.move(-1)).active = this.names.size() > 1;
      this.button(var1 + var2 - 24, this.y + 93, 24, Component.literal("›"), var1x -> this.move(1)).active = this.names.size() > 1;
      this.button(var1, this.y + 119, var2, Component.literal("Применить к текущему луту"), var2x -> this.request("apply", var4)).active = !this.names
         .isEmpty();
      int var5 = (var2 - 6) / 2;
      this.button(var1, this.y + 144, var5, Component.literal("Перезаписать"), var2x -> this.confirm("replace", var4)).active = !this.names.isEmpty();
      this.button(var1 + var5 + 6, this.y + 144, var5, Component.literal("Удалить"), var2x -> this.confirm("delete", var4)).active = !this.names.isEmpty();
      this.button(var1, this.y + 188, var2, Component.literal("Назад"), var1x -> this.onClose());
   }

   @Override
   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      var1.drawString(this.font, "Сохранить текущие настройки", this.x + 12, this.y + 30, -4739682);
      var1.drawString(this.font, "Общие для LootChest и LootZone", this.x + 12, this.y + 78, -1065113);
      String var5 = this.names.isEmpty() ? "Нет пресетов" : this.choice + 1 + "/" + this.names.size() + "   " + this.names.getString(this.choice);
      var1.drawCenteredString(this.font, this.font.plainSubstrByWidth(var5, this.panelWidth - 80), this.width / 2, this.y + 99, -856345);
      var1.drawString(this.font, this.waiting ? "Загрузка…" : this.message, this.x + 12, this.y + 172, -1065113);
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}

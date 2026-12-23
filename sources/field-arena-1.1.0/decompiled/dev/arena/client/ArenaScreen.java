package dev.arena.client;

import dev.arena.ArenaPackets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;

final class ArenaScreen extends Screen {
   private final CompoundTag config;
   private final String kind;
   private final List<EditBox> fields = new ArrayList<>();
   private boolean cp;
   private int x;
   private int y;
   String warning;
   private boolean sent;
   private int timeout;
   private int autosave;
   private boolean dirty;

   private void changed() {
      this.dirty = true;
      this.autosave = 6;
   }

   private void flush() {
      if (this.dirty && this.fields.size() == 10 && this.minecraft.getConnection() != null) {
         CompoundTag var1 = new CompoundTag();
         var1.putString("action", "draft");
         var1.putString("dimension", this.config.getString("dimension"));
         var1.putLong("center", this.config.getLong("center"));
         var1.putLong("revision", this.config.getLong("revision"));
         var1.putBoolean("cp", this.cp);
         ListTag var2 = new ListTag();

         for (EditBox var4 : this.fields) {
            var2.add(StringTag.valueOf(var4.getValue()));
         }

         var1.put("fields", var2);
         PacketDistributor.sendToServer(new ArenaPackets.Request(var1), new CustomPacketPayload[0]);
         this.dirty = false;
      }
   }

   public void removed() {
      this.flush();
      super.removed();
   }

   ArenaScreen(CompoundTag var1) {
      super(Component.literal("Field Arena"));
      this.config = var1;
      this.kind = var1.getString("kind");
      this.cp = var1.getBoolean("cp");
      this.warning = var1.getString("warning");
   }

   boolean choosing() {
      return this.kind.equals("choose");
   }

   public boolean isPauseScreen() {
      return false;
   }

   public boolean shouldCloseOnEsc() {
      return !this.choosing();
   }

   private Button button(int var1, int var2, int var3, String var4, Runnable var5) {
      return (Button)this.addRenderableWidget(
         Button.builder(Component.literal(var4), var1x -> var5.run()).bounds(this.x + var1, this.y + var2, var3, 20).build()
      );
   }

   private void number(int var1, int var2, int var3, int var4) {
      EditBox var5 = new EditBox(this.font, this.x + var1, this.y + var2, var3, 18, Component.literal("Число"));
      var5.setMaxLength(10);
      var5.setFilter(var0 -> var0.matches("-?[0-9]*"));
      var5.setValue(Integer.toString(var4));
      this.fields.add((EditBox)this.addRenderableWidget(var5));
   }

   private void coordinates(BlockPos var1, int var2) {
      this.number(91, var2, 65, var1.getX());
      this.number(162, var2, 65, var1.getY());
      this.number(233, var2, 65, var1.getZ());
   }

   private int integer(int var1) {
      return Integer.parseInt(this.fields.get(var1).getValue());
   }

   private long position(int var1) {
      BlockPos var2 = new BlockPos(this.integer(var1), this.integer(var1 + 1), this.integer(var1 + 2));
      if (!BlockPos.of(var2.asLong()).equals(var2)) {
         throw new NumberFormatException();
      } else {
         return var2.asLong();
      }
   }

   private void save() {
      try {
         this.config.putBoolean("cp", this.cp);
         this.config.putInt("radius", this.integer(0));
         this.config.putInt("seconds", this.integer(1));
         this.config.putLong("redSpawn", this.position(2));
         this.config.putLong("blueSpawn", this.position(5));
         this.config.putInt("points", this.integer(8));
         this.config.putInt("reward", this.cp ? this.integer(9) : 5);
         this.send("save");
      } catch (NumberFormatException var2) {
         this.warning = "Проверьте числа и координаты";
      }
   }

   private void send(String var1) {
      if (!this.sent) {
         this.sent = true;
         this.timeout = 40;
         CompoundTag var2 = this.config.copy();
         var2.remove("players");
         var2.remove("flags");
         var2.putString("action", var1);
         PacketDistributor.sendToServer(new ArenaPackets.Request(var2), new CustomPacketPayload[0]);
      }
   }

   public void tick() {
      if (this.dirty && --this.autosave <= 0) {
         this.flush();
      }

      if (this.sent && --this.timeout == 0) {
         this.sent = false;
         this.warning = "Вернитесь к пульту и повторите";
      }
   }

   void invalid() {
      this.sent = false;
      this.warning = "Проверьте границы, спавны и очки";
   }

   private void join(int var1) {
      this.config.putInt("team", var1);
      this.send("join");
   }

   protected void init() {
      this.x = (this.width - 310) / 2;
      this.y = (this.height - 228) / 2;
      if (this.choosing()) {
         this.button(12, 114, 139, "§cКрасные", () -> this.join(1));
         this.button(159, 114, 139, "§9Синие", () -> this.join(2));
      } else if (this.kind.equals("edit")) {
         List var1 = this.fields.stream().map(EditBox::getValue).toList();
         this.fields.clear();
         BlockPos var2 = BlockPos.of(this.config.getLong("center"));
         boolean var3 = this.config.contains("radius");
         this.button(12, 29, 139, "Team Deathmatch", () -> this.switchMode(false));
         this.button(159, 29, 139, "Control Point", () -> this.switchMode(true));
         this.number(86, 55, 55, var3 ? this.config.getInt("radius") : 64);
         this.number(235, 55, 63, var3 ? this.config.getInt("seconds") : 600);
         this.coordinates(var3 ? BlockPos.of(this.config.getLong("redSpawn")) : var2.west(8), 90);
         this.coordinates(var3 ? BlockPos.of(this.config.getLong("blueSpawn")) : var2.east(8), 113);
         this.number(211, 136, 87, var3 ? this.config.getInt("points") : 0);
         this.number(211, 159, 87, var3 ? this.config.getInt("reward") : 5);
         ListTag var4 = this.config.getList("fields", 8);

         for (int var5 = 0; var5 < this.fields.size(); var5++) {
            EditBox var6 = this.fields.get(var5);
            if (var1.size() == this.fields.size()) {
               var6.setValue((String)var1.get(var5));
            } else if (var4.size() == this.fields.size()) {
               var6.setValue(var4.getString(var5));
            }

            var6.setResponder(var1x -> this.changed());
         }

         this.fields.get(9).visible = this.cp;
         this.button(12, 198, 139, var3 ? "К управлению" : "Закрыть", () -> {
            this.flush();
            if (var3) {
               this.send("manage");
            } else {
               this.onClose();
            }
         });
         this.button(159, 198, 139, "Сохранить", this::save);
      } else {
         String var7 = this.config.getString("stage");
         if (var7.equals("FLAGS")) {
            this.button(12, 82, 286, "Подтвердить флаги", () -> this.send("confirm"));
            this.button(12, 107, 286, "К расстановке", this::onClose);
         } else if (var7.equals("READY") || var7.equals("CHOOSING")) {
            this.button(12, 82, 139, "Раздать случайно", () -> this.send("random"));
            this.button(159, 82, 139, "Выбор стороны", () -> this.send("choose"));
            this.button(12, 107, 286, "Начать бой", () -> this.send("start"));
         } else if (var7.equals("RUNNING")) {
            this.button(12, 107, 286, "Завершить бой", () -> this.send("end"));
         }

         if (this.cp && !var7.equals("RUNNING") && !this.config.getList("flags", 10).isEmpty()) {
            this.button(12, 158, 286, "Убрать флаги", () -> this.minecraft.setScreen(new ConfirmScreen(var1x -> {
               this.minecraft.setScreen(this);
               if (var1x) {
                  this.send("clear_flags");
               }
            }, Component.literal("Убрать флаги этой арены?"), Component.literal("Параметры поля сохранятся."))));
         }

         this.button(12, 134, 139, "Перезапустить", () -> this.send("restart"));
         this.button(159, 134, 139, "Убрать поле", () -> this.minecraft.setScreen(new ConfirmScreen(var1x -> {
            this.minecraft.setScreen(this);
            if (var1x) {
               this.send("remove");
            }
         }, Component.literal("Убрать поле и флаги?"), Component.literal("Текущий бой завершится."))));
         this.button(12, 198, 286, "Закрыть", this::onClose);
      }
   }

   private void switchMode(boolean var1) {
      this.cp = var1;
      this.changed();
      this.fields.get(9).visible = this.cp;
      if (this.cp && this.fields.get(8).getValue().equals("0")) {
         this.fields.get(8).setValue("500");
      }
   }

   private void label(GuiGraphics var1, int var2, int var3, String var4, int var5) {
      var1.drawString(this.font, var4, this.x + var2, this.y + var3, var5);
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      int var5 = this.choosing() ? 77 : 0;
      int var6 = this.choosing() ? 148 : 228;
      var1.fill(this.x, this.y + var5, this.x + 310, this.y + var6, -267183580);
      var1.fill(this.x, this.y + var5, this.x + 155, this.y + var5 + 2, -827296);
      var1.fill(this.x + 155, this.y + var5, this.x + 310, this.y + var5 + 2, -10052353);
      int var7 = -1117185;
      int var8 = -5456172;
      if (this.choosing()) {
         var1.drawCenteredString(this.font, "Выберите команду", this.x + 155, this.y + 93, var7);
      } else {
         this.label(var1, 12, 11, "FIELD ARENA", var7);
         this.label(var1, 115, 11, BlockPos.of(this.config.getLong("center")).toShortString(), var8);
         if (this.kind.equals("edit")) {
            int var16 = this.x + (this.cp ? 159 : 12);
            var1.fill(var16, this.y + 49, var16 + 139, this.y + 51, -10164543);
            this.label(var1, 12, 60, "Радиус", var7);
            this.label(var1, 153, 60, "Время, сек.", var7);
            this.label(var1, 12, 78, "Спавн", var8);

            for (int var17 = 0; var17 < 3; var17++) {
               this.label(var1, 120 + 71 * var17, 78, "XYZ".substring(var17, var17 + 1), var8);
            }

            this.label(var1, 12, 95, "Красные", -36495);
            this.label(var1, 12, 118, "Синие", -8934657);
            this.label(var1, 12, 141, this.cp ? "Очков до победы" : "Стартовые очки команд", var7);
            if (this.cp) {
               this.label(var1, 12, 164, "За точку каждые 5 сек.", var7);
            }
         } else {
            String var9 = this.config.getString("stage");
            int var10 = this.config.getList("flags", 10).size();
            int var11 = 0;
            int var12 = 0;

            for (Tag var14 : this.config.getList("players", 10)) {
               int var15 = ((CompoundTag)var14).getInt("team");
               if (var15 == 1) {
                  var11++;
               }

               if (var15 == 2) {
                  var12++;
               }
            }

            this.label(
               var1,
               12,
               32,
               (this.cp ? "Control Point" : "Team Deathmatch") + "   •   R " + this.config.getInt("radius") + "   •   " + this.config.getInt("seconds") + " с",
               var7
            );
            this.label(var1, 12, 48, "§cКрасные " + var11 + "   §9Синие " + var12 + (this.cp ? "   §fТочек " + var10 + "/10" : ""), var8);

            this.label(var1, 12, 64, switch (var9) {
               case "FLAGS" -> "Поставьте от 1 до 10 флагов в зоне";
               case "RUNNING" -> "Идёт бой";
               case "ENDED" -> "Бой завершён";
               case "CHOOSING" -> "Игроки выбирают команды";
               default -> "Распределите игроков и начните бой";
            }, var8);
         }

         this.label(var1, 12, 183, this.warning, -21118);
      }

      super.render(var1, var2, var3, var4);
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
   }
}

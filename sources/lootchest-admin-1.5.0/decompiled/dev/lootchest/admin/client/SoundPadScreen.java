package dev.lootchest.admin.client;

import dev.lootchest.admin.SoundPadCatalog;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

final class SoundPadScreen extends AdminScreen {
   private static final int GRID_Y = 76;
   private static final int PITCH = 23;
   private final List<SoundPadScreen.Clip> source = new ArrayList<>();
   private final List<Button> cells = new ArrayList<>();
   private final ResourceLocation armed;
   private final boolean looping;
   private final boolean removingLoop;
   private List<SoundPadScreen.Clip> results = List.of();
   private SoundPadScreen.Clip selected;
   private String filter = "";
   private Component status = Component.empty();
   private boolean statusError;
   private int page;
   private Button previous;
   private Button next;
   private Button preview;
   private Button save;
   private Button arm;
   private Button placeLoop;
   private EditBox volume;
   private EditBox delay;

   SoundPadScreen(CompoundTag var1) {
      super(LootClient.tr("sound.title"));
      this.armed = var1.contains("armed") ? ResourceLocation.tryParse(var1.getString("armed")) : null;
      this.looping = var1.getBoolean("loop");
      this.removingLoop = var1.getBoolean("removeMode");

      for (Tag var3 : var1.getList("clips", 10)) {
         CompoundTag var4 = (CompoundTag)var3;
         ResourceLocation var5 = ResourceLocation.tryParse(var4.getString("id"));
         if (var5 != null) {
            this.source
               .add(new SoundPadScreen.Clip(var5, var4.getString("name"), var4.getString("filename"), var4.getInt("volume"), var4.getInt("delay"), true));
         }
      }

      for (SoundPadCatalog.Clip var7 : SoundPadCatalog.localFiles()) {
         if (this.source.stream().noneMatch(var1x -> var1x.id().equals(var7.id()))) {
            this.source.add(new SoundPadScreen.Clip(var7.id(), var7.name(), var7.file().getFileName().toString(), 80, 0, false));
         }
      }

      this.selected = this.source.stream().filter(var1x -> var1x.id().equals(this.armed)).findFirst().orElse(null);
   }

   protected void init() {
      this.sizePanel(406, 318);
      this.tabs(true);
      int var1 = this.x + this.panelWidth - 12;
      this.button(var1 - 106, this.y + 3, 106, LootClient.tr("sound.reload"), var0 -> LootClient.send("sound_open", new CompoundTag()));
      Button var2 = this.button(var1 - 171, this.y + 3, 60, LootClient.tr("sound.folder"), var0 -> Util.getPlatform().openPath(SoundPadCatalog.directory()));
      var2.setTooltip(Tooltip.create(Component.literal(SoundPadCatalog.directory().toAbsolutePath().toString())));
      EditBox var3 = this.field(this.x + 12, this.y + 50, this.panelWidth - 24, LootClient.tr("sound.search"), this.filter, 96);
      var3.setHint(LootClient.tr("sound.search"));
      int var4 = Math.max(1, (this.panelHeight - 189) / 23);
      int var5 = (this.panelWidth - 30) / 2;
      this.cells.clear();

      for (int var6 = 0; var6 < var4 * 2; var6++) {
         int var7 = var6;
         this.cells
            .add(
               this.button(
                  this.x + 12 + var6 % 2 * (var5 + 6),
                  this.y + 76 + var6 / 2 * 23,
                  var5,
                  Component.empty(),
                  var2x -> this.select(this.results.get(this.page * this.cells.size() + var7))
               )
            );
      }

      int var12 = this.gridBottom();
      this.previous = this.button(this.x + 12, var12, 25, Component.literal("‹"), var1x -> this.changePage(-1));
      this.next = this.button(var1 - 25, var12, 25, Component.literal("›"), var1x -> this.changePage(1));
      Button var13 = this.button(var1 - 105, var12, 75, LootClient.tr("sound.disarm"), var0 -> LootClient.send("sound_disarm", new CompoundTag()));
      var13.active = this.armed != null || this.removingLoop;
      int var8 = this.y + this.panelHeight - 83;
      this.placeLoop = this.button(this.x + 12, var8, var5, LootClient.tr("sound.arm_loop"), var1x -> this.save("sound_arm_loop"));
      this.placeLoop.setTooltip(Tooltip.create(LootClient.tr("sound.loop_help")));
      Button var9 = this.button(
         this.x + 18 + var5, var8, var5, LootClient.tr("sound.remove_loop"), var0 -> LootClient.send("sound_remove_arm", new CompoundTag())
      );
      var9.setTooltip(Tooltip.create(LootClient.tr("sound.remove_hint")));
      this.volume = this.number(this.x + 86, this.y + this.panelHeight - 60, LootClient.tr("sound.volume"), 3);
      this.delay = this.number(var1 - 38, this.y + this.panelHeight - 60, LootClient.tr("sound.delay"), 3);
      int var10 = this.y + this.panelHeight - 28;
      int var11 = (this.panelWidth - 42) / 4;
      this.preview = this.button(this.x + 12, var10, var11, LootClient.tr("sound.preview"), var1x -> this.preview());
      this.save = this.button(this.x + 18 + var11, var10, var11, LootClient.tr("save"), var1x -> this.save("sound_save"));
      this.arm = this.button(this.x + 24 + var11 * 2, var10, var11, LootClient.tr("sound.arm"), var1x -> this.save("sound_arm"));
      this.button(this.x + 30 + var11 * 3, var10, var11, LootClient.tr("sound.stop"), var0 -> {
         SoundPadAudio.stopPreview();
         LootClient.send("sound_stop", new CompoundTag());
      });
      var3.setResponder(var1x -> {
         this.filter = var1x;
         this.page = 0;
         this.updateFilter();
      });
      this.updateFilter();
      this.select(this.selected);
   }

   private EditBox number(int var1, int var2, Component var3, int var4) {
      EditBox var5 = this.field(var1, var2, 38, var3, "", var4);
      var5.setFilter(var0 -> var0.chars().allMatch(var0x -> var0x >= 48 && var0x <= 57));
      return var5;
   }

   private int gridBottom() {
      return this.y + 76 + this.cells.size() / 2 * 23 + 1;
   }

   private void updateFilter() {
      String var1 = this.filter.strip().toLowerCase(Locale.ROOT);
      this.results = this.source
         .stream()
         .filter(
            var1x -> var1x.name().toLowerCase(Locale.ROOT).contains(var1)
               || var1x.filename().toLowerCase(Locale.ROOT).contains(var1)
               || var1x.id().toString().contains(var1)
         )
         .toList();
      this.page = Math.min(this.page, this.lastPage());
      this.updateCells();
   }

   private void select(SoundPadScreen.Clip var1) {
      this.selected = var1;
      this.preview.active = var1 != null;
      this.save.active = this.arm.active = this.placeLoop.active = var1 != null && var1.shared();
      this.volume.setEditable(var1 != null);
      this.delay.setEditable(var1 != null && var1.shared());
      this.volume.setValue(var1 == null ? "" : Integer.toString(var1.volume()));
      this.delay.setValue(var1 == null ? "" : Integer.toString(var1.delay()));
      this.status = Component.empty();
      this.updateCells();
   }

   private int lastPage() {
      return Math.max(0, (this.results.size() - 1) / this.cells.size());
   }

   private void changePage(int var1) {
      this.page = Math.clamp(this.page + var1, 0, this.lastPage());
      this.updateCells();
   }

   private void updateCells() {
      this.previous.active = this.page > 0;
      this.next.active = this.page < this.lastPage();

      for (int var1 = 0; var1 < this.cells.size(); var1++) {
         Button var2 = this.cells.get(var1);
         int var3 = var1 + this.page * this.cells.size();
         var2.visible = var3 < this.results.size();
         if (var2.visible) {
            SoundPadScreen.Clip var4 = this.results.get(var3);
            String var5 = (this.selected == var4 ? "▶ " : "") + var4.name();
            var2.setMessage(Component.literal(this.font.plainSubstrByWidth(var5, var2.getWidth() - 10)));
            MutableComponent var6 = Component.literal(var4.filename().isEmpty() ? var4.name() : var4.filename());
            if (!var4.shared()) {
               var6 = var6.copy().append("\n").append(LootClient.tr("sound.client_only"));
            }

            var2.setTooltip(Tooltip.create(var6));
         }
      }
   }

   private static int readNumber(EditBox var0) {
      return var0.getValue().isEmpty() ? -1 : Integer.parseInt(var0.getValue());
   }

   private void preview() {
      int var1 = readNumber(this.volume);
      if (var1 >= 0 && var1 <= 300) {
         if (!SoundPadAudio.preview(this.selected.id(), var1)) {
            this.status = LootClient.tr("sound.local_file_missing");
            this.statusError = true;
         } else {
            this.status = Component.empty();
         }
      } else {
         this.status = LootClient.tr("sound.bad_values");
         this.statusError = true;
      }
   }

   private void save(String var1) {
      int var2 = readNumber(this.volume);
      int var3 = readNumber(this.delay);
      if (var2 >= 0 && var2 <= 300 && var3 >= 0 && var3 <= 300) {
         CompoundTag var4 = new CompoundTag();
         var4.putString("id", this.selected.id().toString());
         var4.putInt("volume", var2);
         var4.putInt("delay", var3);
         LootClient.send(var1, var4);
         SoundPadScreen.Clip var5 = new SoundPadScreen.Clip(this.selected.id(), this.selected.name(), this.selected.filename(), var2, var3, true);
         this.source.set(this.source.indexOf(this.selected), var5);
         this.selected = var5;
         this.status = Component.empty();
         this.updateFilter();
      } else {
         this.status = LootClient.tr("sound.bad_values");
         this.statusError = true;
      }
   }

   void saved() {
      this.status = LootClient.tr("sound.settings_saved");
      this.statusError = false;
   }

   void stopped() {
      this.status = LootClient.tr("sound.stopped");
      this.statusError = false;
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (var7 != 0.0 && var3 >= this.y + 76 && var3 < this.gridBottom()) {
         this.changePage(var7 > 0.0 ? -1 : 1);
         return true;
      } else {
         return super.mouseScrolled(var1, var3, var5, var7);
      }
   }

   public void removed() {
      SoundPadAudio.stopPreview();
      super.removed();
   }

   @Override
   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      int var5 = this.x + this.panelWidth - 12;
      var1.drawCenteredString(
         this.font, LootClient.tr("page", this.page + 1, this.lastPage() + 1), this.x + this.panelWidth / 2, this.gridBottom() + 6, -4739682
      );
      if (this.results.isEmpty()) {
         var1.drawString(this.font, LootClient.tr("picker.empty"), this.x + 12, this.y + 76 + 4, -4739682);
      }

      int var6 = this.y + this.panelHeight - 54;
      var1.drawString(this.font, LootClient.tr("sound.volume"), this.x + 12, var6, -856345);
      Component var7 = LootClient.tr("sound.delay");
      var1.drawString(this.font, var7, var5 - 44 - this.font.width(var7), var6, -856345);
      Component var8 = this.status;
      if (var8.getString().isEmpty()) {
         if (this.selected != null && !this.selected.shared()) {
            var8 = LootClient.tr("sound.client_only");
         } else if (this.removingLoop) {
            var8 = LootClient.tr("sound.remove_hint");
         } else if (this.armed == null) {
            var8 = LootClient.tr("sound.select_hint");
         } else {
            var8 = LootClient.tr(
               this.looping ? "sound.loop_ready" : "sound.ready",
               this.source.stream().filter(var1x -> var1x.id().equals(this.armed)).map(SoundPadScreen.Clip::name).findFirst().orElse(this.armed.toString())
            );
         }
      }

      var1.drawString(
         this.font,
         this.font.plainSubstrByWidth(var8.getString(), this.panelWidth - 24),
         this.x + 12,
         this.y + this.panelHeight - 37,
         !this.status.getString().isEmpty() && this.statusError ? -24163 : -4739682
      );
   }

   private record Clip(ResourceLocation id, String name, String filename, int volume, int delay, boolean shared) {
   }
}

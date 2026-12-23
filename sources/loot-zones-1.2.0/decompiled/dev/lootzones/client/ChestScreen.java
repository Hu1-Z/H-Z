package dev.lootzones.client;

import dev.lootchest.admin.client.PresetScreen;
import dev.lootzones.LootRule;
import dev.lootzones.Zone;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class ChestScreen extends AdminScreen {
   private static final int COLUMNS_Y = 102;
   private static final int FIRST_ROW_Y = 115;
   private final Zone zone;
   private String amount;
   private boolean paired;
   private final Component target;
   private final List<ChestScreen.Row> rows = new ArrayList<>();
   private boolean enabled;
   private boolean clearBeforeRefill;
   private String seconds;
   private int page;
   private static final int ROWS_PER_PAGE = 10;
   private float scale;
   private Component error = Component.empty();

   ChestScreen(Zone var1) {
      super(LootClient.tr("chest.title"));
      this.zone = var1;
      this.amount = Integer.toString(var1.count);
      this.paired = var1.paired;
      this.target = var1.block.getName().copy().append("  ·  " + var1.min.toShortString() + " → " + var1.max.toShortString());
      LootRule var2 = var1.loot;
      this.enabled = var2.enabled;
      this.clearBeforeRefill = var2.clearBeforeRefill;
      this.seconds = Integer.toString(var2.seconds);
      var2.entries.forEach(var1x -> this.rows.add(new ChestScreen.Row(var1x)));
   }

   protected void init() {
      this.scale = Math.min(1.0F, this.minecraft.getWindow().getGuiScaledHeight() / 444.0F);
      this.width = (int)(this.minecraft.getWindow().getGuiScaledWidth() / this.scale);
      this.height = (int)(this.minecraft.getWindow().getGuiScaledHeight() / this.scale);
      this.sizePanel(406, 432);
      int var1 = this.x + this.panelWidth - 12;
      this.button(var1 - 115, this.y + 5, 115, Component.literal("Пресеты лута"), var1x -> PresetScreen.open(this, this::presetDraft, this::applyPreset));
      this.button(this.x + 12, this.y + 44, 104, this.pairLabel(), var1x -> {
         this.paired = !this.paired;
         var1x.setMessage(this.pairLabel());
      }).active = this.zone.revision() == 0L && Zone.canPair(this.zone.block);
      this.button(this.x + 122, this.y + 44, 115, Component.literal("Где ставить"), var1x -> this.minecraft.setScreen(new TerrainScreen(this, this.zone)));
      this.number(var1 - 43, this.y + 44, 43, Component.literal("Сундуков"), this.amount, 3).setResponder(var1x -> this.amount = var1x);
      this.button(this.x + 12, this.y + 69, 92, this.switchLabel(), var1x -> {
         this.enabled = !this.enabled;
         var1x.setMessage(this.switchLabel());
      });
      EditBox var2 = this.number(var1 - 52, this.y + 69, 52, LootClient.tr("chest.interval"), this.seconds, 6);
      var2.setTooltip(Tooltip.create(LootClient.tr("chest.interval")));
      var2.setResponder(var1x -> this.seconds = var1x);
      Button var3 = this.button(this.x + 107, this.y + 69, 95, this.clearLabel(), var1x -> {
         if (this.clearBeforeRefill) {
            this.clearBeforeRefill = false;
            var1x.setMessage(this.clearLabel());
         } else {
            this.minecraft.setScreen(new ConfirmScreen(var1xx -> {
               this.clearBeforeRefill = var1xx;
               this.minecraft.setScreen(this);
            }, LootClient.tr("chest.clear_title"), LootClient.tr("chest.clear_warning")));
         }
      });
      var3.setTooltip(Tooltip.create(LootClient.tr("chest.clear_warning")));
      this.page = Math.clamp(this.page, 0, this.lastPage());
      int var4 = this.page * 10;
      int var5 = Math.min(this.rows.size(), var4 + 10);

      for (int var6 = var4; var6 < var5; var6++) {
         this.addRow(var6, this.y + 115 + (var6 - var4) * 24);
      }

      int var12 = this.y + this.panelHeight - 53;
      Button var7 = this.button(
         this.x + 12,
         var12,
         Math.min(142, this.panelWidth - 155),
         LootClient.tr("chest.add"),
         var1x -> this.minecraft.setScreen(new ItemPicker(this, var1xx -> {
            this.rows.add(new ChestScreen.Row(new LootRule.Entry(var1xx, 100, 1, 1)));
            this.page = this.lastPage();
            this.error = Component.empty();
         }, () -> 24 - this.rows.size()))
      );
      var7.active = this.rows.size() < 24;
      Button var8 = this.button(var1 - 115, var12, 25, Component.literal("‹"), var1x -> this.changePage(-1));
      var8.active = this.page > 0;
      Button var9 = this.button(var1 - 25, var12, 25, Component.literal("›"), var1x -> this.changePage(1));
      var9.active = this.page < this.lastPage();
      int var10 = this.y + this.panelHeight - 27;
      int var11 = (this.panelWidth - 30) / 2;
      this.button(this.x + 12, var10, var11, LootClient.tr("save"), var1x -> this.save());
      this.button(this.x + 18 + var11, var10, var11, LootClient.tr("back"), var1x -> this.onClose());
   }

   private Component pairLabel() {
      return Component.literal(this.paired ? "Двойной" : "Одиночный");
   }

   public void onClose() {
      LootClient.send("list", new CompoundTag());
   }

   private Component switchLabel() {
      return LootClient.tr(this.enabled ? "chest.enabled" : "chest.disabled");
   }

   private Component clearLabel() {
      return LootClient.tr(this.clearBeforeRefill ? "chest.clear_enabled" : "chest.clear_disabled");
   }

   private void addRow(int var1, int var2) {
      ChestScreen.Row var3 = this.rows.get(var1);
      int var4 = this.x + this.panelWidth - 12;
      String var5 = this.font.plainSubstrByWidth(var3.item.getHoverName().getString(), this.panelWidth - 215);
      this.button(this.x + 34, var2, this.panelWidth - 197, Component.literal(var5), var2x -> this.minecraft.setScreen(new ItemPicker(this, var2xx -> {
         var3.item = var2xx;
         this.rebuild();
      })));
      this.number(var4 - 147, var2, 36, LootClient.tr("chest.chance"), var3.chance, 3).setResponder(var1x -> var3.chance = var1x);
      this.number(var4 - 104, var2, 36, LootClient.tr("chest.min"), var3.min, 3).setResponder(var1x -> var3.min = var1x);
      this.number(var4 - 61, var2, 36, LootClient.tr("chest.max"), var3.max, 3).setResponder(var1x -> var3.max = var1x);
      this.button(var4 - 19, var2, 19, Component.literal("×"), var2x -> {
         this.rows.remove(var1);
         this.error = Component.empty();
         this.rebuild();
      });
   }

   private EditBox number(int var1, int var2, int var3, Component var4, String var5, int var6) {
      EditBox var7 = this.field(var1, var2, var3, var4, var5, var6);
      var7.setFilter(var0 -> var0.chars().allMatch(var0x -> var0x >= 48 && var0x <= 57));
      return var7;
   }

   private int lastPage() {
      return Math.max(0, (this.rows.size() - 1) / 10);
   }

   private void changePage(int var1) {
      this.page = Math.clamp(this.page + var1, 0, this.lastPage());
      this.rebuild();
   }

   private void rebuild() {
      this.setFocused(null);
      this.clearWidgets();
      this.init();
   }

   private static int parse(String var0) {
      return var0.isEmpty() ? -1 : Integer.parseInt(var0);
   }

   private LootRule draft() {
      int var1 = parse(this.seconds);
      if (var1 < 1 || var1 > 604800) {
         this.error = LootClient.tr("chest.bad_interval");
         return null;
      }

      if (this.rows.isEmpty()) {
         this.error = LootClient.tr("chest.need_items");
         return null;
      }

      ArrayList var2 = new ArrayList();

      for (int var3 = 0; var3 < this.rows.size(); var3++) {
         ChestScreen.Row var4 = this.rows.get(var3);
         int var5 = parse(var4.chance);
         int var6 = parse(var4.min);
         int var7 = parse(var4.max);
         if (var5 < 0 || var5 > 100 || var6 < 1 || var7 < var6 || var7 > 576) {
            this.error = LootClient.tr("chest.bad_row");
            this.page = var3 / 10;
            this.rebuild();
            return null;
         }

         var2.add(new LootRule.Entry(var4.item, var5, var6, var7));
      }

      return new LootRule(this.enabled, this.clearBeforeRefill, var1, var2);
   }

   private CompoundTag presetDraft() {
      LootRule var1 = this.draft();
      if (var1 != null && !var1.entries.isEmpty()) {
         return var1.write(this.minecraft.level.registryAccess());
      }

      if (var1 != null) {
         this.error = LootClient.tr("chest.need_items");
      }

      return null;
   }

   private void applyPreset(CompoundTag var1) {
      LootRule.read(var1, this.minecraft.level.registryAccess()).ifPresent(var1x -> {
         this.rows.clear();
         var1x.entries.forEach(var1xx -> this.rows.add(new ChestScreen.Row(var1xx)));
         this.page = 0;
         this.enabled = var1x.enabled;
         this.seconds = Integer.toString(var1x.seconds);
         this.clearBeforeRefill = var1x.clearBeforeRefill;
         this.error = Component.empty();
      });
   }

   private void save() {
      int var1 = parse(this.amount);
      if (var1 >= 1 && var1 <= 128) {
         LootRule var2 = this.draft();
         if (var2 != null) {
            Zone var3 = new Zone(this.zone.id, this.zone.min, this.zone.max, this.zone.block, this.paired, var1, var2);
            var3.sky = this.zone.sky;
            var3.denyDirt = this.zone.denyDirt;
            var3.denyGrass = this.zone.denyGrass;
            var3.denySand = this.zone.denySand;
            CompoundTag var4 = var3.write(this.minecraft.level.registryAccess());
            var4.putLong("revision", this.zone.revision());
            this.error = Component.empty();
            LootClient.send("save", var4);
         }
      } else {
         this.error = Component.literal("Количество сундуков от 1 до 128");
      }
   }

   @Override
   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      var1.pose().pushPose();
      var1.pose().scale(this.scale, this.scale, 1.0F);
      var2 = (int)(var2 / this.scale);
      var3 = (int)(var3 / this.scale);
      super.render(var1, var2, var3, var4);
      int var5 = this.x + this.panelWidth - 12;
      var1.drawString(this.font, this.font.plainSubstrByWidth(this.target.getString(), this.panelWidth - 24), this.x + 12, this.y + 29, -4739682);
      var1.drawString(this.font, "Сундуков", var5 - 102, this.y + 50, -856345);
      var1.drawString(this.font, "сек.", var5 - 79, this.y + 75, -856345);
      var1.drawString(this.font, LootClient.tr("chest.item"), this.x + 12, this.y + 102, -4739682);
      var1.drawCenteredString(this.font, LootClient.tr("chest.chance"), var5 - 129, this.y + 102, -4739682);
      var1.drawCenteredString(this.font, LootClient.tr("chest.min"), var5 - 86, this.y + 102, -4739682);
      var1.drawCenteredString(this.font, LootClient.tr("chest.max"), var5 - 43, this.y + 102, -4739682);
      var1.drawCenteredString(this.font, LootClient.tr("page", this.page + 1, this.lastPage() + 1), var5 - 57, this.y + this.panelHeight - 47, -4739682);
      if (this.rows.isEmpty()) {
         var1.drawString(this.font, LootClient.tr("chest.empty"), this.x + 12, this.y + 115 + 8, -4739682);
      }

      for (int var6 = 0; var6 < 10 && this.page * 10 + var6 < this.rows.size(); var6++) {
         int var7 = this.y + 115 + var6 * 24;
         ItemStack var8 = this.rows.get(this.page * 10 + var6).item;
         var1.renderItem(var8, this.x + 13, var7 + 2);
         if (var2 >= this.x + 12 && var2 < this.x + 33 && var3 >= var7 && var3 < var7 + 20) {
            var1.renderTooltip(this.font, var8, var2, var3);
         }
      }

      var1.drawString(
         this.font, this.font.plainSubstrByWidth(this.error.getString(), this.panelWidth - 24), this.x + 12, this.y + this.panelHeight - 67, -24163
      );
      var1.pose().popPose();
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      return super.mouseClicked(var1 / this.scale, var3 / this.scale, var5);
   }

   public boolean mouseReleased(double var1, double var3, int var5) {
      return super.mouseReleased(var1 / this.scale, var3 / this.scale, var5);
   }

   public boolean mouseDragged(double var1, double var3, int var5, double var6, double var8) {
      return super.mouseDragged(var1 / this.scale, var3 / this.scale, var5, var6 / this.scale, var8 / this.scale);
   }

   private static final class Row {
      ItemStack item;
      String chance;
      String min;
      String max;

      Row(LootRule.Entry var1) {
         this.item = var1.item();
         this.chance = Integer.toString(var1.chance());
         this.min = Integer.toString(var1.min());
         this.max = Integer.toString(var1.max());
      }
   }
}

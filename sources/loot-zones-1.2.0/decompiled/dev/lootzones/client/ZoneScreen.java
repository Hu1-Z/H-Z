package dev.lootzones.client;

import dev.lootzones.LootRule;
import dev.lootzones.Zone;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

final class ZoneScreen extends AdminScreen {
   private final ListTag zones;
   int page;
   private int rows;

   ZoneScreen(ListTag var1, int var2) {
      super(Component.literal("Территории с лутом"));
      this.zones = var1;
      this.page = var2;
   }

   private void refresh(int var1) {
      this.page += var1;
      this.rebuildWidgets();
   }

   protected void init() {
      this.sizePanel(430, 304);
      int var1 = this.x + this.panelWidth - 12;
      int var2 = (this.panelWidth - 53) / 2;
      this.button(this.x + 12, this.y + 28, var2, Component.literal("Выделить зону"), var0 -> LootClient.select());
      this.button(
            this.x + 17 + var2,
            this.y + 28,
            var2,
            Component.literal("Добавить сундук"),
            var1x -> this.minecraft
               .setScreen(
                  new ItemPicker(
                     this,
                     var1xx -> {
                        Block var2x = ((BlockItem)var1xx.getItem()).getBlock();
                        this.minecraft
                           .setScreen(
                              new ChestScreen(new Zone(UUID.randomUUID(), LootClient.first(), LootClient.second(), var2x, false, 1, LootRule.defaults()))
                           );
                     },
                     Zone::candidate
                  )
               )
         )
         .active = this.ready();
      this.button(var1 - 20, this.y + 28, 20, Component.literal(LootClient.show ? "§a●" : "○"), var1x -> {
         LootClient.show = !LootClient.show;
         if (LootClient.show) {
            LootClient.send("markers", new CompoundTag());
         }

         this.refresh(0);
      }).setTooltip(Tooltip.create(Component.literal("Показать области и сундуки")));
      int var3 = (this.panelWidth - 32) / 3;
      this.button(this.x + 12, this.y + 69, var3, Component.literal("Снять выделение"), var1x -> {
         LootClient.reset();
         this.refresh(0);
      });
      this.button(
         this.x + 16 + var3,
         this.y + 69,
         var3,
         Component.literal("Пресеты"),
         var1x -> this.minecraft.setScreen(new PresetsScreen(this, this.zones, this.ready()))
      );
      this.button(
         var1 - var3,
         this.y + 69,
         var3,
         Component.literal("Удалить сундуки"),
         var1x -> this.minecraft
            .setScreen(
               new ConfirmScreen(
                  var1xx -> {
                     this.minecraft.setScreen(this);
                     if (var1xx) {
                        LootClient.send("purge", new CompoundTag());
                     }
                  },
                  Component.literal("Удалить все сундуки LootZone в измерении?"),
                  Component.literal("Содержимое исчезнет. Автогенерация остановится. Выгруженные чанки очистятся при загрузке.")
               )
            )
      );
      this.rows = Math.max(1, (this.panelHeight - 132) / 33);
      int var4 = Math.max(0, (this.zones.size() - 1) / this.rows);
      this.page = Math.clamp(this.page, 0, var4);

      for (int var5 = 0; var5 < this.rows && this.page * this.rows + var5 < this.zones.size(); var5++) {
         CompoundTag var6 = this.zones.getCompound(this.page * this.rows + var5);
         int var7 = this.y + 96 + 33 * var5;
         this.button(var1 - 145, var7 + 5, 47, Component.literal("Лут"), var1x -> LootClient.send("edit", var6.copy()));
         this.button(var1 - 94, var7 + 5, 70, Component.literal("Обновить"), var1x -> {
            LootClient.send("generate", var6.copy());
            var1x.active = false;
         }).setTooltip(Tooltip.create(Component.literal("Заполнить сундуки и восстановить недостающие")));
         this.button(var1 - 20, var7 + 5, 20, Component.literal("×"), var2x -> this.minecraft.setScreen(new ConfirmScreen(var2xx -> {
            this.minecraft.setScreen(this);
            if (var2xx) {
               LootClient.send("delete", var6.copy());
            }
         }, Component.literal("Удалить правило?"), Component.literal("Сундуки и предметы останутся в мире."))));
      }

      int var8 = this.y + this.panelHeight - 28;
      this.button(this.x + 12, var8, 25, Component.literal("‹"), var1x -> this.refresh(-1)).active = this.page > 0;
      this.button(this.x + 101, var8, 25, Component.literal("›"), var1x -> this.refresh(1)).active = this.page < var4;
      this.button(var1 - 96, var8, 96, LootClient.tr("close"), var1x -> this.onClose());
   }

   private boolean ready() {
      return LootClient.a != null && LootClient.b != null && Zone.volume(LootClient.first(), LootClient.second()) <= 2000000L;
   }

   @Override
   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      String var5 = LootClient.description();
      if (!this.ready() && LootClient.a != null && LootClient.b != null) {
         var5 = "Максимум 2 000 000 блоков в зоне";
      }

      var1.drawString(this.font, this.font.plainSubstrByWidth(var5, this.panelWidth - 24), this.x + 12, this.y + 55, this.ready() ? -1065113 : -4739682);
      if (this.zones.isEmpty()) {
         var1.drawCenteredString(this.font, "ЛКМ и ПКМ задают углы территории", this.x + this.panelWidth / 2, this.y + 102, -856345);
         var1.drawCenteredString(this.font, "На ровном полу отметьте два блока пола", this.x + this.panelWidth / 2, this.y + 119, -4739682);
      }

      for (int var6 = 0; var6 < this.rows && this.page * this.rows + var6 < this.zones.size(); var6++) {
         CompoundTag var7 = this.zones.getCompound(this.page * this.rows + var6);
         int var8 = this.y + 96 + 33 * var6;
         Block var9 = (Block)BuiltInRegistries.BLOCK.get(ResourceLocation.parse(var7.getString("block")));
         ItemStack var10 = new ItemStack(var9);
         var1.renderItem(var10, this.x + 12, var8 + 6);
         String var11 = var7.getInt("count") + "× " + (var7.getBoolean("paired") ? "2× " : "") + var10.getHoverName().getString();
         String var12 = BlockPos.of(var7.getLong("a")).toShortString() + " → " + BlockPos.of(var7.getLong("b")).toShortString();
         var1.drawString(
            this.font, this.font.plainSubstrByWidth(var11, this.panelWidth - 195), this.x + 35, var8 + 4, var7.getBoolean("enabled") ? -1065113 : -856345
         );
         var1.drawString(this.font, this.font.plainSubstrByWidth(var12, this.panelWidth - 195), this.x + 35, var8 + 16, -4739682);
         if (var3 >= var8 && var3 < var8 + 30 && var2 >= this.x + 12 && var2 < this.x + this.panelWidth - 160) {
            var1.renderTooltip(this.font, Component.literal(var12), var2, var3);
         }
      }

      var1.drawCenteredString(
         this.font,
         LootClient.tr("page", this.page + 1, Math.max(1, (this.zones.size() + this.rows - 1) / this.rows)),
         this.x + 69,
         this.y + this.panelHeight - 22,
         -4739682
      );
   }
}

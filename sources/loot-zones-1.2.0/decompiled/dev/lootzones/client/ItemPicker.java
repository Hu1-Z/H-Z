package dev.lootzones.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class ItemPicker extends AdminScreen {
   private static final int SLOT = 22;
   private static final int PITCH = 24;
   private final Screen parent;
   private final Consumer<ItemStack> select;
   private List<ItemStack> source = List.of();
   private List<ItemStack> matches = List.of();
   private final List<ItemPicker.ItemSlot> slots = new ArrayList<>();
   private Button previous;
   private Button next;
   private String query = "";
   private boolean inventory;
   private final Predicate<ItemStack> allowed;
   private int page;
   private IntSupplier remaining;

   ItemPicker(Screen var1, Consumer<ItemStack> var2, IntSupplier var3) {
      this(var1, var2);
      this.remaining = var3;
   }

   ItemPicker(Screen var1, Consumer<ItemStack> var2) {
      this(var1, var2, var0 -> true);
   }

   ItemPicker(Screen var1, Consumer<ItemStack> var2, Predicate<ItemStack> var3) {
      super(LootClient.tr("picker.title"));
      this.allowed = var3;
      this.parent = var1;
      this.select = var2;
   }

   protected void init() {
      this.sizePanel(406, 295);
      int var1 = (this.panelWidth - 30) / 2;
      this.button(this.x + 12, this.y + 26, var1, LootClient.tr(this.inventory ? "picker.all" : "picker.inventory"), var1x -> {
         this.inventory = !this.inventory;
         this.setFocused(null);
         this.clearWidgets();
         this.init();
      });
      this.button(this.x + 18 + var1, this.y + 26, var1, LootClient.tr("back"), var1x -> this.onClose());
      EditBox var2 = this.field(this.x + 12, this.y + 50, this.panelWidth - 24, LootClient.tr("picker.search"), this.query, 120);
      var2.setHint(LootClient.tr("picker.search"));
      int var3 = Math.max(1, (this.panelWidth - 24) / 24);
      int var4 = Math.max(1, (this.panelHeight - 106) / 24);
      int var5 = this.x + (this.panelWidth - var3 * 24 + 24 - 22) / 2;
      this.slots.clear();

      for (int var6 = 0; var6 < var3 * var4; var6++) {
         int var7 = var6;
         this.slots
            .add((ItemPicker.ItemSlot)this.addRenderableWidget(new ItemPicker.ItemSlot(var5 + var6 % var3 * 24, this.y + 76 + var6 / var3 * 24, var2x -> {
               ItemStack var3x = this.slots.get(var7).item;
               if (this.remaining == null) {
                  this.minecraft.setScreen(this.parent);
               } else if (this.remaining.getAsInt() <= 0) {
                  return;
               }

               this.select.accept(var3x.copyWithCount(1));
            })));
      }

      this.previous = this.button(this.x + 12, this.y + this.panelHeight - 25, 30, Component.literal("‹"), var1x -> this.go(-1));
      this.next = this.button(this.x + this.panelWidth - 42, this.y + this.panelHeight - 25, 30, Component.literal("›"), var1x -> this.go(1));
      if (this.inventory) {
         Inventory var10 = this.minecraft.player.getInventory();
         ArrayList var11 = new ArrayList();

         for (int var8 = 0; var8 < var10.getContainerSize(); var8++) {
            ItemStack var9 = var10.getItem(var8);
            if (!var9.isEmpty() && this.allowed.test(var9) && var11.stream().noneMatch(var1x -> ItemStack.isSameItemSameComponents(var1x, var9))) {
               var11.add(var9.copyWithCount(1));
            }
         }

         this.source = var11;
      } else {
         this.source = BuiltInRegistries.ITEM
            .stream()
            .filter(var1x -> var1x != Items.AIR && var1x.isEnabled(this.minecraft.level.enabledFeatures()))
            .<ItemStack>map(ItemStack::new)
            .filter(this.allowed)
            .sorted(Comparator.comparing(var0 -> var0.getHoverName().getString(), String.CASE_INSENSITIVE_ORDER))
            .toList();
      }

      var2.setResponder(var1x -> {
         this.query = var1x;
         this.page = 0;
         this.filter();
      });
      this.page = 0;
      this.filter();
   }

   private void filter() {
      String var1 = this.query.strip().toLowerCase(Locale.ROOT);
      this.matches = this.source
         .stream()
         .filter(
            var1x -> var1x.getHoverName().getString().toLowerCase(Locale.ROOT).contains(var1)
               || BuiltInRegistries.ITEM.getKey(var1x.getItem()).toString().contains(var1)
         )
         .sorted(
            Comparator.comparing(
               var1x -> !BuiltInRegistries.ITEM.getKey(var1x.getItem()).toString().equals(var1) && !var1x.getHoverName().getString().equalsIgnoreCase(var1)
            )
         )
         .toList();
      this.updateSlots();
   }

   private int lastPage() {
      return Math.max(0, (this.matches.size() - 1) / this.slots.size());
   }

   private void go(int var1) {
      this.page = Math.clamp(this.page + var1, 0, this.lastPage());
      this.updateSlots();
   }

   private void updateSlots() {
      this.previous.active = this.page > 0;
      this.next.active = this.page < this.lastPage();

      for (int var1 = 0; var1 < this.slots.size(); var1++) {
         int var2 = var1 + this.page * this.slots.size();
         this.slots.get(var1).setItem(var2 < this.matches.size() ? this.matches.get(var2) : ItemStack.EMPTY);
      }
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (var7 != 0.0) {
         this.go(var7 > 0.0 ? -1 : 1);
         return true;
      } else {
         return super.mouseScrolled(var1, var3, var5, var7);
      }
   }

   @Override
   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      if (this.remaining != null) {
         int var5 = this.remaining.getAsInt();
         var1.drawString(this.font, "+ " + var5, this.x + this.panelWidth - 50, this.y + 11, var5 > 0 ? -1065113 : -24163);
      }

      if (this.matches.isEmpty()) {
         var1.drawString(this.font, LootClient.tr("picker.empty"), this.x + 12, this.y + 83, -4739682);
      }

      var1.drawCenteredString(
         this.font, LootClient.tr("page", this.page + 1, this.lastPage() + 1), this.x + this.panelWidth / 2, this.y + this.panelHeight - 19, -4739682
      );
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   private static final class ItemSlot extends Button {
      private ItemStack item = ItemStack.EMPTY;

      ItemSlot(int var1, int var2, OnPress var3) {
         super(var1, var2, 22, 22, Component.empty(), var3, DEFAULT_NARRATION);
      }

      void setItem(ItemStack var1) {
         this.item = var1;
         this.visible = this.active = !var1.isEmpty();
         if (this.visible) {
            this.setMessage(var1.getHoverName());
            this.setTooltip(
               Tooltip.create(
                  var1.getHoverName()
                     .copy()
                     .append("\n")
                     .append(Component.literal(BuiltInRegistries.ITEM.getKey(var1.getItem()).toString()).withStyle(ChatFormatting.GRAY))
               )
            );
         } else {
            this.setTooltip(null);
         }
      }

      protected void renderWidget(GuiGraphics var1, int var2, int var3, float var4) {
         int var5 = this.getX();
         int var6 = this.getY();
         boolean var7 = this.isHoveredOrFocused();
         var1.fill(var5, var6, var5 + 22, var6 + 22, var7 ? -1065113 : -9939910);
         var1.fill(var5 + 1, var6 + 1, var5 + 22 - 1, var6 + 22 - 1, var7 ? -10795216 : -13489631);
         var1.renderItem(this.item, var5 + 3, var6 + 3);
      }
   }
}

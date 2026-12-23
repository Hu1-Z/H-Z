package top.cnpcplus.transport.client;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import top.cnpcplus.transport.TransportFare;

final class TransportFareScreen extends Screen {
   private static final String KEY = "cnpcplus.transporter.fare.";
   private final Screen parent;
   private final Consumer<CompoundTag> save;
   private final List<ItemStack> costs;
   private boolean enabled;
   private ItemStack carried = ItemStack.EMPTY;

   TransportFareScreen(Screen parent, CompoundTag fare, Consumer<CompoundTag> save) {
      super(Component.translatable("cnpcplus.transporter.fare.title"));
      this.parent = parent;
      this.save = save;
      this.costs = TransportFare.items(fare, Minecraft.getInstance().level.registryAccess());
      this.enabled = fare.getBoolean("Enabled");
   }

   protected void init() {
      this.addRenderableWidget(Button.builder(this.toggleLabel(), button -> {
         this.enabled = !this.enabled;
         button.setMessage(this.toggleLabel());
      }).bounds(this.width / 2 + 38, this.top() + 45, 85, 20).build());
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
         if (!this.enabled || !this.costs.stream().allMatch(ItemStack::isEmpty)) {
            this.save.accept(TransportFare.save(this.enabled, this.costs, this.minecraft.level.registryAccess()));
            this.onClose();
         }
      }).bounds(this.width / 2 - 81, this.top() + 181, 78, 20).build());
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).bounds(this.width / 2 + 3, this.top() + 181, 78, 20).build()
      );
   }

   private Component toggleLabel() {
      return Component.translatable("cnpcplus.transporter.fare." + (this.enabled ? "enabled" : "disabled"));
   }

   private int top() {
      return (this.height - 208) / 2;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(graphics, mouseX, mouseY, partialTick);
      int center = this.width / 2;
      int top = this.top();
      graphics.fill(center - 132, top, center + 132, top + 208, -15724528);
      graphics.fill(center - 131, top + 1, center + 131, top + 207, -11184811);
      graphics.fill(center - 131, top + 1, center + 129, top + 205, -1);
      graphics.fill(center - 129, top + 3, center + 129, top + 205, -3750202);
      graphics.drawString(this.font, this.title, center - 122, top + 9, 4210752, false);
      graphics.drawString(this.font, Component.translatable("container.inventory"), center - 80, top + 80, 4210752, false);
      ItemStack hovered = ItemStack.EMPTY;

      for (int i = 0; i < 45; i++) {
         boolean fee = i < 9;
         int index = fee ? i : i - 9;
         int columns = fee ? 3 : 9;
         int x = center - columns * 9 + index % columns * 18;
         int y = top + (fee ? 22 : 91) + index / columns * 18 + (!fee && index >= 27 ? 4 : 0);
         ItemStack stack = fee ? this.costs.get(index) : this.inventorySample(index);
         graphics.fill(x, y, x + 18, y + 18, -1);
         graphics.fill(x, y, x + 17, y + 17, -13158601);
         graphics.fill(x + 1, y + 1, x + 17, y + 17, -7631989);
         boolean highlight = mouseX > x && mouseX < x + 17 && mouseY > y && mouseY < y + 17;
         if (highlight) {
            graphics.fill(x + 1, y + 1, x + 17, y + 17, 1895825407);
         }

         graphics.renderItem(stack, x + 1, y + 1);
         graphics.renderItemDecorations(this.font, stack, x + 1, y + 1);
         if (highlight) {
            hovered = stack;
         }
      }

      boolean empty = this.enabled && this.costs.stream().allMatch(ItemStack::isEmpty);
      Component hint = Component.translatable("cnpcplus.transporter.fare." + (empty ? "empty" : "help"));
      graphics.drawString(this.font, hint, center - this.font.width(hint) / 2, top + 170, empty ? 10428448 : 4210752, false);
      super.render(graphics, mouseX, mouseY, partialTick);
      if (!this.carried.isEmpty()) {
         graphics.pose().pushPose();
         graphics.pose().translate(0.0F, 0.0F, 250.0F);
         graphics.renderItem(this.carried, mouseX - 8, mouseY - 8);
         graphics.renderItemDecorations(this.font, this.carried, mouseX - 8, mouseY - 8);
         graphics.pose().popPose();
      } else if (!hovered.isEmpty()) {
         graphics.renderTooltip(this.font, hovered, mouseX, mouseY);
      }
   }

   public boolean mouseClicked(double x, double y, int button) {
      if (button != 0 && button != 1) {
         return super.mouseClicked(x, y, button);
      }

      int fee = this.slotAt(x, y, 3, 3, 22);
      if (fee >= 0) {
         ItemStack existing = this.costs.get(fee);
         if (this.carried.isEmpty()) {
            this.carried = existing.split(button == 0 ? existing.getCount() : (existing.getCount() + 1) / 2);
         } else if (existing.isEmpty()) {
            this.costs.set(fee, this.carried.split(button == 0 ? this.carried.getCount() : 1));
         } else if (ItemStack.isSameItemSameComponents(this.carried, existing)) {
            int moved = Math.min(button == 0 ? this.carried.getCount() : 1, existing.getMaxStackSize() - existing.getCount());
            existing.grow(moved);
            this.carried.shrink(moved);
         } else if (button == 0) {
            this.costs.set(fee, this.carried);
            this.carried = existing;
         }

         return true;
      } else {
         int sample = this.slotAt(x, y, 9, 3, 91);
         int hotbar = this.slotAt(x, y, 9, 1, 149);
         if (hotbar >= 0) {
            sample = 27 + hotbar;
         }

         if (sample >= 0) {
            ItemStack stack = this.inventorySample(sample);
            this.carried = stack.copyWithCount(button == 0 ? stack.getCount() : (stack.getCount() + 1) / 2);
            return true;
         }

         if (super.mouseClicked(x, y, button)) {
            return true;
         }

         this.carried = ItemStack.EMPTY;
         return true;
      }
   }

   public boolean mouseScrolled(double x, double y, double scrollX, double delta) {
      int fee = this.slotAt(x, y, 3, 3, 22);
      if (fee >= 0 && delta != 0.0 && !this.costs.get(fee).isEmpty()) {
         ItemStack stack = this.costs.get(fee);
         stack.setCount(Math.max(1, Math.min(stack.getMaxStackSize(), stack.getCount() + (delta > 0.0 ? 1 : -1))));
         return true;
      } else {
         return false;
      }
   }

   private ItemStack inventorySample(int index) {
      return this.minecraft.player.getInventory().getItem((index + 9) % 36);
   }

   private int slotAt(double x, double y, int columns, int rows, int offset) {
      x -= this.width / 2 - columns * 9;
      y -= this.top() + offset;
      return x >= 0.0 && x < columns * 18 && y >= 0.0 && y < rows * 18 ? (int)y / 18 * columns + (int)x / 18 : -1;
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   public boolean isPauseScreen() {
      return false;
   }
}

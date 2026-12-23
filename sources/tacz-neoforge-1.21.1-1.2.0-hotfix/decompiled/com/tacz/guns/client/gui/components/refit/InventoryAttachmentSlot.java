package com.tacz.guns.client.gui.components.refit;

import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.client.gui.GunRefitScreen;
import java.util.function.Consumer;
import javax.annotation.Nonnull;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class InventoryAttachmentSlot extends Button implements IStackTooltip {
   private final int slotIndex;
   private final Inventory inventory;
   private final ItemStack displayStack;

   public InventoryAttachmentSlot(int pX, int pY, int slotIndex, Inventory inventory, OnPress onPress) {
      this(pX, pY, slotIndex, inventory, ItemStack.EMPTY, onPress);
   }

   public InventoryAttachmentSlot(int pX, int pY, ItemStack displayStack, Inventory inventory, OnPress onPress) {
      this(pX, pY, -1, inventory, displayStack, onPress);
   }

   private InventoryAttachmentSlot(int pX, int pY, int slotIndex, Inventory inventory, ItemStack displayStack, OnPress onPress) {
      super(pX, pY, 18, 18, Component.empty(), onPress, DEFAULT_NARRATION);
      this.slotIndex = slotIndex;
      this.inventory = inventory;
      this.displayStack = displayStack;
   }

   @Override
   public void renderTooltip(Consumer<ItemStack> consumer) {
      if (this.isHoveredOrFocused()) {
         ItemStack item = this.getItemStack();
         if (!item.isEmpty()) {
            consumer.accept(item);
         }
      }
   }

   public void renderWidget(@Nonnull GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTick) {
      RenderSystem.disableDepthTest();
      RenderSystem.enableBlend();
      int x = this.getX();
      int y = this.getY();
      if (this.isHoveredOrFocused()) {
         graphics.blit(GunRefitScreen.SLOT_TEXTURE, x, y, 0.0F, 0.0F, this.width, this.height, 18, 18);
      } else {
         graphics.blit(GunRefitScreen.SLOT_TEXTURE, x + 1, y + 1, 1.0F, 1.0F, this.width - 2, this.height - 2, 18, 18);
      }

      graphics.renderItem(this.getItemStack(), x + 1, y + 1);
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public int getSlotIndex() {
      return this.slotIndex;
   }

   public ItemStack getItemStack() {
      if (!this.displayStack.isEmpty()) {
         return this.displayStack;
      } else {
         return 0 <= this.slotIndex && this.slotIndex < this.inventory.getContainerSize() ? this.inventory.getItem(this.slotIndex) : ItemStack.EMPTY;
      }
   }
}

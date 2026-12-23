package noppes.npcs.api.wrapper.gui;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.NBTTags;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.gui.IItemRenderer;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.api.wrapper.ItemStackWrapper;

public class CustomGuiItemRendererWrapper extends CustomGuiComponentWrapper implements IItemRenderer {
   IItemStack stack;
   public int width;
   public int height;
   public float scale;

   public CustomGuiItemRendererWrapper() {
      this.stack = ItemStackWrapper.AIR;
   }

   public CustomGuiItemRendererWrapper(int id, int x, int y, int width, int height, IItemStack stack) {
      this.setID(id);
      this.stack = ItemStackWrapper.AIR;
      this.scale = 1.0F;
      this.setPos(x, y);
      this.setStack(stack);
      this.setHoverBox(width, height);
   }

   @Override
   public boolean hasStack() {
      return !this.stack.isEmpty();
   }

   @Override
   public IItemStack getStack() {
      return this.stack;
   }

   @Override
   public IItemRenderer setStack(IItemStack itemStack) {
      if (itemStack == null) {
         this.stack = ItemStackWrapper.AIR;
      } else {
         this.stack = itemStack;
      }

      return this;
   }

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   @Override
   public IItemRenderer setHoverBox(int width, int height) {
      this.width = width;
      this.height = height;
      return this;
   }

   @Override
   public float getScale() {
      return this.scale;
   }

   @Override
   public IItemRenderer setScale(float scaleFactor) {
      this.scale = scaleFactor;
      return this;
   }

   @Override
   public int getType() {
      return 12;
   }

   @Override
   public CompoundTag toNBT(CompoundTag nbt) {
      super.toNBT(nbt);
      CompoundTag tag = new CompoundTag();
      if (!this.stack.getMCItemStack().isEmpty()) {
         tag = (CompoundTag)this.stack.getMCItemStack().save(NBTTags.getProvider(), tag);
      }

      nbt.put("stack", tag);
      nbt.putFloat("scale", this.scale);
      nbt.putInt("width", this.width);
      nbt.putInt("height", this.height);
      return nbt;
   }

   @Override
   public CustomGuiComponentWrapper fromNBT(CompoundTag nbt) {
      super.fromNBT(nbt);
      this.setStack(NpcAPI.Instance().getIItemStack(ItemStack.parseOptional(NBTTags.getProvider(), nbt.getCompound("stack"))));
      this.setScale(nbt.getFloat("scale"));
      this.setHoverBox(nbt.getInt("width"), nbt.getInt("height"));
      return this;
   }
}

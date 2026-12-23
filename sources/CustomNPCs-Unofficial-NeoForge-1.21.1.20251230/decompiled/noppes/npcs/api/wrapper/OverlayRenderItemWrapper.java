package noppes.npcs.api.wrapper;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import noppes.npcs.NBTTags;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.api.overlay.IRenderItemOverlay;

public class OverlayRenderItemWrapper extends OverlayComponentWrapper implements IRenderItemOverlay {
   private ItemStack item;

   public OverlayRenderItemWrapper(int id, int x, int y, IItemStack item) {
      super(id, x, y);
      if (item == null) {
         this.item = ItemStack.EMPTY;
      } else {
         this.item = item.getMCItemStack();
      }
   }

   @Override
   public IItemStack getItem() {
      return NpcAPI.Instance().getIItemStack(this.item);
   }

   @Override
   public IRenderItemOverlay setItem(IItemStack item) {
      this.item = item.getMCItemStack();
      return this;
   }

   @Override
   public int getType() {
      return 2;
   }

   @Override
   public void toNbt(CompoundTag compound) {
      super.toNbt(compound);
      CompoundTag tag = new CompoundTag();
      if (!this.item.isEmpty()) {
         tag = (CompoundTag)this.item.save(NBTTags.getProvider(), tag);
      }

      compound.put("item", tag);
   }

   @Override
   public void fromNbt(CompoundTag compound) {
      super.fromNbt(compound);
      this.item = ItemStack.parseOptional(NBTTags.getProvider(), compound.getCompound("item"));
   }
}

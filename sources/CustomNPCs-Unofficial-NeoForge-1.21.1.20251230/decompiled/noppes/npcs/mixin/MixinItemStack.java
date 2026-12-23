package noppes.npcs.mixin;

import net.minecraft.world.item.ItemStack;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.items.IMixinItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemStack.class)
public class MixinItemStack implements IMixinItemStack {
   @Unique
   IItemStack cnpcStackWrapper;

   @Override
   public IItemStack getItemStackWrapper() {
      return this.cnpcStackWrapper;
   }

   @Override
   public void setItemStackWrapper(IItemStack wrapper) {
      this.cnpcStackWrapper = wrapper;
   }
}

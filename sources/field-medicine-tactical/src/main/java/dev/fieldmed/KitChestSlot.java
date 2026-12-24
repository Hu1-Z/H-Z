package dev.fieldmed;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Keep the real vanilla armor storage and equip hooks; filter FP backpacks out of chest. */
final class KitChestSlot extends Slot {
    private final Slot original;
    KitChestSlot(Slot original){
        super(original.container,original.getContainerSlot(),original.x,original.y);
        this.original=original;
    }
    static boolean acceptsGroup(int group){return group!=3;}
    @Override public boolean mayPlace(ItemStack stack){
        return acceptsGroup(Pockets.group(stack))&&original.mayPlace(stack);
    }
    @Override public boolean mayPickup(Player player){return original.mayPickup(player);}
    @Override public boolean isActive(){return original.isActive();}
    @Override public ItemStack getItem(){return original.getItem();}
    @Override public void set(ItemStack stack){original.set(stack);}
    @Override public void setByPlayer(ItemStack stack){original.setByPlayer(stack);}
    @Override public void setByPlayer(ItemStack stack,ItemStack oldStack){original.setByPlayer(stack,oldStack);}
    @Override public ItemStack remove(int count){return original.remove(count);}
    @Override public void setChanged(){original.setChanged();}
    @Override public int getMaxStackSize(){return original.getMaxStackSize();}
    @Override public int getMaxStackSize(ItemStack stack){return original.getMaxStackSize(stack);}
    @Override public void onTake(Player player,ItemStack stack){original.onTake(player,stack);}
}

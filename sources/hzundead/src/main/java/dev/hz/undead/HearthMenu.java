package dev.hz.undead;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Uses vanilla 9x1 client screen; server slots accept only usable fuel. */
final class HearthMenu extends AbstractContainerMenu {
    private final HearthEntity hearth;
    HearthMenu(int id,Inventory inventory,HearthEntity hearth){
        super(MenuType.GENERIC_9x1,id);this.hearth=hearth;
        for(int i=0;i<9;i++)addSlot(new Slot(hearth,i,8+i*18,18){
            @Override public boolean mayPlace(ItemStack stack){return HearthEntity.fuel(stack);}
        });
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,9+row*9+col,8+col*18,49+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,8+col*18,107));
    }
    @Override public boolean stillValid(Player player){return hearth.stillValid(player)&&hearth.canAccess(player);}
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size()||!stillValid(player))return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),copy=stack.copy();
        boolean moved=index<9?moveItemStackTo(stack,9,45,true):HearthEntity.fuel(stack)&&moveItemStackTo(stack,0,9,false);
        if(!moved)return ItemStack.EMPTY;
        if(stack.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==copy.getCount())return ItemStack.EMPTY;
        slot.onTake(player,stack);return copy;
    }
}

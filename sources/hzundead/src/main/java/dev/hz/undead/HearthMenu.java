package dev.hz.undead;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

final class HearthMenu extends AbstractContainerMenu {
    private final HearthEntity hearth;
    private final ContainerData data;
    HearthMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainer(9),new SimpleContainerData(6),null);}
    HearthMenu(int id,Inventory inventory,HearthEntity hearth){this(id,inventory,hearth,hearth.data(),hearth);}
    private HearthMenu(int id,Inventory inventory,Container container,ContainerData data,HearthEntity hearth){
        super(Hearths.MENU.get(),id);this.hearth=hearth;this.data=data;addDataSlots(data);
        for(int i=0;i<9;i++)addSlot(new Slot(container,i,8+i*18,24){
            @Override public boolean mayPlace(ItemStack stack){return HearthEntity.fuel(stack);}
        });
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,9+row*9+col,8+col*18,115+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,8+col*18,169));
    }
    int burnRemaining(){return data.get(0);}
    int burnDuration(){return data.get(1);}
    int totalFuelTicks(){return data.get(2);}
    int controlCount(){return data.get(3);}
    int safeCount(){return (data.get(4)&65535)|((data.get(5)&65535)<<16);}
    @Override public boolean stillValid(Player player){return hearth==null||(hearth.stillValid(player)&&hearth.canAccess(player));}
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

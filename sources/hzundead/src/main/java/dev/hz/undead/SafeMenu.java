package dev.hz.undead;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

final class SafeMenu extends AbstractContainerMenu {
    private final SecurityEntity lock;
    private final Player viewer;
    private final int revision,size;
    private final DataSlot lootOnly=DataSlot.standalone();
    SafeMenu(int id,Inventory inv,int size){this(id,inv,new SimpleContainer(size),null,size,0);}
    SafeMenu(int id,Inventory inv,SecurityEntity lock,int revision){this(id,inv,lock.inventory(),lock,lock.slots(),revision);}
    private SafeMenu(int id,Inventory inv,Container storage,SecurityEntity lock,int size,int revision){
        super(size==9?SecurityBlocks.SMALL_MENU.get():SecurityBlocks.LARGE_MENU.get(),id);
        this.lock=lock;this.size=size;this.revision=revision;viewer=inv.player;
        if(lock!=null)lootOnly.set(lock.publicLoot()?1:0);addDataSlot(lootOnly);
        for(int i=0;i<size;i++)addSlot(new Slot(storage,i,8+(i%9)*18,19+(i/9)*18){
            @Override public boolean mayPickup(Player p){return SafeMenu.this.stillValid(p);}
            @Override public boolean mayPlace(ItemStack stack){return lootOnly.get()==0&&SafeMenu.this.stillValid(viewer);}
        });
        int y=19+size/9*18+14;
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inv,9+r*9+c,8+c*18,y+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(inv,c,8+c*18,y+58));
    }
    int rows(){return size/9;}
    @Override public boolean stillValid(Player p){return lock==null||(p==viewer&&lock.validNear(p)&&(lock.publicLoot()||lock.remembered(p))&&lock.revision()==revision);}
    @Override public void clicked(int slot,int button,ClickType type,Player p){
        if(stillValid(p)&&!(lootOnly.get()!=0&&slot>=0&&slot<size&&(type==ClickType.SWAP||type==ClickType.CLONE)))super.clicked(slot,button,type,p);
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(!stillValid(p)||index<0||index>=slots.size()||lootOnly.get()!=0&&index>=size)return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),copy=stack.copy();
        if(!(index<size?moveItemStackTo(stack,size,slots.size(),true):moveItemStackTo(stack,0,size,false)))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==copy.getCount())return ItemStack.EMPTY;
        slot.onTake(p,stack);return copy;
    }
}


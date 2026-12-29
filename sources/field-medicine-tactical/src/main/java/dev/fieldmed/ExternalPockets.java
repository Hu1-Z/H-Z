package dev.fieldmed;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Adapter for the 27 native player-main slots of a crafting table or FP gear menu.
 * Server owns every stack. The client's mirror is populated by the existing menu
 * slot packets, never by copying item NBT from its locally worn clothing.
 * No new storage: writes go back to Pockets.store, exactly as in KitMenu.
 */
public final class ExternalPockets {
    private final Inventory inventory;
    private final Player owner;
    private final boolean server,restrictedAtOpen;
    private final SimpleContainer mirror=new SimpleContainer(27);
    private final ItemStack[] bound={ItemStack.EMPTY,ItemStack.EMPTY,ItemStack.EMPTY};
    private final ItemContainerContents[] previous=new ItemContainerContents[3];
    private final Slot[] nativeSlots=new Slot[27];
    private int flags;
    private boolean refreshing;
    private final DataSlot state=new DataSlot(){
        @Override public int get(){return flags;}
        @Override public void set(int value){
            boolean first=!ExternalPocketLayout.ready(flags);
            flags=value;
            // Initial content packet precedes menu-data packet. When unrestricted,
            // copy that snapshot into native client inventory, not when restricted.
            if(!server&&first&&ready()&&!restricted()){
                for(int i=0;i<27;i++)if(nativeSlots[i]!=null)
                    nativeSlots[i].set(mirror.getItem(i).copy());
            }
        }
    };
    public ExternalPockets(Inventory inventory){
        this.inventory=inventory;this.owner=inventory.player;
        server=owner instanceof ServerPlayer;
        restrictedAtOpen=server&&Kit.active(owner);
        if(server)refresh();
    }
    /** Explicitly supported native storage types. Modded blocks that open these
     * exact menus get the same adapter; custom menu semantics are not guessed. */
    public static boolean storageMenu(AbstractContainerMenu menu){
        Class<?> type=menu.getClass();
        return type==net.minecraft.world.inventory.ChestMenu.class
            ||type==net.minecraft.world.inventory.ShulkerBoxMenu.class
            ||type==net.minecraft.world.inventory.HopperMenu.class
            ||type==net.minecraft.world.inventory.DispenserMenu.class;
    }
    public static boolean supports(AbstractContainerMenu menu){
        return storageMenu(menu)||menu instanceof CraftingMenu ||
            (Pockets.FP&&menu.getClass().getName().equals("com.raiiiden.fracturepoint.gear.GearMenu"));
    }
    public static ExternalPockets of(AbstractContainerMenu menu){
        return ((ExternalPocketAccess)menu).fieldmed$pockets();
    }
    public DataSlot data(){return state;}
    public boolean ready(){return ExternalPocketLayout.ready(flags);}
    public boolean restricted(){return ExternalPocketLayout.restricted(flags);}
    public boolean available(int group){return ExternalPocketLayout.available(flags,group);}
    public boolean validMode(){return !server||restrictedAtOpen==Kit.active(owner);}
    public Player owner(){return owner;}
    public Slot wrap(Slot slot){
        int index=slot.getContainerSlot();
        nativeSlots[index-9]=slot;
        return new PocketSlot(slot,index);
    }

    /** Refresh before every click and menu sync; never overwrite changed clothing. */
    public void refresh(){
        if(!server)return;
        if(!restrictedAtOpen){
            flags=ExternalPocketLayout.READY;
            return;
        }
        ItemStack[] worn=Pockets.worn(owner);
        int next=ExternalPocketLayout.READY|ExternalPocketLayout.RESTRICTED;
        refreshing=true;
        try{
            for(int group=0;group<3;group++){
                ItemStack stack=worn[group];
                if(!stack.isEmpty())next|=1<<group;
                ItemContainerContents content=stack.get(DataComponents.CONTAINER);
                if(bound[group]==stack&&previous[group]==content)continue;
                bound[group]=stack;previous[group]=content;
                NonNullList<ItemStack> items=Pockets.contents(stack);
                for(int i=0;i<9;i++)mirror.setItem(group*9+i,items.get(i));
            }
        }finally{refreshing=false;}
        flags=next;
    }
    private void write(int group){
        if(!server||refreshing||!restrictedAtOpen||bound[group].isEmpty())return;
        NonNullList<ItemStack> items=NonNullList.withSize(9,ItemStack.EMPTY);
        for(int i=0;i<9;i++)items.set(i,mirror.getItem(group*9+i));
        Pockets.store(bound[group],items);
        previous[group]=bound[group].get(DataComponents.CONTAINER);
        inventory.setChanged();
    }

    public final class PocketSlot extends Slot {
        private final Slot nativeSlot;
        private final int index,group;
        PocketSlot(Slot original,int index){
            super(mirror,index-9,ExternalPocketLayout.x(index),ExternalPocketLayout.y(index));
            this.nativeSlot=original;this.index=index-9;this.group=ExternalPocketLayout.group(index);
        }
        public int group(){return group;}
        private boolean nativeMode(){return ready()&&!restricted();}
        @Override public boolean isActive(){return available(group);}
        @Override public boolean mayPlace(ItemStack stack){
            return isActive()&&(nativeMode()?nativeSlot.mayPlace(stack):Pockets.accepts(stack));
        }
        @Override public boolean mayPickup(Player player){
            return isActive()&&(!nativeMode()||nativeSlot.mayPickup(player));
        }
        @Override public ItemStack getItem(){
            if(nativeMode())return nativeSlot.getItem();
            return isActive()?mirror.getItem(index):ItemStack.EMPTY;
        }
        @Override public void set(ItemStack stack){
            if(!server){
                // Packet may arrive before the first mask update.
                mirror.setItem(index,stack);
                if(nativeMode())nativeSlot.set(stack);
                return;
            }
            if(nativeMode()){nativeSlot.set(stack);return;}
            if(!isActive())return;
            mirror.setItem(index,stack);
            write(group);
        }
        @Override public void setByPlayer(ItemStack stack){set(stack);}
        @Override public void setByPlayer(ItemStack stack,ItemStack oldStack){set(stack);}
        @Override public ItemStack remove(int count){
            if(!isActive())return ItemStack.EMPTY;
            if(nativeMode())return nativeSlot.remove(count);
            ItemStack removed=mirror.removeItem(index,count);
            write(group);return removed;
        }
        @Override public void setChanged(){
            if(nativeMode())nativeSlot.setChanged();
            else write(group);
        }
        @Override public int getMaxStackSize(){return nativeMode()?nativeSlot.getMaxStackSize():super.getMaxStackSize();}
        @Override public int getMaxStackSize(ItemStack stack){
            return nativeMode()?nativeSlot.getMaxStackSize(stack):super.getMaxStackSize(stack);
        }
        @Override public void onTake(Player player,ItemStack stack){
            if(nativeMode())nativeSlot.onTake(player,stack);
            else super.onTake(player,stack);
        }
    }
}

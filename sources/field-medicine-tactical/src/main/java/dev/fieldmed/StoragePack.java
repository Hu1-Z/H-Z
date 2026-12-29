package dev.fieldmed;

import com.raiiiden.fracturepoint.gear.GearStorage;
import com.raiiiden.fracturepoint.pack.Gear;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import java.util.function.Consumer;

/**
 * No independent backpack inventory: nine visible slots mirror one page of the
 * actual worn FP backpack. Every change commits immediately to the existing
 * GearStorage component. Server-only open timer and page selection.
 */
public final class StoragePack {
    public static final int ABSENT=0,CLOSED=1,OPENING=2,OPEN=3;
    private final Player owner;
    private final boolean server;
    private final SimpleContainer mirror=new SimpleContainer(StoragePackLayout.COUNT);
    private ItemStack bound=ItemStack.EMPTY;
    private int status=ABSENT,capacity,page,limit=64,deadline;
    private Vec3 origin=Vec3.ZERO;
    private float health;
    private final DataSlot statusData=new DataSlot(){
        public int get(){return status;}public void set(int v){status=v;}
    },capacityData=new DataSlot(){
        public int get(){return capacity;}public void set(int v){capacity=Math.max(0,v);}
    },pageData=new DataSlot(){
        public int get(){return page;}public void set(int v){page=Math.max(0,v);}
    },limitData=new DataSlot(){
        public int get(){return limit;}public void set(int v){limit=Math.max(1,v);}
    };
    public StoragePack(Player owner,Consumer<Slot> slots,Consumer<DataSlot> data){
        this.owner=owner;server=owner instanceof ServerPlayer;
        data.accept(statusData);data.accept(capacityData);data.accept(pageData);data.accept(limitData);
        for(int i=0;i<StoragePackLayout.COUNT;i++)slots.accept(new PackSlot(i));
        if(server)refresh();
    }
    public static StoragePack of(AbstractContainerMenu menu){
        return menu instanceof ExternalPackAccess access?access.fieldmed$pack():null;
    }
    public int status(){return status;}
    public boolean opened(){return status==OPEN;}
    public int page(){return page;}
    public int pages(){return StoragePackLayout.pages(capacity);}
    private int index(int cell){return StoragePackLayout.index(page,cell);}
    private boolean active(int cell){return opened()&&index(cell)<capacity;}
    private ItemStack worn(){
        if(!Pockets.FP||!owner.isAlive()||owner.isSpectator())return ItemStack.EMPTY;
        ItemStack bag=Pockets.worn(owner)[3];
        return Bridge.backpack(bag)?bag:ItemStack.EMPTY;
    }
    private void reset(ItemStack bag){
        bound=bag;status=bag.isEmpty()?ABSENT:CLOSED;
        page=0;capacity=0;deadline=0;mirror.clearContent();
    }
    public void refresh(){
        if(!server)return;
        ItemStack bag=worn();
        if(bag!=bound)reset(bag);
        if(bag.isEmpty())return;
        if(status==OPENING){
            if(owner.getHealth()<health||owner.hurtTime>0||owner.position().distanceToSqr(origin)>.64){
                status=CLOSED;deadline=0;
            }else if(owner.tickCount>=deadline){status=OPEN;deadline=0;}
        }
        if(status!=OPEN)return;
        if(!Bridge.read(this,bag)){reset(ItemStack.EMPTY);return;}
    }
    public boolean button(int id){
        if(!server||!StoragePackLayout.button(id))return false;
        refresh();
        if(id==StoragePackLayout.TOGGLE){
            if(status==ABSENT)return false;
            if(status==CLOSED){
                if(owner.isCreative()){status=OPEN;}
                else{status=OPENING;deadline=owner.tickCount+80;origin=owner.position();health=owner.getHealth();}
            }else{status=CLOSED;page=0;capacity=0;deadline=0;mirror.clearContent();}
        }else{
            if(!opened())return false;
            page=Math.clamp(page+(id==StoragePackLayout.NEXT?1:-1),0,pages()-1);
        }
        refresh();
        return true;
    }
    private boolean write(int cell,ItemStack value){
        if(!server){mirror.setItem(cell,value);return true;}
        if(!active(cell)||bound.isEmpty()||worn()!=bound)return false;
        if(!Bridge.write(bound,index(cell),value))return false;
        mirror.setItem(cell,value);
        owner.getInventory().setChanged();
        return true;
    }
    public final class PackSlot extends Slot{
        private final int cell;
        PackSlot(int cell){super(mirror,cell,StoragePackLayout.x(cell),StoragePackLayout.CELL_Y);this.cell=cell;}
        @Override public boolean isActive(){return active(cell);}
        @Override public ItemStack getItem(){return isActive()?mirror.getItem(cell):ItemStack.EMPTY;}
        @Override public boolean mayPickup(Player p){return p==owner&&isActive();}
        @Override public boolean mayPlace(ItemStack stack){
            if(!isActive()||!Pockets.FP)return false;
            return server?Bridge.valid(bound,index(cell),stack):Bridge.candidate(stack);
        }
        @Override public int getMaxStackSize(){return isActive()?limit:0;}
        @Override public void set(ItemStack stack){
            // Slot packets may precede the open-state DataSlot packet.
            if(!server)mirror.setItem(cell,stack);
            else write(cell,stack);
        }
        @Override public void setByPlayer(ItemStack stack){set(stack);}
        @Override public void setByPlayer(ItemStack stack,ItemStack oldStack){set(stack);}
        @Override public ItemStack remove(int count){
            if(!isActive())return ItemStack.EMPTY;
            ItemStack remainder=getItem().copy(),taken=remainder.split(count);
            return write(cell,remainder)?taken:ItemStack.EMPTY;
        }
        @Override public void setChanged(){if(server&&isActive())write(cell,mirror.getItem(cell));}
    }
    private static final class Bridge{
        static boolean backpack(ItemStack stack){
            var definition=Gear.of(stack);
            return definition!=null&&definition.category().name().equals("BACKPACK")&&definition.storage()!=null;
        }
        static boolean read(StoragePack panel,ItemStack bag){
            var storage=GearStorage.of(bag).orElse(null);
            if(storage==null)return false;
            panel.capacity=Math.min(32767,storage.unlockedSlots());
            panel.page=Math.clamp(panel.page,0,panel.pages()-1);
            panel.limit=Math.clamp(storage.getSlotLimit(0),1,32767);
            for(int i=0;i<StoragePackLayout.COUNT;i++){
                int index=panel.index(i);
                panel.mirror.setItem(i,index<panel.capacity?storage.getStackInSlot(index).copy():ItemStack.EMPTY);
            }
            return true;
        }
        static boolean candidate(ItemStack stack){
            var gear=Gear.of(stack);
            return (gear==null||gear.storage()==null)&&stack.getItem().canFitInsideContainerItems();
        }
        static boolean valid(ItemStack bag,int index,ItemStack stack){
            return GearStorage.of(bag).map(s->index<s.unlockedSlots()&&s.isItemValid(index,stack)).orElse(false);
        }
        static boolean write(ItemStack bag,int index,ItemStack stack){
            var storage=GearStorage.of(bag).orElse(null);
            if(storage==null||index>=storage.unlockedSlots())return false;
            storage.setStackInSlot(index,stack.copy());
            return true;
        }
    }
}

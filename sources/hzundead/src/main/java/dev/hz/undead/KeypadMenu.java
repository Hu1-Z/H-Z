package dev.hz.undead;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** Uses vanilla menu button packets: the server holds digits and authenticates each action. */
final class KeypadMenu extends AbstractContainerMenu {
    static final int ENTRY=0,SET=1,CONFIRM=2,AUTH=3;
    static final int BACK=10,ENTER=11,OPEN=12,CHANGE=13,CONTROL=14,REMOVE=15;
    static final int BAD_LENGTH=1,WRONG=2,MISMATCH=3,DENIED=4,CONTROL_LIMIT=5,REMOVE_CONFIRM=6,NOT_EMPTY=7;
    static final int MANAGER=1,DOOR=2,CONTROL_AVAILABLE=4,LINKED=8;
    private static final int FIELDS=5;
    private final SecurityEntity lock;
    private final Player viewer;
    private final ContainerData data;
    private final StringBuilder digits=new StringBuilder(6);
    private String first="";
    private int mode=ENTRY,status,revision;
    private boolean authenticated,removeConfirm;
    KeypadMenu(int id,Inventory inventory){this(id,inventory,null);}
    KeypadMenu(int id,Inventory inventory,SecurityEntity lock){
        super(SecurityBlocks.KEYPAD.get(),id);this.lock=lock;viewer=inventory.player;
        if(lock!=null){revision=lock.revision();authenticated=lock.remembered(viewer);mode=lock.canRepair(viewer)?SET:authenticated?AUTH:lock.configured()?ENTRY:SET;}
        data=lock==null?new SimpleContainerData(FIELDS):new ContainerData(){
            @Override public int get(int i){return switch(i){
                case 0->mode;case 1->digits.length();case 2->status;case 3->lock.cooldown();
                case 4->(lock.manager(viewer)?MANAGER:0)|(lock.kind()==SecurityBlock.Kind.DOOR?DOOR:0)|
                    (lock.canControl(viewer)?CONTROL_AVAILABLE:0)|(lock.isControl()?LINKED:0);default->0;
            };}
            @Override public void set(int i,int v){}
            @Override public int getCount(){return FIELDS;}
        };
        addDataSlots(data);
    }
    int mode(){return data.get(0);}
    int count(){return data.get(1);}
    int status(){return data.get(2);}
    int cooldown(){return data.get(3);}
    boolean flag(int flag){return (data.get(4)&flag)!=0;}
    @Override public boolean stillValid(Player p){return lock==null||(p==viewer&&lock.validNear(p)&&lock.revision()==revision);}
    @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
    @Override public boolean clickMenuButton(Player p,int id){
        if(lock==null||!(p instanceof ServerPlayer server)||p.containerMenu!=this||!stillValid(p))return false;
        if(id!=REMOVE)removeConfirm=false;
        status=0;
        if(id>=0&&id<=9){
            if(mode!=AUTH&&(mode!=ENTRY||lock.cooldown()==0)&&digits.length()<6)digits.append(id);
            return true;
        }
        if(id==BACK){
            if(mode!=AUTH&&!digits.isEmpty())digits.deleteCharAt(digits.length()-1);
            return true;
        }
        if(id==ENTER&&mode!=AUTH){
            if(mode==ENTRY&&lock.cooldown()>0){digits.setLength(0);return true;}
            String value=digits.toString();digits.setLength(0);
            if(!LockPin.valid(value)){status=BAD_LENGTH;return true;}
            if(mode==ENTRY){
                if(lock.authenticate(p,value)){authenticated=true;mode=AUTH;}
                else status=WRONG;
            }else if(mode==SET){
                if(!lock.manager(p)){status=DENIED;return true;}
                first=value;mode=CONFIRM;
            }else if(mode==CONFIRM){
                if(!first.equals(value)){status=MISMATCH;first="";mode=SET;return true;}
                first="";
                if(lock.setPin(server,value,revision,authenticated)){revision=lock.revision();authenticated=true;mode=AUTH;}
                else {status=DENIED;mode=ENTRY;authenticated=false;}
            }
            return true;
        }
        if(id==REMOVE&&(mode==AUTH&&authenticated||!lock.configured()&&mode==SET)){
            if(!lock.manager(p)){status=DENIED;return true;}
            if(!removeConfirm){removeConfirm=true;status=REMOVE_CONFIRM;return true;}
            removeConfirm=false;
            if(!lock.dismantle(server,revision,authenticated))status=NOT_EMPTY;
            return true;
        }
        if(mode!=AUTH||!authenticated||!lock.remembered(p))return false;
        switch(id){
            case OPEN -> lock.openUnlocked(server,revision);
            case CHANGE -> {
                if(!lock.manager(p)){status=DENIED;return true;}
                digits.setLength(0);first="";mode=SET;
            }
            case CONTROL -> {if(!lock.toggleControl(server))status=CONTROL_LIMIT;}
            default -> {return false;}
        }
        return true;
    }
    @Override public void removed(Player p){
        digits.setLength(0);first="";authenticated=false;super.removed(p);
    }
}


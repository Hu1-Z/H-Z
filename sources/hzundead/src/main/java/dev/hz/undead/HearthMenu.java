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
    private final ContainerData relocation=new SimpleContainerData(8);
    private final Player viewer;
    private long checked=Long.MIN_VALUE;
    private java.util.List<net.minecraft.core.BlockPos> choices=java.util.List.of();
    HearthMenu(int id,Inventory inventory){this(id,inventory,new SimpleContainer(9),new SimpleContainerData(8),null);}
    HearthMenu(int id,Inventory inventory,HearthEntity hearth){this(id,inventory,hearth,hearth.data(),hearth);}
    private HearthMenu(int id,Inventory inventory,Container container,ContainerData data,HearthEntity hearth){
        super(Hearths.MENU.get(),id);this.hearth=hearth;this.data=data;this.viewer=inventory.player;addDataSlots(data);addDataSlots(relocation);
        for(int i=0;i<9;i++)addSlot(new Slot(container,i,8+i*18,24){
            @Override public boolean mayPlace(ItemStack stack){return HearthEntity.fuel(stack);}
        });
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inventory,9+row*9+col,8+col*18,185+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(inventory,col,8+col*18,239));
    }
    int burnRemaining(){return data.get(0);}
    int burnDuration(){return data.get(1);}
    int totalFuelTicks(){return data.get(2);}
    boolean building(){return data.get(3)!=0;}
    int buildCooldown(){return data.get(6);}
    boolean raided(){return data.get(7)!=0;}
    private boolean removeConfirm;
    private net.minecraft.core.BlockPos target;
    int choiceCount(){return relocation.get(1)&65535;}
    int choiceIndex(){return relocation.get(0)&65535;}
    private void writeCoordinate(int slot,int value){relocation.set(slot,value&65535);relocation.set(slot+1,value>>>16);}
    private int readCoordinate(int slot){return (relocation.get(slot)&65535)|((relocation.get(slot+1)&65535)<<16);}
    net.minecraft.core.BlockPos selectedTarget(){return choiceIndex()==0?null:new net.minecraft.core.BlockPos(readCoordinate(2),readCoordinate(4),readCoordinate(6));}
    private void refreshTargets(boolean advance){
        if(hearth==null||!(viewer instanceof net.minecraft.server.level.ServerPlayer p)||!hearth.isOwner(p))return;
        var level=p.serverLevel();
        var data=HearthData.get(level);
        choices=data.targets(p.getUUID()).stream().filter(q->!data.raidActive(q,level.getGameTime()))
            .limit(32767).toList();
        int i=target==null?-1:choices.indexOf(target);
        if(choices.isEmpty()){target=null;relocation.set(0,0);}
        else{
            if(advance||i<0)i=(i+1)%choices.size();
            target=choices.get(i);relocation.set(0,i+1);
            writeCoordinate(2,target.getX());writeCoordinate(4,target.getY());writeCoordinate(6,target.getZ());
        }
        relocation.set(1,choices.size());checked=level.getGameTime();
    }
    @Override public void broadcastChanges(){
        if(viewer instanceof net.minecraft.server.level.ServerPlayer p&&hearth!=null&&
            (checked==Long.MIN_VALUE||p.serverLevel().getGameTime()-checked>=20))refreshTargets(false);
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player player,int id){
        if(hearth==null||!(player instanceof net.minecraft.server.level.ServerPlayer p)||!stillValid(player)||p.containerMenu!=this)return false;
        if(id==3&&hearth.isOwner(p)){
            refreshTargets(true);
            if(target==null){Hearths.tell(p,"Нет доступных свободных Очагов.");return true;}
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal("Цель переноса "+choiceIndex()+"/"+choiceCount()+": "+target.toShortString()+". Нажмите «Перенести»."));
            return true;
        }
        if(id==4&&hearth.isOwner(p)){
            var l=p.serverLevel();var d=HearthData.get(l);
            if(d.raidActive(hearth.getBlockPos(),l.getGameTime())||target!=null&&d.raidActive(target,l.getGameTime())){
                Hearths.tell(p,"Перенос недоступен: идёт рейд.");return true;
            }
            if(target==null||!d.availableTarget(target,p.getUUID())){
                Hearths.tell(p,"Сначала выберите свободный захваченный Очаг.");return true;
            }
            if(!d.relocate(hearth.getBlockPos(),target,p.getUUID(),l.getGameTime())){
                Hearths.tell(p,"Перенос недоступен: проверьте владельца и выбранный Очаг.");return true;
            }
            hearth.releaseOwnership(l);p.closeContainer();
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal("База перенесена: "+target.toShortString()+". Вещи остались на прежнем месте."));
            return true;
        }
        if(id==1){removeConfirm=false;boolean ok=hearth.toggleBuilding(p);Hearths.tell(p,ok?"Режим строительства изменён.":"Переключение недоступно (владелец, режим рейда или КД).");return true;}
        if(id==2&&BuildTool.holding(p)&&hearth.isOwner(p)){
            if(!removeConfirm){removeConfirm=true;Hearths.tell(p,"Нажмите ещё раз для подтверждения демонтажа.");return true;}
            removeConfirm=false;hearth.dismantle(p);return true;
        }
        return false;
    }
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

package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

final class HearthEntity extends BaseContainerBlockEntity {
    private NonNullList<ItemStack> items=NonNullList.withSize(9,ItemStack.EMPTY);
    private final Set<UUID> trusted=new HashSet<>();
    private int remaining,duration;
    private UUID captor,captureOwner;
    private int captureTicks;
    static final int CAPTURE_TICKS=600,MAX_TRUSTED=32;
    private final ContainerData data=new ContainerData(){
        @Override public int get(int index){
            return switch(index){case 0->remaining;case 1->duration;case 2->totalFuelTicks();case 3->controlCount();case 4->safeCount()&65535;case 5->safeCount()>>>16;default->0;};
        }
        @Override public void set(int index,int value){}
        @Override public int getCount(){return 6;}
    };
    HearthEntity(BlockPos pos,BlockState state){super(Hearths.ENTITY.get(),pos,state);}
    UUID owner(){return level instanceof ServerLevel l?HearthData.get(l).owner(worldPosition):null;}
    boolean burning(){return !isRemoved()&&remaining>0&&getBlockState().getValue(HearthBlock.LIT);}
    boolean canAccess(Player p){UUID id=owner();return id!=null&&(id.equals(p.getUUID())||trusted.contains(p.getUUID()));}
    boolean isOwner(Player p){return p.getUUID().equals(owner());}
    void clearTrust(){trusted.clear();setChanged();}
    boolean trust(UUID id){if(trusted.size()>=MAX_TRUSTED||id.equals(owner()))return false;boolean changed=trusted.add(id);if(changed)setChanged();return changed;}
    boolean untrust(UUID id){boolean changed=trusted.remove(id);if(changed)setChanged();return changed;}
    static int burnTime(ItemStack item){return item.isEmpty()?0:Math.max(0,item.getBurnTime(RecipeType.SMELTING));}
    static boolean fuel(ItemStack item){return burnTime(item)>0;}
    private int totalFuelTicks(){
        long result=remaining;
        for(ItemStack item:items)result+=(long)burnTime(item)*item.getCount();
        return (int)Math.min(Integer.MAX_VALUE,result);
    }
    private int controlCount(){return level instanceof ServerLevel l?HearthData.get(l).controlCount(worldPosition):0;}
    private int safeCount(){return level instanceof ServerLevel l?HearthData.get(l).safeCount(worldPosition):0;}
    ContainerData data(){return data;}
    boolean captureInProgress(){return captor!=null;}
    void showInfo(ServerPlayer p){
        String ownerText=isOwner(p)?"вы":String.valueOf(owner());
        p.sendSystemMessage(Component.literal("Очаг | "+(burning()?"горит":"погас")+" | владелец: "+ownerText+
            " | текущая порция: "+(remaining+19)/20+" сек. | всего топлива: "+totalFuelTicks()/20+" сек. | доверенных: "+trusted.size()+
            " | контрольных дверей: "+controlCount()+" | сейфов: "+safeCount()));
    }
    private boolean closeEnough(ServerPlayer p){
        return p.level()==level&&p.isAlive()&&!p.isSpectator()&&p.distanceToSqr(worldPosition.getX()+0.5,worldPosition.getY()+0.5,worldPosition.getZ()+0.5)<=16;
    }
    void startCapture(ServerPlayer p){
        if(!(level instanceof ServerLevel l)||!Hearths.overworld(l)||!closeEnough(p)||p.isCreative()||canAccess(p)||owner()==null){
            Hearths.tell(p,"Захват недоступен.");return;
        }
        if(captor!=null||!HearthData.get(l).canTransfer(worldPosition,p.getUUID())||!Hearths.begin(p.getUUID(),this)){
            Hearths.tell(p,"Очаг уже захватывается или у вас есть другой Очаг.");return;
        }
        captor=p.getUUID();captureOwner=owner();captureTicks=0;
        Hearths.tell(p,"Захват начат: оставайтесь в 4 блоках, не получайте урон. 30 сек.");
    }
    void cancelCapture(String why){
        if(captor==null)return;
        UUID id=captor;captor=null;captureOwner=null;captureTicks=0;Hearths.end(id,this);
        if(level instanceof ServerLevel l){ServerPlayer p=l.getServer().getPlayerList().getPlayer(id);if(p!=null)Hearths.tell(p,why);}
    }
    private void tickCapture(ServerLevel l){
        if(captor==null)return;
        ServerPlayer p=l.getServer().getPlayerList().getPlayer(captor);
        if(p==null||!closeEnough(p)||p.isCreative()||!Objects.equals(captureOwner,owner())||canAccess(p)
            ||!HearthData.get(l).canTransfer(worldPosition,captor)){cancelCapture("Захват прерван.");return;}
        if(++captureTicks>=CAPTURE_TICKS){
            UUID old=owner(),id=captor;
            if(HearthData.get(l).transfer(worldPosition,id)){
                clearTrust();cancelCapture("Очаг захвачен. Топливо сохранено.");
                ServerPlayer previous=l.getServer().getPlayerList().getPlayer(old);
                if(previous!=null)Hearths.tell(previous,"Ваш Очаг захвачен!");
            }else cancelCapture("Захват не удался.");
        }else if(captureTicks%20==0)Hearths.tell(p,"Захват Очага: "+(CAPTURE_TICKS-captureTicks)/20+" сек.");
    }
    static void tick(Level level,BlockPos pos,BlockState state,HearthEntity hearth){
        if(!(level instanceof ServerLevel l))return;
        hearth.tickCapture(l);
        boolean claimed=Hearths.overworld(l)&&hearth.owner()!=null;
        if(claimed){
            if(hearth.remaining>0)hearth.remaining--;
            if(hearth.remaining==0){
                for(int i=0;i<hearth.items.size();i++){
                    ItemStack stack=hearth.getItem(i);int ticks=burnTime(stack);if(ticks<=0)continue;
                    ItemStack residue=stack.getCraftingRemainingItem();
                    hearth.remaining=ticks;hearth.duration=ticks;stack.shrink(1);
                    if(stack.isEmpty())hearth.setItem(i,residue);
                    else if(!residue.isEmpty())Containers.dropItemStack(level,pos.getX(),pos.getY()+1,pos.getZ(),residue);
                    hearth.setChanged();break;
                }
            }
        }
        boolean lit=claimed&&hearth.remaining>0;
        if(lit!=state.getValue(HearthBlock.LIT)){
            level.setBlock(pos,state.setValue(HearthBlock.LIT,lit),3);hearth.setChanged();
        }
        if(lit&&l.getGameTime()%20==0)hearth.setChanged();
    }
    @Override public void setRemoved(){cancelCapture("Захват прерван: Очаг выгружен.");super.setRemoved();}
    @Override public int getContainerSize(){return items.size();}
    @Override protected NonNullList<ItemStack> getItems(){return items;}
    @Override protected void setItems(NonNullList<ItemStack> value){items=value;}
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return fuel(stack);}
    @Override protected Component getDefaultName(){return Component.translatable("block.hzundead.hearth");}
    @Override protected AbstractContainerMenu createMenu(int id,Inventory inventory){return new HearthMenu(id,inventory,this);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);ContainerHelper.loadAllItems(tag,items,lookup);
        remaining=Math.max(0,tag.getInt("remaining"));duration=Math.max(remaining,tag.getInt("duration"));
        trusted.clear();ListTag list=tag.getList("trusted",Tag.TAG_INT_ARRAY);
        for(int i=0;i<list.size()&&trusted.size()<MAX_TRUSTED;i++){try{trusted.add(NbtUtils.loadUUID(list.get(i)));}catch(IllegalArgumentException ignored){}}
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);
        tag.putInt("remaining",remaining);tag.putInt("duration",duration);
        ListTag list=new ListTag();for(UUID id:trusted)list.add(NbtUtils.createUUID(id));tag.put("trusted",list);
    }
}

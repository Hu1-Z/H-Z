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
    private UUID captor,captureOwner,captureTeam;
    private int captureTicks;
    static final int CAPTURE_TICKS=RaidRules.SUPPRESSION+RaidRules.CAPTURE,MAX_TRUSTED=32;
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
    Set<UUID> defenders(){
        Set<UUID> ids=new HashSet<>(trusted);
        UUID id=owner();
        if(id!=null&&level instanceof ServerLevel l){ids.add(id);ids.addAll(HZTeams.members(l.getServer(),id));}
        return ids;
    }
    boolean isOwner(Player p){return p.getUUID().equals(owner());}
    void clearTrust(){trusted.clear();setChanged();}
    boolean trust(UUID id){if(underRaid()||trusted.size()>=MAX_TRUSTED||id.equals(owner()))return false;boolean changed=trusted.add(id);if(changed)setChanged();return changed;}
    boolean untrust(UUID id){if(underRaid())return false;boolean changed=trusted.remove(id);if(changed)setChanged();return changed;}
    private boolean underRaid(){return level instanceof ServerLevel l&&HearthData.get(l).raidActive(worldPosition,l.getGameTime());}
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
    void startCapture(ServerPlayer p){
        if(!(level instanceof ServerLevel l)||!Hearths.overworld(l)||!Raids.near(p,worldPosition,false,2.5)||
            !Raids.eligible(l,this,p,Raids.team(p),true)){
            Hearths.tell(p,"Захват недоступен: подойдите к Очагу и обеспечьте численное превосходство.");return;
        }
        if(!Raids.doorsReady(l,worldPosition)){Hearths.tell(p,"Сначала взломайте все контрольные двери.");return;}
        if(captor!=null||Raids.busy(p.getUUID())||!HearthData.get(l).canTransfer(worldPosition,p.getUUID())||!Hearths.begin(p.getUUID(),this)){
            Hearths.tell(p,"Очаг уже захватывается, выполняется взлом или у вас есть другой Очаг.");return;
        }
        captor=p.getUUID();captureOwner=owner();captureTeam=Raids.team(p);captureTicks=0;
        HearthData.get(l).touchRaid(worldPosition,l.getGameTime());Raids.signal(l,worldPosition);
        Raids.notifyDefenders(l,this,"Тревога: начался захват вашего Очага!");
        Hearths.tell(p,"Подавление защиты: 20 сек., затем захват 45 сек. Не отходите и не получайте урон.");
    }
    void cancelCapture(String why){
        if(captor==null)return;
        UUID id=captor;captor=null;captureOwner=null;captureTeam=null;captureTicks=0;Hearths.end(id,this);
        if(level instanceof ServerLevel l){ServerPlayer p=l.getServer().getPlayerList().getPlayer(id);if(p!=null)Hearths.tell(p,why);}
    }
    private void tickCapture(ServerLevel l){
        if(captor==null)return;
        ServerPlayer p=l.getServer().getPlayerList().getPlayer(captor);
        HearthData data=HearthData.get(l);
        if(p==null||!Raids.near(p,worldPosition,false,2.5)||!Objects.equals(captureOwner,owner())||
            !Raids.eligible(l,this,p,captureTeam,true)||!Raids.doorsReady(l,worldPosition)||!data.canTransfer(worldPosition,captor)){
            cancelCapture("Захват прерван: потеря превосходства, двери или дистанция.");return;
        }
        if(++captureTicks>=CAPTURE_TICKS){
            UUID id=captor;
            Raids.notifyDefenders(l,this,"Ваш Очаг захвачен!");
            if(data.transfer(worldPosition,id)){
                clearTrust();cancelCapture("Очаг захвачен. Топливо и замки сохранены.");
            }else cancelCapture("Захват не удался.");
        }else if(captureTicks%20==0){
            data.touchRaid(worldPosition,l.getGameTime());
            if(captureTicks%60==0||captureTicks==RaidRules.SUPPRESSION)Raids.signal(l,worldPosition);
            Hearths.tell(p,captureTicks<RaidRules.SUPPRESSION?"Подавление: "+(RaidRules.SUPPRESSION-captureTicks)/20+" сек.":"Захват: "+(CAPTURE_TICKS-captureTicks)/20+" сек.");
        }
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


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
    private long outage=-1,noFort=-1,doorsCleared=-1;
    private UUID captor,captureOwner,captureTeam;
    private int captureTicks,capturePhase;
    private boolean phaseRunning;
    static final int MAX_TRUSTED=32;
    private final ContainerData data=new ContainerData(){
        @Override public int get(int index){
            return switch(index){case 0->remaining;case 1->duration;case 2->totalFuelTicks();case 3->building()?1:0;case 4->safeCount()&65535;case 5->safeCount()>>>16;case 6->buildCooldown();case 7->underRaid()?1:0;default->0;};
        }
        @Override public void set(int index,int value){}
        @Override public int getCount(){return 8;}
    };
    HearthEntity(BlockPos pos,BlockState state){super(Hearths.ENTITY.get(),pos,state);}
    UUID owner(){return level instanceof ServerLevel l?HearthData.get(l).owner(worldPosition):null;}
    boolean burning(){return !isRemoved()&&remaining>0&&getBlockState().getValue(HearthBlock.LIT);}
    boolean canAccess(Player p){UUID id=owner();return id!=null&&(id.equals(p.getUUID())||trusted.contains(p.getUUID())||level instanceof ServerLevel l&&HZTeams.sameTeam(l.getServer(),id,p.getUUID()));}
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
    boolean building(){return level instanceof ServerLevel l&&HearthData.get(l).building(worldPosition);}
    int buildCooldown(){return level instanceof ServerLevel l?HearthData.get(l).buildCooldown(worldPosition,l.getGameTime()):0;}
    boolean toggleBuilding(ServerPlayer p){return isOwner(p)&&stillValid(p)&&level instanceof ServerLevel l&&HearthData.get(l).toggleBuilding(worldPosition,l.getGameTime());}
    boolean dismantle(ServerPlayer p){
        if(!isOwner(p)||!stillValid(p)||underRaid()||captureInProgress()||!(level instanceof ServerLevel l))return false;
        if(!isEmpty()||safeCount()>0||ProtectionBlocks.hasStructures(l,worldPosition)){Hearths.tell(p,"Сначала освободите очаг и демонтируйте укрепления и сейфы.");return false;}
        if(!l.removeBlock(worldPosition,false))return false;
        p.closeContainer();if(!p.isCreative()){var item=new ItemStack(Hearths.ITEM.get());if(!p.getInventory().add(item))p.drop(item,false);}return true;
    }
    private int safeCount(){return level instanceof ServerLevel l?HearthData.get(l).safeCount(worldPosition):0;}
    ContainerData data(){return data;}
    boolean captureInProgress(){return phaseRunning;}
    void showInfo(ServerPlayer p){
        String ownerText=isOwner(p)?"вы":String.valueOf(owner());
        p.sendSystemMessage(Component.literal("Очаг | "+(burning()?"горит":"погас")+" | владелец: "+ownerText+
            " | текущая порция: "+(remaining+19)/20+" сек. | всего топлива: "+totalFuelTicks()/20+" сек. | доверенных: "+trusted.size()+
            " | режим строительства: "+(building()?"вкл.":"выкл.")+" | сейфов: "+safeCount()));
    }
    void startCapture(ServerPlayer p){
        if(!(level instanceof ServerLevel l)||!Hearths.overworld(l)||!Raids.near(p,worldPosition,false,3)||
            !Raids.eligible(l,this,p,Raids.team(p))){
            Hearths.tell(p,"Захват недоступен: подойдите к чужому Очагу в режиме выживания.");return;
        }
        HearthData data=HearthData.get(l);
        if(!data.raidActive(worldPosition,l.getGameTime())&&captor!=null)cancelCapture("Рейд завершён.");
        if(phaseRunning||Raids.busy(p.getUUID())||!data.canTransfer(worldPosition,p.getUUID())){
            Hearths.tell(p,"Уже выполняется взлом/захват или у вас есть другой Очаг.");return;
        }
        UUID team=Raids.team(p);
        if(captor!=null&&!Objects.equals(captor,p.getUUID())&&(team==null||!team.equals(captureTeam))){
            Hearths.tell(p,"Очаг уже захватывает другая сторона.");return;
        }
        if(!Hearths.begin(p.getUUID(),this)){Hearths.tell(p,"Вы уже захватываете другой Очаг.");return;}
        captor=p.getUUID();captureOwner=owner();captureTeam=team;captureTicks=0;phaseRunning=true;
        Raids.activity(l,this,p);Raids.signal(l,worldPosition);
        Raids.notifyDefenders(l,this,"Тревога: захват очага! Этап "+(capturePhase+1)+"/3: "+RaidRules.PHASE_NAMES[capturePhase]);
        Hearths.tell(p,RaidRules.PHASE_NAMES[capturePhase]+": 20 сек. Оставайтесь внутри кольца.");
    }
    void cancelCapture(String why){
        if(captor==null)return;
        UUID id=captor;captor=null;captureOwner=null;captureTeam=null;captureTicks=0;capturePhase=0;phaseRunning=false;Hearths.end(id,this);
        if(level instanceof ServerLevel l){ServerPlayer p=l.getServer().getPlayerList().getPlayer(id);if(p!=null)Hearths.tell(p,why);}
    }
    private void pauseCapture(ServerLevel l,String reason){
        phaseRunning=false;captureTicks=0;Hearths.end(captor,this);
        ServerPlayer p=l.getServer().getPlayerList().getPlayer(captor);if(p!=null)Hearths.tell(p,reason);
    }
    private void tickCapture(ServerLevel l){
        if(captor==null)return;
        HearthData data=HearthData.get(l);long now=l.getGameTime();
        if(!data.raidActive(worldPosition,now)||!Objects.equals(captureOwner,owner())){cancelCapture("Рейд завершён.");return;}
        if(now%10==0)for(int i=0;i<48;i++){
            double angle=2*Math.PI*i/48;
            l.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,worldPosition.getX()+.5+3*Math.cos(angle),worldPosition.getY()+.1,worldPosition.getZ()+.5+3*Math.sin(angle),1,0,0,0,0);
        }
        if(!phaseRunning)return;
        ServerPlayer p=l.getServer().getPlayerList().getPlayer(captor);
        if(p==null||!Raids.eligible(l,this,p,captureTeam)||!data.canTransfer(worldPosition,captor)||
            p.position().distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(worldPosition))>9){
            pauseCapture(l,"Этап приостановлен. Вернитесь к очагу и нажмите ПКМ. Завершённые этапы сохранены.");return;
        }
        if(++captureTicks>=RaidRules.PHASE){
            int stage=++capturePhase;data.touchRaid(worldPosition,now);
            if(stage>=RaidRules.PHASES){
                UUID id=captor;Set<UUID> defenders=defenders();
                if(data.transfer(worldPosition,id)){
                    for(UUID d:defenders){ServerPlayer defender=l.getServer().getPlayerList().getPlayer(d);if(defender!=null)defender.sendSystemMessage(Component.literal("Ваш Очаг захвачен!").withStyle(net.minecraft.ChatFormatting.RED));}
                    releaseOwnership(l);cancelCapture("Очаг захвачен. Он ничейный, сейфы вскрыты; можно присвоить или перенести базу.");
                }else cancelCapture("Захват не удался.");
            }else{
                pauseCapture(l,"Этап "+stage+"/3 завершён. Нажмите ПКМ для следующего этапа.");
                Raids.signal(l,worldPosition);
                Raids.notifyDefenders(l,this,"Тревога: этап захвата "+stage+"/3 завершён!");
            }
        }else if(captureTicks%20==0){
            data.touchRaid(worldPosition,now);
            if(captureTicks%60==0)Raids.signal(l,worldPosition);
            Hearths.tell(p,"Этап "+(capturePhase+1)+"/3: "+(RaidRules.PHASE-captureTicks+19)/20+" сек.");
        }
    }
    void releaseOwnership(ServerLevel l){
        clearTrust();remaining=duration=0;outage=l.getGameTime();noFort=doorsCleared=-1;
        BlockState state=getBlockState();if(state.getValue(HearthBlock.LIT))l.setBlock(worldPosition,state.setValue(HearthBlock.LIT,false),3);
        for(SecurityEntity lock:locks(l,false))lock.syncCapture(l);
        setChanged();
    }
    private List<SecurityEntity> locks(ServerLevel l,boolean load){
        List<SecurityEntity> result=new ArrayList<>();
        int r=HearthMath.HORIZONTAL;
        for(int x=(worldPosition.getX()-r)>>4;x<=(worldPosition.getX()+r)>>4;x++)
            for(int z=(worldPosition.getZ()-r)>>4;z<=(worldPosition.getZ()+r)>>4;z++){
                var chunk=load?l.getChunk(x,z):l.getChunkSource().getChunkNow(x,z);
                if(chunk!=null)for(var be:new ArrayList<>(chunk.getBlockEntities().values()))
                    if(be instanceof SecurityEntity lock&&Raids.inside(worldPosition,be.getBlockPos()))result.add(lock);
            }
        return result;
    }
    private void upkeep(ServerLevel l,boolean lit,long now){
        if(!HearthData.get(l).registered(worldPosition))return;
        if(lit){
            if(outage>=0||noFort>=0||doorsCleared>=0){outage=noFort=doorsCleared=-1;setChanged();}
            if(now%SecurityConfig.interval()==0&&!underRaid())ProtectionBlocks.upkeep(l,worldPosition,3);
            return;
        }
        if(outage<0){
            outage=now;setChanged();UUID owner=owner();
            if(owner!=null){var p=l.getServer().getPlayerList().getPlayer(owner);if(p!=null)p.sendSystemMessage(Component.literal("Ваш Очаг потух! Укрепления начнут разрушаться после отсрочки.").withStyle(net.minecraft.ChatFormatting.RED));}
        }
        if(now%SecurityConfig.interval()!=0)return;
        if(now-outage>=SecurityConfig.grace())ProtectionBlocks.upkeep(l,worldPosition,-1);
        if(ProtectionBlocks.hasStructures(l,worldPosition)){
            if(noFort>=0||doorsCleared>=0){noFort=doorsCleared=-1;setChanged();}
            return;
        }
        if(noFort<0){noFort=now;setChanged();}
        if(now-noFort<SecurityConfig.doors())return;
        if(doorsCleared<0){
            for(SecurityEntity lock:locks(l,true))if(lock.kind()==SecurityBlock.Kind.DOOR&&!lock.isRemoved())l.removeBlock(lock.getBlockPos(),false);
            doorsCleared=now;setChanged();
        }
        if(now-doorsCleared>=SecurityConfig.collapse()){
            for(SecurityEntity lock:locks(l,true))if(!lock.isRemoved()){
                if(lock.kind()!=SecurityBlock.Kind.DOOR)Containers.dropContents(l,lock.getBlockPos(),lock.inventory());
                l.removeBlock(lock.getBlockPos(),false);
            }
            l.removeBlock(worldPosition,false);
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
        if(!claimed)hearth.remaining=hearth.duration=0;
        boolean lit=claimed&&hearth.remaining>0;
        state=hearth.getBlockState();
        if(lit!=state.getValue(HearthBlock.LIT)){
            level.setBlock(pos,state.setValue(HearthBlock.LIT,lit),3);hearth.setChanged();
        }
        if(lit&&l.getGameTime()%20==0)hearth.setChanged();
        hearth.upkeep(l,lit,l.getGameTime());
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
        outage=tag.contains("outage")?tag.getLong("outage"):-1;noFort=tag.contains("noFort")?tag.getLong("noFort"):-1;doorsCleared=tag.contains("doorsCleared")?tag.getLong("doorsCleared"):-1;
        remaining=Math.max(0,tag.getInt("remaining"));duration=Math.max(remaining,tag.getInt("duration"));
        trusted.clear();ListTag list=tag.getList("trusted",Tag.TAG_INT_ARRAY);
        for(int i=0;i<list.size()&&trusted.size()<MAX_TRUSTED;i++){try{trusted.add(NbtUtils.loadUUID(list.get(i)));}catch(IllegalArgumentException ignored){}}
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);
        tag.putLong("outage",outage);tag.putLong("noFort",noFort);tag.putLong("doorsCleared",doorsCleared);tag.putInt("remaining",remaining);tag.putInt("duration",duration);
        ListTag list=new ListTag();for(UUID id:trusted)list.add(NbtUtils.createUUID(id));tag.put("trusted",list);
    }
}


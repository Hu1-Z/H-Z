package dev.hz.undead;

import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Server-owned inventory and lock. Deliberately not a Container and no item-handler capability. */
final class SecurityEntity extends BlockEntity {
    private final SimpleContainer storage;
    private UUID custodian,hearthIdentity;
    private BlockPos hearth;
    private LockPin pin;
    private boolean configured;
    private int revision,failures;
    private long blockedUntil,closeAt;
    private final RememberedAccess remembered=new RememberedAccess();
    SecurityEntity(BlockPos pos,BlockState state){
        super(SecurityBlocks.ENTITY.get(),pos,state);
        storage=new SimpleContainer(((SecurityBlock)state.getBlock()).kind.slots);
        storage.addListener(container->{setChanged();scheduleEmpty();});
    }
    SecurityBlock.Kind kind(){return ((SecurityBlock)getBlockState().getBlock()).kind;}
    boolean damaged(){return getBlockState().getValue(SecurityBlock.DAMAGED);}
    boolean doorBreached(){return kind()==SecurityBlock.Kind.DOOR&&damaged();}
    boolean publicLoot(){return kind()!=SecurityBlock.Kind.DOOR&&damaged();}
    boolean configured(){return configured;}
    BlockPos raidHearth(){
        if(liveBinding())return hearth;
        return level instanceof ServerLevel l?HearthData.get(l).claimAt(worldPosition):null;
    }
    boolean underRaid(){
        BlockPos h=raidHearth();
        return h!=null&&level instanceof ServerLevel l&&HearthData.get(l).raidActive(h,l.getGameTime());
    }
    boolean canRepair(Player p){return doorBreached()&&manager(p)&&!underRaid()&&!Raids.busy(this);}
    boolean reclaimable(Player p){
        return kind()!=SecurityBlock.Kind.DOOR&&liveBinding()&&manager(p)&&!p.getUUID().equals(custodian)&&!remembered(p);
    }
    boolean breachable(Player p){return !damaged()&&custodian!=null&&(!manager(p)||reclaimable(p));}
    private void setDamage(ServerLevel l,boolean damaged){
        BlockState s=getBlockState();
        l.setBlock(worldPosition,s.setValue(SecurityBlock.DAMAGED,damaged).setValue(SecurityBlock.OPEN,damaged&&kind()==SecurityBlock.Kind.DOOR),3);
        if(kind().tall){
            BlockState upper=l.getBlockState(worldPosition.above());
            if(upper.is(s.getBlock()))l.setBlock(worldPosition.above(),upper.setValue(SecurityBlock.DAMAGED,damaged).setValue(SecurityBlock.OPEN,damaged&&kind()==SecurityBlock.Kind.DOOR),3);
        }
        closeAt=0;setChanged();
    }
    boolean finishBreach(ServerPlayer p,RaidRules.Tool tool){
        if(!validNear(p)||!breachable(p))return false;
        if(kind()==SecurityBlock.Kind.DOOR||tool==RaidRules.Tool.CHARGE){
            revision++;remembered.clear();
            setDamage(p.serverLevel(),true);scheduleEmpty();
        }else{
            // Breach grants access, never the owner's PIN or management rights.
            remembered.grant(p.getUUID());failures=0;blockedUntil=0;setChanged();
        }
        return true;
    }
    private void scheduleEmpty(){
        if(level instanceof ServerLevel l&&!isRemoved()&&publicLoot()&&storage.isEmpty()&&l.hasChunkAt(worldPosition))
            l.scheduleTick(worldPosition,getBlockState().getBlock(),1);
    }
    int revision(){return revision;}
    int slots(){return storage.getContainerSize();}
    SimpleContainer inventory(){return storage;}
    void initialize(ServerPlayer p,BlockPos bound){
        custodian=p.getUUID();hearth=bound==null?null:bound.immutable();
        hearthIdentity=hearth==null?null:HearthData.get(p.serverLevel()).identity(hearth);
        pin=null;configured=false;failures=0;blockedUntil=0;closeAt=0;remembered.clear();revision++;
        storage.clearContent();registerSafe();setChanged();
    }
    private void registerSafe(){
        if(kind()!=SecurityBlock.Kind.DOOR&&liveBinding()&&level instanceof ServerLevel l)
            HearthData.get(l).observeSafe(hearth,hearthIdentity,worldPosition);
    }
    @Override public void onLoad(){
        super.onLoad();
        if(!(level instanceof ServerLevel l))return;
        registerSafe(); // Alpha 2 safes are indexed on the first load after upgrading.
        scheduleEmpty();
        if(kind()==SecurityBlock.Kind.DOOR&&!damaged()&&getBlockState().getValue(SecurityBlock.OPEN)){
            if(closeAt<=0){closeAt=l.getGameTime()+SecurityConfig.autoClose();setChanged();}
            scheduleClose(l);
        }
    }
    boolean validNear(Player player){
        if(!(level instanceof ServerLevel l)||player.level()!=l||!player.isAlive()||player.isSpectator()||isRemoved()
            ||custodian==null||!l.hasChunkAt(worldPosition)||l.getBlockEntity(worldPosition)!=this)return false;
        if(kind().tall){
            if(!l.hasChunkAt(worldPosition.above()))return false;
            BlockState upper=l.getBlockState(worldPosition.above());
            if(!upper.is(getBlockState().getBlock())||upper.getValue(SecurityBlock.HALF)!=DoubleBlockHalf.UPPER||
                upper.getValue(SecurityBlock.FACING)!=getBlockState().getValue(SecurityBlock.FACING)||upper.getValue(SecurityBlock.DAMAGED)!=damaged())return false;
        }
        return player.distanceToSqr(worldPosition.getX()+0.5,worldPosition.getY()+0.5,worldPosition.getZ()+0.5)<=36;
    }
    private boolean liveBinding(){
        return level instanceof ServerLevel l&&hearth!=null&&hearthIdentity!=null&&
            hearthIdentity.equals(HearthData.get(l).identity(hearth));
    }
    boolean manager(Player p){
        if(!(level instanceof ServerLevel l)||custodian==null)return false;
        UUID owner=liveBinding()?HearthData.get(l).owner(hearth):custodian;
        return p.getUUID().equals(owner);
    }
    private BlockPos controlHearth(Player p){
        if(kind()!=SecurityBlock.Kind.DOOR||underRaid()||Raids.busy(this)||!manager(p)||!(level instanceof ServerLevel l))return null;
        HearthData data=HearthData.get(l);
        // Existing unbound doors may be explicitly linked after placing a hearth.
        // An orphaned old binding must never silently attach to a replacement hearth.
        BlockPos target=liveBinding()?hearth:hearthIdentity==null?data.claimAt(worldPosition):null;
        if(target==null||!p.getUUID().equals(data.owner(target))||!target.equals(data.claimAt(worldPosition.above())))return null;
        if(!LockRules.controlDistance(worldPosition.getX()-target.getX(),worldPosition.getY()-target.getY(),worldPosition.getZ()-target.getZ(),SecurityConfig.radius())&&!isControl())return null;
        return l.hasChunkAt(target)&&l.getBlockEntity(target) instanceof HearthEntity entity&&!entity.captureInProgress()?target:null;
    }
    boolean canControl(Player p){return controlHearth(p)!=null;}
    boolean isControl(){
        return liveBinding()&&level instanceof ServerLevel l&&HearthData.get(l).isControl(hearth,hearthIdentity,worldPosition);
    }
    boolean toggleControl(ServerPlayer p){
        if(!validNear(p))return false;
        BlockPos target=controlHearth(p);if(target==null)return false;
        HearthData data=HearthData.get(p.serverLevel());UUID identity=data.identity(target);
        boolean linked=!isControl();
        if(!data.setControl(target,identity,worldPosition,linked,SecurityConfig.radius(),SecurityConfig.limit()))return false;
        if(linked&&!liveBinding()){hearth=target.immutable();hearthIdentity=identity;setChanged();}
        return true;
    }
    int cooldown(){
        if(level==null)return 0;
        long remaining=blockedUntil-level.getGameTime();
        return remaining<=0?0:(int)Math.min(30,(remaining+19)/20);
    }
    boolean remembered(Player p){return !damaged()&&remembered.contains(p.getUUID());}
    boolean authenticate(Player p,String candidate){
        if(!validNear(p)||damaged()||!configured||pin==null||level==null||cooldown()>0||!LockPin.valid(candidate))return false;
        if(pin.matches(candidate)){remembered.grant(p.getUUID());failures=0;blockedUntil=0;setChanged();return true;}
        if(blockedUntil!=0&&level.getGameTime()>=blockedUntil){failures=0;blockedUntil=0;}
        failures=LockRules.nextFailures(failures);
        if(failures>=LockRules.MAX_FAILURES)blockedUntil=level.getGameTime()+LockRules.COOLDOWN_TICKS;
        setChanged();return false;
    }
    boolean setPin(ServerPlayer p,String value,int expectedRevision,boolean authenticated){
        if(!validNear(p)||!manager(p)||underRaid()||Raids.busy(this)||publicLoot()||expectedRevision!=revision||(configured&&!canRepair(p)&&(!authenticated||!remembered(p)))||!LockPin.valid(value))return false;
        if(doorBreached())setDamage(p.serverLevel(),false);
        pin=LockPin.create(value);configured=true;custodian=p.getUUID();remembered.resetTo(p.getUUID());revision++;failures=0;blockedUntil=0;
        if(kind()==SecurityBlock.Kind.DOOR&&getBlockState().getValue(SecurityBlock.OPEN))setDoorOpen(p.serverLevel(),false);
        setChanged();return true;
    }
    void openKeypad(ServerPlayer p){
        if(!validNear(p))return;
        if(publicLoot()){
            p.openMenu(new SimpleMenuProvider((id,inv,player)->new SafeMenu(id,inv,this,revision),Component.literal("Повреждённый сейф")));
            return;
        }
        if(doorBreached()&&!canRepair(p)){Hearths.tell(p,"Дверь взломана и открыта.");return;}
        if(!configured&&!manager(p)&&!remembered(p)){Hearths.tell(p,"Замок ещё не настроен владельцем.");return;}
        if(remembered(p)&&!p.isShiftKeyDown()){openUnlocked(p,revision);return;}
        p.openMenu(new SimpleMenuProvider((id,inv,player)->new KeypadMenu(id,inv,this),getBlockState().getBlock().getName()));
    }
    void openUnlocked(ServerPlayer p,int expectedRevision){
        if(!validNear(p)||!remembered(p)||revision!=expectedRevision)return;
        if(kind()==SecurityBlock.Kind.DOOR){
            ServerLevel l=p.serverLevel();
            boolean open=!getBlockState().getValue(SecurityBlock.OPEN);
            setDoorOpen(l,open);
            p.closeContainer();
        }else{
            level.playSound(null,worldPosition,SoundEvents.IRON_TRAPDOOR_OPEN,SoundSource.BLOCKS,0.65F,0.9F);
            p.openMenu(new SimpleMenuProvider((id,inv,player)->new SafeMenu(id,inv,this,expectedRevision),getBlockState().getBlock().getName()));
        }
    }
    private void setDoorOpen(ServerLevel l,boolean open){
        BlockState s=getBlockState(),upper=l.getBlockState(worldPosition.above());
        if(!upper.is(s.getBlock())||upper.getValue(SecurityBlock.HALF)!=DoubleBlockHalf.UPPER)return;
        l.setBlock(worldPosition,s.setValue(SecurityBlock.OPEN,open),3);
        l.setBlock(worldPosition.above(),upper.setValue(SecurityBlock.OPEN,open),3);
        closeAt=open?l.getGameTime()+SecurityConfig.autoClose():0;
        if(open)scheduleClose(l);
        setChanged();
        l.playSound(null,worldPosition,open?SoundEvents.IRON_DOOR_OPEN:SoundEvents.IRON_DOOR_CLOSE,SoundSource.BLOCKS,1,1);
    }
    private void scheduleClose(ServerLevel l){
        long left=closeAt-l.getGameTime();
        l.scheduleTick(worldPosition,getBlockState().getBlock(),(int)Math.clamp(left,1,200));
    }
    void tickSecurity(ServerLevel l){
        if(publicLoot()){if(storage.isEmpty())l.removeBlock(worldPosition,false);return;}
        if(kind()!=SecurityBlock.Kind.DOOR||damaged()||!getBlockState().getValue(SecurityBlock.OPEN))return;
        if(closeAt>l.getGameTime())scheduleClose(l);else setDoorOpen(l,false);
    }
    boolean dismantle(ServerPlayer p,int expectedRevision,boolean authenticated){
        if(!validNear(p)||damaged()||underRaid()||Raids.busy(this)||!manager(p)||revision!=expectedRevision||(configured&&(!authenticated||!remembered(p)))||!storage.isEmpty())return false;
        if(isControl()&&!canControl(p))return false;
        ItemStack item=new ItemStack(getBlockState().getBlock().asItem());
        ServerLevel l=p.serverLevel();
        if(!l.removeBlock(worldPosition,false))return false;
        p.closeContainer();
        if(!p.isCreative()&&!p.getInventory().add(item))p.drop(item,false);
        return true;
    }
    void removedFromWorld(){
        if(level instanceof ServerLevel l&&liveBinding()){
            HearthData data=HearthData.get(l);
            if(kind()==SecurityBlock.Kind.DOOR)data.setControl(hearth,hearthIdentity,worldPosition,false,0,0);
            else data.removeSafe(hearth,hearthIdentity,worldPosition);
        }
        // No contents are dropped by unauthorized/administrative block removal.
        revision++;remembered.clear();storage.clearContent();
    }
    // Private information and items are never present in a block-entity update packet.
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup){return new CompoundTag();}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);
        custodian=tag.hasUUID("custodian")?tag.getUUID("custodian"):null;
        hearth=tag.contains("hearth")?BlockPos.of(tag.getLong("hearth")):null;
        hearthIdentity=tag.hasUUID("hearthIdentity")?tag.getUUID("hearthIdentity"):null;
        configured=tag.getBoolean("configured")||tag.contains("digest");
        pin=LockPin.load(tag.getByteArray("salt"),tag.getByteArray("digest"));
        failures=Math.clamp(tag.getInt("failures"),0,LockRules.MAX_FAILURES);
        blockedUntil=Math.max(0,tag.getLong("blockedUntil"));closeAt=Math.max(0,tag.getLong("closeAt"));
        remembered.clear();ListTag access=tag.getList("rememberedPlayers",Tag.TAG_INT_ARRAY);
        for(int i=0;i<access.size()&&i<RememberedAccess.LIMIT;i++){
            try{remembered.grant(NbtUtils.loadUUID(access.get(i)));}catch(IllegalArgumentException ignored){}
        }
        NonNullList<ItemStack> contents=NonNullList.withSize(slots(),ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag,contents,lookup);
        for(int i=0;i<slots();i++)storage.setItem(i,contents.get(i));
        revision++;
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);
        if(custodian!=null)tag.putUUID("custodian",custodian);
        if(hearth!=null)tag.putLong("hearth",hearth.asLong());
        if(hearthIdentity!=null)tag.putUUID("hearthIdentity",hearthIdentity);
        tag.putBoolean("configured",configured);
        if(pin!=null){tag.putByteArray("salt",pin.salt());tag.putByteArray("digest",pin.digest());}
        tag.putInt("failures",failures);tag.putLong("blockedUntil",blockedUntil);tag.putLong("closeAt",closeAt);
        ListTag access=new ListTag();for(UUID id:remembered.players())access.add(NbtUtils.createUUID(id));
        tag.put("rememberedPlayers",access);
        NonNullList<ItemStack> contents=NonNullList.withSize(slots(),ItemStack.EMPTY);
        for(int i=0;i<slots();i++)contents.set(i,storage.getItem(i));
        ContainerHelper.saveAllItems(tag,contents,lookup);
    }
}


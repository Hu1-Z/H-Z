package dev.hz.undead;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.EventPriority;

/** Sleeping bags are real two-cell game blocks; their owner, HP and remaining spawns persist. */
final class RaidBags extends SavedData{
    private static final Factory<RaidBags> FACTORY=new Factory<>(RaidBags::new,RaidBags::load,null);
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("hzundead");
    static final Supplier<BagBlock> HOME=block("home_sleeping_bag",RaidEquipmentRules.Bag.HOME),RAIDER=block("raider_sleeping_bag",RaidEquipmentRules.Bag.RAIDER);
    static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    static final BooleanProperty FOOT=BooleanProperty.create("foot");
    record Bag(UUID owner,RaidEquipmentRules.Bag type,BlockPos head,Direction facing,int hp,int uses){
        BlockPos foot(){return head.relative(facing);}
        boolean contains(BlockPos p){return head.equals(p)||foot().equals(p);}
        Vec3 center(){return Vec3.atCenterOf(head).add(facing.getStepX()*.5,-.5,facing.getStepZ()*.5);}
    }
    private final Map<BlockPos,Bag> bags=new HashMap<>();
    private final Map<BlockPos,BlockPos> parts=new HashMap<>();
    // After two spawns, placing another bag may not bypass the limit during the same offensive raid.
    private final Set<UUID> exhausted=new HashSet<>();
    private final Set<BlockPos> orphaned=new HashSet<>();
    static RaidBags get(ServerLevel l){return l.getDataStorage().computeIfAbsent(FACTORY,"hzundead_sleeping_bags");}
    private static Supplier<BagBlock> block(String id,RaidEquipmentRules.Bag type){
        return BLOCKS.register(id,()->new BagBlock(type,BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).strength(-1,3600000)
            .noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)));
    }
    static void register(IEventBus bus){
        BLOCKS.register(bus);
        NeoForge.EVENT_BUS.addListener(RaidBags::breakBlock);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,RaidBags::explosion);
        if(net.neoforged.fml.ModList.get().isLoaded("tacz"))Tacz.connect();
    }
    static final class BagBlock extends Block{
        final RaidEquipmentRules.Bag type;
        BagBlock(RaidEquipmentRules.Bag type,Properties properties){
            super(properties);this.type=type;
            registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(FOOT,false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,FOOT);}
        @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext ctx){return box(1,0,1,15,4,15);}
        @Override protected void onRemove(BlockState old,Level level,BlockPos pos,BlockState next,boolean moving){
            if(level instanceof ServerLevel l&&old.getBlock()!=next.getBlock()){
                var data=get(l);Bag bag=data.at(pos);
                if(bag!=null)data.remove(l,bag);
            }
            super.onRemove(old,level,pos,next,moving);
        }
    }
    Bag at(BlockPos p){BlockPos head=parts.get(p);return head==null?null:bags.get(head);}
    private void index(Bag b){
        bags.put(b.head,b);parts.put(b.head,b.head);parts.put(b.foot(),b.head);
    }
    private void remove(ServerLevel l,Bag b){
        bags.remove(b.head);parts.remove(b.head);parts.remove(b.foot());setDirty();
        for(BlockPos pos:List.of(b.head,b.foot())){
            if(!l.hasChunkAt(pos)){orphaned.add(pos);continue;}
            if(l.getBlockState(pos).getBlock() instanceof BagBlock)l.removeBlock(pos,false);
        }
    }
    private static boolean own(ServerLevel l,BlockPos pos,UUID player){
        HearthData data=HearthData.get(l);UUID owner=data.owner(data.claimAt(pos));
        return owner!=null&&(owner.equals(player)||HZTeams.sameTeam(l.getServer(),owner,player));
    }
    private static boolean hostile(ServerLevel l,BlockPos pos,UUID player){
        return HearthData.get(l).claimAt(pos)!=null&&!own(l,pos,player);
    }
    private static boolean placeAllowed(ServerLevel l,Bag bag){
        boolean own=own(l,bag.head,bag.owner)&&own(l,bag.foot(),bag.owner);
        boolean hostile=hostile(l,bag.head,bag.owner)||hostile(l,bag.foot(),bag.owner);
        return bag.type.placementAllowed(own,hostile);
    }
    private boolean intact(ServerLevel l,Bag bag){
        if(!l.hasChunkAt(bag.head)||!l.hasChunkAt(bag.foot()))return false;
        return l.getBlockState(bag.head).getBlock() instanceof BagBlock h&&h.type==bag.type&&
            l.getBlockState(bag.foot()).getBlock() instanceof BagBlock f&&f.type==bag.type&&
            !l.getBlockState(bag.head).getValue(FOOT)&&l.getBlockState(bag.foot()).getValue(FOOT)&&
            l.getBlockState(bag.head).getValue(FACING)==bag.facing&&l.getBlockState(bag.foot()).getValue(FACING)==bag.facing;
    }
    static boolean place(ServerPlayer p,ItemStack stack,RaidEquipmentRules.Bag type,BlockPos pos,Direction face){
        ServerLevel l=p.serverLevel();if(!Hearths.overworld(l)||!p.isAlive()||p.isSpectator())return false;
        RaidBags data=get(l);Bag b=new Bag(p.getUUID(),type,pos.immutable(),face,RaidEquipmentRules.BAG_HP,0);
        if(!placeAllowed(l,b)){
            Hearths.tell(p,type==RaidEquipmentRules.Bag.HOME?"Домашний спальник ставится внутри территории своей базы.":"Рейдерский спальник нельзя размещать на чужой территории.");
            return false;
        }
        if(data.bags.values().stream().anyMatch(x->x.owner.equals(b.owner)&&x.type==type)){
            Hearths.tell(p,"У вас уже установлен спальник этого типа.");return false;
        }
        if(type==RaidEquipmentRules.Bag.RAIDER&&data.exhausted.contains(b.owner)&&HearthData.get(l).attacking(b.owner,l.getGameTime())){
            Hearths.tell(p,"Лимит возрождений в этом рейде исчерпан.");return false;
        }
        BlockState state=(type==RaidEquipmentRules.Bag.HOME?HOME:RAIDER).get().defaultBlockState().setValue(FACING,face);
        for(BlockPos q:List.of(b.head,b.foot())){
            if(!l.hasChunkAt(q)||l.isOutsideBuildHeight(q)||!l.getWorldBorder().isWithinBounds(q)||!l.getBlockState(q).isAir()||
                !l.getBlockState(q.below()).isFaceSturdy(l,q.below(),Direction.UP)||
                !l.isUnobstructed(state,q,CollisionContext.empty())||BuildZones.placement(l,q,state)!=null||data.at(q)!=null){
                Hearths.tell(p,"Нужна свободная площадка 1×2 с прочным полом.");return false;
            }
            BlockPos claim=HearthData.get(l).claimAt(q);
            if(claim!=null&&HearthData.get(l).raidActive(claim,l.getGameTime())){
                Hearths.tell(p,"Нельзя ставить спальник на территории активного рейда.");return false;
            }
        }
        if(!l.setBlock(b.head,state,3))return false;
        if(!l.setBlock(b.foot(),state.setValue(FOOT,true),3)){l.removeBlock(b.head,false);return false;}
        data.index(b);data.setDirty();
        if(!p.isCreative())stack.shrink(1);
        Hearths.tell(p,type==RaidEquipmentRules.Bag.HOME?"Домашний спальник установлен.":"Рейдерский спальник установлен (2 возрождения).");
        return true;
    }
    Bag choice(ServerLevel l,UUID owner,RaidEquipmentRules.Bag type){
        for(Bag b:bags.values())if(b.owner.equals(owner)&&b.type==type&&placeAllowed(l,b)){
            if(type==RaidEquipmentRules.Bag.RAIDER&&(!HearthData.get(l).attacking(owner,l.getGameTime())||b.uses>=RaidEquipmentRules.RAIDER_RESPAWNS||exhausted.contains(owner)))return null;
            // Do not generate chunks to check distant bags. The server verifies the
            // real two-cell block after intentionally loading a chosen spawn.
            return b;
        }
        return null;
    }
    boolean validLoaded(ServerLevel l,Bag b){
        if(!Objects.equals(bags.get(b.head),b)||!placeAllowed(l,b))return false;
        l.getChunkAt(b.head);l.getChunkAt(b.foot());
        if(!intact(l,b)){remove(l,b);return false;}
        return true;
    }
    boolean homeUnderRaid(ServerLevel l,Bag b){
        BlockPos h=HearthData.get(l).claimAt(b.head);
        return h!=null&&HearthData.get(l).raidActive(h,l.getGameTime());
    }
    void use(ServerLevel l,Bag b){
        if(b.type!=RaidEquipmentRules.Bag.RAIDER||!Objects.equals(bags.get(b.head),b))return;
        if(b.uses+1>=RaidEquipmentRules.RAIDER_RESPAWNS){exhausted.add(b.owner);remove(l,b);}
        else {index(new Bag(b.owner,b.type,b.head,b.facing,b.hp,b.uses+1));setDirty();}
    }
    static void tick(ServerLevel l,long now){
        if(now%20!=0)return;
        RaidBags data=get(l);
        if(data.orphaned.removeIf(pos->{if(!l.hasChunkAt(pos))return false;if(data.at(pos)==null&&l.getBlockState(pos).getBlock() instanceof BagBlock)l.removeBlock(pos,false);return true;}))data.setDirty();
        if(data.exhausted.removeIf(id->!HearthData.get(l).attacking(id,now)))data.setDirty();
        for(Bag b:List.copyOf(data.bags.values())){
            if(b.type==RaidEquipmentRules.Bag.RAIDER&&b.uses>0&&!HearthData.get(l).attacking(b.owner,now)){
                data.index(new Bag(b.owner,b.type,b.head,b.facing,b.hp,0));data.setDirty();
            }
            if(!l.hasChunkAt(b.head)||!l.hasChunkAt(b.foot()))continue;
            if(!data.intact(l,b)){data.remove(l,b);continue;}
            if(b.type==RaidEquipmentRules.Bag.HOME&&!placeAllowed(l,b))data.remove(l,b);
        }
    }
    Collection<Bag> visible(){return Collections.unmodifiableCollection(bags.values());}
    static void damage(ServerLevel l,BlockPos pos,int hit){
        RaidBags data=get(l);Bag b=data.at(pos);
        if(b==null||hit<=0)return;
        if(b.hp<=hit)data.remove(l,b);
        else {data.index(new Bag(b.owner,b.type,b.head,b.facing,b.hp-hit,b.uses));data.setDirty();}
    }
    private static void breakBlock(BlockEvent.BreakEvent e){
        if(e.getState().getBlock() instanceof BagBlock&&!e.getPlayer().isCreative())e.setCanceled(true);
    }
    private static void explosion(ExplosionEvent.Detonate e){
        if(!(e.getLevel() instanceof ServerLevel l))return;
        Set<BlockPos> heads=new HashSet<>();
        RaidBags data=get(l);
        for(BlockPos pos:List.copyOf(e.getAffectedBlocks())){
            Bag b=data.at(pos);if(b!=null)heads.add(b.head);
        }
        e.getAffectedBlocks().removeIf(p->l.getBlockState(p).getBlock() instanceof BagBlock);
        if(RaidExplosion.manualStructures()||RaidExplosion.lrFrag(e.getExplosion().getDirectSourceEntity()))return;
        // Resistance keeps normal terrain logic from deleting these blocks. The exposed
        // game object is separately tested for a direct game explosion.
        int multiplier=RaidExplosion.structureMultiplier(e.getExplosion());
        double reach=Math.min(16,e.getExplosion().radius()*1.5*multiplier);
        for(Bag b:List.copyOf(data.bags.values())){
            if(!l.hasChunkAt(b.head)||!l.hasChunkAt(b.foot())||b.center().distanceTo(e.getExplosion().center())>reach)continue;
            var hit=l.clip(new net.minecraft.world.level.ClipContext(e.getExplosion().center(),b.center().add(0,.15,0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,CollisionContext.empty()));
            if(hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS||b.contains(hit.getBlockPos()))heads.add(b.head);
        }
        for(BlockPos head:heads){Bag b=data.at(head);if(b!=null){int hit=FortificationRules.blast(e.getExplosion().radius(),b.center().distanceTo(e.getExplosion().center()),multiplier);if(hit>0&&e.getExplosion().getIndirectSourceEntity() instanceof ServerPlayer p)RaidCharges.registerRaid(l,HearthData.get(l).claimAt(head),p.getUUID());damage(l,head,hit);}}
    }
    private static final class Tacz{
        static void connect(){NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,Tacz::hit);}
        private static void hit(com.tacz.guns.api.event.server.AmmoHitBlockEvent e){
            if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel l)||!(e.getState().getBlock() instanceof BagBlock))return;
            var index=com.tacz.guns.api.TimelessAPI.getCommonGunIndex(e.getAmmo().getGunId());
            if(index.isPresent()&&"mg".equals(index.get().getType())){if(e.getAmmo().getOwner() instanceof ServerPlayer p)RaidCharges.registerRaid(l,HearthData.get(l).claimAt(e.getHitResult().getBlockPos()),p.getUUID());damage(l,e.getHitResult().getBlockPos(),FortificationRules.MACHINE_GUN);}
        }
    }
    static RaidBags load(CompoundTag root,HolderLookup.Provider lookup){
        RaidBags data=new RaidBags();ListTag list=root.getList("bags",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){
            CompoundTag n=list.getCompound(i);int kind=n.getInt("kind");
            if(kind<0||kind>=RaidEquipmentRules.Bag.values().length||!n.hasUUID("owner"))continue;
            int hp=Math.min(RaidEquipmentRules.BAG_HP,n.getInt("hp"));if(hp<=0)continue;
            BlockPos head=BlockPos.of(n.getLong("head"));Direction facing=Direction.from3DDataValue(n.getInt("facing"));
            if(!facing.getAxis().isHorizontal())continue;
            Bag b=new Bag(n.getUUID("owner"),RaidEquipmentRules.Bag.values()[kind],head,facing,hp,Math.max(0,n.getInt("uses")));
            if(data.at(head)==null&&data.at(b.foot())==null)data.index(b);
        }
        for(long pos:root.getLongArray("orphaned"))data.orphaned.add(BlockPos.of(pos));
        ListTag spent=root.getList("exhausted",Tag.TAG_INT_ARRAY);
        for(int i=0;i<spent.size();i++)try{data.exhausted.add(net.minecraft.nbt.NbtUtils.loadUUID(spent.get(i)));}catch(IllegalArgumentException ignored){}
        return data;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        ListTag list=new ListTag();
        for(Bag b:bags.values()){
            CompoundTag n=new CompoundTag();n.putUUID("owner",b.owner);n.putInt("kind",b.type.ordinal());n.putLong("head",b.head.asLong());
            n.putInt("facing",b.facing.get3DDataValue());n.putInt("hp",b.hp);n.putInt("uses",b.uses);list.add(n);
        }
        ListTag spent=new ListTag();for(UUID id:exhausted)spent.add(net.minecraft.nbt.NbtUtils.createUUID(id));
        root.putLongArray("orphaned",orphaned.stream().mapToLong(BlockPos::asLong).toArray());
        root.put("bags",list);root.put("exhausted",spent);return root;
    }
}

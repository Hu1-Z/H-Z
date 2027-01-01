package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Sparse chunk index; only positions and non-full HP, no per-block ticking or block entities. */
final class ProtectionLedger extends SavedData{
    private static final Factory<ProtectionLedger> FACTORY=new Factory<>(ProtectionLedger::new,ProtectionLedger::load,null);
    private final Map<Long,Set<BlockPos>> chunks=new HashMap<>();
    private final Map<BlockPos,Integer> damage=new HashMap<>();
    private final Map<BlockPos,Integer> paid=new HashMap<>(),modern=new HashMap<>();
    static ProtectionLedger get(ServerLevel l){return l.getDataStorage().computeIfAbsent(FACTORY,"hzundead_fortifications");}
    private static long key(int x,int z){return ((long)x<<32)|(z&0xFFFFFFFFL);}
    private static long key(BlockPos p){return key(p.getX()>>4,p.getZ()>>4);}
    void add(BlockPos p){if(chunks.computeIfAbsent(key(p),k->new HashSet<>()).add(p.immutable()))setDirty();}
    void remove(BlockPos p){
        Set<BlockPos> entries=chunks.get(key(p));if(entries!=null&&entries.remove(p)){if(entries.isEmpty())chunks.remove(key(p));setDirty();}
        if(damage.remove(p)!=null)setDirty();
        if(paid.remove(p)!=null)setDirty();
        if(modern.remove(p)!=null)setDirty();
    }
    int health(BlockPos p,int tier){return Math.min(FortificationRules.hp(tier),damage.getOrDefault(p,FortificationRules.hp(tier)));}
    void setHealth(BlockPos p,int tier,int hp){
        add(p);if(hp>=FortificationRules.hp(tier))damage.remove(p);else damage.put(p.immutable(),hp);setDirty();
    }
    int paidMask(BlockPos p,int tier){return FortificationMaterials.paid(paid.getOrDefault(p,-1),tier);}
    int modernMask(BlockPos p,int tier){return FortificationMaterials.modern(modern.getOrDefault(p,0),paidMask(p,tier));}
    void recordPurchase(BlockPos p,int oldTier,int nextTier,boolean charged,boolean hzItems){
        int oldPaid=paidMask(p,oldTier),oldModern=modernMask(p,oldTier);
        int nextPaid=FortificationMaterials.after(oldPaid,oldTier,nextTier,charged);
        int nextModern=FortificationMaterials.after(oldModern,oldTier,nextTier,charged&&hzItems);
        add(p);paid.put(p.immutable(),nextPaid);modern.put(p.immutable(),nextModern);setDirty();
    }
    List<BlockPos> nearby(BlockPos center,int radius){
        List<BlockPos> out=new ArrayList<>();
        for(int x=(center.getX()-radius)>>4;x<=(center.getX()+radius)>>4;x++)
            for(int z=(center.getZ()-radius)>>4;z<=(center.getZ()+radius)>>4;z++){
                Set<BlockPos> set=chunks.get(key(x,z));if(set!=null)for(BlockPos p:set)
                    if(Math.abs(p.getX()-center.getX())<=radius&&Math.abs(p.getZ()-center.getZ())<=radius)out.add(p);
            }
        return out;
    }
    static ProtectionLedger load(CompoundTag root,HolderLookup.Provider lookup){
        ProtectionLedger ledger=new ProtectionLedger();ListTag list=root.getList("blocks",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){CompoundTag n=list.getCompound(i);BlockPos p=BlockPos.of(n.getLong("pos"));ledger.add(p);
            int hp=n.getInt("hp");if(hp>0)ledger.damage.put(p,hp);
            if(n.contains("paid",Tag.TAG_INT)){int mask=n.getInt("paid")&31;ledger.paid.put(p,mask);ledger.modern.put(p,n.getInt("modern")&mask);}}
        ledger.setDirty(false);return ledger;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        ListTag list=new ListTag();for(Set<BlockPos> set:chunks.values())for(BlockPos p:set){
            CompoundTag n=new CompoundTag();n.putLong("pos",p.asLong());if(damage.containsKey(p))n.putInt("hp",damage.get(p));
            if(paid.containsKey(p)){n.putInt("paid",paid.get(p));n.putInt("modern",modern.getOrDefault(p,0));}list.add(n);
        }
        root.put("blocks",list);return root;
    }
}

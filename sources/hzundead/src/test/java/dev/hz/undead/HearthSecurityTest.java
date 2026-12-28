package dev.hz.undead;

import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public final class HearthSecurityTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        UUID old=new UUID(1,1),next=new UUID(1,2);
        BlockPos h=new BlockPos(-17,68,31);
        var legacy=new CompoundTag();var list=new ListTag();var entry=new CompoundTag();
        entry.putLong("pos",h.asLong());entry.putUUID("owner",old);list.add(entry);legacy.putInt("schema",1);legacy.put("hearths",list);
        HearthData data=HearthData.load(legacy,null);
        UUID id=data.identity(h);check(id!=null&&data.owner(h).equals(old),"legacy migration");
        check(h.equals(data.claimAt(h.offset(32,16,-32)))&&data.claimAt(h.offset(33,0,0))==null,"claim radius");
        BlockPos a=h.offset(1,0,0),b=h.offset(0,2,1),c=h.offset(0,0,6),d=h.offset(3,0,0);
        check(data.setControl(h,id,a,true,6,3)&&data.setControl(h,id,b,true,6,3)&&data.setControl(h,id,c,true,6,3),"three controls");
        check(data.setControl(h,id,a,true,6,3),"idempotent");
        check(!data.setControl(h,id,d,true,6,3)&&!data.setControl(h,id,h.offset(6,1,0),true,6,16),"limit and distance");
        check(data.controlDoors(h).equals(Set.of(a,b,c)),"control registry");
        BlockPos safe=h.offset(-4,1,7),big=h.offset(3,0,-12);
        check(data.observeSafe(h,id,safe)&&data.observeSafe(h,id,big)&&data.observeSafe(h,id,safe),"register safe once");
        check(data.safeCount(h)==2&&!data.observeSafe(h,id,h.offset(33,0,0)),"count bounds and idempotence");
        data.touchRaid(h,100);check(data.raidActive(h,100)&&!data.raidActive(h,100+RaidRules.WINDOW),"raid expiry");
        var restored=HearthData.load(data.save(new CompoundTag(),null),null);
        check(restored.raidActive(h,101),"raid persists");
        check(restored.safeCount(h)==2&&restored.controlCount(h)==3,"both counts survive restart");
        check(restored.identity(h).equals(id)&&restored.controlDoors(h).equals(Set.of(a,b,c)),"persist stable ID and controls");
        check(restored.transfer(h,next)&&restored.identity(h).equals(id)&&restored.isControl(h,id,c),"transfer retains identity and linked doors");
        check(!restored.raidActive(h,101),"capture clears raid lockout");
        check(restored.setControl(h,id,b,false,0,0)&&restored.setControl(h,id,d,true,6,3),"unlink and link");
        check(restored.safeCount(h)==2,"capture and control unlink retain safes");
        for(BlockPos control:restored.controlDoors(h))check(restored.setControl(h,id,control,false,0,0),"unlink all");
        check(restored.controlCount(h)==0&&restored.safeCount(h)==2,"last door removal retains safes");
        check(restored.setControl(h,id,c,true,6,3),"relink");
        restored.removeSafe(h,id,safe);check(restored.safeCount(h)==1,"removal");
        restored.remove(h);
        check(restored.claim(h,old)&&!id.equals(restored.identity(h))&&restored.controlDoors(h).isEmpty()&&restored.safeCount(h)==0,"new hearth at same position does not inherit locks");
        check(!restored.observeSafe(h,id,safe),"stale safe not adopted");
        check(!restored.setControl(h,id,a,true,6,3),"stale binding rejected");
        System.out.println("Hearth schema migration, claim lookup, control links, ownership transfer and stale identity rejection passed");
    }
}


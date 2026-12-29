package dev.hz.undead;

import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public final class HearthSecurityTest {
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        UUID old=new UUID(1,1),next=new UUID(1,2),friend=new UUID(1,3);
        BlockPos h=new BlockPos(-17,68,31);
        var legacy=new CompoundTag();var list=new ListTag();var entry=new CompoundTag();
        entry.putLong("pos",h.asLong());entry.putUUID("owner",old);
        entry.putLongArray("controlDoors",new long[]{h.offset(2,0,0).asLong()});
        list.add(entry);legacy.putInt("schema",4);legacy.put("hearths",list);
        HearthData data=HearthData.load(legacy,null);
        UUID id=data.identity(h);check(id!=null&&data.owner(h).equals(old),"legacy migration");
        check(h.equals(data.claimAt(h.offset(32,16,-32)))&&data.claimAt(h.offset(33,0,0))==null,"claim radius");
        BlockPos safe=h.offset(-4,1,7),big=h.offset(3,0,-12);
        check(data.observeSafe(h,id,safe)&&data.observeSafe(h,id,big)&&data.observeSafe(h,id,safe),"register safe once");
        check(data.safeCount(h)==2&&!data.observeSafe(h,id,h.offset(33,0,0)),"count bounds and idempotence");
        check(data.toggleBuilding(h,100)&&data.building(h)&&!data.toggleBuilding(h,101),"building cooldown");
        data.registerRaid(h,200,Set.of(old,next,friend));check(data.raidActive(h,200)&&!data.raidActive(h,200+RaidRules.WINDOW),"raid expiry");
        check(data.participating(next,200)&&data.participating(old,200)&&data.participating(friend,200),"both sides");
        data.lockRespawn(friend,250);
        var saved=data.save(new CompoundTag(),null);
        check(!saved.getList("hearths",10).getCompound(0).contains("controlDoors"),"old control registry removed");
        var restored=HearthData.load(saved,null);
        check(restored.raidActive(h,201)&&restored.building(h)&&restored.buildCooldown(h,201)>0,"raid and building persist");
        check(restored.safeCount(h)==2&&restored.identity(h).equals(id),"safe and identity persist");
        check(restored.participating(friend,201)&&restored.respawnUntil(friend)==2650,"respawn persists");
        check(!restored.toggleBuilding(h,6001),"cannot toggle during raid after cooldown");
        check(restored.transfer(h,next)&&restored.identity(h).equals(id),"ownership transfer retains identity");
        check(!restored.raidActive(h,201)&&!restored.building(h),"capture clears raid and construction mode");
        restored.removeSafe(h,id,safe);check(restored.safeCount(h)==1,"removal");
        restored.remove(h);
        check(restored.claim(h,old)&&!id.equals(restored.identity(h))&&restored.safeCount(h)==0,"new hearth does not inherit locks");
        check(!restored.observeSafe(h,id,safe),"stale safe not adopted");
        System.out.println("Hearth migration, raid parties, bed lock, building cooldown and safe persistence passed");
    }
}

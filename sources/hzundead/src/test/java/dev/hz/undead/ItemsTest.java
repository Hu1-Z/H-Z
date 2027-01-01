package dev.hz.undead;

import java.util.Arrays;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public final class ItemsTest {
    private static void check(boolean value,String what){if(!value)throw new AssertionError(what);}
    private static boolean edit(RegionData data,RegionCommands.Selection sel,RegionNetwork.Action action,String id,int value){
        return RegionEdit.apply(data,sel,action,id,value).success();
    }
    public static void main(String[] args){
        int[][] expected={{0,0,0,0,0,0,0,1,0},{4,1,0,0,0,0,0,0,0},{3,1,1,1,0,0,0,0,1},
            {4,0,2,1,0,1,0,0,2},{3,2,0,0,2,1,1,0,3},{4,2,0,0,2,0,1,1,4},{0,0,0,0,0,0,0,0,1}};
        int[] totals={1,5,7,10,12,14,1};
        for(int i=0;i<expected.length;i++){
            check(Arrays.equals(HordePlan.counts(i),expected[i]),"recipe "+i);
            var members=HordePlan.members(i);
            check(members.size()==totals[i],"total "+i);
            for(int j=0;j<HordePlan.TYPES.size();j++)
                check(java.util.Collections.frequency(members,HordePlan.TYPES.get(j))==expected[i][j],"member "+i+"/"+j);
        }
        check(HordePlan.members(5).getFirst().equals(HordePlan.STALKER),"largest first");
        for(int radius:new int[]{1,7}){
            var offsets=HordePlan.offsets(radius);
            check(offsets.getFirst().equals(new HordePlan.Offset(0,0)),"center");
            check(new HashSet<>(offsets).size()==offsets.size(),"unique offsets");
            int prior=-1;
            for(var p:offsets){int dist=p.x()*p.x()+p.z()*p.z();check(dist>=prior&&dist<=radius*radius,"bounded ordered");prior=dist;}
        }
        var a=new BlockPos(-8,50,-2);var b=new BlockPos(7,70,6);var player=new UUID(1,1);
        RegionCommands.setPoint(player,Level.OVERWORLD,a,true);
        check(RegionCommands.selection(player,Level.NETHER).a()==null,"dimension selection");
        RegionCommands.setPoint(player,Level.OVERWORLD,b,false);
        var sel=RegionCommands.selection(player,Level.OVERWORLD);check(sel.a().equals(a)&&sel.b().equals(b),"tool/command shared points");
        var data=new RegionData();
        var action=RegionNetwork.Action.CREATE;
        check(!edit(data,RegionCommands.selection(player,Level.NETHER),action,"empty",0),"missing points");
        check(!edit(data,sel,action,"INVALID ID",3)&&!edit(data,sel,action,"bad",99),"invalid ID/preset");
        check(edit(data,sel,action,"test",Preset.CITY.ordinal()),"create");
        check(!edit(data,sel,action,"overlap",3)&&!edit(data,sel,action,"test",3),"overlap/duplicate");
        check(edit(data,sel,RegionNetwork.Action.DENSITY,"test",32)&&!edit(data,sel,RegionNetwork.Action.DENSITY,"test",-1)
            &&!edit(data,sel,RegionNetwork.Action.DENSITY,"test",33),"density bounds");
        check(edit(data,sel,RegionNetwork.Action.SIEGE,"test",1)&&data.siegeAt(a)
            &&!edit(data,sel,RegionNetwork.Action.SIEGE,"test",2),"siege actual boolean");
        check(edit(data,sel,RegionNetwork.Action.PRESET,"test",Preset.SAFE.ordinal())&&data.safeAt(a)&&!data.siegeAt(a),"SAFE preset");
        check(!edit(data,sel,RegionNetwork.Action.SIEGE,"test",1)&&!edit(data,sel,RegionNetwork.Action.DENSITY,"test",1),"SAFE protection");
        check(!edit(data,sel,RegionNetwork.Action.DELETE,"unknown",0),"missing region");
        data=RegionData.load(data.save(new CompoundTag(),null),null);
        check(data.safeAt(b)&&edit(data,sel,RegionNetwork.Action.DELETE,"test",0)&&data.at(a)==null,"persistence/delete");
        check(edit(data,sel,RegionNetwork.Action.REFRESH,"",0)&&edit(data,sel,RegionNetwork.Action.POPULATION,"",0),"read-only actions");
        RegionCommands.clear();
        System.out.println("Seven exact egg recipes, bounded placement spiral, shared selections, region GUI operations, SAFE validation and NBT passed");
    }
}

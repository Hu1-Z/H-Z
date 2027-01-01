package dev.hz.undead;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
public final class FortificationTest {
    static void check(boolean yes){if(!yes)throw new AssertionError();}
    public static void main(String[] args){
        for(int tier=0;tier<5;tier++){
            check(!FortificationRules.placeAdjacent(tier,false));
            check(FortificationRules.placeAdjacent(tier,true));
        }
        check(FortificationRules.placeAdjacent(-1,false));
        check(FortificationRules.instantUpgrade(true,false)&&FortificationRules.instantUpgrade(false,true));
        check(!FortificationRules.instantUpgrade(false,false));
        check(FortificationRules.hp(0)==100&&FortificationRules.hp(4)==600);
        check(FortificationRules.CAN_GRENADE==50&&FortificationRules.M67_GRENADE==80&&FortificationRules.RGN_GRENADE==70&&FortificationRules.CHARGE==200);
        check(FortificationRules.LR_LIVING_MULTIPLIER>=2.5f&&FortificationRules.LR_LIVING_MULTIPLIER<=3f);
        check(FortificationRules.lrFragDamage("lrtactical:m67")==80&&FortificationRules.lrFragDamage("lrtactical:rgn")==70&&FortificationRules.lrFragDamage("other:m67")==0);
        check(FortificationRules.lrFragId("lrtactical:m67")&&FortificationRules.lrFragId("lrtactical:rgn"));
        check(!FortificationRules.lrFragId("lrtactical:c4")&&!FortificationRules.lrFragId("lrtactical:smoke_grenade")&&!FortificationRules.lrFragId("other:m67")&&!FortificationRules.lrFragId(null));
        check(FortificationRules.fragMin(0.1)==-1&&FortificationRules.fragMin(0.5)==0&&FortificationRules.fragMin(-0.2)==-1);
        check(FortificationRules.impact(2,true)==20&&FortificationRules.impact(2,false)==2);
        check(FortificationRules.blast(4,0)==100&&FortificationRules.blast(4,6)==0);
        check(FortificationRules.blast(4,0,2)==200);
        check(FortificationRules.blast(4,6,2)==100&&FortificationRules.blast(4,12,2)==0);
        check(FortificationRules.blast(4,4,1)==FortificationRules.blast(4,4));
        BlockPos p=new BlockPos(-17,70,31);
        for(Direction d:new Direction[]{Direction.NORTH,Direction.SOUTH,Direction.EAST,Direction.WEST}){
            var boxes=BuildZones.doorBoxes(p,d);
            check(boxes.size()==4&&boxes.stream().filter(b->b.clear()).count()==2);
            for(var b:boxes){
                int dx=b.max().getX()-b.min().getX()+1,dz=b.max().getZ()-b.min().getZ()+1;
                check(b.max().getY()-b.min().getY()==1&&dx*dz==(b.clear()?1:10));
                check(!BuildZones.contains(b,p));
            }
        }
        check(BuildZones.contains(BuildZones.hearthBox(p),p.offset(-1,1,1))&&!BuildZones.contains(BuildZones.hearthBox(p),p.above(2)));
        var ledger=new ProtectionLedger();ledger.setHealth(p,2,123);ledger.setHealth(p.offset(3,0,1),4,600);
        var loaded=ProtectionLedger.load(ledger.save(new CompoundTag(),null),null);
        check(loaded.health(p,2)==123&&loaded.nearby(p,3).size()==2);
        loaded.remove(p);check(loaded.nearby(p,3).size()==1&&loaded.health(p,2)==300);
        System.out.println("Fortification blast, gun damage, spatial zones and durable HP ledger passed");
    }
}

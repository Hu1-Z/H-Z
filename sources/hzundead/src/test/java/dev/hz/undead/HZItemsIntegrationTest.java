package dev.hz.undead;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import java.util.*;
public final class HZItemsIntegrationTest {
    private static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    public static void main(String[] args){
        var roles=EliteRules.Mutant.values();int[] rates={20,30,40,30,40,50,50};
        for(int i=0;i<roles.length;i++){var r=TrophyRules.mutant(roles[i]);check(r.chance()==rates[i],"chance "+roles[i]);check(r.drops(r.chance()-1)&&!r.drops(r.chance()),"roll boundary");}
        check(TrophyRules.INFECTED.chance()==20&&TrophyRules.STALKER.chance()==50&&TrophyRules.mutant(null)==null,"specials");
        check(Arrays.equals(FortificationMaterials.IDS,new String[]{"construction_planks","construction_stone","brick_pack","concrete_mix","rebar_section"}),"tier IDs");
        var p=new BlockPos(4,64,5);var ledger=new ProtectionLedger();ledger.setHealth(p,1,200);
        check(ledger.paidMask(p,1)==3&&ledger.modernMask(p,1)==0,"legacy inferred");
        ledger.recordPurchase(p,1,2,true,true);
        check(ledger.paidMask(p,2)==7&&ledger.modernMask(p,2)==4,"mixed provenance");
        ledger.recordPurchase(p,2,3,false,true);
        check(ledger.paidMask(p,3)==7&&ledger.modernMask(p,3)==4,"creative not refunded");
        ledger=ProtectionLedger.load(ledger.save(new CompoundTag(),null),null);
        check(ledger.paidMask(p,3)==7&&ledger.modernMask(p,3)==4,"NBT roundtrip");
        ledger.remove(p);ledger.recordPurchase(p,-1,0,false,true);
        check(ledger.paidMask(p,0)==0&&ledger.modernMask(p,0)==0,"free creative placement");
        ledger.recordPurchase(p,0,1,true,true);
        check(ledger.paidMask(p,1)==2&&ledger.modernMask(p,1)==2,"upgrade free base");
        System.out.println("HZItems trophy chances, resource IDs, legacy/modern and creative refund provenance passed");
    }
}

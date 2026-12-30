package dev.hz.undead;

import java.util.ArrayList;
import java.util.List;
import dev.fieldmed.Kit;
import dev.fieldmed.Pockets;
import dev.fieldmed.Stamina;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

/** The native inventory and the three actual worn pocket containers, never GUI mirrors. */
final class BuildMaterials {
    private record Pocket(ItemStack gear,NonNullList<ItemStack> contents){}
    private final ServerPlayer player;
    private final List<Pocket> pockets;
    private BuildMaterials(ServerPlayer p){
        player=p;pockets=Pockets.FP&&Kit.active(p)?FP.pockets(p):List.of();
    }
    private int count(Item item){
        if(item==Items.AIR)return 0;
        int n=0;
        for(int i=0;i<player.getInventory().getContainerSize();i++){
            ItemStack s=player.getInventory().getItem(i);
            if(s.is(item))n+=s.getCount();
        }
        for(Pocket pocket:pockets)for(ItemStack s:pocket.contents)if(s.is(item))n+=s.getCount();
        return n;
    }
    static boolean has(ServerPlayer p,Item item,int amount){return new BuildMaterials(p).count(item)>=amount;}
    static boolean consume(ServerPlayer p,Item item,int amount){
        BuildMaterials m=new BuildMaterials(p);
        if(amount<=0||m.count(item)<amount)return false;
        int left=amount;
        for(int i=0;i<p.getInventory().getContainerSize()&&left>0;i++){
            ItemStack s=p.getInventory().getItem(i);
            if(s.is(item)){int n=Math.min(left,s.getCount());s.shrink(n);left-=n;}
        }
        for(Pocket pocket:m.pockets){
            boolean changed=false;
            for(int i=0;i<pocket.contents.size()&&left>0;i++){
                ItemStack s=pocket.contents.get(i);
                if(!s.is(item))continue;
                int n=Math.min(left,s.getCount());
                ItemStack copy=s.copy();copy.shrink(n);pocket.contents.set(i,copy.isEmpty()?ItemStack.EMPTY:copy);
                left-=n;changed=true;
            }
            if(changed){
                if(pocket.contents.stream().allMatch(ItemStack::isEmpty))pocket.gear.remove(DataComponents.CONTAINER);
                else pocket.gear.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(pocket.contents));
            }
        }
        p.getInventory().setChanged();p.containerMenu.broadcastChanges();Stamina.invalidate(p);
        return left==0;
    }
    static void refund(ServerPlayer p,ItemStack stack){
        if(Kit.active(p))Pockets.collect(p,stack);
        else p.getInventory().add(stack);
        if(!stack.isEmpty())p.drop(stack,false);
        p.getInventory().setChanged();p.containerMenu.broadcastChanges();Stamina.invalidate(p);
    }
    private static final class FP{
        static List<Pocket> pockets(ServerPlayer p){
            List<Pocket> result=new ArrayList<>(3);boolean[] seen=new boolean[3];
            for(ItemStack gear:com.raiiiden.fracturepoint.gear.GearMenus.worn(p)){
                int group=Pockets.group(gear);
                if(group<0||group>=3||seen[group])continue;
                seen[group]=true;result.add(new Pocket(gear,Pockets.contents(gear)));
            }
            return result;
        }
    }
}

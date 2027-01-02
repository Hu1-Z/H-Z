package dev.fieldmed;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.api.item.IGun;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

/** In tactical mode the real nine-slot clothing components, not menu mirrors,
 * are the only extra accessible ammo source. FP's existing TaCZ hooks retain
 * their native inventory-first behavior. */
public final class PocketAmmo {
    private static final int[] GROUPS={2,1}; // vest first, jacket second
    private PocketAmmo(){}
    public static boolean active(Player player){
        return Pockets.FP&&Kit.active(player)&&!player.isCreative()&&!player.isSpectator();
    }
    private static boolean eligible(ItemStack gun){
        return !gun.isEmpty()&&gun.getItem() instanceof IGun g&&!g.useDummyAmmo(gun);
    }
    public static int count(Player player,ItemStack gun){
        if(!active(player)||!eligible(gun))return 0;
        ItemStack[] worn=Pockets.worn(player);
        int count=0;
        for(int group:GROUPS){
            if(worn[group].isEmpty())continue;
            for(ItemStack stack:Pockets.contents(worn[group]).subList(0,Pockets.capacity(worn[group]))){
                if(stack.getItem() instanceof IAmmo ammo&&ammo.isAmmoOfGun(gun,stack))
                    count+=Math.min(stack.getCount(),9999-count);
                else if(stack.getItem() instanceof IAmmoBox box&&box.isAmmoBoxOfGun(gun,stack)){
                    if(box.isAllTypeCreative(stack)||box.isCreative(stack))return 9999;
                    count+=Math.min(Math.max(0,box.getAmmoCount(stack)),9999-count);
                }
                if(count>=9999)return 9999;
            }
        }
        return count;
    }
    public static int extract(Player player,ItemStack gun,int needed){
        if(!(player instanceof ServerPlayer server)||!active(player)||!eligible(gun)||needed<=0)return 0;
        ItemStack[] worn=Pockets.worn(player);
        int taken=0;
        for(int group:GROUPS){
            ItemStack gear=worn[group];
            if(gear.isEmpty()||taken>=needed)continue;
            NonNullList<ItemStack> slots=Pockets.contents(gear);
            boolean changed=false;
            for(int i=0;i<Pockets.capacity(gear)&&taken<needed;i++){
                ItemStack stack=slots.get(i);
                if(stack.getItem() instanceof IAmmo ammo&&ammo.isAmmoOfGun(gun,stack)){
                    int n=Math.min(stack.getCount(),needed-taken);
                    if(n<=0)continue;
                    ItemStack copy=stack.copy();copy.shrink(n);
                    slots.set(i,copy.isEmpty()?ItemStack.EMPTY:copy);
                    taken+=n;changed=true;
                }else if(stack.getItem() instanceof IAmmoBox box&&box.isAmmoBoxOfGun(gun,stack)){
                    if(box.isAllTypeCreative(stack)||box.isCreative(stack)){taken=needed;break;}
                    int available=Math.max(0,box.getAmmoCount(stack)),n=Math.min(available,needed-taken);
                    if(n<=0)continue;
                    ItemStack copy=stack.copy();
                    box.setAmmoCount(copy,available-n);
                    if(available==n)box.setAmmoId(copy,DefaultAssets.EMPTY_AMMO_ID);
                    slots.set(i,copy);taken+=n;changed=true;
                }
            }
            if(changed)Pockets.store(gear,slots);
        }
        if(taken>0){
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
            Stamina.invalidate(server);
        }
        return taken;
    }
}


package dev.fieldmed;

import com.tacz.guns.advancement.GunRefitTrigger;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.network.NetworkHandler;
import com.tacz.guns.network.message.ServerMessageRefreshRefitScreen;
import com.tacz.guns.resource.modifier.AttachmentPropertyManager;
import com.tacz.guns.util.VirtualOemAttachment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Virtual refit indexes are private to the TaCZ refit UI/packet. Never expand vanilla inventory. */
public final class PocketAttachments {
    private PocketAttachments(){}
    private static final int GROUPS=3, SLOTS=9;
    public static boolean virtual(Inventory inv,int index){
        int offset=index-inv.getContainerSize();
        return offset>=0&&offset<GROUPS*SLOTS;
    }
    public static int size(Inventory inv){
        return inv.getContainerSize()+(PocketAmmo.active(inv.player)?GROUPS*SLOTS:0);
    }
    public static ItemStack get(Inventory inv,int index){
        if(!virtual(inv,index))return inv.getItem(index);
        if(!PocketAmmo.active(inv.player))return ItemStack.EMPTY;
        int offset=index-inv.getContainerSize();
        ItemStack gear=Pockets.worn(inv.player)[offset/SLOTS];
        return offset%SLOTS>=Pockets.capacity(gear)?ItemStack.EMPTY:Pockets.contents(gear).get(offset%SLOTS);
    }
    public static void install(ServerPlayer player,int index,int gunIndex,AttachmentType requested){
        Inventory inv=player.getInventory();
        if(!player.isAlive()||!PocketAmmo.active(player)||!virtual(inv,index)||gunIndex!=inv.selected||gunIndex<0||gunIndex>8
            ||player.containerMenu!=player.inventoryMenu)return;
        int offset=index-inv.getContainerSize();
        ItemStack gear=Pockets.worn(player)[offset/SLOTS];
        if(offset%SLOTS>=Pockets.capacity(gear))return;
        var slots=Pockets.contents(gear);
        int slot=offset%SLOTS;
        ItemStack attachment=slots.get(slot);
        IAttachment item=IAttachment.getIAttachmentOrNull(attachment);
        ItemStack gun=inv.getItem(gunIndex);
        IGun gunApi=IGun.getIGunOrNull(gun);
        if(item==null||gunApi==null||gunApi.hasAttachmentLock(gun)||!gunApi.allowAttachment(gun,attachment))return;
        AttachmentType actual=item.getType(attachment);
        if(actual!=requested||actual==AttachmentType.NONE)return;
        ItemStack previous=gunApi.getAttachment(player.registryAccess(),gun,actual).copy();
        if(VirtualOemAttachment.isMarked(previous))previous=ItemStack.EMPTY;
        ItemStack rest=attachment.copy();rest.shrink(1);slots.set(slot,rest);
        // Return the previous real attachment to the same clothing item. If no room
        // exists, refuse the swap without changing the gun or either inventory.
        if(!previous.isEmpty()){
            Pockets.insert(slots.subList(0,Pockets.capacity(gear)),previous);
            if(!previous.isEmpty())return;
        }
        ItemStack before=gun.copy();
        ItemStack install=attachment.copy();install.setCount(1);
        gunApi.installAttachment(player.registryAccess(),gun,install);
        Pockets.store(gear,slots);
        GunRefitTrigger.INSTANCE.trigger(player,before,gun);
        AttachmentPropertyManager.postChangeEvent(player,gun);
        if(actual==AttachmentType.EXTENDED_MAG)gunApi.dropAllAmmo(player,gun);
        inv.setChanged();player.inventoryMenu.broadcastChanges();Stamina.invalidate(player);
        NetworkHandler.sendToClientPlayer(ServerMessageRefreshRefitScreen.INSTANCE,player);
    }
}


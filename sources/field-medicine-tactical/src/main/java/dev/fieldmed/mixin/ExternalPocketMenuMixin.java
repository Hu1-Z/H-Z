package dev.fieldmed.mixin;

import dev.fieldmed.ExternalPocketAccess;
import dev.fieldmed.ExternalPackAccess;
import dev.fieldmed.StoragePack;
import dev.fieldmed.StoragePackLayout;
import dev.fieldmed.ExternalPocketLayout;
import dev.fieldmed.ExternalPockets;
import dev.fieldmed.Pockets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
abstract class ExternalPocketMenuMixin implements ExternalPocketAccess,ExternalPackAccess {
    @Unique private ExternalPockets fieldmed$external;
    @Unique private StoragePack fieldmed$storagePack;
    @Shadow protected abstract Slot addSlot(Slot slot);
    @Override public StoragePack fieldmed$pack(){return fieldmed$storagePack;}
    @Shadow protected abstract DataSlot addDataSlot(DataSlot slot);
    @Override public ExternalPockets fieldmed$pockets(){return fieldmed$external;}

    // Preserve native menu slot count and ordering for crafting and FP scrolling.
    @ModifyVariable(method="addSlot",at=@At("HEAD"),argsOnly=true)
    private Slot fieldmed$replaceMainInventory(Slot original){
        AbstractContainerMenu menu=(AbstractContainerMenu)(Object)this;
        if(!(original.container instanceof Inventory inv)||!ExternalPockets.supports(menu))return original;
        int index=original.getContainerSlot();
        if(index>=0&&index<9){
            ((ExternalSlotPositionMixin)original).fieldmed$setY(ExternalPocketLayout.HOTBAR_Y);
            return original;
        }
        if(!ExternalPocketLayout.isPocketIndex(index))return original;
        if(fieldmed$external==null){
            fieldmed$external=new ExternalPockets(inv);
            addDataSlot(fieldmed$external.data());
        }
        return fieldmed$external.wrap(original);
    }

    /** These four native storage constructors add their hotbar last. Append
     * nine backpack cells without shifting any original slot ID. */
    @Inject(method="addSlot",at=@At("RETURN"))
    private void fieldmed$appendBackpack(Slot slot,CallbackInfoReturnable<Slot> cir){
        AbstractContainerMenu menu=(AbstractContainerMenu)(Object)this;
        if(fieldmed$storagePack!=null||fieldmed$external==null||!ExternalPockets.storageMenu(menu)
            ||!(slot.container instanceof Inventory inv)||slot.getContainerSlot()!=8)return;
        fieldmed$storagePack=new StoragePack(inv.player,this::addSlot,this::addDataSlot);
    }
    @Inject(method="clickMenuButton",at=@At("HEAD"),cancellable=true)
    private void fieldmed$backpackButton(Player player,int id,CallbackInfoReturnable<Boolean> cir){
        if(fieldmed$storagePack==null||!StoragePackLayout.button(id))return;
        AbstractContainerMenu menu=(AbstractContainerMenu)(Object)this;
        boolean valid=player instanceof ServerPlayer&&player.containerMenu==menu&&menu.stillValid(player)
            &&fieldmed$external.validMode()&&menu.getCarried().isEmpty();
        cir.setReturnValue(valid&&fieldmed$storagePack.button(id));
    }

    @Inject(method="broadcastChanges",at=@At("HEAD"),cancellable=true)
    private void fieldmed$refresh(CallbackInfo ci){
        if(fieldmed$external==null)return;
        if(!fieldmed$external.validMode()){
            if(fieldmed$external.owner() instanceof ServerPlayer p&&p.containerMenu==(Object)this)p.closeContainer();
            ci.cancel();return;
        }
        fieldmed$external.refresh();
        if(fieldmed$storagePack!=null)fieldmed$storagePack.refresh();
    }

    @Inject(method="broadcastFullState",at=@At("HEAD"))
    private void fieldmed$refreshFull(CallbackInfo ci){
        if(fieldmed$external!=null)fieldmed$external.refresh();
        if(fieldmed$storagePack!=null)fieldmed$storagePack.refresh();
    }

    @Inject(method="clicked",at=@At("HEAD"),cancellable=true)
    private void fieldmed$validateClick(int id,int button,ClickType type,Player player,CallbackInfo ci){
        if(fieldmed$external==null)return;
        if(!fieldmed$external.validMode()){
            if(player instanceof ServerPlayer p&&p.containerMenu==(Object)this)p.closeContainer();
            ci.cancel();return;
        }
        fieldmed$external.refresh();
        if(fieldmed$storagePack!=null)fieldmed$storagePack.refresh();
        if(id<0)return;
        AbstractContainerMenu menu=(AbstractContainerMenu)(Object)this;
        if(id>=menu.slots.size())return;
        Slot slot=menu.getSlot(id);
        if((slot instanceof ExternalPockets.PocketSlot||slot instanceof StoragePack.PackSlot)&&!slot.isActive()){
            ci.cancel();return;
        }
        if(fieldmed$external.restricted()&&type==ClickType.SWAP&&!Pockets.allows(button,slot.getItem()))ci.cancel();
    }

    // Closing a crafting table must return unconsumed ingredients to the real
    // accessible inventory, rather than silently putting them in hidden reserve.
    @Inject(method="clearContainer",at=@At("HEAD"),cancellable=true)
    private void fieldmed$returnIngredients(Player player,Container container,CallbackInfo ci){
        if(!((Object)this instanceof CraftingMenu)||fieldmed$external==null
            ||!fieldmed$external.restricted()||!(player instanceof ServerPlayer server))return;
        for(int i=0;i<container.getContainerSize();i++){
            ItemStack stack=container.removeItemNoUpdate(i);
            if(stack.isEmpty())continue;
            if(server.isAlive()&&server.connection.isAcceptingMessages())Pockets.collect(server,stack);
            if(!stack.isEmpty())server.drop(stack,false);
        }
        ci.cancel();
    }
}

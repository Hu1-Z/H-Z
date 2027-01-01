package dev.fieldmed.mixin;

import com.tacz.guns.client.gui.components.refit.InventoryAttachmentSlot;
import dev.fieldmed.PocketAttachments;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=InventoryAttachmentSlot.class,remap=false)
abstract class TaczRefitSlotMixin {
    @Shadow @Final private int slotIndex;
    @Shadow @Final private Inventory inventory;
    @Inject(method="getItemStack",at=@At("HEAD"),cancellable=true,require=1)
    private void hzsurvival$pocket(CallbackInfoReturnable<ItemStack> cir){
        if(PocketAttachments.virtual(inventory,slotIndex))cir.setReturnValue(PocketAttachments.get(inventory,slotIndex));
    }
}

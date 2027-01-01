package dev.fieldmed.mixin;

import com.tacz.guns.client.gui.GunRefitScreen;
import dev.fieldmed.PocketAttachments;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=GunRefitScreen.class,remap=false)
abstract class TaczRefitScreenMixin {
    @Redirect(method="addInventoryAttachmentButtons",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/player/Inventory;getContainerSize()I"),require=1)
    private int hzsurvival$size(Inventory inv){return PocketAttachments.size(inv);}
    @Redirect(method="addInventoryAttachmentButtons",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;"),require=1)
    private ItemStack hzsurvival$item(Inventory inv,int index){return PocketAttachments.get(inv,index);}
}

package dev.fieldmed.mixin;
import dev.fieldmed.ExternalPockets;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla autofill uses raw Inventory, which is not the field pocket inventory.
 * Keep recipe book browsing but reject that unsafe automatic move in field mode. */
@Mixin(RecipeBookMenu.class)
abstract class ExternalRecipeBookMixin {
    @Inject(method="handlePlacement",at=@At("HEAD"),cancellable=true)
    private void fieldmed$preventHiddenReserve(boolean all,RecipeHolder<?> recipe,ServerPlayer player,CallbackInfo ci){
        if(!((Object)this instanceof CraftingMenu))return;
        ExternalPockets pockets=ExternalPockets.of((AbstractContainerMenu)(Object)this);
        if(pockets!=null&&pockets.restricted()){
            player.displayClientMessage(Component.literal("Переложите ингредиенты из карманов вручную"),true);
            ci.cancel();
        }
    }
}

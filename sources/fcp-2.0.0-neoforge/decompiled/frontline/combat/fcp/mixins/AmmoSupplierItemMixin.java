package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.item.ammo.AmmoSupplierItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AmmoSupplierItem.class)
public abstract class AmmoSupplierItemMixin {
   @Inject(method = "use", at = @At("HEAD"), cancellable = true)
   private void fcp$noAmmoPoolConversion(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
      cir.setReturnValue(InteractionResultHolder.pass(player.getItemInHand(hand)));
   }
}

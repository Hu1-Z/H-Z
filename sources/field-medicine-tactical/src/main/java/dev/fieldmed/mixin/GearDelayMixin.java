package dev.fieldmed.mixin;
import dev.fieldmed.GearOpenDelay;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo
@Mixin(targets="com.raiiiden.fracturepoint.gear.GearMenus",remap=false)
abstract class GearDelayMixin {
    @Inject(method="open",at=@At("HEAD"),cancellable=true,require=0)
    private static void fieldmed$delay(Player player,ItemStack stack,CallbackInfo ci){
        if(player instanceof ServerPlayer server&&GearOpenDelay.defer(server,stack))ci.cancel();
    }
}

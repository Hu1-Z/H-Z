package dev.hz.undead;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Raid props must receive their item interaction even when the clicked block
 * has its own right-click action (doors, containers, and similar blocks). */
final class RaidInteraction {
    static void right(PlayerInteractEvent.RightClickBlock event){
        if(event.getHand()!=InteractionHand.MAIN_HAND)return;
        var item=event.getItemStack().getItem();
        if(!(item instanceof RaidChargeItem)&&!(item instanceof RaidBagItem))return;
        var result=item.useOn(new UseOnContext(event.getEntity(),event.getHand(),event.getHitVec()));
        event.setCancellationResult(result);
        event.setCanceled(true);
    }
}

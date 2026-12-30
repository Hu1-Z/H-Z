package dev.hz.undead;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
final class RaidChargeItem extends Item {
    final RaidEquipmentRules.Charge type;
    RaidChargeItem(RaidEquipmentRules.Charge type){super(new Item.Properties().stacksTo(type==RaidEquipmentRules.Charge.C4?4:1));this.type=type;}
    @Override public InteractionResult useOn(UseOnContext ctx){
        if(ctx.getHand()!=InteractionHand.MAIN_HAND)return InteractionResult.FAIL;
        if(ctx.getLevel().isClientSide)return InteractionResult.SUCCESS;
        if(ctx.getPlayer() instanceof ServerPlayer p&&RaidCharges.start(p,ctx.getItemInHand(),type,
            new BlockHitResult(ctx.getClickLocation(),ctx.getClickedFace(),ctx.getClickedPos(),ctx.isInside())))return InteractionResult.CONSUME;
        if(ctx.getPlayer() instanceof ServerPlayer p)Hearths.tell(p,"Здесь нельзя установить заряд.");
        return InteractionResult.FAIL;
    }
}

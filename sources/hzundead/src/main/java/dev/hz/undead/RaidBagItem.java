package dev.hz.undead;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
final class RaidBagItem extends Item{
    final RaidEquipmentRules.Bag type;
    RaidBagItem(RaidEquipmentRules.Bag type){super(new Item.Properties().stacksTo(1));this.type=type;}
    @Override public InteractionResult useOn(UseOnContext ctx){
        if(ctx.getHand()!=InteractionHand.MAIN_HAND||ctx.getClickedFace()!=Direction.UP)return InteractionResult.FAIL;
        if(ctx.getLevel().isClientSide)return InteractionResult.SUCCESS;
        if(ctx.getPlayer() instanceof ServerPlayer p){
            if(RaidBags.place(p,ctx.getItemInHand(),type,ctx.getClickedPos().above(),p.getDirection()))return InteractionResult.CONSUME;
            Hearths.tell(p,"Здесь нельзя поставить спальник или у вас уже есть такой спальник.");
        }
        return InteractionResult.FAIL;
    }
}

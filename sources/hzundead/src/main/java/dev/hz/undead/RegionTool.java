package dev.hz.undead;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

final class RegionTool extends Item {
    RegionTool(){super(new Item.Properties().stacksTo(1));}
    static void clickBlock(PlayerInteractEvent.RightClickBlock event){
        if(!event.getItemStack().is(UndeadItems.REGION_TOOL.get()))return;
        InteractionResult result=event.getItemStack().getItem().useOn(new UseOnContext(event.getEntity(),event.getHand(),event.getHitVec()));
        event.setCancellationResult(result);event.setCanceled(true);
    }
    @Override public InteractionResult useOn(UseOnContext context){
        if(context.getLevel().isClientSide)return InteractionResult.SUCCESS;
        if(!(context.getPlayer() instanceof ServerPlayer p)||!p.hasPermissions(2))return InteractionResult.FAIL;
        var pos=context.getClickedPos();boolean first=!p.isShiftKeyDown();
        RegionCommands.setPoint(p.getUUID(),p.level().dimension(),pos,first);
        p.displayClientMessage(Component.translatable("hint.hzundead.region.point",first?1:2,pos.getX(),pos.getZ()),true);
        return InteractionResult.CONSUME;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        if(level.isClientSide)return InteractionResultHolder.success(stack);
        if(!(player instanceof ServerPlayer p)||!p.hasPermissions(2))return InteractionResultHolder.fail(stack);
        RegionNetwork.open(p);
        return InteractionResultHolder.consume(stack);
    }
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag flag){
        for(String key:List.of("admin","pos1","pos2","menu"))lines.add(Component.translatable("tooltip.hzundead.region."+key));
    }
}

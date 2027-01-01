package dev.hz.undead;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

final class BuildTool extends Item {
    private static final Map<UUID,Upgrade> UPGRADES=new HashMap<>();
    private static final Map<UUID,PlaceIntent> PLACE_INTENTS=new HashMap<>();
    private record PlaceIntent(BlockPos pos,Direction face,ServerLevel level,long expires){}
    private record Upgrade(ServerPlayer p,BlockPos pos,BlockState initial,int next,UUID claim,long finish){}
    BuildTool(){super(new Item.Properties().stacksTo(1));}
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag flag){
        lines.add(Component.translatable("item.hzundead.build_tool.place").withStyle(net.minecraft.ChatFormatting.GRAY));
        lines.add(Component.translatable("item.hzundead.build_tool.upgrade").withStyle(net.minecraft.ChatFormatting.GRAY));
        lines.add(Component.translatable("item.hzundead.build_tool.remove").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
    static boolean holding(Player p){return p.getMainHandItem().is(UndeadItems.BUILD_TOOL.get());}
    static void clear(){UPGRADES.clear();PLACE_INTENTS.clear();}
    // Modifier is sent immediately before the normal client interaction. It never grants
    // placement itself; the server's ordinary validated right-click consumes it once.
    static void markPlacement(ServerPlayer p,BlockPos pos,Direction face,boolean ctrl){
        PLACE_INTENTS.remove(p.getUUID());
        if(!ctrl)return;
        if(!p.isAlive()||p.isSpectator()||!holding(p))return;
        if(p.getEyePosition().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos))>100)return;
        PLACE_INTENTS.put(p.getUUID(),new PlaceIntent(pos.immutable(),face,p.serverLevel(),p.serverLevel().getGameTime()+20));
    }
    private static boolean takePlacement(ServerPlayer p,BlockPos pos,Direction face){
        PlaceIntent mark=PLACE_INTENTS.remove(p.getUUID());
        return mark!=null&&mark.level==p.serverLevel()&&mark.expires>=p.serverLevel().getGameTime()&&mark.pos.equals(pos)&&mark.face==face;
    }
    static boolean usesHZItems(){return net.neoforged.fml.ModList.get().isLoaded("hzitems");}
    static Item resource(int tier){return resource(tier,usesHZItems());}
    static Item resource(int tier,boolean modern){
        if(tier<0||tier>=FortificationMaterials.IDS.length)return Items.AIR;
        if(modern)return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("hzitems",FortificationMaterials.IDS[tier]));
        return switch(tier){
            case 0->Items.STICK;case 1->Items.FLINT;case 2->Items.COPPER_INGOT;
            case 3->BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("supplementaries","ash"));
            case 4->Items.IRON_INGOT;default->Items.AIR;
        };
    }
    private static boolean canBuild(ServerLevel l,BlockPos pos,ServerPlayer p){
        if(!p.isAlive()||p.isSpectator()||!l.hasChunkAt(pos)||!l.getWorldBorder().isWithinBounds(pos)||l.isOutsideBuildHeight(pos))return false;
        // Creative bypasses territory, raid and corridor restrictions; collision remains.
        if(p.isCreative())return true;
        if(!Hearths.overworld(l))return false;
        var data=HearthData.get(l);
        BlockPos h=data.claimAt(pos);UUID owner=h==null?null:data.owner(h);
        if(h!=null&&data.raidActive(h,l.getGameTime()))return false;
        return h!=null&&(owner==null||p.getUUID().equals(owner)||HZTeams.sameTeam(l.getServer(),owner,p.getUUID()));
    }
    private static boolean has(ServerPlayer p,Item item){return BuildMaterials.has(p,item,FortificationRules.RESOURCE_COUNT);}
    private static boolean consume(ServerPlayer p,Item item){return BuildMaterials.consume(p,item,FortificationRules.RESOURCE_COUNT);}
    private static void give(ServerPlayer p,Item item){
        if(item!=Items.AIR)BuildMaterials.refund(p,new ItemStack(item,FortificationRules.RESOURCE_COUNT));
    }
    private static boolean install(ServerLevel l,ServerPlayer p,BlockPos pos,int tier){
        boolean charged=!p.isCreative(),modern=usesHZItems();
        Item material=resource(tier,modern);
        if(charged&&!consume(p,material)){
            Hearths.tell(p,material==Items.AIR?"Материал для строительства не зарегистрирован.":"Недостаточно ресурсов для строительства (3 ед. "+material.getDefaultInstance().getHoverName().getString()+").");return false;
        }
        int prior=ProtectionBlocks.tier(l.getBlockState(pos));
        if(!ProtectionBlocks.install(l,pos,tier)){if(charged)give(p,material);return false;}
        ProtectionLedger.get(l).recordPurchase(pos,prior,tier,charged,modern);
        l.playSound(null,pos,l.getBlockState(pos).getSoundType().getPlaceSound(),net.minecraft.sounds.SoundSource.BLOCKS,1,.9f);
        return true;
    }
    @Override public InteractionResult useOn(UseOnContext ctx){
        if(ctx.getLevel().isClientSide)return InteractionResult.SUCCESS;
        if(!(ctx.getPlayer() instanceof ServerPlayer p)||ctx.getHand()!=InteractionHand.MAIN_HAND)return InteractionResult.FAIL;
        return performUse(ctx,p,false);
    }
    private static InteractionResult performUse(UseOnContext ctx,ServerPlayer p,boolean placeAdjacent){
        ServerLevel l=p.serverLevel();BlockPos pos=ctx.getClickedPos();BlockState state=l.getBlockState(pos);
        if(l.getBlockEntity(pos) instanceof HearthEntity h){
            if(h.isOwner(p)){p.openMenu(h);Hearths.tell(p,"Демонтаж — кнопка в меню Очага.");}else Hearths.tell(p,"Только владелец управляет Очагом.");
            return InteractionResult.CONSUME;
        }
        SecurityEntity lock=SecurityBlock.lockAt(l,pos);
        if(lock!=null){lock.openDismantle(p);return InteractionResult.CONSUME;}
        int tier=ProtectionBlocks.tier(state);
        if(FortificationRules.placeAdjacent(tier,placeAdjacent)){
            pos=pos.relative(ctx.getClickedFace());
            if(!canBuild(l,pos,p)){Hearths.tell(p,"Строительство доступно только на своей базе вне рейда.");return InteractionResult.FAIL;}
            if(!l.getBlockState(pos).isAir()||!l.isUnobstructed(ProtectionBlocks.TIERS.get(0).get().defaultBlockState(),pos,CollisionContext.empty()))return InteractionResult.FAIL;
            String reason=p.isCreative()?null:BuildZones.placement(l,pos,ProtectionBlocks.TIERS.get(0).get().defaultBlockState());
            if(reason!=null){Hearths.tell(p,reason);return InteractionResult.FAIL;}
            install(l,p,pos,0);return InteractionResult.CONSUME;
        }
        if(!canBuild(l,pos,p)){Hearths.tell(p,"Нельзя улучшать чужие укрепления или строить во время рейда.");return InteractionResult.FAIL;}
        if(tier>=4){Hearths.tell(p,"Максимальный уровень укрепления. "+ProtectionLedger.get(l).health(pos,tier)+"/"+FortificationRules.hp(tier)+" HP");return InteractionResult.CONSUME;}
        if(!p.isCreative()&&!has(p,resource(tier+1))){
            Item material=resource(tier+1);
            Hearths.tell(p,material==Items.AIR?"Материал для улучшения не зарегистрирован.":"Для улучшения необходимо 3 ед. "+material.getDefaultInstance().getHoverName().getString());return InteractionResult.FAIL;
        }
        String reason=p.isCreative()?null:BuildZones.placement(l,pos,ProtectionBlocks.TIERS.get(tier+1).get().defaultBlockState());
        if(reason!=null){Hearths.tell(p,reason);return InteractionResult.FAIL;}
        HearthData data=HearthData.get(l);BlockPos h=data.claimAt(pos);
        if(FortificationRules.instantUpgrade(p.isCreative(),h!=null&&data.building(h))){install(l,p,pos,tier+1);return InteractionResult.CONSUME;}
        if(UPGRADES.containsKey(p.getUUID())||UPGRADES.values().stream().anyMatch(u->u.pos.equals(ctx.getClickedPos()))){Hearths.tell(p,"Улучшение уже выполняется.");return InteractionResult.CONSUME;}
        UPGRADES.put(p.getUUID(),new Upgrade(p,pos.immutable(),state,tier+1,data.identity(h),l.getGameTime()+FortificationRules.UPGRADE));
        Hearths.tell(p,"Улучшение: 3 сек. Оставайтесь рядом с блоком.");
        return InteractionResult.CONSUME;
    }
    static void right(PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()!=InteractionHand.MAIN_HAND||!holding(e.getEntity()))return;
        InteractionResult result=InteractionResult.SUCCESS;
        if(e.getEntity() instanceof ServerPlayer p){
            result=performUse(new UseOnContext(p,e.getHand(),e.getHitVec()),p,takePlacement(p,e.getPos(),e.getHitVec().getDirection()));
        }else if(e.getLevel().isClientSide()){
            BuildVisualNetwork.clientPlaceIntent.accept(e.getPos(),e.getHitVec().getDirection());
        }
        e.setCancellationResult(result);e.setCanceled(true);
    }
    static void left(PlayerInteractEvent.LeftClickBlock e){
        if(!holding(e.getEntity())||ProtectionBlocks.tier(e.getLevel().getBlockState(e.getPos()))<0)return;
        e.setCanceled(true);
        if(e.getAction()!=PlayerInteractEvent.LeftClickBlock.Action.START||!(e.getEntity() instanceof ServerPlayer p))return;
        ServerLevel l=p.serverLevel();BlockPos pos=e.getPos();int tier=ProtectionBlocks.tier(l.getBlockState(pos));
        if(!canBuild(l,pos,p)){Hearths.tell(p,"Демонтаж доступен только на своей базе вне рейда.");return;}
        BlockPos hearth=HearthData.get(l).claimAt(pos);
        if(!p.isCreative()&&hearth!=null&&pos.getY()==hearth.getY()-1&&BuildZones.contains(BuildZones.hearthBox(hearth),pos.above())){
            Hearths.tell(p,"Нельзя убрать пол под Очагом.");return;
        }
        var ledger=ProtectionLedger.get(l);
        int paid=ledger.paidMask(pos,tier),modern=ledger.modernMask(pos,tier);
        if(!p.isCreative())for(int i=0;i<=tier;i++)if((paid&(1<<i))!=0&&resource(i,(modern&(1<<i))!=0)==Items.AIR){
            Hearths.tell(p,"Не найден исходный ресурс возврата. Проверьте HZItems и Supplementaries.");return;
        }
        if(l.removeBlock(pos,false)&&!p.isCreative())for(int i=0;i<=tier;i++)if((paid&(1<<i))!=0)give(p,resource(i,(modern&(1<<i))!=0));
    }
    static void tick(ServerLevel l,long now){
        if(now%20==0)PLACE_INTENTS.values().removeIf(mark->mark.expires<now);
        for(var it=UPGRADES.values().iterator();it.hasNext();){
            Upgrade u=it.next();ServerPlayer p=u.p;
            var data=HearthData.get(l);BlockPos claim=data.claimAt(u.pos);
            if(p.level()!=l||p.isRemoved()||!holding(p)||!canBuild(l,u.pos,p)||!Objects.equals(u.claim,data.identity(claim))||
                p.distanceToSqr(u.pos.getX()+.5,u.pos.getY()+.5,u.pos.getZ()+.5)>25||l.getBlockState(u.pos)!=u.initial){
                it.remove();Hearths.tell(p,"Улучшение отменено.");continue;
            }
            if(now>=u.finish){it.remove();if(BuildZones.placement(l,u.pos,ProtectionBlocks.TIERS.get(u.next).get().defaultBlockState())==null)install(l,p,u.pos,u.next);}
        }
    }
}

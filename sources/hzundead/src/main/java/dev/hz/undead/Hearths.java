package dev.hz.undead;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class Hearths {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("hzundead");
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("hzundead");
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"hzundead");
    private static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,"hzundead");
    static final Supplier<HearthBlock> BLOCK=BLOCKS.register("hearth",()->new HearthBlock(
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(5.0F,3600000F).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK).noOcclusion().lightLevel(s->s.getValue(HearthBlock.LIT)?13:0)));
    static final Supplier<BlockItem> ITEM=ITEMS.register("hearth",()->new BlockItem(BLOCK.get(),new Item.Properties()){
        @Override public InteractionResult place(BlockPlaceContext context){
            if(context.getLevel() instanceof ServerLevel l){
                if(!(context.getPlayer() instanceof ServerPlayer player))return InteractionResult.FAIL;
                if(!l.dimension().equals(Level.OVERWORLD)){
                    tell(player,"Очаг можно установить только в обычном мире.");return InteractionResult.FAIL;
                }
                String error=placementError(l,context.getClickedPos(),player.getUUID());
                if(error!=null){tell(player,error);return InteractionResult.FAIL;}
            }
            return super.place(context);
        }
    });
    static final Supplier<BlockEntityType<HearthEntity>> ENTITY=ENTITIES.register("hearth",()->BlockEntityType.Builder.of(HearthEntity::new,BLOCK.get()).build(null));
    static final Supplier<MenuType<HearthMenu>> MENU=MENUS.register("hearth",()->new MenuType<>(HearthMenu::new,FeatureFlags.VANILLA_SET));
    private static final Map<UUID,HearthEntity> CAPTURES=new HashMap<>();
    private Hearths(){}
    static void register(IEventBus bus){
        BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);MENUS.register(bus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Hearths::breakBlock);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Hearths::explosion);
        bus.addListener((BuildCreativeModeTabContentsEvent e)->{if(e.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS))e.accept(ITEM.get());});
    }
    private static void breakBlock(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e){
        if(!e.getState().is(BLOCK.get())||!(e.getLevel() instanceof ServerLevel l)||!overworld(l))return;
        if(e.getPlayer().isCreative()&&e.getPlayer().hasPermissions(2))return;
        HearthData data=HearthData.get(l);UUID owner=data.owner(e.getPos());
        if(owner!=null&&(!owner.equals(e.getPlayer().getUUID())||data.raidActive(e.getPos(),l.getGameTime()))){
            e.setCanceled(true);
            if(e.getPlayer() instanceof ServerPlayer p)tell(p,"Зарегистрированный Очаг можно захватить, но не ломать во время рейда.");
        }
    }
    private static void explosion(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate e){
        if(e.getLevel() instanceof ServerLevel l&&overworld(l))
            e.getAffectedBlocks().removeIf(pos->l.getBlockState(pos).is(BLOCK.get())&&HearthData.get(l).owner(pos)!=null);
    }
    static boolean overworld(ServerLevel l){return l.dimension().equals(Level.OVERWORLD);}
    public static boolean activeAt(ServerLevel l,BlockPos pos){
        return overworld(l) && HearthData.get(l).activeAt(l,pos);
    }
    static String placementError(ServerLevel l,BlockPos pos,UUID owner){
        for(RegionData.Region r:RegionData.get(l).all()){
            if((r.preset()==Preset.MILITARY||r.preset()==Preset.OUTBREAK)&&RaidRules.overlaps(pos.getX(),pos.getZ(),HearthMath.HORIZONTAL,r.minX(),r.minZ(),r.maxX(),r.maxZ()))
                return "Территория Очага не должна пересекать военную зону или Outbreak.";
        }
        return HearthData.get(l).placementError(pos,owner);
    }
    public static boolean blockLoot(ServerLevel l,BlockPos pos){
        if(!overworld(l))return false;
        HearthData data=HearthData.get(l);
        if(data.claimAt(pos)!=null)return true;
        if(l.hasChunkAt(pos)){
            var state=l.getBlockState(pos);
            if(state.getBlock() instanceof net.minecraft.world.level.block.ChestBlock&&
                state.getValue(net.minecraft.world.level.block.ChestBlock.TYPE)!=net.minecraft.world.level.block.state.properties.ChestType.SINGLE)
                return data.claimAt(pos.relative(net.minecraft.world.level.block.ChestBlock.getConnectedDirection(state)))!=null;
        }
        return false;
    }
    static boolean isCapturing(UUID id){return CAPTURES.containsKey(id);}
    static void tell(ServerPlayer p,String text){p.displayClientMessage(Component.literal(text),true);}
    static boolean begin(UUID id,HearthEntity entity){return CAPTURES.putIfAbsent(id,entity)==null;}
    static void end(UUID id,HearthEntity entity){CAPTURES.remove(id,entity);}
    static void cancel(ServerPlayer player,String why){
        HearthEntity entity=CAPTURES.get(player.getUUID());if(entity!=null)entity.cancelCapture(why);
    }
    static void damage(LivingDamageEvent.Post e){
        if(e.getNewDamage()>0 && e.getEntity() instanceof ServerPlayer player){cancel(player,"Захват прерван: получен урон.");Raids.cancel(player,"Взлом прерван: получен урон.");}
    }
    static void clear(){CAPTURES.clear();}
}


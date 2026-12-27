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
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(5.0F,6.0F).noOcclusion().lightLevel(s->s.getValue(HearthBlock.LIT)?13:0)));
    static final Supplier<BlockItem> ITEM=ITEMS.register("hearth",()->new BlockItem(BLOCK.get(),new Item.Properties()){
        @Override public InteractionResult place(BlockPlaceContext context){
            if(context.getLevel() instanceof ServerLevel l){
                if(!(context.getPlayer() instanceof ServerPlayer player))return InteractionResult.FAIL;
                if(!l.dimension().equals(Level.OVERWORLD)){
                    tell(player,"Очаг можно установить только в обычном мире.");return InteractionResult.FAIL;
                }
                String error=HearthData.get(l).placementError(context.getClickedPos(),player.getUUID());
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
        bus.addListener((BuildCreativeModeTabContentsEvent e)->{if(e.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS))e.accept(ITEM.get());});
    }
    static boolean overworld(ServerLevel l){return l.dimension().equals(Level.OVERWORLD);}
    public static boolean activeAt(ServerLevel l,BlockPos pos){
        return overworld(l) && HearthData.get(l).activeAt(l,pos);
    }
    static void tell(ServerPlayer p,String text){p.displayClientMessage(Component.literal(text),true);}
    static boolean begin(UUID id,HearthEntity entity){return CAPTURES.putIfAbsent(id,entity)==null;}
    static void end(UUID id,HearthEntity entity){CAPTURES.remove(id,entity);}
    static void cancel(ServerPlayer player,String why){
        HearthEntity entity=CAPTURES.get(player.getUUID());if(entity!=null)entity.cancelCapture(why);
    }
    static void damage(LivingDamageEvent.Post e){
        if(e.getNewDamage()>0 && e.getEntity() instanceof ServerPlayer player)cancel(player,"Захват прерван: получен урон.");
    }
    static void clear(){CAPTURES.clear();}
}

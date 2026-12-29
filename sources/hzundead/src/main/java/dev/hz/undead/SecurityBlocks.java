package dev.hz.undead;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

final class SecurityBlocks {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("hzundead");
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("hzundead");
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES=DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"hzundead");
    private static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,"hzundead");
    static final Supplier<SecurityBlock> SMALL=block("small_safe",SecurityBlock.Kind.SMALL);
    static final Supplier<SecurityBlock> LARGE=block("large_safe",SecurityBlock.Kind.LARGE);
    static final Supplier<SecurityBlock> DOOR=block("steel_door",SecurityBlock.Kind.DOOR);
    static final Supplier<BlockItem> SMALL_ITEM=item("small_safe",SMALL),LARGE_ITEM=item("large_safe",LARGE),DOOR_ITEM=item("steel_door",DOOR);
    static final Supplier<BlockEntityType<SecurityEntity>> ENTITY=ENTITIES.register("security_lock",()->BlockEntityType.Builder.of(SecurityEntity::new,SMALL.get(),LARGE.get(),DOOR.get()).build(null));
    static final Supplier<MenuType<KeypadMenu>> KEYPAD=MENUS.register("keypad",()->new MenuType<>(KeypadMenu::new,FeatureFlags.VANILLA_SET));
    static final Supplier<MenuType<SafeMenu>> SMALL_MENU=MENUS.register("small_safe",()->new MenuType<>((id,inv)->new SafeMenu(id,inv,9),FeatureFlags.VANILLA_SET));
    static final Supplier<MenuType<SafeMenu>> LARGE_MENU=MENUS.register("large_safe",()->new MenuType<>((id,inv)->new SafeMenu(id,inv,27),FeatureFlags.VANILLA_SET));
    private static Supplier<SecurityBlock> block(String name,SecurityBlock.Kind kind){
        return BLOCKS.register(name,()->new SecurityBlock(kind,BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .strength(-1,3600000).noOcclusion().pushReaction(PushReaction.BLOCK).noLootTable()));
    }
    private static Supplier<BlockItem> item(String name,Supplier<SecurityBlock> block){
        return ITEMS.register(name,()->new BlockItem(block.get(),new Item.Properties().stacksTo(1)){
            @Override public InteractionResult place(BlockPlaceContext c){
                if(c.getLevel() instanceof ServerLevel l){
                    if(!(c.getPlayer() instanceof ServerPlayer p))return InteractionResult.FAIL;
                    String error=block.get().placementError(l,c.getClickedPos(),p,c.getHorizontalDirection().getOpposite());
                    if(error!=null){Hearths.tell(p,error);return InteractionResult.FAIL;}
                }
                return super.place(c);
            }
        });
    }
    static void register(IEventBus bus){
        BLOCKS.register(bus);ITEMS.register(bus);ENTITIES.register(bus);MENUS.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e)->{
            if(e.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)){
                e.accept(SMALL_ITEM.get());e.accept(LARGE_ITEM.get());e.accept(DOOR_ITEM.get());
            }
        });
        NeoForge.EVENT_BUS.addListener(SecurityBlocks::breakBlock);
        NeoForge.EVENT_BUS.addListener(SecurityBlocks::explosion);
    }
    private static void breakBlock(BlockEvent.BreakEvent e){
        if(e.getState().getBlock() instanceof SecurityBlock&&!e.getPlayer().isCreative()){
            e.setCanceled(true);
            if(e.getPlayer() instanceof ServerPlayer p)Hearths.tell(p,"Для демонтажа используйте меню замка.");
        }
    }
    private static void explosion(ExplosionEvent.Detonate e){
        e.getAffectedBlocks().removeIf(pos->e.getLevel().getBlockState(pos).getBlock() instanceof SecurityBlock);
    }
}

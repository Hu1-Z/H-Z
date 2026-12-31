package dev.fieldmed;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public final class StoveBlock extends AbstractFurnaceBlock {
   private static final MapCodec<StoveBlock> CODEC = simpleCodec(StoveBlock::new);
   private static final VoxelShape SHAPE = Shapes.or(
      box(2.0, 4.0, 2.0, 14.0, 13.0, 14.0),
      new VoxelShape[]{
         box(6.0, 13.0, 6.0, 10.0, 16.0, 10.0),
         box(2.0, 0.0, 2.0, 3.5, 4.0, 3.5),
         box(12.5, 0.0, 2.0, 14.0, 4.0, 3.5),
         box(2.0, 0.0, 12.5, 3.5, 4.0, 14.0),
         box(12.5, 0.0, 12.5, 14.0, 4.0, 14.0)
      }
   );
   private static final Blocks BLOCKS = DeferredRegister.createBlocks("fieldmed");
   private static final Items ITEMS = DeferredRegister.createItems("fieldmed");
   private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "fieldmed");
   private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "fieldmed");
   private static final DeferredBlock<StoveBlock> BLOCK = BLOCKS.register(
      "stove",
      () -> new StoveBlock(
            Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.IRON_BLOCK)
               .strength(3.5F)
               .noOcclusion()
               .lightLevel(var0 -> var0.getValue(LIT) ? 13 : 0)
         )
   );
   private static final DeferredItem<BlockItem> ITEM = ITEMS.registerSimpleBlockItem(BLOCK);
   static final Supplier<BlockEntityType<StoveEntity>> ENTITY = ENTITIES.register(
      "stove", () -> Builder.of(StoveEntity::new, new Block[]{(Block)BLOCK.get()}).build(null)
   );
   public static final Supplier<MenuType<StoveMenu>> MENU = MENUS.register("stove", () -> new MenuType(StoveMenu::new, FeatureFlags.VANILLA_SET));

   static void register(IEventBus var0) {
      BLOCKS.register(var0);
      ITEMS.register(var0);
      ENTITIES.register(var0);
      MENUS.register(var0);
      var0.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent var0x) -> {
         if (var0x.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            var0x.accept(ITEM);
         }
      });
   }

   private StoveBlock(Properties var1) {
      super(var1);
   }

   public MapCodec<StoveBlock> codec() {
      return CODEC;
   }

   protected VoxelShape getShape(BlockState var1, BlockGetter var2, BlockPos var3, CollisionContext var4) {
      return SHAPE;
   }

   public BlockEntity newBlockEntity(BlockPos var1, BlockState var2) {
      return new StoveEntity(var1, var2);
   }

   protected void openContainer(Level var1, BlockPos var2, Player var3) {
      BlockEntity var5;
      if ((var5 = var1.getBlockEntity(var2)) instanceof StoveEntity) {
         StoveEntity var4 = (StoveEntity)var5;
         var3.openMenu(var4);
      }
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level var1, BlockState var2, BlockEntityType<T> var3) {
      return var1.isClientSide ? null : createTickerHelper(var3, ENTITY.get(), StoveEntity::tick);
   }

   protected void onRemove(BlockState var1, Level var2, BlockPos var3, BlockState var4, boolean var5) {
      if (!var4.is(this)) {
         BlockEntity var7;
         if (!var2.isClientSide && (var7 = var2.getBlockEntity(var3)) instanceof StoveEntity) {
            StoveEntity var6 = (StoveEntity)var7;
            Containers.dropContents(var2, var3, var6);
            var2.updateNeighbourForOutputSignal(var3, this);
         }

         var2.removeBlockEntity(var3);
      }
   }

   public void animateTick(BlockState var1, Level var2, BlockPos var3, RandomSource var4) {
      if ((Boolean)var1.getValue(LIT)) {
         if (var4.nextInt(8) == 0) {
            var2.playLocalSound(var3, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.6F, 1.0F, false);
         }

         var2.addParticle(ParticleTypes.SMOKE, (double)var3.getX() + 0.5, (double)var3.getY() + 1.02, (double)var3.getZ() + 0.5, 0.0, 0.055, 0.0);
      }
   }
}

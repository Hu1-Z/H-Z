package net.luckystudio.cozyhome.block.custom.lamps;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.enums.VerticalLinearConnectionBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class OminousLampBlock extends AbstractLampBlock {
   public static final MapCodec<OminousLampBlock> CODEC = simpleCodec(OminousLampBlock::new);
   public static final VoxelShape TOP_PIECE = Block.box(3.0, 2.0, 3.0, 13.0, 8.0, 13.0);
   public static final VoxelShape BOTTOM_PIECE = Block.box(5.0, 0.0, 5.0, 11.0, 2.0, 11.0);
   public static final VoxelShape SINGLE_SHAPE = Shapes.or(TOP_PIECE, BOTTOM_PIECE);
   public static final VoxelShape TOP_SHAPE = Shapes.or(TOP_PIECE, Block.box(6.0, 0.0, 6.0, 10.0, 4.0, 10.0));
   public static final VoxelShape MIDDLE_SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);
   public static final VoxelShape BOTTOM_SHAPE = Shapes.or(BOTTOM_PIECE, Block.box(6.0, 2.0, 6.0, 10.0, 16.0, 10.0));

   public OminousLampBlock(Properties settings) {
      super(settings);
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((VerticalLinearConnectionBlock)state.getValue(CONNECTION)) {
         case HEAD -> TOP_SHAPE;
         case MIDDLE -> MIDDLE_SHAPE;
         case TAIL -> BOTTOM_SHAPE;
         default -> SINGLE_SHAPE;
      };
   }

   @Override
   public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
      if (world.getBlockEntity(pos) instanceof LampBlockEntity lampBlockEntity) {
         int color = DyedItemColor.getOrDefault(itemStack, -5231066);
         DataComponentMap components = DataComponentMap.builder().set(DataComponents.DYED_COLOR, new DyedItemColor(color, false)).build();
         lampBlockEntity.setComponents(components);
         lampBlockEntity.setChanged();
         world.sendBlockUpdated(pos, state, state, 0);
      }

      super.setPlacedBy(world, pos, state, placer, itemStack);
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      super.animateTick(state, world, pos, random);
      if ((state.getValue(CONNECTION) == VerticalLinearConnectionBlock.HEAD || state.getValue(CONNECTION) == VerticalLinearConnectionBlock.SINGLE)
         && (Boolean)state.getValue(LIT)) {
         double x = pos.getX() + 0.5;
         double y = pos.getY() + 0.55;
         double z = pos.getZ() + 0.5;
         world.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
         world.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0, 0.0, 0.0);
      }
   }
}

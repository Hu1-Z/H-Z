package com.railwayteam.railways.content.palettes.trapdoors;

import com.railwayteam.railways.content.palettes.doors.HingedDoorBlock;
import com.railwayteam.railways.registry.CRBlockSetTypes;
import com.railwayteam.railways.util.EntityUtils;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class PalettesTrapDoorBlock extends TrapDoorBlock implements IWrenchable {
   public static final BooleanProperty WINDOWED = HingedDoorBlock.WINDOWED;

   public PalettesTrapDoorBlock(Properties properties) {
      super(CRBlockSetTypes.LOCOMETAL, properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WINDOWED, false));
   }

   public InteractionResult onWrenched(BlockState state, UseOnContext context) {
      Level world = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState newState = (BlockState)state.cycle(WINDOWED);
      world.setBlock(pos, newState, 3);
      return InteractionResult.SUCCESS;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      return EntityUtils.isHolding(player, AllItems.WRENCH::isIn) ? InteractionResult.PASS : super.useWithoutItem(state, level, pos, player, hit);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder.add(new Property[]{WINDOWED}));
   }
}

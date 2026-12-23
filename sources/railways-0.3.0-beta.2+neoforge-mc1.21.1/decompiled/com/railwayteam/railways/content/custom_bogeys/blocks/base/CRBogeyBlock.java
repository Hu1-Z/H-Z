package com.railwayteam.railways.content.custom_bogeys.blocks.base;

import com.railwayteam.railways.content.custom_bogeys.blocks.base.be.CRBogeyBlockEntity;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class CRBogeyBlock extends AbstractBogeyBlock<CRBogeyBlockEntity> implements IBE<CRBogeyBlockEntity>, ProperWaterloggedBlock, SpecialBlockItemRequirement {
   private final BogeyStyle defaultStyle;

   protected CRBogeyBlock(Properties props, BogeyStyle defaultStyle, BogeySize size) {
      super(props, size);
      this.defaultStyle = defaultStyle;
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false));
   }

   public TrackType getTrackType(BogeyStyle style) {
      return TrackType.STANDARD;
   }

   public double getWheelPointSpacing() {
      return 2.0;
   }

   public double getWheelRadius() {
      return 0.40625;
   }

   public Vec3 getConnectorAnchorOffset() {
      return new Vec3(0.0, 0.21875, 1.0);
   }

   public BogeyStyle getDefaultStyle() {
      return this.defaultStyle;
   }

   @NotNull
   public ItemStack getCloneItemStack(@NotNull LevelReader level, @NotNull BlockPos pos, @NotNull BlockState state) {
      return AllBlocks.RAILWAY_CASING.asStack();
   }

   public Class<CRBogeyBlockEntity> getBlockEntityClass() {
      return CRBogeyBlockEntity.class;
   }

   public BlockEntityType<? extends CRBogeyBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends CRBogeyBlockEntity>)CRBlockEntities.BOGEY.get();
   }
}

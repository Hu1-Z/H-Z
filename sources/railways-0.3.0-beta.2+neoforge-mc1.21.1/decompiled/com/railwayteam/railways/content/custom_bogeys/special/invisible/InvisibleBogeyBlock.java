package com.railwayteam.railways.content.custom_bogeys.special.invisible;

import com.google.common.collect.ImmutableSet;
import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.railwayteam.railways.registry.CRShapes;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.TravellingPoint;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class InvisibleBogeyBlock
   extends AbstractBogeyBlock<InvisibleBogeyBlockEntity>
   implements IBE<InvisibleBogeyBlockEntity>,
   ProperWaterloggedBlock,
   SpecialBlockItemRequirement {
   public InvisibleBogeyBlock(Properties props) {
      super(props, BogeySizes.SMALL);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false));
   }

   public TrackType getTrackType(BogeyStyle style) {
      return CRTrackMaterials.CRTrackType.STANDARD;
   }

   public boolean isOnIncompatibleTrack(Carriage carriage, boolean leading) {
      TravellingPoint point = leading ? carriage.getLeadingPoint() : carriage.getTrailingPoint();
      CarriageBogey bogey = leading ? carriage.leadingBogey() : carriage.trailingBogey();
      return point.edge == null
         ? false
         : point.edge.getTrackMaterial().trackType != this.getTrackType(bogey.getStyle())
            && point.edge.getTrackMaterial().trackType != CRTrackMaterials.CRTrackType.WIDE_GAUGE
            && point.edge.getTrackMaterial().trackType != CRTrackMaterials.CRTrackType.NARROW_GAUGE
            && point.edge.getTrackMaterial().trackType != CRTrackMaterials.CRTrackType.MONORAIL;
   }

   public Set<TrackType> getValidPathfindingTypes(BogeyStyle style) {
      return ImmutableSet.of(
         this.getTrackType(style), CRTrackMaterials.CRTrackType.WIDE_GAUGE, CRTrackMaterials.CRTrackType.NARROW_GAUGE, CRTrackMaterials.CRTrackType.MONORAIL
      );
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
      return CRBogeyStyles.INVISIBLE;
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return AllBlocks.RAILWAY_CASING.asStack();
   }

   public Class<InvisibleBogeyBlockEntity> getBlockEntityClass() {
      return InvisibleBogeyBlockEntity.class;
   }

   public BlockEntityType<? extends InvisibleBogeyBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends InvisibleBogeyBlockEntity>)CRBlockEntities.INVISIBLE_BOGEY.get();
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return CRShapes.INVISIBLE_BOGEY;
   }
}

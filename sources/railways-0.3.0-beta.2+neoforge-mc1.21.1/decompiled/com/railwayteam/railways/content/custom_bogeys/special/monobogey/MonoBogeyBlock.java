package com.railwayteam.railways.content.custom_bogeys.special.monobogey;

import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class MonoBogeyBlock extends AbstractMonoBogeyBlock<MonoBogeyBlockEntity> {
   public MonoBogeyBlock(Properties pProperties) {
      super(pProperties);
   }

   public BogeyStyle getDefaultStyle() {
      return CRBogeyStyles.MONOBOGEY;
   }

   public Class<MonoBogeyBlockEntity> getBlockEntityClass() {
      return MonoBogeyBlockEntity.class;
   }

   public BlockEntityType<? extends MonoBogeyBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends MonoBogeyBlockEntity>)CRBlockEntities.MONO_BOGEY.get();
   }
}

package com.railwayteam.railways.content.custom_bogeys.blocks.base.be;

import com.railwayteam.railways.content.custom_bogeys.blocks.base.CRBogeyBlock;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlockEntity;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import java.util.List;
import net.createmod.catnip.lang.Lang;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CRBogeyBlockEntity extends AbstractBogeyBlockEntity implements IHaveGoggleInformation {
   public CRBogeyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public BogeyStyle getDefaultStyle() {
      return this.getBlockState().getBlock() instanceof CRBogeyBlock bogeyBlock ? bogeyBlock.getDefaultStyle() : CRBogeyStyles.SINGLEAXLE;
   }

   public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
      Lang.builder("railways").add(Component.empty().append(this.getStyle().displayName).withStyle(ChatFormatting.GOLD)).forGoggles(tooltip);
      return true;
   }
}

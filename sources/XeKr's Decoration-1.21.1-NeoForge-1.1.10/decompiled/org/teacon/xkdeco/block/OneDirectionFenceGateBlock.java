package org.teacon.xkdeco.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.teacon.xkdeco.util.CommonProxy;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public class OneDirectionFenceGateBlock extends FenceGateBlock {
   public static final MapCodec<OneDirectionFenceGateBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(WoodType.CODEC.optionalFieldOf("wood_type", WoodType.OAK).forGetter($ -> WoodType.OAK), propertiesCodec())
         .apply(instance, OneDirectionFenceGateBlock::new)
   );

   public OneDirectionFenceGateBlock(WoodType pType, Properties pProperties) {
      super(pType, pProperties);
   }

   public MapCodec<FenceGateBlock> codec() {
      return CODEC;
   }

   protected InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHit) {
      pLevel.setBlock(pPos, (BlockState)pState.cycle(OPEN), 10);
      boolean flag = (Boolean)pState.getValue(OPEN);
      SoundEvent sound = CommonProxy.getFenceGateSound(this, flag);
      pLevel.playSound(pPlayer, pPos, sound, SoundSource.BLOCKS, 1.0F, pLevel.getRandom().nextFloat() * 0.1F + 0.9F);
      pLevel.gameEvent(pPlayer, flag ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pPos);
      return InteractionResult.sidedSuccess(pLevel.isClientSide);
   }
}

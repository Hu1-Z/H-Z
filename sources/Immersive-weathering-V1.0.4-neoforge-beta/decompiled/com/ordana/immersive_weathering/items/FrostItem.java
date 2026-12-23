package com.ordana.immersive_weathering.items;

import com.ordana.immersive_weathering.blocks.frosted.Frosty;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.client.util.ParticleUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class FrostItem extends BlockItem {
   public FrostItem(Block block, Properties properties) {
      super(block, properties);
   }

   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState state = level.getBlockState(pos);
      Optional<Block> frosty = Frosty.getFrosty(state.getBlock());
      if (frosty.isPresent()) {
         Player player = context.getPlayer();
         level.playSound(player, pos, SoundEvents.POWDER_SNOW_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
         if (level.isClientSide()) {
            ParticleUtil.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.SNOWFLAKE, UniformInt.of(3, 5), -0.05F, 0.05F, false);
         }

         if (player instanceof ServerPlayer) {
            if (!player.getAbilities().instabuild) {
               context.getItemInHand().shrink(1);
            }

            level.setBlockAndUpdate(pos, frosty.get().withPropertiesOf(state));
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.useOn(context);
      }
   }
}

package fr.madu59.fwa.anims;

import fr.madu59.fwa.FancyWorldAnimationsClient;
import fr.madu59.fwa.config.SettingsManager;
import fr.madu59.fwa.utils.SwingingBlockHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class ChainAnimation extends AbstractChainAnimation {
   public ChainAnimation(BlockPos position, double startTick, boolean oldIsOpen, boolean newIsOpen, BlockState oldState, BlockState newState) {
      super(position, startTick, oldIsOpen, newIsOpen, oldState, newState);
   }

   @Override
   public boolean isEnabled(BlockState state) {
      return SettingsManager.LANTERN_STATE.getValue() || SettingsManager.CHAIN_STATE.getValue();
   }

   @Override
   public boolean hasInfiniteAnimation() {
      return SettingsManager.LANTERN_STATE.getValue() || SettingsManager.CHAIN_STATE.getValue();
   }

   @Override
   protected void updateChainCount() {
      ClientLevel level = Minecraft.getInstance().level;
      if (this.isLast == null && !level.getBlockState(this.position).isAir()) {
         this.isLast = SwingingBlockHelper.isLast(this.position);
         if (SettingsManager.CHAIN_GROUNDED.getValue() && this.isLast && !level.getBlockState(this.position.below()).isAir()) {
            FancyWorldAnimationsClient.onBlockUpdate(this.position, this.defaultState, this.defaultState);
         }
      }

      this.chainCount = SwingingBlockHelper.getChainCount(this.position);
   }

   @Override
   public void tick(double nowTick) {
      super.tick(nowTick);
      if (this.isLast == null) {
         this.update();
      } else if (this.isLast) {
         if (this.needUpdate) {
            this.update();
         }
      }
   }
}

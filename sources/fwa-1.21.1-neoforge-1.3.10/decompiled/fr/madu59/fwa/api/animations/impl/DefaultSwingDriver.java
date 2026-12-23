package fr.madu59.fwa.api.animations.impl;

import fr.madu59.fwa.api.animations.HangingSwing;
import fr.madu59.fwa.api.animations.SwingDriver;
import fr.madu59.fwa.config.SettingsManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class DefaultSwingDriver implements SwingDriver {
   float effects = 0.0F;
   double lastNowTick = 0.0;

   @Override
   public boolean getSwing(BlockPos position, BlockState state, double nowTick, HangingSwing swing) {
      float speed = 0.1F * SettingsManager.SWINGING_SPEED.getValue();
      if (nowTick != this.lastNowTick) {
         this.updateWeatherEffect();
         this.lastNowTick = nowTick;
      }

      float posOffset = position.getX() * 0.6F + position.getZ() * 0.6F;
      float uniqueTime = ((float)nowTick + this.effects) * speed + posOffset;
      float intensity = SettingsManager.SWINGING_INTENSITY.getValue();
      swing.tiltX = (float)Math.sin(uniqueTime) * 8.0F * intensity;
      swing.tiltZ = (float)Math.cos(uniqueTime * 0.8F) * 6.0F * intensity;
      swing.spin = (float)Math.sin(uniqueTime * 1.5F) * 4.0F * intensity;
      return true;
   }

   private void updateWeatherEffect() {
      Level level = Minecraft.getInstance().level;
      if (level != null && SettingsManager.SWINGING_WEATHER_STATE.getValue()) {
         float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
         float frameTime = Minecraft.getInstance().getTimer().getRealtimeDeltaTicks();
         this.effects = this.effects + level.getRainLevel(partialTick) * frameTime;
         this.effects = this.effects + level.getThunderLevel(partialTick) * frameTime;
      }
   }
}

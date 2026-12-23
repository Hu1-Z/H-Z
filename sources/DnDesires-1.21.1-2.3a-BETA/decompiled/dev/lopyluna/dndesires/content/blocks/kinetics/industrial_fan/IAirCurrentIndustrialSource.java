package dev.lopyluna.dndesires.content.blocks.kinetics.industrial_fan;

import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import dev.lopyluna.dndesires.content.configs.server.DKinetics;
import dev.lopyluna.dndesires.register.DesiresConfigs;
import net.minecraft.util.Mth;

public interface IAirCurrentIndustrialSource extends IAirCurrentSource {
   default float getMaxDistance() {
      float speed = Math.abs(this.getSpeed());
      DKinetics config = DesiresConfigs.server().kinetics;
      float distanceFactor = Math.min(speed / ((Integer)config.fanRotationArgmax.get()).intValue(), 1.0F);
      float pushDistance = Mth.lerp(distanceFactor, 3.0F, ((Integer)config.fanPushDistance.get()).intValue());
      float pullDistance = Mth.lerp(distanceFactor, 3.0F, ((Integer)config.fanPullDistance.get()).intValue());
      return this.getSpeed() > 0.0F ? pushDistance : pullDistance;
   }
}

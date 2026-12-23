package snownee.snow.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import snownee.snow.SnowCommonConfig;
import snownee.snow.WorldTickHandler;
import snownee.snow.util.CommonProxy;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
   @WrapMethod(method = "tickPrecipitation")
   private void srm_tickPrecipitation(BlockPos pos, Operation<Void> original) {
      ServerLevel level = (ServerLevel)this;
      if (SnowCommonConfig.forceVanillaIceSnowLogic || !CommonProxy.weatherTick(level, () -> WorldTickHandler.tick(level, pos))) {
         original.call(new Object[]{pos});
      }
   }
}

package net.mcreator.createstuffadditions.procedures;

import javax.annotation.Nullable;
import net.mcreator.createstuffadditions.configuration.CreateSaConfigConfiguration;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;

@EventBusSubscriber
public class CreateSaConfigSyncProcedure {
   @SubscribeEvent
   public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      execute(event, event.getEntity().level());
   }

   public static void execute(LevelAccessor world) {
      execute(null, world);
   }

   private static void execute(@Nullable Event event, LevelAccessor world) {
      CreateSaModVariables.MapVariables.get(world).brassJetpackMaxHeight = (Double)CreateSaConfigConfiguration.BRASSJETPACKMAXHEIGHT.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).andesiteJetpackMaxHeight = (Double)CreateSaConfigConfiguration.ANDESITEJETPACKMAXHEIGHT.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).copperJetpackMaxHeight = (Double)CreateSaConfigConfiguration.COPPERJETPACKMAXHEIGHT.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).netheriteJetpackMaxHeight = (Double)CreateSaConfigConfiguration.NETHERITEJETPACKMAXHEIGHT.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).enableAboveCloudEnchant = (Boolean)CreateSaConfigConfiguration.ENABLEABOVECLOUDENCHANT.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).brassJetpackSpeed = (Double)CreateSaConfigConfiguration.BRASSJETPACKSPEED.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).andesiteJetpackSpeed = (Double)CreateSaConfigConfiguration.ANDESITEJETPACKSPEED.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).copperJetpackSpeed = (Double)CreateSaConfigConfiguration.COPPERJETPACKSPEED.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).netheriteJetpackSpeed = (Double)CreateSaConfigConfiguration.NETHERITEJETPACKSPEED.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).grapplinWhiskSpeed = (Double)CreateSaConfigConfiguration.GRAPPLINWHISKSPEED.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).gadgetCapacity = (Double)CreateSaConfigConfiguration.GADGETCAPACITY.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).smallTankCapacity = (Double)CreateSaConfigConfiguration.SMALLTANKCAPACITY.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).mediumTankCapacity = (Double)CreateSaConfigConfiguration.MEDIUMTANKCAPACITY.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).largeTankCapacity = (Double)CreateSaConfigConfiguration.LARGETANKCAPACITY.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).enableDiggingEnchant = (Boolean)CreateSaConfigConfiguration.ENABLEDIGGINGENCHANT.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).enableImpactEnchant = (Boolean)CreateSaConfigConfiguration.ENABLEIMPACTENCHANT.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).enableGravityGunEnchant = (Boolean)CreateSaConfigConfiguration.ENABLEGRAVITYGUNENCHANT.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).enableHellfireEnchant = (Boolean)CreateSaConfigConfiguration.ENABLEHELLFIREENCHANT.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).enableChunkEaterEnchant = (Boolean)CreateSaConfigConfiguration.ENABLECHUNKEATERENCHANT.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).enableDrillDroneModule = (Boolean)CreateSaConfigConfiguration.ENABLEDRILLDRONEMODULE.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).enableFanDroneModule = (Boolean)CreateSaConfigConfiguration.ENABLEFANDRONEMODULE.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).enableMagnetDroneModule = (Boolean)CreateSaConfigConfiguration.ENABLEMAGNETDRONEMODULE.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).enableVaultDroneModule = (Boolean)CreateSaConfigConfiguration.ENABLEVAULTDRONEMODULE.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
      CreateSaModVariables.MapVariables.get(world).MagnetModuleBlockLimitation = (Boolean)CreateSaConfigConfiguration.MAGNETMODULEBLOCKLIMITATION.get();
      CreateSaModVariables.MapVariables.get(world).syncData(world);
   }
}

package com.tacz.guns.client.event;

import com.tacz.guns.GunMod;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.entity.sync.core.DataHolder;
import com.tacz.guns.entity.sync.core.SyncedEntityData;
import com.tacz.guns.util.DelayedTask;
import java.util.HashMap;
import java.util.function.BooleanSupplier;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.Clone;
import net.neoforged.neoforge.client.event.ClientTickEvent.Pre;

@EventBusSubscriber(value = Dist.CLIENT, modid = "tacz")
public class RefreshClonePlayerDataEvent {
   @SubscribeEvent
   public static void onClientPlayerClone(Clone event) {
      LocalPlayer oldPlayer = event.getOldPlayer();
      LocalPlayer newPlayer = event.getNewPlayer();
      DataHolder oldHolder = SyncedEntityData.instance().getDataHolder(oldPlayer);
      DataHolder newHolder = SyncedEntityData.instance().getDataHolder(newPlayer);
      if (oldHolder != null && newHolder != null) {
         newHolder.dataMap = new HashMap<>(oldHolder.dataMap);
      }

      IClientPlayerGunOperator.fromLocalPlayer(newPlayer).getDataHolder().clientBaseTimestamp = IClientPlayerGunOperator.fromLocalPlayer(oldPlayer)
         .getDataHolder()
         .clientBaseTimestamp;
      DelayedTask.add(() -> IGunOperator.fromLivingEntity(newPlayer).initialData(), 10);
   }

   @SubscribeEvent
   public static void onClientTick(Pre event) {
      try {
         DelayedTask.SUPPLIERS.removeIf(BooleanSupplier::getAsBoolean);
      } catch (Exception e) {
         DelayedTask.SUPPLIERS.clear();
         GunMod.LOGGER.catching(e);
      }
   }
}

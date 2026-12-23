package net.mcreator.createstuffadditions.init;

import net.mcreator.createstuffadditions.network.DecreaseReachMessage;
import net.mcreator.createstuffadditions.network.FlyingMessage;
import net.mcreator.createstuffadditions.network.IncreaseReachMessage;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(bus = Bus.MOD, value = Dist.CLIENT)
public class CreateSaModKeyMappings {
   public static final KeyMapping FLYING = new KeyMapping("key.create_sa.flying", 32, "key.categories.movement") {
      private boolean isDownOld = false;

      public void setDown(boolean isDown) {
         super.setDown(isDown);
         if (this.isDownOld != isDown && isDown) {
            PacketDistributor.sendToServer(new FlyingMessage(0, 0), new CustomPacketPayload[0]);
            FlyingMessage.pressAction(Minecraft.getInstance().player, 0, 0);
            CreateSaModKeyMappings.FLYING_LASTPRESS = System.currentTimeMillis();
         } else if (this.isDownOld != isDown && !isDown) {
            int dt = (int)(System.currentTimeMillis() - CreateSaModKeyMappings.FLYING_LASTPRESS);
            PacketDistributor.sendToServer(new FlyingMessage(1, dt), new CustomPacketPayload[0]);
            FlyingMessage.pressAction(Minecraft.getInstance().player, 1, dt);
         }

         this.isDownOld = isDown;
      }
   };
   public static final KeyMapping INCREASE_REACH = new KeyMapping("key.create_sa.increase_reach", 265, "key.categories.gameplay") {
      private boolean isDownOld = false;

      public void setDown(boolean isDown) {
         super.setDown(isDown);
         if (this.isDownOld != isDown && isDown) {
            PacketDistributor.sendToServer(new IncreaseReachMessage(0, 0), new CustomPacketPayload[0]);
            IncreaseReachMessage.pressAction(Minecraft.getInstance().player, 0, 0);
         }

         this.isDownOld = isDown;
      }
   };
   public static final KeyMapping DECREASE_REACH = new KeyMapping("key.create_sa.decrease_reach", 264, "key.categories.gameplay") {
      private boolean isDownOld = false;

      public void setDown(boolean isDown) {
         super.setDown(isDown);
         if (this.isDownOld != isDown && isDown) {
            PacketDistributor.sendToServer(new DecreaseReachMessage(0, 0), new CustomPacketPayload[0]);
            DecreaseReachMessage.pressAction(Minecraft.getInstance().player, 0, 0);
         }

         this.isDownOld = isDown;
      }
   };
   private static long FLYING_LASTPRESS = 0L;

   @SubscribeEvent
   public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
      event.register(FLYING);
      event.register(INCREASE_REACH);
      event.register(DECREASE_REACH);
   }

   @EventBusSubscriber(Dist.CLIENT)
   public static class KeyEventListener {
      @SubscribeEvent
      public static void onClientTick(Post event) {
         if (Minecraft.getInstance().screen == null) {
            CreateSaModKeyMappings.FLYING.consumeClick();
            CreateSaModKeyMappings.INCREASE_REACH.consumeClick();
            CreateSaModKeyMappings.DECREASE_REACH.consumeClick();
         }
      }
   }
}

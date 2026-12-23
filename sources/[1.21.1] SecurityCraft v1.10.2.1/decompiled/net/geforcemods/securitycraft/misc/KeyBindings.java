package net.geforcemods.securitycraft.misc;

import java.util.function.Consumer;
import net.geforcemods.securitycraft.entity.camera.CameraController;
import net.geforcemods.securitycraft.entity.camera.SecurityCamera;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = "securitycraft", value = Dist.CLIENT)
public class KeyBindings {
   public static KeyMapping cameraZoomIn;
   public static KeyMapping cameraZoomOut;
   public static KeyBindings.TickingKeyMapping<SecurityCamera> cameraEmitRedstone;
   public static KeyBindings.TickingKeyMapping<SecurityCamera> cameraActivateNightVision;
   public static KeyBindings.TickingKeyMapping<SecurityCamera> setDefaultViewingDirection;

   private KeyBindings() {
   }

   @SubscribeEvent
   public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
      cameraZoomIn = register(event, "cameraZoomIn", 61);
      cameraZoomOut = register(event, "cameraZoomOut", 45);
      cameraEmitRedstone = registerTicking(event, "cameraEmitRedstone", 82, CameraController::toggleRedstone);
      cameraActivateNightVision = registerTicking(event, "cameraActivateNightVision", 78, CameraController::toggleNightVision);
      setDefaultViewingDirection = registerTicking(event, "setDefaultViewingDirection", 85, CameraController::setDefaultViewingDirection);
   }

   private static KeyMapping register(RegisterKeyMappingsEvent event, String name, int defaultKey) {
      KeyMapping keyMapping = new KeyBindings.SCKeyMapping(name, defaultKey);
      event.register(keyMapping);
      return keyMapping;
   }

   private static <T> KeyBindings.TickingKeyMapping<T> registerTicking(RegisterKeyMappingsEvent event, String name, int defaultKey, Consumer<T> action) {
      KeyBindings.TickingKeyMapping<T> keyMapping = new KeyBindings.TickingKeyMapping<>(name, defaultKey, action);
      event.register(keyMapping);
      return keyMapping;
   }

   public static class SCKeyMapping extends KeyMapping {
      public SCKeyMapping(String name, int defaultKey) {
         super("key.securitycraft." + name, defaultKey, "key.categories.securitycraft");
      }
   }

   public static class TickingKeyMapping<T> extends KeyBindings.SCKeyMapping {
      private static final int MAX_COOLDOWN = 30;
      private int cooldown = 30;
      private Consumer<T> action;

      public TickingKeyMapping(String name, int defaultKey, Consumer<T> action) {
         super(name, defaultKey);
         this.action = action;
      }

      public void tick(T t) {
         this.cooldown--;
         if (this.consumeClick() && this.cooldown <= 0) {
            this.action.accept(t);
            this.cooldown = 30;
         }
      }
   }
}

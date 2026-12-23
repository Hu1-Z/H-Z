package com.mrcrayfish.framework.event;

import com.mrcrayfish.framework.api.event.IFrameworkEvent;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.InteractionHand;

public interface IInputEvent extends IFrameworkEvent {
   @FunctionalInterface
   interface Click extends IInputEvent {
      boolean handle(boolean var1, boolean var2, boolean var3, InteractionHand var4);
   }

   @FunctionalInterface
   interface Key extends IInputEvent {
      void handle(int var1, int var2, int var3, int var4);
   }

   @FunctionalInterface
   interface RegisterKeyMapping extends IInputEvent {
      void handle(Consumer<KeyMapping> var1);
   }
}

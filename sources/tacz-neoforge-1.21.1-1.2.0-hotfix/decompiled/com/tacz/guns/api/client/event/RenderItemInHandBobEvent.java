package com.tacz.guns.api.client.event;

import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class RenderItemInHandBobEvent extends Event implements ICancellableEvent {
   public static class BobHurt extends RenderItemInHandBobEvent {
   }

   public static class BobView extends RenderItemInHandBobEvent {
   }
}

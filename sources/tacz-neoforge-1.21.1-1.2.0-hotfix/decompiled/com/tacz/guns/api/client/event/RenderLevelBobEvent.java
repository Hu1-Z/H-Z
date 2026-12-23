package com.tacz.guns.api.client.event;

import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class RenderLevelBobEvent extends Event implements ICancellableEvent {
   public static class BobHurt extends RenderLevelBobEvent {
   }

   public static class BobView extends RenderLevelBobEvent {
   }
}

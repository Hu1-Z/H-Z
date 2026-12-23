package noppes.npcs.api.event;

import net.neoforged.bus.api.Event;
import noppes.npcs.api.NpcAPI;

public class CustomNPCsEvent extends Event {
   public final NpcAPI API = NpcAPI.Instance();
}

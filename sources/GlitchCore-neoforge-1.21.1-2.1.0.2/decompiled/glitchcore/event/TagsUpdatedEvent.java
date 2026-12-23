package glitchcore.event;

import net.minecraft.core.RegistryAccess;

public class TagsUpdatedEvent extends Event {
   private final RegistryAccess registryAccess;
   private final TagsUpdatedEvent.UpdateCause updateCause;

   public TagsUpdatedEvent(RegistryAccess registryAccess, TagsUpdatedEvent.UpdateCause cause) {
      this.registryAccess = registryAccess;
      this.updateCause = cause;
   }

   public RegistryAccess getRegistryAccess() {
      return this.registryAccess;
   }

   public TagsUpdatedEvent.UpdateCause getUpdateCause() {
      return this.updateCause;
   }

   public enum UpdateCause {
      SERVER_DATA_LOAD,
      CLIENT_PACKET_RECEIVED;
   }
}

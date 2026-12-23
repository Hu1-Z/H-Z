package starlight_lnk.tacz_x_guns_lights_addon.api.light;

import java.util.UUID;

public final class LightHandle {
   private final UUID id;
   private final LightHandle.IHandleOwner owner;

   public LightHandle(UUID id, LightHandle.IHandleOwner owner) {
      this.id = id;
      this.owner = owner;
   }

   public UUID getId() {
      return this.id;
   }

   public boolean isAlive() {
      return this.owner.isAlive(this.id);
   }

   public void remove() {
      this.owner.remove(this.id);
   }

   @Override
   public String toString() {
      return "LightHandle{" + this.id + ", alive=" + this.isAlive() + "}";
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return o instanceof LightHandle that ? this.id.equals(that.id) : false;
      }
   }

   @Override
   public int hashCode() {
      return this.id.hashCode();
   }

   public interface IHandleOwner {
      boolean isAlive(UUID var1);

      void remove(UUID var1);
   }
}

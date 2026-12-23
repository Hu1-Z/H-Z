package fi.dy.masa.litematica.schematic;

import javax.annotation.Nonnull;

public record SchematicSchema(int litematicVersion, int minecraftDataVersion) {
   @Nonnull
   @Override
   public String toString() {
      return "V" + this.litematicVersion() + " / DataVersion " + this.minecraftDataVersion();
   }
}

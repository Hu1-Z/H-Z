package fi.dy.masa.malilib.util.data;

import fi.dy.masa.malilib.gui.GuiBase;
import java.util.function.Supplier;
import javax.annotation.Nullable;

public class ModInfo {
   public static final ModInfo NO_MOD = new ModInfo("-", "-");
   protected final String modId;
   protected final String modName;
   @Nullable
   protected final Supplier<GuiBase> configScreenSupplier;

   public ModInfo(String modId, String modName) {
      this.modId = modId;
      this.modName = modName;
      this.configScreenSupplier = null;
   }

   public ModInfo(String modId, String modName, @Nullable Supplier<GuiBase> configScreenSupplier) {
      this.modId = modId;
      this.modName = modName;
      this.configScreenSupplier = configScreenSupplier;
   }

   public String getModId() {
      return this.modId;
   }

   public String getModName() {
      return this.modName;
   }

   @Nullable
   public Supplier<GuiBase> getConfigScreenSupplier() {
      return this.configScreenSupplier;
   }

   @Override
   public String toString() {
      return "ModInfo{modId='" + this.modId + "', modName='" + this.modName + "'}";
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         ModInfo modInfo = (ModInfo)o;
         return !this.modId.equals(modInfo.modId) ? false : this.modName.equals(modInfo.modName);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int result = this.modId.hashCode();
      return 31 * result + this.modName.hashCode();
   }
}

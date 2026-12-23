package com.railwayteam.railways.registry.neoforge;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.registry.CRExtraRegistration;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.data.CreateRegistrate;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.invoke.MethodHandles.Lookup;
import net.minecraft.core.registries.Registries;

public class CRExtraRegistrationImpl {
   private static final CreateRegistrate REGISTRATE;

   public static void platformSpecificRegistration() {
      if (REGISTRATE != null) {
         REGISTRATE.addRegisterCallback("copycat", Registries.BLOCK_ENTITY_TYPE, CRExtraRegistration::addVentAsCopycat);
         REGISTRATE.addRegisterCallback("track_signal", Registries.BLOCK, CRExtraRegistration::addSignalSource);
      }
   }

   static {
      CreateRegistrate localRegistrate = null;

      try {
         Lookup lookup = MethodHandles.lookup();
         Lookup privateLookup = MethodHandles.privateLookupIn(Create.class, lookup);
         VarHandle handle = privateLookup.findStaticVarHandle(Create.class, "REGISTRATE", CreateRegistrate.class);
         localRegistrate = (CreateRegistrate)handle.get();
      } catch (Exception e) {
         Railways.LOGGER.error("Failed to get Create's Registrate Instance, This should not happen!!", e);
      }

      REGISTRATE = localRegistrate;
   }
}

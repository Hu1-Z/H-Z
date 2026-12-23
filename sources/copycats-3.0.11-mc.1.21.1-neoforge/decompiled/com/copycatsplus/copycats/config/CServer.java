package com.copycatsplus.copycats.config;

import net.createmod.catnip.config.ConfigBase;
import org.jetbrains.annotations.NotNull;

public class CServer extends ConfigBase {
   public final CStress stress = (CStress)this.nested(0, CStress::new, new String[]{CServer.Comments.stress});

   @NotNull
   public String getName() {
      return "server";
   }

   private static class Comments {
      static String stress = "Fine tune the kinetic stats of individual components";
   }
}

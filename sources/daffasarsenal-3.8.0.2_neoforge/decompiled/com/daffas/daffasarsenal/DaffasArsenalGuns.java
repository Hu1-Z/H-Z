package com.daffas.daffasarsenal;

import com.tacz.guns.api.resource.ResourceManager;
import net.neoforged.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("daffasarsenal")
public final class DaffasArsenalGuns {
   public static final String MOD_ID = "daffasarsenal";
   public static final String DEFAULT_GUN_PACK_NAME = "daffas_arsenal_guns";
   private static final String DEFAULT_GUN_PACK_PATH = "/addon/daffas";
   public static final Logger LOGGER = LogManager.getLogger("daffasarsenal");

   public DaffasArsenalGuns() {
      registerDefaultGunPack();
   }

   private static void registerDefaultGunPack() {
      ResourceManager.registerExportResource(DaffasArsenalGuns.class, "/addon/daffas");
      LOGGER.info("Registered default gun pack '{}' from '{}'", "daffas_arsenal_guns", "/addon/daffas");
   }
}

package ru.liko.warbornrenewed;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class Constants {
   public static final String MODID = "warbornrenewed";
   public static final Logger LOGGER = LogUtils.getLogger();

   public static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("warbornrenewed", path);
   }
}

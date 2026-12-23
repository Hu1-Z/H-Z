package snownee.snow;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import snownee.kiwi.util.KUtil;

public class SnowRealMagic {
   public static final String ID = "snowrealmagic";
   public static final Logger LOGGER = LogUtils.getLogger();

   public static ResourceLocation id(String path) {
      return KUtil.RL(path, "snowrealmagic");
   }
}

package com.yuushya;

import com.yuushya.neoforge.YuushyaExpectPlatformImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.nio.file.Path;

public class YuushyaExpectPlatform {
   @ExpectPlatform
   @Transformed
   public static Path getConfigDirectory() {
      return YuushyaExpectPlatformImpl.getConfigDirectory();
   }
}

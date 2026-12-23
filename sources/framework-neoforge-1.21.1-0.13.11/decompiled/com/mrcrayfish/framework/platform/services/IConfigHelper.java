package com.mrcrayfish.framework.platform.services;

import com.mrcrayfish.framework.api.config.FrameworkConfig;
import java.nio.file.Path;
import java.util.List;
import org.apache.commons.lang3.tuple.Pair;

public interface IConfigHelper {
   List<Pair<FrameworkConfig, Object>> getAllFrameworkConfigs();

   Path getConfigPath();

   Path getGamePath();

   String getDefaultConfigPath();
}

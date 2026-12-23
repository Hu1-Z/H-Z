package com.typesafe.config;

public class DefaultConfigLoadingStrategy implements ConfigLoadingStrategy {
   @Override
   public Config parseApplicationConfig(ConfigParseOptions parseOptions) {
      return ConfigFactory.parseApplicationReplacement(parseOptions).orElseGet(() -> ConfigFactory.parseResourcesAnySyntax("application", parseOptions));
   }
}

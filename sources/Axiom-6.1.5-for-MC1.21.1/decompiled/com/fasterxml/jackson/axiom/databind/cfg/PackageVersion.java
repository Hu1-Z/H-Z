package com.fasterxml.jackson.axiom.databind.cfg;

import com.fasterxml.jackson.axiom.core.Version;
import com.fasterxml.jackson.axiom.core.Versioned;
import com.fasterxml.jackson.axiom.core.util.VersionUtil;

public final class PackageVersion implements Versioned {
   public static final Version VERSION = VersionUtil.parseVersion("2.14.2", "com.fasterxml.jackson.axiom.core", "jackson-databind");

   @Override
   public Version version() {
      return VERSION;
   }
}

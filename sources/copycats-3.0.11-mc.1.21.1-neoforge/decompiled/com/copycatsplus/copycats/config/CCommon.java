package com.copycatsplus.copycats.config;

import net.createmod.catnip.config.ConfigBase.ConfigBool;
import net.neoforged.fml.config.ModConfig.Type;

public class CCommon extends SyncConfigBase {
   private static final String VERSION = "1.0.0";
   public final ConfigBool disableMigration = this.b(false, "disableMigration", new String[]{CCommon.Comments.disableMigration});
   public final CFeatures toggle = (CFeatures)this.nested(0, CFeatures::new, new String[]{CCommon.Comments.toggle});
   public final CFeatureCategories categories = (CFeatureCategories)this.nested(0, CFeatureCategories::new, new String[]{CCommon.Comments.categories});

   @Override
   protected Type type() {
      return Type.COMMON;
   }

   public String getName() {
      return "common";
   }

   public void register() {
   }

   private static class Comments {
      static String toggle = "Enable/disable features. Values on server override clients";
      static String categories = "Enable/disable categories of features. Disabling a category hides all related features. Values on server override clients";
      static String disableMigration = "Disables the migration of placed copycats from old versions to new ones. Setting this to true may cause copycats to lose their textures when you upgrade this mod. Restart the game to apply changes.";
   }
}

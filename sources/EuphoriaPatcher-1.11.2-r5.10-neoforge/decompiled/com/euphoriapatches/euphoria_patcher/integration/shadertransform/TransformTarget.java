package com.euphoriapatches.euphoria_patcher.integration.shadertransform;

public enum TransformTarget {
   ENTITY_SOLID(
      TransformTarget.VanillaNames.NEW_ENTITY_FORMAT,
      TransformTarget.VanillaNames.pipeline("ENTITY_SOLID", "field_56901"),
      "getRendertypeEntitySolidShader",
      "m_172661_",
      "method_34502"
   ),
   ENTITY_CUTOUT(
      TransformTarget.VanillaNames.NEW_ENTITY_FORMAT,
      TransformTarget.VanillaNames.pipeline("ENTITY_CUTOUT", "field_56903"),
      "getRendertypeEntityCutoutShader",
      "m_172664_",
      "method_34503"
   ),
   ENTITY_TRANSLUCENT(
      TransformTarget.VanillaNames.NEW_ENTITY_FORMAT,
      TransformTarget.VanillaNames.pipeline("ENTITY_TRANSLUCENT", "field_56906"),
      "getRendertypeEntityTranslucentShader",
      "m_172679_",
      "method_34508"
   ),
   ENTITY_EMISSIVE(
      TransformTarget.VanillaNames.NEW_ENTITY_FORMAT,
      TransformTarget.VanillaNames.pipeline("ENTITY_TRANSLUCENT_EMISSIVE", "field_56907"),
      "getRendertypeEntityTranslucentEmissiveShader",
      "m_234223_",
      "method_42595"
   ),
   EYES(
      TransformTarget.VanillaNames.NEW_ENTITY_FORMAT,
      TransformTarget.VanillaNames.pipeline("EYES", "field_56912"),
      "getRendertypeEyesShader",
      "m_172700_",
      "method_34515"
   ),
   LIGHTNING(
      TransformTarget.VanillaNames.POSITION_COLOR_FORMAT,
      TransformTarget.VanillaNames.pipeline("LIGHTNING", "field_56825"),
      "getRendertypeLightningShader",
      "m_172753_",
      "method_34531"
   ),
   SKY_TEXTURED(TransformTarget.VanillaNames.NONE, TransformTarget.VanillaNames.pipeline("CELESTIAL", "field_56878")),
   SKY_COLOR(TransformTarget.VanillaNames.NONE, TransformTarget.VanillaNames.pipeline("SUNRISE_SUNSET", "field_56876"));

   private final String[] expectedFormatFields;
   private final String[] modernPipelineFields;
   private final String[] legacyGetterNames;

   TransformTarget(String[] expectedFormatFields, String[] modernPipelineFields, String... legacyGetterNames) {
      this.expectedFormatFields = expectedFormatFields;
      this.modernPipelineFields = modernPipelineFields;
      this.legacyGetterNames = legacyGetterNames;
   }

   public String[] expectedFormatFields() {
      return this.expectedFormatFields;
   }

   public String[] modernPipelineFields() {
      return this.modernPipelineFields;
   }

   public String[] legacyGetterNames() {
      return this.legacyGetterNames;
   }

   private static final class VanillaNames {
      static final String[] NONE = new String[0];
      static final String[] NEW_ENTITY_FORMAT = new String[]{"NEW_ENTITY", "f_85812_", "field_1580"};
      static final String[] POSITION_COLOR_FORMAT = new String[]{"POSITION_COLOR", "f_85815_", "field_1576"};

      static String[] pipeline(String mojmapName, String intermediaryName) {
         return new String[]{mojmapName, intermediaryName};
      }
   }
}

package com.railwayteam.railways.content.smokestack.block.variable;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;

public enum VariableStackPart implements StringRepresentable {
   SINGLE("single", true, false),
   DOUBLE("double", true, true),
   SEGMENT("segment", false, true);

   private final String name;
   private final boolean top;
   private final boolean fullHeight;

   VariableStackPart(String name, boolean top, boolean fullHeight) {
      this.name = name;
      this.top = top;
      this.fullHeight = fullHeight;
   }

   public boolean isTop() {
      return this.top;
   }

   public boolean isSegment() {
      return this == SEGMENT;
   }

   public boolean isFullHeight() {
      return this.fullHeight;
   }

   @Override
   public String toString() {
      return this.name;
   }

   @NotNull
   public String getSerializedName() {
      return this.name;
   }

   public String generatedModelName() {
      return switch (this) {
         case SINGLE -> "";
         case DOUBLE -> "_double";
         case SEGMENT -> "_segment";
      };
   }

   public enum Type {
      STANDARD(VariableSmokeStackBlock.PART, VariableStackPart.SINGLE, ""),
      NO_HALF(VariableSmokeStackBlock.PART_NO_HALF, VariableStackPart.DOUBLE, "_double");

      public final EnumProperty<VariableStackPart> property;
      public final VariableStackPart defaultPart;
      public final String modelSuffix;

      Type(EnumProperty<VariableStackPart> property, VariableStackPart defaultPart, String modelSuffix) {
         this.property = property;
         this.defaultPart = defaultPart;
         this.modelSuffix = modelSuffix;
      }
   }
}

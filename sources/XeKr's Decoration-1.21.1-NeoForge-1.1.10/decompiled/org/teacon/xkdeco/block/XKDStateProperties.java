package org.teacon.xkdeco.block;

import java.util.List;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import snownee.kiwi.customization.block.StringProperty;
import snownee.kiwi.util.NotNullByDefault;

@NotNullByDefault
public interface XKDStateProperties {
   List<BooleanProperty> DIRECTION_PROPERTIES = List.of(
      BlockStateProperties.DOWN,
      BlockStateProperties.UP,
      BlockStateProperties.NORTH,
      BlockStateProperties.SOUTH,
      BlockStateProperties.WEST,
      BlockStateProperties.EAST
   );
   StringProperty HALF = StringProperty.convert(EnumProperty.create("half", XKDStateProperties.RoofHalf.class));
   StringProperty ROOF_VARIANT = StringProperty.convert(EnumProperty.create("variant", XKDStateProperties.RoofVariant.class));
   StringProperty ROOF_VARIANT_WITHOUT_SLOW = StringProperty.convert(
      EnumProperty.create(
         "variant",
         XKDStateProperties.RoofVariant.class,
         new XKDStateProperties.RoofVariant[]{XKDStateProperties.RoofVariant.NORMAL, XKDStateProperties.RoofVariant.STEEP}
      )
   );
   StringProperty ROOF_SHAPE = StringProperty.convert(EnumProperty.create("shape", XKDStateProperties.RoofShape.class));
   StringProperty ROOF_EAVE_SHAPE = StringProperty.convert(EnumProperty.create("shape", XKDStateProperties.RoofEaveShape.class));
   StringProperty ROOF_END_SHAPE = StringProperty.convert(EnumProperty.create("shape", XKDStateProperties.RoofEndShape.class));

   enum RoofEaveShape implements StringRepresentable {
      STRAIGHT,
      INNER,
      OUTER,
      LEFT_END,
      RIGHT_END;

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }

      @Override
      public String toString() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }
   }

   enum RoofEndShape implements StringRepresentable {
      LEFT,
      RIGHT;

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }

      @Override
      public String toString() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }
   }

   enum RoofHalf implements StringRepresentable {
      UPPER,
      LOWER;

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }

      @Override
      public String toString() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }
   }

   enum RoofShape implements StringRepresentable {
      STRAIGHT,
      INNER,
      OUTER;

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }

      @Override
      public String toString() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }
   }

   enum RoofVariant implements StringRepresentable {
      NORMAL,
      SLOW,
      STEEP;

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }

      @Override
      public String toString() {
         return this.name().toLowerCase(Locale.ENGLISH);
      }
   }
}

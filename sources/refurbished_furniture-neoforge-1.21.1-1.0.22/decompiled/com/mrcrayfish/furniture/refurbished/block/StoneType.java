package com.mrcrayfish.furniture.refurbished.block;

import com.mojang.serialization.Codec;
import java.util.stream.Stream;
import net.minecraft.util.StringRepresentable;

public enum StoneType implements StringRepresentable {
   STONE("stone"),
   GRANITE("granite"),
   DIORITE("diorite"),
   ANDESITE("andesite"),
   DEEPSLATE("deepslate");

   public static final Codec<StoneType> CODEC = StringRepresentable.fromEnum(StoneType::values);
   private final String name;

   StoneType(String name) {
      this.name = name;
   }

   public String getName() {
      return this.name;
   }

   public static StoneType byName(String value) {
      return Stream.of(values()).filter(type -> type.name.equalsIgnoreCase(value)).findFirst().orElse(STONE);
   }

   public String getSerializedName() {
      return this.name;
   }
}

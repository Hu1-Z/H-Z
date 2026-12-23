package com.moulberry.axiom.world_properties;

import com.moulberry.axiom.i18n.AxiomI18n;
import net.minecraft.class_2540;

public record WorldPropertyCategory(String name, boolean localizeName) {
   public String getLocalizedName() {
      return this.localizeName ? AxiomI18n.get(this.name) : this.name;
   }

   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10814(this.name);
      friendlyByteBuf.method_52964(this.localizeName);
   }

   public static WorldPropertyCategory read(class_2540 friendlyByteBuf) {
      return new WorldPropertyCategory(friendlyByteBuf.method_19772(), friendlyByteBuf.readBoolean());
   }
}

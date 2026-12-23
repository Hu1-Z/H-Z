package com.moulberry.axiom.world_properties.client;

import com.moulberry.axiom.world_properties.WorldPropertyDataType;
import imgui.moulberry92.ImGui;
import net.minecraft.class_2960;
import net.minecraft.class_3902;

public class ClientWorldPropertyButton extends ClientWorldProperty<class_3902> {
   public ClientWorldPropertyButton(class_2960 id, String name, boolean localizeName) {
      super(id, name, localizeName, class_3902.field_17274);
   }

   @Override
   public void renderImgui() {
      if (ImGui.button(this.getLocalizedName())) {
         this.changeLocalValue(class_3902.field_17274);
      }
   }

   @Override
   public WorldPropertyDataType<class_3902> getType() {
      return WorldPropertyDataType.EMPTY;
   }
}

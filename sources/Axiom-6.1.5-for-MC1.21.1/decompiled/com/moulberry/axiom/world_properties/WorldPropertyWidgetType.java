package com.moulberry.axiom.world_properties;

import com.moulberry.axiom.utils.NetworkHelper;
import com.moulberry.axiom.world_properties.client.ClientWorldProperty;
import com.moulberry.axiom.world_properties.client.ClientWorldPropertyButton;
import com.moulberry.axiom.world_properties.client.ClientWorldPropertyButtonArray;
import com.moulberry.axiom.world_properties.client.ClientWorldPropertyCheckbox;
import com.moulberry.axiom.world_properties.client.ClientWorldPropertySlider;
import com.moulberry.axiom.world_properties.client.ClientWorldPropertyTextbox;
import com.moulberry.axiom.world_properties.client.ClientWorldPropertyTime;
import java.util.List;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3902;

public interface WorldPropertyWidgetType<T> {
   WorldPropertyWidgetType<Boolean> CHECKBOX = new WorldPropertyWidgetType<Boolean>() {
      @Override
      public WorldPropertyDataType<Boolean> dataType() {
         return WorldPropertyDataType.BOOLEAN;
      }

      @Override
      public ClientWorldProperty<Boolean> create(class_2960 id, String name, boolean localizeName, byte[] data) {
         return new ClientWorldPropertyCheckbox(id, name, localizeName, this.dataType().deserialize(data));
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_10804(0);
      }
   };
   WorldPropertyWidgetType<String> TEXTBOX = new WorldPropertyWidgetType<String>() {
      @Override
      public WorldPropertyDataType<String> dataType() {
         return WorldPropertyDataType.STRING;
      }

      @Override
      public ClientWorldProperty<String> create(class_2960 id, String name, boolean localizeName, byte[] data) {
         return new ClientWorldPropertyTextbox(id, name, localizeName, this.dataType().deserialize(data));
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_10804(2);
      }
   };
   WorldPropertyWidgetType<class_3902> TIME = new WorldPropertyWidgetType<class_3902>() {
      @Override
      public WorldPropertyDataType<class_3902> dataType() {
         return WorldPropertyDataType.EMPTY;
      }

      @Override
      public ClientWorldProperty<class_3902> create(class_2960 id, String name, boolean localizeName, byte[] data) {
         return new ClientWorldPropertyTime(id, name, localizeName);
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_10804(3);
      }
   };
   WorldPropertyWidgetType<class_3902> BUTTON = new WorldPropertyWidgetType<class_3902>() {
      @Override
      public WorldPropertyDataType<class_3902> dataType() {
         return WorldPropertyDataType.EMPTY;
      }

      @Override
      public ClientWorldProperty<class_3902> create(class_2960 id, String name, boolean localizeName, byte[] data) {
         return new ClientWorldPropertyButton(id, name, localizeName);
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_10804(4);
      }
   };

   WorldPropertyDataType<T> dataType();

   ClientWorldProperty<T> create(class_2960 var1, String var2, boolean var3, byte[] var4);

   void write(class_2540 var1);

   static WorldPropertyWidgetType<?> read(class_2540 friendlyByteBuf) {
      int type = friendlyByteBuf.method_10816();

      return switch (type) {
         case 0 -> CHECKBOX;
         case 1 -> new WorldPropertyWidgetType.Slider(friendlyByteBuf.readInt(), friendlyByteBuf.readInt());
         case 2 -> TEXTBOX;
         case 3 -> TIME;
         case 4 -> BUTTON;
         case 5 -> new WorldPropertyWidgetType.ButtonArray(NetworkHelper.readList(friendlyByteBuf, class_2540::method_19772));
         default -> throw new RuntimeException("Unknown widget type: " + type);
      };
   }

   record ButtonArray(List<String> otherButtons) implements WorldPropertyWidgetType<Integer> {
      @Override
      public WorldPropertyDataType<Integer> dataType() {
         return WorldPropertyDataType.INTEGER;
      }

      @Override
      public ClientWorldProperty<Integer> create(class_2960 id, String name, boolean localizeName, byte[] data) {
         return new ClientWorldPropertyButtonArray(id, name, localizeName, this.otherButtons);
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_10804(5);
         NetworkHelper.writeCollection(friendlyByteBuf, this.otherButtons, class_2540::method_10814);
      }
   }

   record Slider(int min, int max) implements WorldPropertyWidgetType<Integer> {
      @Override
      public WorldPropertyDataType<Integer> dataType() {
         return WorldPropertyDataType.INTEGER;
      }

      @Override
      public ClientWorldProperty<Integer> create(class_2960 id, String name, boolean localizeName, byte[] data) {
         return new ClientWorldPropertySlider(id, name, localizeName, this.dataType().deserialize(data), this.min, this.max);
      }

      @Override
      public void write(class_2540 friendlyByteBuf) {
         friendlyByteBuf.method_10804(1);
         friendlyByteBuf.method_53002(this.min);
         friendlyByteBuf.method_53002(this.max);
      }
   }
}

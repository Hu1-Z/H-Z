package com.mrcrayfish.furniture.refurbished.data.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.function.Supplier;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public class PreparedItem {
   private final Item item;
   private PreparedItem.Model model;

   public PreparedItem(Item item) {
      this.item = item;
   }

   public Item getItem() {
      return this.item;
   }

   public void setModel(PreparedItem.Model model) {
      this.model = model;
   }

   public PreparedItem.Model getModel() {
      return this.model;
   }

   public static class Model extends ParentModel<PreparedItem.Model> implements Supplier<JsonElement> {
      private Model(String name, ResourceLocation model, TextureSlot[] slots) {
         super(name, model, slots);
      }

      public static PreparedItem.Model create(String name, ResourceLocation model, TextureSlot[] slots) {
         return new PreparedItem.Model(name, model, slots);
      }

      public PreparedItem.Model self() {
         return this;
      }

      public JsonElement get() {
         JsonObject object = new JsonObject();
         object.addProperty("parent", this.model.toString());
         JsonObject textures = new JsonObject();

         for (TextureSlot slot : this.slots) {
            textures.addProperty(slot.getId(), this.textures.get(slot).toString());
         }

         object.add("textures", textures);
         return object;
      }
   }
}

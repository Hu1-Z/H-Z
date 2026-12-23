package com.github.rinorsi.cadeditor.client.screen.model.category.entity;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.FloatEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.ReadOnlyStringEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.TextEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.world.entity.player.Player;

public class EntityGeneralCategoryModel extends EntityCategoryModel {
   private static final String HEALTH_TAG = "Health";
   private static final String ATTRIBUTES_TAG = "attributes";
   private static final String ATTRIBUTE_ID_TAG = "id";
   private static final String ATTRIBUTE_BASE_TAG = "base";
   private static final String MAX_HEALTH_ATTRIBUTE_ID = "minecraft:generic.max_health";

   public EntityGeneralCategoryModel(EntityEditorModel model) {
      super(ModTexts.GENERAL, model);
   }

   @Override
   protected void setupEntries() {
      this.getEntries().add(new FloatEntryModel(this, ModTexts.HEALTH, this.getData().getFloat("Health"), this::setHealth));
      this.getEntries().add(new TextEntryModel(this, ModTexts.CUSTOM_NAME, this.getCustomName(), this::setCustomName));
      String playerUuid = this.resolvePlayerUuid();
      if (playerUuid != null) {
         this.getEntries().add(new ReadOnlyStringEntryModel(this, ModTexts.gui("uuid"), playerUuid));
      }

      this.getEntries()
         .add(
            new BooleanEntryModel(
               this, ModTexts.ALWAYS_SHOW_NAME, this.getData().getBoolean("CustomNameVisible"), b -> this.putBooleanOrRemove("CustomNameVisible", b)
            )
         );
      this.getEntries()
         .add(new BooleanEntryModel(this, ModTexts.INVULNERABLE, this.getData().getBoolean("Invulnerable"), b -> this.getData().putBoolean("Invulnerable", b)));
      this.getEntries().add(new BooleanEntryModel(this, ModTexts.SILENT, this.getData().getBoolean("Silent"), b -> this.putBooleanOrRemove("Silent", b)));
      this.getEntries()
         .add(new BooleanEntryModel(this, ModTexts.NO_GRAVITY, this.getData().getBoolean("NoGravity"), b -> this.putBooleanOrRemove("NoGravity", b)));
      this.getEntries().add(new BooleanEntryModel(this, ModTexts.GLOWING, this.getData().getBoolean("Glowing"), b -> this.putBooleanOrRemove("Glowing", b)));
      this.getEntries().add(new IntegerEntryModel(this, ModTexts.FIRE, this.getData().getShort("Fire"), s -> this.getData().putShort("Fire", s.shortValue())));
   }

   private String resolvePlayerUuid() {
      if (this.getEntity() instanceof Player player) {
         return player.getUUID().toString();
      } else {
         CompoundTag data = this.getData();
         if (data != null) {
            if (data.hasUUID("UUID")) {
               return data.getUUID("UUID").toString();
            }

            if (data.contains("UUIDMost", 4) && data.contains("UUIDLeast", 4)) {
               return new UUID(data.getLong("UUIDMost"), data.getLong("UUIDLeast")).toString();
            }

            if (data.contains("components", 10)) {
               CompoundTag components = data.getCompound("components");
               if (components.contains("minecraft:profile", 10)) {
                  CompoundTag profile = components.getCompound("minecraft:profile");
                  if (profile.contains("id", 8)) {
                     String uuid = profile.getString("id");
                     if (!uuid.isBlank()) {
                        return uuid;
                     }
                  }
               }
            }

            String id = data.getString("id");
            if (("minecraft:player".equals(id) || "player".equals(id)) && Minecraft.getInstance().player != null) {
               return Minecraft.getInstance().player.getUUID().toString();
            }
         }

         return null;
      }
   }

   private MutableComponent getCustomName() {
      String s = this.getData().getString("CustomName");
      if (s.isEmpty()) {
         return null;
      }

      Component component = Serializer.fromJson(s, ClientUtil.registryAccess());
      return component == null ? null : component.copy();
   }

   private void setCustomName(MutableComponent value) {
      if (value != null && !value.getString().isEmpty()) {
         this.getData().putString("CustomName", Serializer.toJson(value, ClientUtil.registryAccess()));
      } else if (this.getData().getString("CustomName").isEmpty()) {
         this.getData().remove("CustomName");
      } else {
         this.getData().putString("CustomName", "");
      }
   }

   private void putBooleanOrRemove(String tagName, boolean value) {
      if (value) {
         this.getData().putBoolean(tagName, true);
      } else {
         this.getData().remove(tagName);
      }
   }

   private void setHealth(float health) {
      this.getData().putFloat("Health", health);
      this.updateMaxHealthAttribute(health);
   }

   private void updateMaxHealthAttribute(float health) {
      CompoundTag data = this.getData();
      ListTag attributes = data.getList("attributes", 10);
      CompoundTag maxHealthAttribute = null;

      for (int i = 0; i < attributes.size(); i++) {
         CompoundTag attribute = attributes.getCompound(i);
         if ("minecraft:generic.max_health".equals(attribute.getString("id"))) {
            maxHealthAttribute = attribute;
            break;
         }
      }

      if (maxHealthAttribute == null) {
         maxHealthAttribute = new CompoundTag();
         maxHealthAttribute.putString("id", "minecraft:generic.max_health");
         attributes.add(maxHealthAttribute);
      }

      maxHealthAttribute.putDouble("base", health);
      data.put("attributes", attributes);
   }
}

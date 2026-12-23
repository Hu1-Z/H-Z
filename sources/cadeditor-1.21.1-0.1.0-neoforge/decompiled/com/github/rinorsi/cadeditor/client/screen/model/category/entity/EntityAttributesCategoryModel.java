package com.github.rinorsi.cadeditor.client.screen.model.category.entity;

import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.DoubleEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

public class EntityAttributesCategoryModel extends EntityCategoryModel {
   private static final String ATTRIBUTES_TAG = "attributes";
   private static final String ID_TAG = "id";
   private static final String LEGACY_ID_TAG = "Name";
   private static final String BASE_TAG = "base";
   private static final String LEGACY_BASE_TAG = "Base";
   private final Map<ResourceLocation, EntityAttributesCategoryModel.AttributeState> attributeStates = new LinkedHashMap<>();

   public EntityAttributesCategoryModel(EntityEditorModel editor) {
      super(ModTexts.ENTITY_ATTRIBUTES, editor);
   }

   @Override
   protected void setupEntries() {
      CompoundTag data = this.ensureEntityTag();
      if (this.getEntity() instanceof LivingEntity living) {
         Map var6 = this.readExistingAttributes(data);
         Provider registries = ClientUtil.registryAccess();
         if (registries == null) {
            var6.forEach((id, tag) -> {
               double baseValue = this.extractBaseValue(tag, 0.0);
               EntityAttributesCategoryModel.AttributeState state = this.addOrUpdateState(null, id, tag, baseValue);
               MutableComponent label = Component.literal(id.toString());
               this.getEntries().add(new DoubleEntryModel(this, label, state.baseValue, value -> state.setBaseValue(value)));
            });
         } else {
            RegistryLookup<Attribute> lookup = registries.lookupOrThrow(Registries.ATTRIBUTE);
            lookup.listElements().forEach(holder -> this.addAttributeEntry((Reference<Attribute>)holder, living, var6));
            var6.forEach((id, tag) -> {
               double baseValue = this.extractBaseValue(tag, 0.0);
               EntityAttributesCategoryModel.AttributeState state = this.addOrUpdateState(null, id, tag, baseValue);
               MutableComponent label = Component.literal(id.toString());
               this.getEntries().add(new DoubleEntryModel(this, label, state.baseValue, value -> state.setBaseValue(value)));
            });
         }
      }
   }

   @Override
   public void apply() {
      super.apply();
      if (!this.attributeStates.isEmpty()) {
         ListTag attributes = new ListTag();

         for (EntityAttributesCategoryModel.AttributeState state : this.attributeStates.values()) {
            if (state.shouldPersist()) {
               CompoundTag tag = state.tag.copy();
               String id = state.id.toString();
               tag.putString("id", id);
               tag.putDouble("base", state.baseValue);
               if (tag.contains("Base")) {
                  tag.putDouble("Base", state.baseValue);
               }

               if (tag.contains("Name") && !Objects.equals(tag.getString("Name"), id)) {
                  tag.putString("Name", id);
               }

               attributes.add(tag);
            }
         }

         CompoundTag data = this.ensureEntityTag();
         if (attributes.isEmpty()) {
            data.remove("attributes");
         } else {
            data.put("attributes", attributes);
         }
      }
   }

   private void addAttributeEntry(Reference<Attribute> holder, LivingEntity living, Map<ResourceLocation, CompoundTag> existing) {
      AttributeInstance instance = living.getAttribute(holder);
      ResourceLocation id = holder.key().location();
      CompoundTag backing = existing.remove(id);
      if (instance != null || backing != null) {
         double defaultValue = instance != null ? instance.getBaseValue() : ((Attribute)holder.value()).getDefaultValue();
         double baseValue = this.extractBaseValue(backing, defaultValue);
         EntityAttributesCategoryModel.AttributeState state = this.addOrUpdateState(holder, id, backing, baseValue);
         MutableComponent label = Component.translatable(((Attribute)holder.value()).getDescriptionId());
         this.getEntries().add(new DoubleEntryModel(this, label, state.baseValue, value -> state.setBaseValue(value)));
      }
   }

   private EntityAttributesCategoryModel.AttributeState addOrUpdateState(Holder<Attribute> holder, ResourceLocation id, CompoundTag backing, double baseValue) {
      EntityAttributesCategoryModel.AttributeState state = this.attributeStates
         .computeIfAbsent(
            id, key -> new EntityAttributesCategoryModel.AttributeState(key, backing == null ? new CompoundTag() : backing.copy(), baseValue, backing != null)
         );
      state.setBaseValue(baseValue);
      return state;
   }

   private Map<ResourceLocation, CompoundTag> readExistingAttributes(CompoundTag data) {
      Map<ResourceLocation, CompoundTag> existing = new LinkedHashMap<>();
      if (!data.contains("attributes", 9)) {
         return existing;
      }

      for (Tag element : data.getList("attributes", 10)) {
         if (element instanceof CompoundTag compound) {
            String idString = compound.getString("id");
            if (idString.isEmpty() && compound.contains("Name", 8)) {
               idString = compound.getString("Name");
            }

            ResourceLocation id = ResourceLocation.tryParse(idString);
            if (id != null) {
               existing.putIfAbsent(id, compound);
            }
         }
      }

      return existing;
   }

   private double extractBaseValue(CompoundTag tag, double fallback) {
      if (tag == null) {
         return fallback;
      } else if (tag.contains("base")) {
         return tag.getDouble("base");
      } else {
         return tag.contains("Base") ? tag.getDouble("Base") : fallback;
      }
   }

   private CompoundTag ensureEntityTag() {
      CompoundTag data = this.getData();
      if (data == null) {
         data = new CompoundTag();
         this.getContext().setTag(data);
      }

      return data;
   }

   private static boolean nearlyEquals(double a, double b) {
      return Math.abs(a - b) < 1.0E-6;
   }

   private final class AttributeState {
      private final ResourceLocation id;
      private final CompoundTag tag;
      private final boolean hadExisting;
      private final double originalValue;
      private double baseValue;
      private boolean dirty;

      private AttributeState(ResourceLocation id, CompoundTag tag, double baseValue, boolean hadExisting) {
         this.id = id;
         this.tag = tag;
         this.baseValue = baseValue;
         this.originalValue = baseValue;
         this.hadExisting = hadExisting;
         this.ensureIdentity();
      }

      private void ensureIdentity() {
         if (!this.tag.contains("id", 8)) {
            this.tag.putString("id", this.id.toString());
         }

         if (!this.tag.contains("Name", 8)) {
            this.tag.putString("Name", this.id.toString());
         }
      }

      private void setBaseValue(double value) {
         this.baseValue = value;
         this.dirty = !EntityAttributesCategoryModel.nearlyEquals(value, this.originalValue);
      }

      private boolean shouldPersist() {
         return this.hadExisting || this.dirty;
      }
   }
}

package com.github.rinorsi.cadeditor.client.screen.model.entry.item;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.screen.model.category.CategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.SelectionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;

public class PotionEffectEntryModel extends SelectionEntryModel {
   private final IntegerProperty amplifierProperty;
   private final IntegerProperty durationProperty;
   private final BooleanProperty ambientProperty;
   private final BooleanProperty showParticlesProperty;
   private final BooleanProperty showIconProperty;
   private final BooleanProperty useSecondsProperty;
   private final PotionEffectEntryModel.PotionEffectConsumer callback;
   private boolean defaultUseSeconds;
   private final boolean baseEffect;
   private final CompoundTag originalSnapshot;

   public PotionEffectEntryModel(
      CategoryModel category,
      String id,
      int amplifier,
      int duration,
      boolean ambient,
      boolean showParticles,
      boolean showIcon,
      PotionEffectEntryModel.PotionEffectConsumer callback
   ) {
      this(category, id, amplifier, duration, ambient, showParticles, showIcon, callback, false, null);
   }

   public PotionEffectEntryModel(
      CategoryModel category,
      String id,
      int amplifier,
      int duration,
      boolean ambient,
      boolean showParticles,
      boolean showIcon,
      PotionEffectEntryModel.PotionEffectConsumer callback,
      boolean baseEffect,
      CompoundTag originalTag
   ) {
      super(category, null, id, s -> {});
      this.amplifierProperty = IntegerProperty.create(amplifier);
      this.durationProperty = IntegerProperty.create(duration);
      this.ambientProperty = BooleanProperty.create(ambient);
      this.showParticlesProperty = BooleanProperty.create(showParticles);
      this.showIconProperty = BooleanProperty.create(showIcon);
      boolean useSeconds = duration % 20 == 0;
      this.useSecondsProperty = BooleanProperty.create(useSeconds);
      this.callback = callback;
      this.defaultUseSeconds = useSeconds;
      this.baseEffect = baseEffect;
      this.originalSnapshot = originalTag == null ? null : normalizeTag(originalTag);
   }

   @Override
   public void apply() {
      this.callback.consume(this);
      super.apply();
      this.defaultUseSeconds = this.isUseSeconds();
   }

   @Override
   public void reset() {
      super.reset();
      this.setUseSeconds(this.defaultUseSeconds);
   }

   public int getAmplifier() {
      return this.amplifierProperty().getValue();
   }

   public IntegerProperty amplifierProperty() {
      return this.amplifierProperty;
   }

   public void setAmplifier(int value) {
      this.amplifierProperty().setValue(value);
   }

   public int getDuration() {
      return this.durationProperty().getValue();
   }

   public IntegerProperty durationProperty() {
      return this.durationProperty;
   }

   public void setDuration(int value) {
      this.durationProperty().setValue(value);
   }

   public boolean isAmbient() {
      return this.ambientProperty().getValue();
   }

   public BooleanProperty ambientProperty() {
      return this.ambientProperty;
   }

   public void setAmbient(boolean value) {
      this.ambientProperty().setValue(value);
   }

   public boolean isShowParticles() {
      return this.showParticlesProperty().getValue();
   }

   public BooleanProperty showParticlesProperty() {
      return this.showParticlesProperty;
   }

   public void setShowParticles(boolean value) {
      this.showParticlesProperty().setValue(value);
   }

   public boolean isShowIcon() {
      return this.showIconProperty().getValue();
   }

   public BooleanProperty showIconProperty() {
      return this.showIconProperty;
   }

   public void setShowIcon(boolean value) {
      this.showIconProperty().setValue(value);
   }

   public boolean isUseSeconds() {
      return this.useSecondsProperty().getValue();
   }

   public BooleanProperty useSecondsProperty() {
      return this.useSecondsProperty;
   }

   public void setUseSeconds(boolean value) {
      this.useSecondsProperty().setValue(value);
   }

   public boolean isBaseEffect() {
      return this.baseEffect;
   }

   public boolean isModifiedFromOriginal() {
      if (!this.baseEffect) {
         return true;
      } else {
         return this.originalSnapshot == null ? true : !this.originalSnapshot.equals(normalizeTag(this.toCompoundTag()));
      }
   }

   public CompoundTag toCompoundTag() {
      CompoundTag tag = new CompoundTag();
      String id = this.getValue();
      if (id != null && !id.isBlank()) {
         tag.putString("id", id);
         tag.putString("Id", id);
         tag.putString("effect", id);
      }

      int amplifier = this.getAmplifier();
      int duration = Math.max(1, this.getDuration());
      boolean ambient = this.isAmbient();
      boolean showParticles = this.isShowParticles();
      boolean showIcon = this.isShowIcon();
      tag.putInt("amplifier", amplifier);
      tag.putInt("duration", duration);
      tag.putBoolean("ambient", ambient);
      tag.putBoolean("show_particles", showParticles);
      tag.putBoolean("show_icon", showIcon);
      tag.putByte("Amplifier", (byte)amplifier);
      tag.putInt("Duration", duration);
      tag.putBoolean("Ambient", ambient);
      tag.putBoolean("ShowParticles", showParticles);
      tag.putBoolean("ShowIcon", showIcon);
      return tag;
   }

   private static CompoundTag normalizeTag(CompoundTag tag) {
      CompoundTag normalized = new CompoundTag();
      String id = "";
      if (tag.contains("id", 8)) {
         id = tag.getString("id");
      } else if (tag.contains("Id", 8)) {
         id = tag.getString("Id");
      } else if (tag.contains("effect", 8)) {
         id = tag.getString("effect");
      }

      normalized.putString("id", id);
      int amplifier = tag.contains("amplifier", 3) ? tag.getInt("amplifier") : tag.getInt("Amplifier");
      int duration = tag.contains("duration", 3) ? tag.getInt("duration") : tag.getInt("Duration");
      boolean ambient = tag.contains("ambient", 99) ? tag.getBoolean("ambient") : tag.getBoolean("Ambient");
      boolean showParticles;
      if (tag.contains("show_particles", 99)) {
         showParticles = tag.getBoolean("show_particles");
      } else if (tag.contains("ShowParticles", 99)) {
         showParticles = tag.getBoolean("ShowParticles");
      } else {
         showParticles = true;
      }

      boolean showIcon;
      if (tag.contains("show_icon", 99)) {
         showIcon = tag.getBoolean("show_icon");
      } else if (tag.contains("ShowIcon", 99)) {
         showIcon = tag.getBoolean("ShowIcon");
      } else {
         showIcon = true;
      }

      normalized.putInt("amplifier", amplifier);
      normalized.putInt("duration", Math.max(1, duration));
      normalized.putBoolean("ambient", ambient);
      normalized.putBoolean("show_particles", showParticles);
      normalized.putBoolean("show_icon", showIcon);
      return normalized;
   }

   @Override
   public EntryModel.Type getType() {
      return EntryModel.Type.POTION_EFFECT;
   }

   @Override
   public List<String> getSuggestions() {
      return ClientCache.getEffectSuggestions();
   }

   @Override
   public MutableComponent getSelectionScreenTitle() {
      return ModTexts.EFFECTS;
   }

   @Override
   public List<? extends ListSelectionElementModel> getSelectionItems() {
      return ClientCache.getEffectSelectionItems();
   }

   @FunctionalInterface
   public interface PotionEffectConsumer {
      void consume(PotionEffectEntryModel var1);
   }
}

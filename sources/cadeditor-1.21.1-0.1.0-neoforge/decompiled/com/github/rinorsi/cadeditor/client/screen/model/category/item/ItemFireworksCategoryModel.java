package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import com.github.rinorsi.cadeditor.client.screen.model.ItemEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.ActionEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.AddListEntryEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.EnumEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.item.FireworkColorEntryModel;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.component.FireworkExplosion.Shape;

public class ItemFireworksCategoryModel extends ItemEditorCategoryModel {
   private final List<FireworkExplosionEditor> explosions = new ArrayList<>();
   private int flightDuration;
   private boolean loadedFromStack;

   public ItemFireworksCategoryModel(ItemEditorModel editor) {
      super(ModTexts.FIREWORK_ROCKET, editor);
   }

   @Override
   protected void setupEntries() {
      if (!this.loadedFromStack) {
         this.loadFromStack();
         this.loadedFromStack = true;
      }

      IntegerEntryModel flightEntry = new IntegerEntryModel(
         this,
         ModTexts.FIREWORK_FLIGHT_DURATION,
         this.flightDuration,
         value -> this.flightDuration = Math.max(0, Math.min(3, value)),
         value -> value >= 0 && value <= 3
      );
      this.getEntries().add(flightEntry);

      for (int i = 0; i < this.explosions.size(); i++) {
         this.addExplosionEntries(this.explosions.get(i), i);
      }

      this.getEntries().add(new AddListEntryEntryModel(this, ModTexts.FIREWORK_ADD_EXPLOSION, this::addExplosion));
   }

   private void loadFromStack() {
      ItemStack stack = this.getParent().getContext().getItemStack();
      Fireworks data = (Fireworks)stack.get(DataComponents.FIREWORKS);
      this.explosions.clear();
      if (data != null) {
         this.flightDuration = data.flightDuration();
         data.explosions().forEach(explosion -> this.explosions.add(new FireworkExplosionEditor(explosion)));
      } else {
         this.flightDuration = 0;
      }
   }

   private void addExplosionEntries(FireworkExplosionEditor editor, int explosionIndex) {
      this.getEntries().add(new ActionEntryModel(this, ModTexts.fireworkRemoveExplosion(explosionIndex + 1), () -> this.removeExplosion(explosionIndex)));
      EnumEntryModel<Shape> shapeEntry = new EnumEntryModel<>(
         this, this.labelForExplosion(ModTexts.FIREWORK_SHAPE, explosionIndex), Shape.values(), editor.getShape(), editor::setShape
      );
      BooleanEntryModel trailEntry = new BooleanEntryModel(
         this, this.labelForExplosion(ModTexts.FIREWORK_TRAIL, explosionIndex), editor.hasTrail(), editor::setHasTrail
      );
      BooleanEntryModel twinkleEntry = new BooleanEntryModel(
         this, this.labelForExplosion(ModTexts.FIREWORK_TWINKLE, explosionIndex), editor.hasTwinkle(), editor::setHasTwinkle
      );
      this.getEntries().add(shapeEntry);
      this.getEntries().add(trailEntry);
      this.getEntries().add(twinkleEntry);
      this.addColorSection(editor.getColors(), true, explosionIndex);
      this.addColorSection(editor.getFadeColors(), false, explosionIndex);
   }

   private void addColorSection(List<Integer> colors, boolean primary, int explosionIndex) {
      for (int i = 0; i < colors.size(); i++) {
         int index = i;
         FireworkColorEntryModel entry = new FireworkColorEntryModel(
            this,
            this.explosionColorLabel(primary, explosionIndex, index),
            colors.get(i),
            value -> colors.set(index, value),
            () -> this.removeColor(colors, index)
         );
         this.getEntries().add(entry);
      }

      MutableComponent addLabel = primary
         ? this.labelForExplosion(ModTexts.FIREWORK_ADD_PRIMARY_COLOR, explosionIndex)
         : this.labelForExplosion(ModTexts.FIREWORK_ADD_FADE_COLOR, explosionIndex);
      this.getEntries().add(new ActionEntryModel(this, addLabel, () -> this.addColor(colors)));
   }

   private MutableComponent explosionColorLabel(boolean primary, int explosionIndex, int colorIndex) {
      MutableComponent base = primary ? ModTexts.fireworkPrimaryColor(colorIndex + 1) : ModTexts.fireworkFadeColor(colorIndex + 1);
      return this.labelForExplosion(base, explosionIndex);
   }

   private MutableComponent labelForExplosion(MutableComponent base, int explosionIndex) {
      return base.copy().append(" ").append(ModTexts.fireworkExplosion(explosionIndex + 1));
   }

   private void addColor(List<Integer> colors) {
      colors.add(Integer.MIN_VALUE);
      this.initalize();
   }

   private void removeColor(List<Integer> colors, int index) {
      if (index >= 0 && index < colors.size()) {
         colors.remove(index);
         this.initalize();
      }
   }

   private void addExplosion() {
      this.explosions.add(new FireworkExplosionEditor());
      this.initalize();
   }

   private void removeExplosion(int index) {
      if (index >= 0 && index < this.explosions.size()) {
         this.explosions.remove(index);
         this.initalize();
      }
   }

   @Override
   public void apply() {
      super.apply();
      ItemStack stack = this.getParent().getContext().getItemStack();
      List<FireworkExplosion> built = this.explosions
         .stream()
         .map(FireworkExplosionEditor::toComponent)
         .filter(explosion -> explosion.colors() != null && explosion.colors().size() > 0)
         .toList();
      int clampedFlight = Math.max(0, Math.min(3, this.flightDuration));
      if (built.isEmpty() && clampedFlight == 0) {
         stack.remove(DataComponents.FIREWORKS);
      } else {
         stack.set(DataComponents.FIREWORKS, new Fireworks(clampedFlight, built));
      }
   }
}

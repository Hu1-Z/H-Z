package com.github.rinorsi.cadeditor.client.screen.model.category.item;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.FireworkExplosion.Shape;

public class FireworkExplosionEditor {
   private Shape shape;
   private final List<Integer> colors = new ArrayList<>();
   private final List<Integer> fadeColors = new ArrayList<>();
   private boolean hasTrail;
   private boolean hasTwinkle;

   public FireworkExplosionEditor() {
      this(FireworkExplosion.DEFAULT);
   }

   public FireworkExplosionEditor(FireworkExplosion explosion) {
      FireworkExplosion source = explosion == null ? FireworkExplosion.DEFAULT : explosion;
      this.shape = source.shape();
      this.copyList(source.colors(), this.colors);
      this.copyList(source.fadeColors(), this.fadeColors);
      this.hasTrail = source.hasTrail();
      this.hasTwinkle = source.hasTwinkle();
   }

   private void copyList(IntList src, List<Integer> dst) {
      dst.clear();
      if (src != null) {
         for (int i = 0; i < src.size(); i++) {
            dst.add(src.getInt(i));
         }
      }
   }

   public Shape getShape() {
      return this.shape;
   }

   public void setShape(Shape shape) {
      this.shape = shape;
   }

   public List<Integer> getColors() {
      return this.colors;
   }

   public List<Integer> getFadeColors() {
      return this.fadeColors;
   }

   public boolean hasTrail() {
      return this.hasTrail;
   }

   public void setHasTrail(boolean hasTrail) {
      this.hasTrail = hasTrail;
   }

   public boolean hasTwinkle() {
      return this.hasTwinkle;
   }

   public void setHasTwinkle(boolean hasTwinkle) {
      this.hasTwinkle = hasTwinkle;
   }

   public FireworkExplosion toComponent() {
      IntArrayList primary = new IntArrayList(this.colors);
      IntArrayList fades = new IntArrayList(this.fadeColors);
      return new FireworkExplosion(this.shape, primary, fades, this.hasTrail, this.hasTwinkle);
   }
}

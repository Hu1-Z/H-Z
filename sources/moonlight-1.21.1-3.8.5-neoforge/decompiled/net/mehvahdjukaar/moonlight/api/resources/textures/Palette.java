package net.mehvahdjukaar.moonlight.api.resources.textures;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.IntUnaryOperator;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.util.math.MthUtils;
import net.mehvahdjukaar.moonlight.api.util.math.colors.BaseColor;
import net.mehvahdjukaar.moonlight.api.util.math.colors.HCLColor;
import net.mehvahdjukaar.moonlight.api.util.math.colors.LABColor;
import net.mehvahdjukaar.moonlight.api.util.math.colors.RGBColor;
import net.mehvahdjukaar.moonlight.core.Moonlight;
import net.minecraft.util.Mth;
import net.minecraft.util.FastColor.ABGR32;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Palette implements Set<PaletteColor> {
   public static final float BASE_TOLERANCE = 0.005882353F;
   private float tolerance = 0.0F;
   private final ArrayList<PaletteColor> internal = new ArrayList<>();

   protected Palette(Collection<PaletteColor> colors) {
      this.internal.addAll(colors);
      this.sort();
   }

   protected Palette(Collection<PaletteColor> colors, float tolerance) {
      this.internal.addAll(colors);
      this.sort();
      this.updateTolerance(tolerance);
   }

   @Override
   public boolean isEmpty() {
      return this.internal.isEmpty();
   }

   public Palette copy() {
      Palette copy = new Palette(new ArrayList<>(this.internal));
      copy.tolerance = this.tolerance;
      return copy;
   }

   public static Palette empty() {
      return new Palette(new ArrayList<>());
   }

   public void updateTolerance(float tolerance) {
      if (this.tolerance != tolerance) {
         this.tolerance = tolerance;
         if (tolerance != 0.0F && this.size() >= 2) {
            List<PaletteColor> merged = new ArrayList<>(this.size());
            Palette.RunningAverage run = new Palette.RunningAverage();

            for (PaletteColor color : this.internal) {
               if (!run.isEmpty() && !(run.average().distTo(color.lab()) <= tolerance)) {
                  merged.add(run.collapse());
                  run.accept(color);
               } else {
                  run.accept(color);
               }
            }

            if (!run.isEmpty()) {
               merged.add(run.collapse());
            }

            this.internal.clear();
            this.internal.addAll(merged);
            this.sort();
         }
      }
   }

   @Override
   public int size() {
      return this.internal.size();
   }

   public List<PaletteColor> getValues() {
      return this.internal;
   }

   public void sort() {
      Collections.sort(this.internal);
   }

   private void addUnchecked(PaletteColor color) {
      if (!wasColorClipped(color)) {
         if (color.rgb().alpha() != 0.0F) {
            this.internal.add(color);
            this.sort();
         }
      }
   }

   public boolean add(PaletteColor color) {
      if (color.rgb().alpha() == 0.0F) {
         return false;
      } else if (!this.hasColor(color)) {
         this.internal.add(color);
         this.sort();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean addAll(@NotNull Collection<? extends PaletteColor> colors) {
      boolean added = false;

      for (PaletteColor c : colors) {
         if (c.rgb().alpha() != 0.0F && !this.hasColor(c)) {
            this.internal.add(c);
            added = true;
         }
      }

      if (added) {
         this.sort();
         return true;
      } else {
         return false;
      }
   }

   public void set(int index, PaletteColor color) {
      if (color.rgb().alpha() != 0.0F) {
         for (int i = 0; i < this.internal.size(); i++) {
            if (i != index) {
               PaletteColor c = this.internal.get(i);
               if (this.tolerance == 0.0F ? c.value() == color.value() : c.distanceTo(color) <= this.tolerance) {
                  return;
               }
            }
         }

         this.internal.set(index, color);
      }
   }

   public PaletteColor get(int index) {
      return this.internal.get(index);
   }

   public int indexOf(PaletteColor color) {
      return this.internal.indexOf(color);
   }

   public boolean hasColor(int rgba) {
      if (ABGR32.alpha(rgba) == 0) {
         return false;
      }

      for (PaletteColor c : this.internal) {
         if (c.value() == rgba) {
            return true;
         }
      }

      return false;
   }

   public boolean hasColor(PaletteColor color) {
      return this.hasColor(color, this.tolerance);
   }

   public boolean hasColor(PaletteColor color, float tolerance) {
      if (color.rgb().alpha() != 0.0F) {
         for (PaletteColor c : this.getValues()) {
            if (tolerance == 0.0F) {
               if (c.value() == color.value()) {
                  return true;
               }
            } else if (c.distanceTo(color) <= tolerance) {
               return true;
            }
         }
      }

      return false;
   }

   public PaletteColor getDarkest() {
      return this.getDarkest(0);
   }

   public PaletteColor getDarkest(int offset) {
      return this.get(offset);
   }

   public PaletteColor getLightest() {
      return this.getLightest(0);
   }

   public PaletteColor getLightest(int offset) {
      return this.get(this.internal.size() - 1 - offset);
   }

   public PaletteColor remove(int index) {
      return this.internal.remove(index);
   }

   public boolean remove(PaletteColor color) {
      return this.internal.remove(color);
   }

   @Override
   public boolean remove(Object o) {
      return this.internal.remove(o);
   }

   @Override
   public boolean removeAll(Collection<?> colors) {
      if (this.internal.removeAll(colors)) {
         this.sort();
         return true;
      } else {
         return false;
      }
   }

   public PaletteColor calculateAverage() {
      return new PaletteColor(LABColor.averageColors(this.getValues().stream().map(PaletteColor::lab).toArray(LABColor[]::new)));
   }

   public PaletteColor getColorAtSlope(float slope) {
      int index = Math.round((this.internal.size() - 1) * Mth.clamp(slope, 0.0F, 1.0F));
      return this.internal.get(index);
   }

   public PaletteColor getCenterColor() {
      PaletteColor center = this.calculateAverage();
      return this.getColorClosestTo(center);
   }

   public PaletteColor getColorClosestTo(PaletteColor target) {
      PaletteColor bestMatch = target;
      float lastDist = Float.MAX_VALUE;

      for (PaletteColor c : this.getValues()) {
         float dist = target.distanceTo(c);
         if (dist < lastDist) {
            lastDist = dist;
            bestMatch = c;
         }
      }

      return bestMatch;
   }

   public IntUnaryOperator nearestColorMapper() {
      Int2IntMap cache = new Int2IntOpenHashMap();
      return color -> {
         int cached = cache.get(color);
         if (cached != 0) {
            return cached;
         }

         int match = this.getColorClosestTo(new PaletteColor(color)).value();
         cache.put(color, match);
         return match;
      };
   }

   public void matchSize(int targetSize) {
      this.matchSize(targetSize, null);
   }

   public void matchSize(int targetSize, @Nullable Float targetLumStep) {
      int originalSize = this.size();
      int sizeDiff = Mth.abs(targetSize - originalSize);
      sizeDiff = Math.max(6, sizeDiff);
      if (targetLumStep != null && (targetSize - 1) * targetLumStep > 1.0F) {
         throw new UnsupportedOperationException("Palette (size-1) * luminance step must be less than 1");
      }

      if (targetLumStep != null && targetLumStep < 0.0F) {
         throw new UnsupportedOperationException("Luminance step must be positive");
      }

      if (this.size() != 0 && targetSize > 0) {
         if (targetLumStep != null) {
            targetLumStep = targetLumStep - 1.0E-5F;
         }

         if (this.size() == 1) {
            PaletteColor first = this.get(0);
            this.add(first.getDarkened());
            this.add(first.getLightened());
            if (this.size() == 1) {
               Moonlight.LOGGER.warn("Could not expand single color palette {}", first);
               return;
            }
         }

         if (this.size() == 2 && targetSize > 1 && targetLumStep == null) {
            PaletteColor lightest = this.getLightest();
            PaletteColor darkest = this.getDarkest();
            Palette other = fromArc(lightest.hcl(), darkest.hcl(), targetSize);
            this.internal.clear();
            this.internal.addAll(other.getValues());
         }

         int maxTries = sizeDiff * 6;

         while (this.size() > targetSize && maxTries-- > 0) {
            if (this.size() > 14) {
               this.removeLeastUsed();
            } else {
               this.reduceAndAverage();
            }

            if (maxTries == 1) {
               Moonlight.LOGGER
                  .warn(
                     "Something went wrong while reducing colors. Max iteration step reached. O {}, T {}, C {}, L {}",
                     originalSize,
                     targetSize,
                     this.size(),
                     targetLumStep
                  );
            }
         }

         boolean down = true;
         boolean canIncreaseDown = true;
         boolean canIncreaseUp = true;
         maxTries = sizeDiff * 6;

         while (this.size() < targetSize && maxTries-- > 0) {
            if ((canIncreaseDown || canIncreaseUp) && this.shouldExpandRange(targetSize, targetLumStep)) {
               PaletteColor added = down ? this.increaseDown() : this.increaseUp();
               if (added == null) {
                  if (down) {
                     canIncreaseDown = false;
                  } else {
                     canIncreaseUp = false;
                  }

                  down = !down;
               }

               if (canIncreaseDown && canIncreaseUp) {
                  down = !down;
               }
            } else {
               this.increaseInner();
            }

            if (maxTries == 1) {
               Moonlight.LOGGER
                  .warn(
                     "Something went wrong while increasing colors. Max iteration step reached. O {}, T {}, C {}, L {}",
                     originalSize,
                     targetSize,
                     this.size(),
                     targetLumStep
                  );
            }
         }
      } else {
         throw new UnsupportedOperationException("Palette size can't be 0");
      }
   }

   private boolean shouldExpandRange(int targetSize, @Nullable Float targetStep) {
      if (targetStep == null) {
         return false;
      }

      float targetRange = (targetSize - 1) * targetStep;
      float currentRange = this.getLuminanceSpan();
      return currentRange < targetRange;
   }

   public PaletteColor removeLeastUsed() {
      PaletteColor toRemove = this.internal.getFirst();

      for (PaletteColor p : this.internal) {
         if (p.getOccurrence() < toRemove.getOccurrence()) {
            toRemove = p;
         }
      }

      this.remove(toRemove);
      return toRemove;
   }

   public PaletteColor reduce() {
      return this.size() < 2 ? this.remove(0) : this.remove(this.indexOfSmallestLuminanceStep());
   }

   public PaletteColor reduceAndAverage() {
      int index = this.indexOfSmallestLuminanceStep();
      PaletteColor toRemove = this.get(index);
      PaletteColor toRemove2 = this.get(index - 1);
      this.remove(toRemove);
      this.remove(toRemove2);
      PaletteColor newColor = new PaletteColor(toRemove.lab().mixWith(toRemove2.lab()));
      newColor.setOccurrence(toRemove.getOccurrence() + toRemove2.getOccurrence());
      this.addUnchecked(newColor);
      return newColor;
   }

   private int indexOfSmallestLuminanceStep() {
      int index = 1;
      float minDelta = Float.MAX_VALUE;
      float lastLum = this.get(0).luminance();

      for (int i = 1; i < this.size(); i++) {
         float l = this.get(i).luminance();
         float dl = l - lastLum;
         if (dl < minDelta) {
            index = i;
            minDelta = dl;
         }

         lastLum = l;
      }

      return index;
   }

   public void changeSizeMatchingLuminanceSpan(float targetLuminanceSpan) {
      if (!(targetLuminanceSpan > 1.0F) && !(targetLuminanceSpan < 0.0F)) {
         for (float currentSpan = this.getLuminanceSpan();
            Mth.abs(currentSpan - targetLuminanceSpan) > 0.5 * this.getAverageLuminanceStep();
            currentSpan = this.getLuminanceSpan()
         ) {
            int sizeBefore = this.size();
            if (currentSpan < targetLuminanceSpan) {
               if (this.getLightest().luminance() < 1.0F - this.getDarkest().luminance()) {
                  this.increaseUp();
               } else {
                  this.increaseDown();
               }
            } else {
               if (!(currentSpan > targetLuminanceSpan) || this.size() <= 2) {
                  break;
               }

               if (this.getLightest().luminance() > 1.0F - this.getDarkest().luminance()) {
                  this.reduceUp();
               } else {
                  this.reduceDown();
               }
            }

            if (sizeBefore == this.size()) {
               break;
            }
         }
      } else {
         throw new UnsupportedOperationException("Luminance span must be between 0 and 1");
      }
   }

   public void expandMatchingLuminanceRange(float minLuminance, float maxLuminance) {
      float currentMin = this.getDarkest().luminance();
      float currentMax = this.getLightest().luminance();

      while (Mth.abs(currentMin - minLuminance) > 0.5 * this.getAverageLuminanceStep()) {
         int sizeBefore = this.size();
         if (currentMin < minLuminance) {
            if (this.size() <= 2) {
               break;
            }

            this.reduceDown();
         } else {
            this.increaseDown();
         }

         if (sizeBefore == this.size()) {
            break;
         }

         currentMin = this.getDarkest().luminance();
      }

      while (Mth.abs(currentMax - maxLuminance) > 0.5 * this.getAverageLuminanceStep()) {
         int sizeBefore = this.size();
         if (currentMax > maxLuminance) {
            if (this.size() <= 2) {
               break;
            }

            this.reduceUp();
         } else {
            this.increaseUp();
         }

         if (sizeBefore == this.size()) {
            break;
         }

         currentMax = this.getLightest().luminance();
      }
   }

   public void matchLuminanceStep(float newLuminanceStep) {
      int size = this.size();
      if (size >= 2) {
         float span = newLuminanceStep * (size - 1);
         if (span > 1.0F) {
            newLuminanceStep = 1.0F / (size - 1);
            span = 1.0F;
         }

         float lowerLuminance = Mth.clamp(this.getCenterLuminance() - span / 2.0F, 0.0F, 1.0F - span);
         List<PaletteColor> rescaled = new ArrayList<>(size);

         for (int i = 0; i < size; i++) {
            PaletteColor color = this.internal.get(i);
            PaletteColor moved = new PaletteColor(color.hcl().withLuminance(lowerLuminance + i * newLuminanceStep));
            moved.setOccurrence(color.getOccurrence());
            rescaled.add(moved);
         }

         this.internal.clear();
         this.internal.addAll(rescaled);
         this.sort();
      }
   }

   public void multiplyContrast(float factor) {
      this.matchLuminanceStep(this.getAverageLuminanceStep() * factor);
   }

   public void matchLuminanceSpan(float targetLuminanceSpan) {
      if (this.size() >= 2) {
         this.matchLuminanceStep(targetLuminanceSpan / (this.size() - 1));
      }
   }

   public void shiftLuminance(float delta) {
      this.transformColors(c -> new PaletteColor(c.hcl().withLuminance(c.hcl().luminance() + delta)));
   }

   public void multiplyChroma(float factor) {
      this.transformColors(c -> new PaletteColor(c.hcl().withChroma(c.hcl().chroma() * factor)));
   }

   public void transformColors(UnaryOperator<PaletteColor> transform) {
      List<PaletteColor> transformed = new ArrayList<>(this.size());

      for (PaletteColor color : this.internal) {
         PaletteColor newColor = transform.apply(color);
         newColor.setOccurrence(color.getOccurrence());
         if (newColor.rgb().alpha() != 0.0F && !containsValue(transformed, newColor.value())) {
            transformed.add(newColor);
         }
      }

      this.internal.clear();
      this.internal.addAll(transformed);
      this.sort();
   }

   private static boolean containsValue(List<PaletteColor> colors, int value) {
      for (PaletteColor c : colors) {
         if (c.value() == value) {
            return true;
         }
      }

      return false;
   }

   public float getLuminanceStepVariationCoeff() {
      float mean = this.getAverageLuminanceStep();
      if (this.size() >= 3 && mean != 0.0F) {
         List<Float> list = this.getLuminanceSteps();
         float sum = 0.0F;

         for (Float s : list) {
            sum += (s - mean) * (s - mean);
         }

         return Mth.sqrt(sum / (list.size() - 1)) / mean;
      } else {
         return 0.0F;
      }
   }

   public List<Float> getLuminanceSteps() {
      List<Float> list = new ArrayList<>();
      float lastLum = this.get(0).luminance();

      for (int i = 1; i < this.size(); i++) {
         float l = this.get(i).luminance();
         list.add(l - lastLum);
         lastLum = l;
      }

      return list;
   }

   public float getAverageLuminanceStep() {
      return this.size() < 2 ? 0.0F : this.getLuminanceSpan() / (this.size() - 1);
   }

   public float getLuminanceSpan() {
      return this.getLightest().luminance() - this.getDarkest().luminance();
   }

   public float getCenterLuminance() {
      return (this.getLightest().luminance() + this.getDarkest().luminance()) / 2.0F;
   }

   public PaletteColor reduceUp() {
      PaletteColor c = this.getLightest();
      this.remove(c);
      return c;
   }

   public PaletteColor reduceDown() {
      PaletteColor c = this.getDarkest();
      this.remove(c);
      return c;
   }

   @Deprecated(forRemoval = true)
   public PaletteColor increaseInner() {
      assert this.size() >= 2;
      int index = 1;
      float maxDelta = 0.0F;
      float lastLum = this.get(0).luminance();

      for (int i = 1; i < this.size(); i++) {
         float l = this.get(i).luminance();
         float dl = l - lastLum;
         if (dl > maxDelta) {
            index = i;
            maxDelta = dl;
         }

         lastLum = l;
      }

      HCLColor c1 = this.get(index).hcl();
      HCLColor c2 = this.get(index - 1).hcl();
      PaletteColor newC = new PaletteColor(c1.mixWith(c2));
      this.addUnchecked(newC);
      return newC;
   }

   public void resampleWithOneMore(float jitterFraction) {
      if (this.size() >= 2) {
         Random rng = new Random(this.get(0).value());
         int newSize = this.size() + 1;
         float firstLum = this.get(0).luminance();
         float lastLum = this.get(this.size() - 1).luminance();
         float span = lastLum - firstLum;
         float idealStep = span / (newSize - 1);
         List<PaletteColor> newPalette = new ArrayList<>();
         newPalette.add(this.get(0));

         for (int i = 1; i < newSize - 1; i++) {
            float jitter = (float)((rng.nextDouble() * 2.0 - 1.0) * jitterFraction * idealStep);
            float targetLum = firstLum + i * idealStep + jitter;
            if (targetLum <= firstLum) {
               targetLum = firstLum + 0.01F;
            }

            if (targetLum >= lastLum) {
               targetLum = lastLum - 0.01F;
            }

            PaletteColor lower = this.get(0);
            PaletteColor upper = this.get(this.size() - 1);

            for (int j = 1; j < this.size(); j++) {
               if (this.get(j).luminance() >= targetLum) {
                  lower = this.get(j - 1);
                  upper = this.get(j);
                  break;
               }
            }

            float ratio = (targetLum - lower.luminance()) / (upper.luminance() - lower.luminance());
            PaletteColor mixed = new PaletteColor(lower.hcl().mixWith(upper.hcl(), ratio));
            newPalette.add(mixed);
         }

         newPalette.add(this.get(this.size() - 1));
         this.clear();
         this.addAll(newPalette);
      }
   }

   @Nullable
   public PaletteColor increaseUp() {
      assert this.size() >= 2;
      float averageDeltaLum = this.getAverageLuminanceStep();
      HCLColor lightest = this.getLightest().hcl();
      HCLColor secondLightest = this.get(this.size() - 2).hcl();
      return this.addNextColor(this.getNextColor(averageDeltaLum, lightest, secondLightest));
   }

   @Nullable
   public PaletteColor increaseDown() {
      assert this.size() >= 2;
      float averageDeltaLum = this.getAverageLuminanceStep();
      HCLColor darkest = this.getDarkest().hcl();
      HCLColor secondDarkest = this.get(1).hcl();
      return this.addNextColor(this.getNextColor(-averageDeltaLum, darkest, secondDarkest));
   }

   @Nullable
   private PaletteColor addNextColor(@Nullable HCLColor next) {
      if (next == null) {
         return null;
      }

      PaletteColor color = new PaletteColor(next);
      if (this.hasColor(color.value())) {
         return null;
      }

      int sizeBefore = this.size();
      this.addUnchecked(color);
      return this.size() > sizeBefore ? color : null;
   }

   private static boolean wasColorClipped(PaletteColor col) {
      RGBColor rgb = col.rgb();
      HCLColor hcl = col.hcl();
      int intValue = rgb.toInt();
      int rgbOnly = intValue & 16777215;
      boolean isWhite = rgbOnly == 16777215;
      boolean isBlack = rgbOnly == 0;
      return hcl.chroma() > 0.0F && (isWhite || isBlack);
   }

   @Nullable
   private HCLColor getNextColor(float lumIncrease, HCLColor source, HCLColor previous) {
      float newLum = source.luminance() + lumIncrease;
      if (!(newLum <= 0.0F) && !(newLum >= 1.0F)) {
         float h1 = source.hue();
         float c1 = source.chroma();
         float a1 = source.alpha();
         float h2 = previous.hue();
         float c2 = previous.chroma();
         float a2 = previous.alpha();
         float hueIncrease = (float)(-MthUtils.signedAngleDiff(h1 * Math.PI * 2.0, h2 * Math.PI * 2.0) / (Math.PI * 2));
         float newH = h1 + hueIncrease * 0.5F;

         while (newH < 0.0F) {
            newH++;
         }

         float newC = Math.max(0.0F, c1 + (c1 - c2) * 0.5F);
         float newA = a1 + (a1 - a2);
         return fitChromaInGamut(new HCLColor(newH, newC, newLum, newA));
      } else {
         return null;
      }
   }

   private static HCLColor fitChromaInGamut(HCLColor color) {
      HCLColor fitted = color;

      for (int i = 0; i < 12 && !isInGamut(fitted); i++) {
         fitted = fitted.withChroma(fitted.chroma() * 0.8F);
      }

      return fitted;
   }

   private static boolean isInGamut(HCLColor color) {
      return color.asRGB().asHCL().distTo(color) < 0.005F;
   }

   public static Palette merge(Palette... palettes) {
      Map<Integer, PaletteColor> map = new LinkedHashMap<>();

      for (Palette p : palettes) {
         for (PaletteColor c : p.getValues()) {
            PaletteColor existing = map.get(c.value());
            if (existing == null) {
               map.put(c.value(), c.copy());
            } else {
               existing.setOccurrence(existing.getOccurrence() + c.getOccurrence());
            }
         }
      }

      return new Palette(map.values());
   }

   public static <C extends BaseColor<C>> Palette ofColors(Collection<C> colors) {
      return new Palette(colors.stream().map(PaletteColor::new).collect(Collectors.toSet()));
   }

   public static <T extends BaseColor<T>> Palette fromArc(T light, T dark, int size) {
      List<BaseColor<T>> colors = new ArrayList<>();
      if (size <= 1) {
         throw new IllegalArgumentException("Size must be greater than one");
      }

      for (int i = 0; i < size; i++) {
         colors.add(dark.mixWith(light, i / (size - 1.0F)));
      }

      return new Palette(colors.stream().map(PaletteColor::new).collect(Collectors.toSet()));
   }

   public static Palette fromImage(TextureImage image) {
      return fromImage(image, null);
   }

   public static Palette fromImage(TextureImage image, @Nullable TextureImage mask) {
      return fromImage(image, mask, 0.005882353F);
   }

   public static Palette fromImage(TextureImage textureImage, @Nullable TextureImage textureMask, float tolerance) {
      List<Palette> palettes = fromAnimatedImage(textureImage, textureMask, 0.0F);
      Palette palette = merge(palettes.toArray(new Palette[0]));
      if (tolerance != 0.0F) {
         palette.updateTolerance(tolerance);
      }

      if (palette.isEmpty()) {
         throw new RuntimeException("Palette from image " + textureImage + " ended up being empty");
      } else {
         return palette;
      }
   }

   public static List<Palette> fromAnimatedImage(TextureImage image) {
      return fromAnimatedImage(image, null);
   }

   public static List<Palette> fromAnimatedImage(TextureImage image, @Nullable TextureImage mask) {
      return fromAnimatedImage(image, mask, 0.005882353F);
   }

   public static List<Palette> fromAnimatedImage(TextureImage textureImage, @Nullable TextureImage textureMask, float tolerance) {
      TextureImage mask = textureMask;
      if (mask != null && (mask.frameWidth() < textureImage.frameWidth() || mask.frameHeight() < textureImage.frameHeight())) {
         Moonlight.LOGGER
            .error(
               "fromAnimatedImage - Palette mask {} needs to be at least as large as the target image {}. You must alter the mask's frame size {}x{} to match the texture's frame size {}x{}",
               mask.debugPath,
               textureImage.debugPath,
               mask.frameWidth(),
               mask.frameHeight(),
               textureImage.frameWidth(),
               textureImage.frameHeight()
            );
         if (PlatHelper.isDev()) {
            throw new IllegalArgumentException("Palette mask " + mask.debugPath + " has invalid frame size");
         }

         mask = null;
      }

      TextureImage maskImage = mask;
      int maskFrames = mask == null ? 1 : mask.frameCount();
      List<Palette> palettes = new ArrayList<>();
      List<Int2ObjectMap<PaletteColor>> paletteBuilders = new ArrayList<>();
      textureImage.forEachPixel(pixel -> {
         int index = pixel.frameIndex();
         if (paletteBuilders.size() <= index) {
            paletteBuilders.add(new Int2ObjectOpenHashMap());
         }

         Int2ObjectMap<PaletteColor> builder = paletteBuilders.get(index);
         if (maskImage == null || ABGR32.alpha(maskImage.getFramePixel(index % maskFrames, pixel.frameX(), pixel.frameY())) == 0) {
            int color = pixel.getValue();
            if (ABGR32.alpha(color) != 0) {
               PaletteColor paletteColor = (PaletteColor)builder.get(color);
               if (paletteColor == null) {
                  paletteColor = new PaletteColor(color);
                  builder.put(color, paletteColor);
               }

               paletteColor.setOccurrence(paletteColor.getOccurrence() + 1);
            }
         }
      });

      for (Int2ObjectMap<PaletteColor> p : paletteBuilders) {
         Palette pal;
         if (p.isEmpty()) {
            pal = new Palette(new ArrayList<>());
         } else {
            pal = new Palette(p.values(), tolerance);
         }

         palettes.add(pal);
      }

      return palettes;
   }

   @NotNull
   @Override
   public Iterator<PaletteColor> iterator() {
      return new Palette.ItrWrapper();
   }

   @NotNull
   @Override
   public Object[] toArray() {
      return this.internal.toArray();
   }

   @NotNull
   @Override
   public <T> T[] toArray(@NotNull T[] a) {
      return (T[])this.internal.toArray(a);
   }

   @Override
   public boolean containsAll(@NotNull Collection<?> c) {
      return this.internal.containsAll(c);
   }

   @Deprecated
   @Override
   public boolean contains(Object o) {
      return this.internal.contains(o);
   }

   @Override
   public boolean retainAll(@NotNull Collection<?> c) {
      if (this.internal.retainAll(c)) {
         this.sort();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void clear() {
      this.internal.clear();
   }

   private class ItrWrapper implements Iterator<PaletteColor> {
      private final Iterator<PaletteColor> itr = Palette.this.internal.iterator();

      @Override
      public boolean hasNext() {
         return this.itr.hasNext();
      }

      public PaletteColor next() {
         return this.itr.next();
      }

      @Override
      public void remove() {
         this.itr.remove();
         Palette.this.sort();
      }
   }

   private static class RunningAverage {
      private PaletteColor single;
      private float l;
      private float a;
      private float b;
      private float alpha;
      private int count;
      private int occurrence;

      boolean isEmpty() {
         return this.count == 0;
      }

      void accept(PaletteColor color) {
         if (this.count == 0) {
            this.single = color;
         }

         LABColor lab = color.lab();
         this.l = this.l + lab.luminance();
         this.a = this.a + lab.a();
         this.b = this.b + lab.b();
         this.alpha = this.alpha + lab.alpha();
         this.occurrence = this.occurrence + color.getOccurrence();
         this.count++;
      }

      LABColor average() {
         return new LABColor(this.l / this.count, this.a / this.count, this.b / this.count, this.alpha / this.count);
      }

      PaletteColor collapse() {
         PaletteColor result = this.count == 1 ? this.single : new PaletteColor(this.average());
         result.setOccurrence(this.occurrence);
         this.l = this.a = this.b = this.alpha = 0.0F;
         this.count = 0;
         this.occurrence = 0;
         this.single = null;
         return result;
      }
   }
}

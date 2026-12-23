package dev.rilith.swinginglanterns.client.ui.widget;

import dev.rilith.swinginglanterns.client.ui.schema.Translator;
import dev.rilith.swinginglanterns.client.ui.schema.ValueFormat;
import dev.rilith.swinginglanterns.client.ui.schema.WeatherFadeStops;
import java.math.BigDecimal;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public class StopSlider extends SliderControl {
   private final StopSlider.Model stops;

   public StopSlider(StopSlider.Model stops) {
      super(new StopSlider.IndexModel(stops));
      this.stops = stops;
   }

   public StopSlider.Model stops() {
      return this.stops;
   }

   public static StopSlider.Model weatherFade(DoubleSupplier stored, DoubleConsumer store, Runnable beginGesture, Consumer<Boolean> endGesture) {
      return new StopSlider.WeatherFadeModel(stored, store, beginGesture, endGesture);
   }

   @Override
   protected String formatValue(UiContext ctx, float value, boolean current) {
      return current
         ? this.stops.currentText(this.separator(), ctx.platform())
         : this.stops.stopLabel(this.clampIndex(Math.round(value)), this.separator(), ctx.platform());
   }

   @Override
   protected int measureValueWidth(UiContext ctx) {
      int widest = 0;

      for (int i = 0; i < this.stops.count(); i++) {
         widest = Math.max(widest, ctx.textWidth(this.stops.stopLabel(i, this.separator(), ctx.platform())));
      }

      return widest + 4;
   }

   @Override
   protected String numberText(UiContext ctx) {
      return this.stops.numberText(this.separator());
   }

   @Override
   protected void commitNumber(double typed, UiContext ctx) {
      int index = this.clampIndex(this.stops.stopForTyped(typed));
      if (this.needsWrite(index)) {
         this.write(index);
      }

      ctx.playClick();
   }

   @Override
   protected int valueIdentity() {
      return Float.floatToIntBits(this.stops.storedValue());
   }

   @Override
   protected boolean needsWrite(float value) {
      return this.stops.stopIndex() != this.clampIndex(Math.round(value));
   }

   private int clampIndex(int index) {
      return Math.max(0, Math.min(this.stops.count() - 1, index));
   }

   private static final class IndexModel implements SliderControl.Model {
      private final StopSlider.Model stops;

      IndexModel(StopSlider.Model stops) {
         if (stops == null) {
            throw new NullPointerException("stops");
         }

         if (stops.count() < 2) {
            throw new IllegalArgumentException("a stop slider needs at least two stops");
         }

         this.stops = stops;
      }

      @Override
      public float get() {
         return this.stops.nearestStop();
      }

      @Override
      public void set(float value) {
         this.stops.select(Math.max(0, Math.min(this.stops.count() - 1, Math.round(value))));
      }

      @Override
      public float min() {
         return 0.0F;
      }

      @Override
      public float max() {
         return this.stops.count() - 1;
      }

      @Override
      public float step() {
         return 1.0F;
      }

      @Override
      public float defaultValue() {
         return this.stops.defaultIndex();
      }

      @Override
      public ValueFormat format() {
         return ValueFormat.plain(0);
      }

      @Override
      public float snap(float value) {
         return Float.isNaN(value) ? 0.0F : Math.max(0, Math.min(this.stops.count() - 1, Math.round(value)));
      }

      @Override
      public boolean atDefault() {
         return this.stops.stopIndex() == this.stops.defaultIndex();
      }

      @Override
      public void beginGesture() {
         this.stops.beginGesture();
      }

      @Override
      public void endGesture(boolean committed) {
         this.stops.endGesture(committed);
      }
   }

   public interface Model {
      int count();

      int stopIndex();

      int nearestStop();

      void select(int var1);

      int defaultIndex();

      String stopLabel(int var1, String var2, Translator var3);

      String currentText(String var1, Translator var2);

      String numberText(String var1);

      int stopForTyped(double var1);

      float storedValue();

      default void beginGesture() {
      }

      default void endGesture(boolean committed) {
      }
   }

   private static final class WeatherFadeModel implements StopSlider.Model {
      private final DoubleSupplier stored;
      private final DoubleConsumer store;
      private final Runnable beginGesture;
      private final Consumer<Boolean> endGesture;

      WeatherFadeModel(DoubleSupplier stored, DoubleConsumer store, Runnable beginGesture, Consumer<Boolean> endGesture) {
         if (stored != null && store != null) {
            this.stored = stored;
            this.store = store;
            this.beginGesture = beginGesture;
            this.endGesture = endGesture;
         } else {
            throw new NullPointerException("getter and setter are required");
         }
      }

      @Override
      public int count() {
         return WeatherFadeStops.COUNT;
      }

      @Override
      public int stopIndex() {
         return WeatherFadeStops.stopIndexFor(this.stored.getAsDouble());
      }

      @Override
      public int nearestStop() {
         return WeatherFadeStops.nearestStop(this.stored.getAsDouble());
      }

      @Override
      public void select(int index) {
         this.store.accept(WeatherFadeStops.storedValue(index));
      }

      @Override
      public int defaultIndex() {
         return 4;
      }

      @Override
      public String stopLabel(int index, String separator, Translator tr) {
         return WeatherFadeStops.label(index, separator, tr);
      }

      @Override
      public String currentText(String separator, Translator tr) {
         return WeatherFadeStops.format(this.stored.getAsDouble(), separator, tr);
      }

      @Override
      public String numberText(String separator) {
         int stop = this.stopIndex();
         if (stop >= 0) {
            double seconds = WeatherFadeStops.labelSeconds(stop);
            int decimals = Math.max(0, BigDecimal.valueOf(seconds).stripTrailingZeros().scale());
            return ValueFormat.number(seconds, decimals, separator);
         } else {
            return ValueFormat.number(WeatherFadeStops.settleSeconds(this.stored.getAsDouble()), 2, separator);
         }
      }

      @Override
      public int stopForTyped(double typed) {
         return WeatherFadeStops.nearestStopForSeconds(typed);
      }

      @Override
      public float storedValue() {
         return (float)this.stored.getAsDouble();
      }

      @Override
      public void beginGesture() {
         if (this.beginGesture != null) {
            this.beginGesture.run();
         }
      }

      @Override
      public void endGesture(boolean committed) {
         if (this.endGesture != null) {
            this.endGesture.accept(committed);
         }
      }
   }
}

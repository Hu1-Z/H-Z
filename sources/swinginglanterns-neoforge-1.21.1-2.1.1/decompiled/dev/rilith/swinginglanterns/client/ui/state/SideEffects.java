package dev.rilith.swinginglanterns.client.ui.state;

import dev.rilith.swinginglanterns.client.ui.core.UiPlatform;
import dev.rilith.swinginglanterns.client.ui.schema.Binding;
import java.util.List;

public final class SideEffects {
   public static final long REBUILD_DEBOUNCE_MS = 250L;
   private final UiPlatform platform;
   private final Binding[] rebuildRows;
   private final double[] built;
   private final double[] seen;
   private final double[] now;
   private int eventDepth;
   private boolean changed;
   private boolean rebuildWaiting;
   private long rebuildAtMs;
   private int rebuildsFired;

   public SideEffects(UiPlatform platform, List<Binding> rebuildRows) {
      this.platform = platform;
      this.rebuildRows = rebuildRows.toArray(new Binding[0]);
      this.built = new double[this.rebuildRows.length];
      this.seen = new double[this.rebuildRows.length];
      this.now = new double[this.rebuildRows.length];
      this.read(this.built);
      System.arraycopy(this.built, 0, this.seen, 0, this.built.length);
   }

   public void beginEvent() {
      this.eventDepth++;
   }

   public void endEvent() {
      if (this.eventDepth != 0) {
         this.eventDepth--;
         if (this.eventDepth == 0) {
            this.flush();
         }
      }
   }

   public void changed() {
      this.changed = true;
      if (this.eventDepth == 0) {
         this.flush();
      }
   }

   public void tick() {
      if (this.rebuildWaiting && this.platform.millis() >= this.rebuildAtMs) {
         this.fire();
      }
   }

   public void flushNow() {
      this.eventDepth = 0;
      this.flush();
      if (this.rebuildWaiting) {
         this.fire();
      }
   }

   public boolean rebuildWaiting() {
      return this.rebuildWaiting;
   }

   public int rebuildsFired() {
      return this.rebuildsFired;
   }

   private void flush() {
      if (this.changed) {
         this.changed = false;
         this.read(this.now);
         if (differs(this.now, this.seen)) {
            System.arraycopy(this.now, 0, this.seen, 0, this.now.length);
            if (differs(this.now, this.built)) {
               this.rebuildWaiting = true;
               this.rebuildAtMs = this.platform.millis() + 250L;
            } else {
               this.rebuildWaiting = false;
            }
         }
      }
   }

   private void fire() {
      this.rebuildWaiting = false;
      this.read(this.now);
      if (differs(this.now, this.built)) {
         if (this.platform.inWorld()) {
            this.platform.rebuildChunks();
            this.rebuildsFired++;
         }

         System.arraycopy(this.now, 0, this.built, 0, this.now.length);
         System.arraycopy(this.now, 0, this.seen, 0, this.now.length);
      }
   }

   private void read(double[] into) {
      for (int i = 0; i < this.rebuildRows.length; i++) {
         into[i] = valueOf(this.rebuildRows[i]);
      }
   }

   static double valueOf(Binding binding) {
      return switch (binding.kind()) {
         case NUMBER -> binding.getNumber();
         case TOGGLE -> binding.getBoolean() ? 1.0 : 0.0;
         case CHOICE -> {
            Enum<?> choice = binding.getChoice();
            yield choice != null ? choice.ordinal() : -1.0;
         }
      };
   }

   private static boolean differs(double[] a, double[] b) {
      for (int i = 0; i < a.length; i++) {
         if (Double.compare(a[i], b[i]) != 0) {
            return true;
         }
      }

      return false;
   }
}

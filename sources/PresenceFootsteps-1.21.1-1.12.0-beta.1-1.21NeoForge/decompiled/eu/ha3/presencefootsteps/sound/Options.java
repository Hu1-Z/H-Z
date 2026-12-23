package eu.ha3.presencefootsteps.sound;

import eu.ha3.presencefootsteps.PresenceFootsteps;

public interface Options {
   Options EMPTY = new Options() {
      @Override
      public boolean containsKey(String option) {
         return false;
      }

      @Override
      public float get(String option) {
         return 0.0F;
      }
   };
   Options WET_VOLUME_OPTIONS = ofGetter("volume_percentage", () -> PresenceFootsteps.getInstance().config.wetSoundsVolume.getPercentage());
   Options FOLIAGE_VOLUME_OPTIONS = ofGetter("volume_percentage", () -> PresenceFootsteps.getInstance().config.foliageSoundsVolume.getPercentage());

   static Options singular(String key, float value) {
      return ofGetter(key, () -> value);
   }

   static Options ofGetter(final String key, final Options.FloatSupplier value) {
      return new Options() {
         @Override
         public boolean containsKey(String option) {
            return key.equals(option);
         }

         @Override
         public float get(String option) {
            return this.containsKey(option) ? value.get() : 0.0F;
         }
      };
   }

   boolean containsKey(String var1);

   float get(String var1);

   default float getOrDefault(String option, float defaultValue) {
      return this.containsKey(option) ? this.get(option) : defaultValue;
   }

   default Options and(final Options other) {
      final Options self = this;
      return self == EMPTY ? other : new Options() {
         @Override
         public boolean containsKey(String o) {
            return other.containsKey(o) || self.containsKey(o);
         }

         @Override
         public float get(String o) {
            return other.containsKey(o) ? other.get(o) : self.get(o);
         }
      };
   }

   interface FloatSupplier {
      float get();
   }
}

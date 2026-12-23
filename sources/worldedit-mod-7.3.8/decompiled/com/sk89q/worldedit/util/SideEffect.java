package com.sk89q.worldedit.util;

import java.util.Locale;

public enum SideEffect {
   LIGHTING(SideEffect.State.ON, true),
   NEIGHBORS(SideEffect.State.ON, true),
   UPDATE(SideEffect.State.ON, true),
   VALIDATION(SideEffect.State.OFF, true),
   ENTITY_AI(SideEffect.State.OFF, true),
   EVENTS(SideEffect.State.OFF, true),
   POI_UPDATE(SideEffect.State.ON, false),
   NETWORK(SideEffect.State.ON, false);

   private final String displayName = "worldedit.sideeffect." + this.name().toLowerCase(Locale.US);
   private final String description = "worldedit.sideeffect." + this.name().toLowerCase(Locale.US) + ".description";
   private final SideEffect.State defaultValue;
   private final boolean exposed;

   SideEffect(SideEffect.State defaultValue, boolean exposed) {
      this.defaultValue = defaultValue;
      this.exposed = exposed;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getDescription() {
      return this.description;
   }

   public SideEffect.State getDefaultValue() {
      return this.defaultValue;
   }

   public boolean isExposed() {
      return this.exposed;
   }

   public enum State {
      OFF,
      ON,
      DELAYED;

      private final String displayName = "worldedit.sideeffect.state." + this.name().toLowerCase(Locale.US);

      public String getDisplayName() {
         return this.displayName;
      }
   }
}

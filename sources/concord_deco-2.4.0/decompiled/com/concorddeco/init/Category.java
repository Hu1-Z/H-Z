package com.concorddeco.init;

public enum Category {
   FLAGS("flags"),
   SIGNS("signs"),
   CRATES("crates"),
   AMMO("ammo"),
   SUPPLIES("supplies"),
   FURNITURE("furniture"),
   FORTIFICATIONS("fortifications"),
   BUILDING("building"),
   OPTICS("optics"),
   DECOR("decor"),
   PAINTINGS("paintings"),
   UTILITY("utility");

   private final String folder;

   Category(String folder) {
      this.folder = folder;
   }

   public String folder() {
      return this.folder;
   }
}

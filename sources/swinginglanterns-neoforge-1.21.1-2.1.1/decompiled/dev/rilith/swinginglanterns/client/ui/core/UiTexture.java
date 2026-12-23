package dev.rilith.swinginglanterns.client.ui.core;

public final class UiTexture {
   private final String namespace;
   private final String path;
   private final int width;
   private final int height;
   private Object adapterHandle;

   private UiTexture(String namespace, String path, int width, int height) {
      if (width > 0 && height > 0) {
         this.namespace = namespace;
         this.path = path;
         this.width = width;
         this.height = height;
      } else {
         throw new IllegalArgumentException("texture size must be positive: " + width + "x" + height);
      }
   }

   public static UiTexture of(String id, int width, int height) {
      int colon = id.indexOf(58);
      return colon < 0 ? new UiTexture("minecraft", id, width, height) : new UiTexture(id.substring(0, colon), id.substring(colon + 1), width, height);
   }

   public static UiTexture whole(String id) {
      return of(id, 1, 1);
   }

   public String namespace() {
      return this.namespace;
   }

   public String path() {
      return this.path;
   }

   public String id() {
      return this.namespace + ":" + this.path;
   }

   public int width() {
      return this.width;
   }

   public int height() {
      return this.height;
   }

   public Object adapterHandle() {
      return this.adapterHandle;
   }

   public void setAdapterHandle(Object handle) {
      this.adapterHandle = handle;
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof UiTexture t && t.width == this.width && t.height == this.height && t.namespace.equals(this.namespace) && t.path.equals(this.path);
   }

   @Override
   public int hashCode() {
      return (this.namespace.hashCode() * 31 + this.path.hashCode()) * 31 + this.width * 7919 + this.height;
   }

   @Override
   public String toString() {
      return this.id() + " (" + this.width + "x" + this.height + ")";
   }
}

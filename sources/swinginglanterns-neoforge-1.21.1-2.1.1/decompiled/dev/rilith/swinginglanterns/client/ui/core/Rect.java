package dev.rilith.swinginglanterns.client.ui.core;

public record Rect(int x, int y, int w, int h) {
   public static final Rect EMPTY = new Rect(0, 0, 0, 0);

   public Rect {
      w = Math.max(0, w);
      h = Math.max(0, h);
   }

   public static Rect ofCorners(int x0, int y0, int x1, int y1) {
      return new Rect(x0, y0, x1 - x0, y1 - y0);
   }

   public int right() {
      return this.x + this.w;
   }

   public int bottom() {
      return this.y + this.h;
   }

   public int centerX() {
      return this.x + this.w / 2;
   }

   public int centerY() {
      return this.y + this.h / 2;
   }

   public boolean isEmpty() {
      return this.w <= 0 || this.h <= 0;
   }

   public boolean contains(double px, double py) {
      return px >= this.x && py >= this.y && px < this.x + this.w && py < this.y + this.h;
   }

   public Rect inset(int d) {
      return this.inset(d, d, d, d);
   }

   public Rect inset(int left, int top, int right, int bottom) {
      return new Rect(this.x + left, this.y + top, this.w - left - right, this.h - top - bottom);
   }

   public Rect offset(int dx, int dy) {
      return new Rect(this.x + dx, this.y + dy, this.w, this.h);
   }

   public Rect withWidth(int width) {
      return new Rect(this.x, this.y, width, this.h);
   }

   public Rect withHeight(int height) {
      return new Rect(this.x, this.y, this.w, height);
   }

   public Rect intersect(Rect other) {
      int x0 = Math.max(this.x, other.x);
      int y0 = Math.max(this.y, other.y);
      int x1 = Math.min(this.right(), other.right());
      int y1 = Math.min(this.bottom(), other.bottom());
      return x1 > x0 && y1 > y0 ? new Rect(x0, y0, x1 - x0, y1 - y0) : new Rect(this.x, this.y, 0, 0);
   }
}

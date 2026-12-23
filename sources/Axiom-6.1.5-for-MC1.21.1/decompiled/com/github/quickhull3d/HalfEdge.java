package com.github.quickhull3d;

class HalfEdge {
   protected Vertex vertex;
   protected Face face;
   protected HalfEdge next;
   protected HalfEdge prev;
   protected HalfEdge opposite;

   public HalfEdge(Vertex v, Face f) {
      this.vertex = v;
      this.face = f;
   }

   public HalfEdge() {
   }

   public void setNext(HalfEdge edge) {
      this.next = edge;
   }

   public HalfEdge getNext() {
      return this.next;
   }

   public void setPrev(HalfEdge edge) {
      this.prev = edge;
   }

   public HalfEdge getPrev() {
      return this.prev;
   }

   public Face getFace() {
      return this.face;
   }

   public HalfEdge getOpposite() {
      return this.opposite;
   }

   public void setOpposite(HalfEdge edge) {
      this.opposite = edge;
      edge.opposite = this;
   }

   public Vertex head() {
      return this.vertex;
   }

   public Vertex tail() {
      return this.prev != null ? this.prev.vertex : null;
   }

   public Face oppositeFace() {
      return this.opposite != null ? this.opposite.face : null;
   }

   public String getVertexString() {
      return this.tail() != null ? "" + this.tail().index + "-" + this.head().index : "?-" + this.head().index;
   }

   public double length() {
      return this.tail() != null ? this.head().pnt.distance(this.tail().pnt) : -1.0;
   }

   public double lengthSquared() {
      return this.tail() != null ? this.head().pnt.distanceSquared(this.tail().pnt) : -1.0;
   }
}

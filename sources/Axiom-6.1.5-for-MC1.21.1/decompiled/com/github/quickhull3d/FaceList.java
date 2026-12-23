package com.github.quickhull3d;

class FaceList {
   private Face head;
   private Face tail;

   public void clear() {
      this.head = this.tail = null;
   }

   public void add(Face vtx) {
      if (this.head == null) {
         this.head = vtx;
      } else {
         this.tail.next = vtx;
      }

      vtx.next = null;
      this.tail = vtx;
   }

   public Face first() {
      return this.head;
   }

   public boolean isEmpty() {
      return this.head == null;
   }
}

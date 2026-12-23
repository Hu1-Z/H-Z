package com.github.quickhull3d;

class Face {
   protected static final int DELETED = 3;
   protected static final int NON_CONVEX = 2;
   protected static final int VISIBLE = 1;
   protected double area;
   protected HalfEdge he0;
   protected int index;
   protected int mark = 1;
   protected Face next;
   protected int numVerts;
   protected Vertex outside;
   protected double planeOffset;
   private Point3d centroid;
   private Vector3d normal = new Vector3d();

   public Face() {
      this.centroid = new Point3d();
      this.mark = 1;
   }

   public static Face create(Vertex[] vtxArray, int[] indices) {
      Face face = new Face();
      HalfEdge hePrev = null;

      for (int i = 0; i < indices.length; i++) {
         HalfEdge he = new HalfEdge(vtxArray[indices[i]], face);
         if (hePrev != null) {
            he.setPrev(hePrev);
            hePrev.setNext(he);
         } else {
            face.he0 = he;
         }

         hePrev = he;
      }

      face.he0.setPrev(hePrev);
      hePrev.setNext(face.he0);
      face.computeNormalAndCentroid();
      return face;
   }

   public static Face createTriangle(Vertex v0, Vertex v1, Vertex v2) {
      return createTriangle(v0, v1, v2, 0.0);
   }

   public static Face createTriangle(Vertex v0, Vertex v1, Vertex v2, double minArea) {
      Face face = new Face();
      HalfEdge he0 = new HalfEdge(v0, face);
      HalfEdge he1 = new HalfEdge(v1, face);
      HalfEdge he2 = new HalfEdge(v2, face);
      he0.prev = he2;
      he0.next = he1;
      he1.prev = he0;
      he1.next = he2;
      he2.prev = he1;
      he2.next = he0;
      face.he0 = he0;
      face.computeNormalAndCentroid(minArea);
      return face;
   }

   public void computeCentroid(Point3d centroid) {
      centroid.setZero();
      HalfEdge he = this.he0;

      do {
         centroid.add(he.head().pnt);
         he = he.next;
      } while (he != this.he0);

      centroid.scale(1.0 / this.numVerts);
   }

   public void computeNormal(Vector3d normal) {
      HalfEdge he1 = this.he0.next;
      HalfEdge he2 = he1.next;
      Point3d p0 = this.he0.head().pnt;
      Point3d p2 = he1.head().pnt;
      double d2x = p2.x - p0.x;
      double d2y = p2.y - p0.y;
      double d2z = p2.z - p0.z;
      normal.setZero();

      for (this.numVerts = 2; he2 != this.he0; this.numVerts++) {
         double d1x = d2x;
         double d1y = d2y;
         double d1z = d2z;
         p2 = he2.head().pnt;
         d2x = p2.x - p0.x;
         d2y = p2.y - p0.y;
         d2z = p2.z - p0.z;
         normal.x += d1y * d2z - d1z * d2y;
         normal.y += d1z * d2x - d1x * d2z;
         normal.z += d1x * d2y - d1y * d2x;
         he2 = he2.next;
      }

      this.area = normal.norm();
      normal.scale(1.0 / this.area);
   }

   public void computeNormal(Vector3d normal, double minArea) {
      this.computeNormal(normal);
      if (this.area < minArea) {
         HalfEdge hedgeMax = null;
         double lenSqrMax = 0.0;
         HalfEdge hedge = this.he0;

         do {
            double lenSqr = hedge.lengthSquared();
            if (lenSqr > lenSqrMax) {
               hedgeMax = hedge;
               lenSqrMax = lenSqr;
            }

            hedge = hedge.next;
         } while (hedge != this.he0);

         Point3d p2 = hedgeMax.head().pnt;
         Point3d p1 = hedgeMax.tail().pnt;
         double lenMax = Math.sqrt(lenSqrMax);
         double ux = (p2.x - p1.x) / lenMax;
         double uy = (p2.y - p1.y) / lenMax;
         double uz = (p2.z - p1.z) / lenMax;
         double dot = normal.x * ux + normal.y * uy + normal.z * uz;
         normal.x -= dot * ux;
         normal.y -= dot * uy;
         normal.z -= dot * uz;
         normal.normalize();
      }
   }

   public double distanceToPlane(Point3d p) {
      return this.normal.x * p.x + this.normal.y * p.y + this.normal.z * p.z - this.planeOffset;
   }

   public HalfEdge findEdge(Vertex vt, Vertex vh) {
      HalfEdge he = this.he0;

      while (he.head() != vh || he.tail() != vt) {
         he = he.next;
         if (he == this.he0) {
            return null;
         }
      }

      return he;
   }

   public Point3d getCentroid() {
      return this.centroid;
   }

   public HalfEdge getEdge(int i) {
      HalfEdge he = this.he0;

      while (i > 0) {
         he = he.next;
         i--;
      }

      while (i < 0) {
         he = he.prev;
         i++;
      }

      return he;
   }

   public HalfEdge getFirstEdge() {
      return this.he0;
   }

   public Vector3d getNormal() {
      return this.normal;
   }

   public void getVertexIndices(int[] idxs) {
      HalfEdge he = this.he0;
      int i = 0;

      do {
         idxs[i++] = he.head().index;
         he = he.next;
      } while (he != this.he0);
   }

   public String getVertexString() {
      String s = null;
      HalfEdge he = this.he0;

      do {
         if (s == null) {
            s = "" + he.head().index;
         } else {
            s = s + " " + he.head().index;
         }

         he = he.next;
      } while (he != this.he0);

      return s;
   }

   public int mergeAdjacentFace(HalfEdge hedgeAdj, Face[] discarded) {
      Face oppFace = hedgeAdj.oppositeFace();
      int numDiscarded = 0;
      discarded[numDiscarded++] = oppFace;
      oppFace.mark = 3;
      HalfEdge hedgeOpp = hedgeAdj.getOpposite();
      HalfEdge hedgeAdjPrev = hedgeAdj.prev;
      HalfEdge hedgeAdjNext = hedgeAdj.next;
      HalfEdge hedgeOppPrev = hedgeOpp.prev;

      HalfEdge hedgeOppNext;
      for (hedgeOppNext = hedgeOpp.next; hedgeAdjPrev.oppositeFace() == oppFace; hedgeOppNext = hedgeOppNext.next) {
         hedgeAdjPrev = hedgeAdjPrev.prev;
      }

      while (hedgeAdjNext.oppositeFace() == oppFace) {
         hedgeOppPrev = hedgeOppPrev.prev;
         hedgeAdjNext = hedgeAdjNext.next;
      }

      for (HalfEdge hedge = hedgeOppNext; hedge != hedgeOppPrev.next; hedge = hedge.next) {
         hedge.face = this;
      }

      if (hedgeAdj == this.he0) {
         this.he0 = hedgeAdjNext;
      }

      Face discardedFace = this.connectHalfEdges(hedgeOppPrev, hedgeAdjNext);
      if (discardedFace != null) {
         discarded[numDiscarded++] = discardedFace;
      }

      discardedFace = this.connectHalfEdges(hedgeAdjPrev, hedgeOppNext);
      if (discardedFace != null) {
         discarded[numDiscarded++] = discardedFace;
      }

      this.computeNormalAndCentroid();
      this.checkConsistency();
      return numDiscarded;
   }

   public int numVertices() {
      return this.numVerts;
   }

   public void triangulate(FaceList newFaces, double minArea) {
      if (this.numVertices() >= 4) {
         Vertex v0 = this.he0.head();
         Face prevFace = null;
         HalfEdge hedge = this.he0.next;
         HalfEdge oppPrev = hedge.opposite;
         Face face0 = null;

         for (HalfEdge var10 = hedge.next; var10 != this.he0.prev; var10 = var10.next) {
            Face face = createTriangle(v0, var10.prev.head(), var10.head(), minArea);
            face.he0.next.setOpposite(oppPrev);
            face.he0.prev.setOpposite(var10.opposite);
            oppPrev = face.he0;
            newFaces.add(face);
            if (face0 == null) {
               face0 = face;
            }
         }

         hedge = new HalfEdge(this.he0.prev.prev.head(), this);
         hedge.setOpposite(oppPrev);
         hedge.prev = this.he0;
         hedge.prev.next = hedge;
         hedge.next = this.he0.prev;
         hedge.next.prev = hedge;
         this.computeNormalAndCentroid(minArea);
         this.checkConsistency();

         for (Face face = face0; face != null; face = face.next) {
            face.checkConsistency();
         }
      }
   }

   private double areaSquared(HalfEdge hedge0, HalfEdge hedge1) {
      Point3d p0 = hedge0.tail().pnt;
      Point3d p1 = hedge0.head().pnt;
      Point3d p2 = hedge1.head().pnt;
      double dx1 = p1.x - p0.x;
      double dy1 = p1.y - p0.y;
      double dz1 = p1.z - p0.z;
      double dx2 = p2.x - p0.x;
      double dy2 = p2.y - p0.y;
      double dz2 = p2.z - p0.z;
      double x = dy1 * dz2 - dz1 * dy2;
      double y = dz1 * dx2 - dx1 * dz2;
      double z = dx1 * dy2 - dy1 * dx2;
      return x * x + y * y + z * z;
   }

   private void computeNormalAndCentroid() {
      this.computeNormal(this.normal);
      this.computeCentroid(this.centroid);
      this.planeOffset = this.normal.dot(this.centroid);
      int numv = 0;
      HalfEdge he = this.he0;

      do {
         numv++;
         he = he.next;
      } while (he != this.he0);

      if (numv != this.numVerts) {
         throw new InternalErrorException("face " + this.getVertexString() + " numVerts=" + this.numVerts + " should be " + numv);
      }
   }

   private void computeNormalAndCentroid(double minArea) {
      this.computeNormal(this.normal, minArea);
      this.computeCentroid(this.centroid);
      this.planeOffset = this.normal.dot(this.centroid);
   }

   private Face connectHalfEdges(HalfEdge hedgePrev, HalfEdge hedge) {
      Face discardedFace = null;
      if (hedgePrev.oppositeFace() == hedge.oppositeFace()) {
         Face oppFace = hedge.oppositeFace();
         if (hedgePrev == this.he0) {
            this.he0 = hedge;
         }

         HalfEdge hedgeOpp;
         if (oppFace.numVertices() == 3) {
            hedgeOpp = hedge.getOpposite().prev.getOpposite();
            oppFace.mark = 3;
            discardedFace = oppFace;
         } else {
            hedgeOpp = hedge.getOpposite().next;
            if (oppFace.he0 == hedgeOpp.prev) {
               oppFace.he0 = hedgeOpp;
            }

            hedgeOpp.prev = hedgeOpp.prev.prev;
            hedgeOpp.prev.next = hedgeOpp;
         }

         hedge.prev = hedgePrev.prev;
         hedge.prev.next = hedge;
         hedge.opposite = hedgeOpp;
         hedgeOpp.opposite = hedge;
         oppFace.computeNormalAndCentroid();
      } else {
         hedgePrev.next = hedge;
         hedge.prev = hedgePrev;
      }

      return discardedFace;
   }

   void checkConsistency() {
      HalfEdge hedge = this.he0;
      double maxd = 0.0;
      int numv = 0;
      if (this.numVerts < 3) {
         throw new InternalErrorException("degenerate face: " + this.getVertexString());
      }

      do {
         HalfEdge hedgeOpp = hedge.getOpposite();
         if (hedgeOpp == null) {
            throw new InternalErrorException("face " + this.getVertexString() + ": " + "unreflected half edge " + hedge.getVertexString());
         }

         if (hedgeOpp.getOpposite() != hedge) {
            throw new InternalErrorException(
               "face "
                  + this.getVertexString()
                  + ": "
                  + "opposite half edge "
                  + hedgeOpp.getVertexString()
                  + " has opposite "
                  + hedgeOpp.getOpposite().getVertexString()
            );
         }

         if (hedgeOpp.head() != hedge.tail() || hedge.head() != hedgeOpp.tail()) {
            throw new InternalErrorException(
               "face " + this.getVertexString() + ": " + "half edge " + hedge.getVertexString() + " reflected by " + hedgeOpp.getVertexString()
            );
         }

         Face oppFace = hedgeOpp.face;
         if (oppFace == null) {
            throw new InternalErrorException("face " + this.getVertexString() + ": " + "no face on half edge " + hedgeOpp.getVertexString());
         }

         if (oppFace.mark == 3) {
            throw new InternalErrorException("face " + this.getVertexString() + ": " + "opposite face " + oppFace.getVertexString() + " not on hull");
         }

         double d = Math.abs(this.distanceToPlane(hedge.head().pnt));
         if (d > maxd) {
            maxd = d;
         }

         numv++;
         hedge = hedge.next;
      } while (hedge != this.he0);

      if (numv != this.numVerts) {
         throw new InternalErrorException("face " + this.getVertexString() + " numVerts=" + this.numVerts + " should be " + numv);
      }
   }
}

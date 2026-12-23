package com.github.quickhull3d;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.StreamTokenizer;
import java.util.Iterator;
import java.util.Vector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QuickHull3D {
   private static Logger LOG = LoggerFactory.getLogger(QuickHull3D.class);
   public static final int CLOCKWISE = 1;
   public static final int INDEXED_FROM_ONE = 2;
   public static final int INDEXED_FROM_ZERO = 4;
   public static final int POINT_RELATIVE = 8;
   public static final double AUTOMATIC_TOLERANCE = -1.0;
   protected int findIndex = -1;
   protected double charLength;
   protected Vertex[] pointBuffer = new Vertex[0];
   protected int[] vertexPointIndices = new int[0];
   private Face[] discardedFaces = new Face[3];
   private Vertex[] maxVtxs = new Vertex[3];
   private Vertex[] minVtxs = new Vertex[3];
   protected Vector faces = new Vector(16);
   protected Vector horizon = new Vector(16);
   private FaceList newFaces = new FaceList();
   private VertexList unclaimed = new VertexList();
   private VertexList claimed = new VertexList();
   protected int numVertices;
   protected int numFaces;
   protected int numPoints;
   protected double explicitTolerance = -1.0;
   protected double tolerance;
   private static final double DOUBLE_PREC = 2.220446E-16F;
   private static final int NONCONVEX_WRT_LARGER_FACE = 1;
   private static final int NONCONVEX = 2;

   public double getDistanceTolerance() {
      return this.tolerance;
   }

   public void setExplicitDistanceTolerance(double tol) {
      this.explicitTolerance = tol;
   }

   public double getExplicitDistanceTolerance() {
      return this.explicitTolerance;
   }

   private void addPointToFace(Vertex vtx, Face face) {
      vtx.face = face;
      if (face.outside == null) {
         this.claimed.add(vtx);
      } else {
         this.claimed.insertBefore(vtx, face.outside);
      }

      face.outside = vtx;
   }

   private void removePointFromFace(Vertex vtx, Face face) {
      if (vtx == face.outside) {
         if (vtx.next != null && vtx.next.face == face) {
            face.outside = vtx.next;
         } else {
            face.outside = null;
         }
      }

      this.claimed.delete(vtx);
   }

   private Vertex removeAllPointsFromFace(Face face) {
      if (face.outside == null) {
         return null;
      }

      Vertex end = face.outside;

      while (end.next != null && end.next.face == face) {
         end = end.next;
      }

      this.claimed.delete(face.outside, end);
      end.next = null;
      return face.outside;
   }

   public QuickHull3D() {
   }

   public QuickHull3D(double[] coords) throws IllegalArgumentException {
      this.build(coords, coords.length / 3);
   }

   public QuickHull3D(Point3d[] points) throws IllegalArgumentException {
      this.build(points, points.length);
   }

   private HalfEdge findHalfEdge(Vertex tail, Vertex head) {
      Iterator it = this.faces.iterator();

      while (it.hasNext()) {
         HalfEdge he = ((Face)it.next()).findEdge(tail, head);
         if (he != null) {
            return he;
         }
      }

      return null;
   }

   protected void setHull(double[] coords, int nump, int[][] faceIndices, int numf) {
      this.initBuffers(nump);
      this.setPoints(coords, nump);
      this.computeMaxAndMin();

      for (int i = 0; i < numf; i++) {
         Face face = Face.create(this.pointBuffer, faceIndices[i]);
         HalfEdge he = face.he0;

         do {
            HalfEdge heOpp = this.findHalfEdge(he.head(), he.tail());
            if (heOpp != null) {
               he.setOpposite(heOpp);
            }

            he = he.next;
         } while (he != face.he0);

         this.faces.add(face);
      }
   }

   private void printQhullErrors(Process proc) throws IOException {
      boolean wrote = false;
      InputStream es = proc.getErrorStream();
      StringBuffer error = new StringBuffer();

      while (es.available() > 0) {
         error.append((char)es.read());
         wrote = true;
      }

      if (wrote) {
         error.append(" ");
         LOG.error(error.toString());
      }
   }

   protected void setFromQhull(double[] coords, int nump, boolean triangulate) {
      String commandStr = "./qhull i";
      if (triangulate) {
         commandStr = commandStr + " -Qt";
      }

      try {
         Process proc = Runtime.getRuntime().exec(commandStr);
         PrintStream ps = new PrintStream(proc.getOutputStream());
         StreamTokenizer stok = new StreamTokenizer(new InputStreamReader(proc.getInputStream()));
         ps.println("3 " + nump);

         for (int i = 0; i < nump; i++) {
            ps.println(coords[i * 3 + 0] + " " + coords[i * 3 + 1] + " " + coords[i * 3 + 2]);
         }

         ps.flush();
         ps.close();
         Vector indexList = new Vector(3);
         stok.eolIsSignificant(true);
         this.printQhullErrors(proc);

         do {
            stok.nextToken();
         } while (stok.sval == null || !stok.sval.startsWith("MERGEexact"));

         for (int i = 0; i < 4; i++) {
            stok.nextToken();
         }

         if (stok.ttype != -2) {
            throw new IllegalArgumentException("Expecting number of faces");
         }

         int numf = (int)stok.nval;
         stok.nextToken();
         int[][] faceIndices = new int[numf][];

         for (int i = 0; i < numf; i++) {
            indexList.clear();

            while (stok.nextToken() != 10) {
               if (stok.ttype != -2) {
                  throw new IllegalArgumentException("Expecting face index");
               }

               indexList.add(0, new Integer((int)stok.nval));
            }

            faceIndices[i] = new int[indexList.size()];
            int k = 0;
            Iterator it = indexList.iterator();

            while (it.hasNext()) {
               faceIndices[i][k++] = (Integer)it.next();
            }
         }

         this.setHull(coords, nump, faceIndices, numf);
      } catch (Exception e) {
         throw new IllegalStateException("problem during hull calculation", e);
      }
   }

   private void printPoints(PrintStream ps) {
      for (int i = 0; i < this.numPoints; i++) {
         Point3d pnt = this.pointBuffer[i].pnt;
         ps.println(pnt.x + ", " + pnt.y + ", " + pnt.z + ",");
      }
   }

   public void build(double[] coords) throws IllegalArgumentException {
      this.build(coords, coords.length / 3);
   }

   public void build(double[] coords, int nump) throws IllegalArgumentException {
      if (nump < 4) {
         throw new IllegalArgumentException("Less than four input points specified");
      }

      if (coords.length / 3 < nump) {
         throw new IllegalArgumentException("Coordinate array too small for specified number of points");
      }

      this.initBuffers(nump);
      this.setPoints(coords, nump);
      this.buildHull();
   }

   public void build(Point3d[] points) throws IllegalArgumentException {
      this.build(points, points.length);
   }

   public void build(Point3d[] points, int nump) throws IllegalArgumentException {
      if (nump < 4) {
         throw new IllegalArgumentException("Less than four input points specified");
      }

      if (points.length < nump) {
         throw new IllegalArgumentException("Point array too small for specified number of points");
      }

      this.initBuffers(nump);
      this.setPoints(points, nump);
      this.buildHull();
   }

   public void triangulate() {
      double minArea = 1000.0 * this.charLength * 2.220446E-16F;
      this.newFaces.clear();

      for (Face face : this.faces) {
         if (face.mark == 1) {
            face.triangulate(this.newFaces, minArea);
         }
      }

      for (Face face = this.newFaces.first(); face != null; face = face.next) {
         this.faces.add(face);
      }
   }

   protected void initBuffers(int nump) {
      if (this.pointBuffer.length < nump) {
         Vertex[] newBuffer = new Vertex[nump];
         this.vertexPointIndices = new int[nump];

         for (int i = 0; i < this.pointBuffer.length; i++) {
            newBuffer[i] = this.pointBuffer[i];
         }

         for (int i = this.pointBuffer.length; i < nump; i++) {
            newBuffer[i] = new Vertex();
         }

         this.pointBuffer = newBuffer;
      }

      this.faces.clear();
      this.claimed.clear();
      this.numFaces = 0;
      this.numPoints = nump;
   }

   protected void setPoints(double[] coords, int nump) {
      int i = 0;

      while (i < nump) {
         Vertex vtx = this.pointBuffer[i];
         vtx.pnt.set(coords[i * 3 + 0], coords[i * 3 + 1], coords[i * 3 + 2]);
         vtx.index = i++;
      }
   }

   protected void setPoints(Point3d[] pnts, int nump) {
      int i = 0;

      while (i < nump) {
         Vertex vtx = this.pointBuffer[i];
         vtx.pnt.set(pnts[i]);
         vtx.index = i++;
      }
   }

   protected void computeMaxAndMin() {
      Vector3d max = new Vector3d();
      Vector3d min = new Vector3d();

      for (int i = 0; i < 3; i++) {
         this.maxVtxs[i] = this.minVtxs[i] = this.pointBuffer[0];
      }

      max.set(this.pointBuffer[0].pnt);
      min.set(this.pointBuffer[0].pnt);

      for (int i = 1; i < this.numPoints; i++) {
         Point3d pnt = this.pointBuffer[i].pnt;
         if (pnt.x > max.x) {
            max.x = pnt.x;
            this.maxVtxs[0] = this.pointBuffer[i];
         } else if (pnt.x < min.x) {
            min.x = pnt.x;
            this.minVtxs[0] = this.pointBuffer[i];
         }

         if (pnt.y > max.y) {
            max.y = pnt.y;
            this.maxVtxs[1] = this.pointBuffer[i];
         } else if (pnt.y < min.y) {
            min.y = pnt.y;
            this.minVtxs[1] = this.pointBuffer[i];
         }

         if (pnt.z > max.z) {
            max.z = pnt.z;
            this.maxVtxs[2] = this.pointBuffer[i];
         } else if (pnt.z < min.z) {
            min.z = pnt.z;
            this.minVtxs[2] = this.pointBuffer[i];
         }
      }

      this.charLength = Math.max(max.x - min.x, max.y - min.y);
      this.charLength = Math.max(max.z - min.z, this.charLength);
      if (this.explicitTolerance == -1.0) {
         this.tolerance = 6.661338E-16F
            * (Math.max(Math.abs(max.x), Math.abs(min.x)) + Math.max(Math.abs(max.y), Math.abs(min.y)) + Math.max(Math.abs(max.z), Math.abs(min.z)));
      } else {
         this.tolerance = this.explicitTolerance;
      }
   }

   protected void createInitialSimplex() throws IllegalArgumentException {
      double max = 0.0;
      int imax = 0;

      for (int i = 0; i < 3; i++) {
         double diff = this.maxVtxs[i].pnt.get(i) - this.minVtxs[i].pnt.get(i);
         if (diff > max) {
            max = diff;
            imax = i;
         }
      }

      if (max <= this.tolerance) {
         throw new IllegalArgumentException("Input points appear to be coincident");
      }

      Vertex[] vtx = new Vertex[]{this.maxVtxs[imax], this.minVtxs[imax], null, null};
      Vector3d u01 = new Vector3d();
      Vector3d diff02 = new Vector3d();
      Vector3d nrml = new Vector3d();
      Vector3d xprod = new Vector3d();
      double maxSqr = 0.0;
      u01.sub(vtx[1].pnt, vtx[0].pnt);
      u01.normalize();

      for (int i = 0; i < this.numPoints; i++) {
         diff02.sub(this.pointBuffer[i].pnt, vtx[0].pnt);
         xprod.cross(u01, diff02);
         double lenSqr = xprod.normSquared();
         if (lenSqr > maxSqr && this.pointBuffer[i] != vtx[0] && this.pointBuffer[i] != vtx[1]) {
            maxSqr = lenSqr;
            vtx[2] = this.pointBuffer[i];
            nrml.set(xprod);
         }
      }

      if (Math.sqrt(maxSqr) <= 100.0 * this.tolerance) {
         throw new IllegalArgumentException("Input points appear to be colinear");
      }

      nrml.normalize();
      double maxDist = 0.0;
      double d0 = vtx[2].pnt.dot(nrml);

      for (int i = 0; i < this.numPoints; i++) {
         double dist = Math.abs(this.pointBuffer[i].pnt.dot(nrml) - d0);
         if (dist > maxDist && this.pointBuffer[i] != vtx[0] && this.pointBuffer[i] != vtx[1] && this.pointBuffer[i] != vtx[2]) {
            maxDist = dist;
            vtx[3] = this.pointBuffer[i];
         }
      }

      if (Math.abs(maxDist) <= 100.0 * this.tolerance) {
         throw new IllegalArgumentException("Input points appear to be coplanar");
      }

      if (LOG.isDebugEnabled()) {
         LOG.debug("initial vertices:");
         LOG.debug(vtx[0].index + ": " + vtx[0].pnt);
         LOG.debug(vtx[1].index + ": " + vtx[1].pnt);
         LOG.debug(vtx[2].index + ": " + vtx[2].pnt);
         LOG.debug(vtx[3].index + ": " + vtx[3].pnt);
      }

      Face[] tris = new Face[4];
      if (vtx[3].pnt.dot(nrml) - d0 < 0.0) {
         tris[0] = Face.createTriangle(vtx[0], vtx[1], vtx[2]);
         tris[1] = Face.createTriangle(vtx[3], vtx[1], vtx[0]);
         tris[2] = Face.createTriangle(vtx[3], vtx[2], vtx[1]);
         tris[3] = Face.createTriangle(vtx[3], vtx[0], vtx[2]);

         for (int i = 0; i < 3; i++) {
            int k = (i + 1) % 3;
            tris[i + 1].getEdge(1).setOpposite(tris[k + 1].getEdge(0));
            tris[i + 1].getEdge(2).setOpposite(tris[0].getEdge(k));
         }
      } else {
         tris[0] = Face.createTriangle(vtx[0], vtx[2], vtx[1]);
         tris[1] = Face.createTriangle(vtx[3], vtx[0], vtx[1]);
         tris[2] = Face.createTriangle(vtx[3], vtx[1], vtx[2]);
         tris[3] = Face.createTriangle(vtx[3], vtx[2], vtx[0]);

         for (int i = 0; i < 3; i++) {
            int k = (i + 1) % 3;
            tris[i + 1].getEdge(0).setOpposite(tris[k + 1].getEdge(1));
            tris[i + 1].getEdge(2).setOpposite(tris[0].getEdge((3 - i) % 3));
         }
      }

      for (int i = 0; i < 4; i++) {
         this.faces.add(tris[i]);
      }

      for (int i = 0; i < this.numPoints; i++) {
         Vertex v = this.pointBuffer[i];
         if (v != vtx[0] && v != vtx[1] && v != vtx[2] && v != vtx[3]) {
            maxDist = this.tolerance;
            Face maxFace = null;

            for (int k = 0; k < 4; k++) {
               double dist = tris[k].distanceToPlane(v.pnt);
               if (dist > maxDist) {
                  maxFace = tris[k];
                  maxDist = dist;
               }
            }

            if (maxFace != null) {
               this.addPointToFace(v, maxFace);
            }
         }
      }
   }

   public int getNumVertices() {
      return this.numVertices;
   }

   public Point3d[] getVertices() {
      Point3d[] vtxs = new Point3d[this.numVertices];

      for (int i = 0; i < this.numVertices; i++) {
         vtxs[i] = this.pointBuffer[this.vertexPointIndices[i]].pnt;
      }

      return vtxs;
   }

   public int getVertices(double[] coords) {
      for (int i = 0; i < this.numVertices; i++) {
         Point3d pnt = this.pointBuffer[this.vertexPointIndices[i]].pnt;
         coords[i * 3 + 0] = pnt.x;
         coords[i * 3 + 1] = pnt.y;
         coords[i * 3 + 2] = pnt.z;
      }

      return this.numVertices;
   }

   public int[] getVertexPointIndices() {
      int[] indices = new int[this.numVertices];

      for (int i = 0; i < this.numVertices; i++) {
         indices[i] = this.vertexPointIndices[i];
      }

      return indices;
   }

   public int getNumFaces() {
      return this.faces.size();
   }

   public int[][] getFaces() {
      return this.getFaces(0);
   }

   public int[][] getFaces(int indexFlags) {
      int[][] allFaces = new int[this.faces.size()][];
      int k = 0;

      for (Face face : this.faces) {
         allFaces[k] = new int[face.numVertices()];
         this.getFaceIndices(allFaces[k], face, indexFlags);
         k++;
      }

      return allFaces;
   }

   public void print(PrintStream ps) {
      this.print(ps, 0);
   }

   public void print(PrintStream ps, int indexFlags) {
      if ((indexFlags & 4) == 0) {
         indexFlags |= 2;
      }

      for (int i = 0; i < this.numVertices; i++) {
         Point3d pnt = this.pointBuffer[this.vertexPointIndices[i]].pnt;
         ps.println("v " + pnt.x + " " + pnt.y + " " + pnt.z);
      }

      for (Face face : this.faces) {
         int[] indices = new int[face.numVertices()];
         this.getFaceIndices(indices, face, indexFlags);
         ps.print("f");

         for (int k = 0; k < indices.length; k++) {
            ps.print(" " + indices[k]);
         }

         ps.println("");
      }
   }

   private void getFaceIndices(int[] indices, Face face, int flags) {
      boolean ccw = (flags & 1) == 0;
      boolean indexedFromOne = (flags & 2) != 0;
      boolean pointRelative = (flags & 8) != 0;
      HalfEdge hedge = face.he0;
      int k = 0;

      do {
         int idx = hedge.head().index;
         if (pointRelative) {
            idx = this.vertexPointIndices[idx];
         }

         if (indexedFromOne) {
            idx++;
         }

         indices[k++] = idx;
         hedge = ccw ? hedge.next : hedge.prev;
      } while (hedge != face.he0);
   }

   protected void resolveUnclaimedPoints(FaceList newFaces) {
      Vertex vtxNext = this.unclaimed.first();
      Vertex vtx = vtxNext;

      while (vtx != null) {
         vtxNext = vtx.next;
         double maxDist = this.tolerance;
         Face maxFace = null;

         for (Face newFace = newFaces.first(); newFace != null; newFace = newFace.next) {
            if (newFace.mark == 1) {
               double dist = newFace.distanceToPlane(vtx.pnt);
               if (dist > maxDist) {
                  maxDist = dist;
                  maxFace = newFace;
               }

               if (maxDist > 1000.0 * this.tolerance) {
                  break;
               }
            }
         }

         if (maxFace != null) {
            this.addPointToFace(vtx, maxFace);
            if (LOG.isDebugEnabled() && vtx.index == this.findIndex) {
               LOG.debug(this.findIndex + " CLAIMED BY " + maxFace.getVertexString());
            }
         } else if (LOG.isDebugEnabled() && vtx.index == this.findIndex) {
            LOG.debug(this.findIndex + " DISCARDED");
         }

         vtx = vtxNext;
      }
   }

   protected void deleteFacePoints(Face face, Face absorbingFace) {
      Vertex faceVtxs = this.removeAllPointsFromFace(face);
      if (faceVtxs != null) {
         if (absorbingFace == null) {
            this.unclaimed.addAll(faceVtxs);
         } else {
            Vertex vtxNext = faceVtxs;
            Vertex vtx = vtxNext;

            while (vtx != null) {
               vtxNext = vtx.next;
               double dist = absorbingFace.distanceToPlane(vtx.pnt);
               if (dist > this.tolerance) {
                  this.addPointToFace(vtx, absorbingFace);
               } else {
                  this.unclaimed.add(vtx);
               }

               vtx = vtxNext;
            }
         }
      }
   }

   protected double oppFaceDistance(HalfEdge he) {
      return he.face.distanceToPlane(he.opposite.face.getCentroid());
   }

   private boolean doAdjacentMerge(Face face, int mergeType) {
      HalfEdge hedge = face.he0;
      boolean convex = true;

      do {
         Face oppFace = hedge.oppositeFace();
         boolean merge = false;
         if (mergeType == 2) {
            if (this.oppFaceDistance(hedge) > -this.tolerance || this.oppFaceDistance(hedge.opposite) > -this.tolerance) {
               merge = true;
            }
         } else if (face.area > oppFace.area) {
            if (this.oppFaceDistance(hedge) > -this.tolerance) {
               merge = true;
            } else if (this.oppFaceDistance(hedge.opposite) > -this.tolerance) {
               convex = false;
            }
         } else if (this.oppFaceDistance(hedge.opposite) > -this.tolerance) {
            merge = true;
         } else if (this.oppFaceDistance(hedge) > -this.tolerance) {
            convex = false;
         }

         if (merge) {
            if (LOG.isDebugEnabled()) {
               LOG.debug("  merging " + face.getVertexString() + "  and  " + oppFace.getVertexString());
            }

            int numd = face.mergeAdjacentFace(hedge, this.discardedFaces);

            for (int i = 0; i < numd; i++) {
               this.deleteFacePoints(this.discardedFaces[i], face);
            }

            if (LOG.isDebugEnabled()) {
               LOG.debug("  result: " + face.getVertexString());
            }

            return true;
         }

         hedge = hedge.next;
      } while (hedge != face.he0);

      if (!convex) {
         face.mark = 2;
      }

      return false;
   }

   protected void calculateHorizon(Point3d eyePnt, HalfEdge edge0, Face face, Vector horizon) {
      this.deleteFacePoints(face, null);
      face.mark = 3;
      if (LOG.isDebugEnabled()) {
         LOG.debug("  visiting face " + face.getVertexString());
      }

      HalfEdge edge;
      if (edge0 == null) {
         edge0 = face.getEdge(0);
         edge = edge0;
      } else {
         edge = edge0.getNext();
      }

      do {
         Face oppFace = edge.oppositeFace();
         if (oppFace.mark == 1) {
            if (oppFace.distanceToPlane(eyePnt) > this.tolerance) {
               this.calculateHorizon(eyePnt, edge.getOpposite(), oppFace, horizon);
            } else {
               horizon.add(edge);
               if (LOG.isDebugEnabled()) {
                  LOG.debug("  adding horizon edge " + edge.getVertexString());
               }
            }
         }

         edge = edge.getNext();
      } while (edge != edge0);
   }

   private HalfEdge addAdjoiningFace(Vertex eyeVtx, HalfEdge he) {
      Face face = Face.createTriangle(eyeVtx, he.tail(), he.head());
      this.faces.add(face);
      face.getEdge(-1).setOpposite(he.getOpposite());
      return face.getEdge(0);
   }

   protected void addNewFaces(FaceList newFaces, Vertex eyeVtx, Vector horizon) {
      newFaces.clear();
      HalfEdge hedgeSidePrev = null;
      HalfEdge hedgeSideBegin = null;

      for (HalfEdge horizonHe : horizon) {
         HalfEdge hedgeSide = this.addAdjoiningFace(eyeVtx, horizonHe);
         if (LOG.isDebugEnabled()) {
            LOG.debug("new face: " + hedgeSide.face.getVertexString());
         }

         if (hedgeSidePrev != null) {
            hedgeSide.next.setOpposite(hedgeSidePrev);
         } else {
            hedgeSideBegin = hedgeSide;
         }

         newFaces.add(hedgeSide.getFace());
         hedgeSidePrev = hedgeSide;
      }

      hedgeSideBegin.next.setOpposite(hedgeSidePrev);
   }

   protected Vertex nextPointToAdd() {
      if (this.claimed.isEmpty()) {
         return null;
      }

      Face eyeFace = this.claimed.first().face;
      Vertex eyeVtx = null;
      double maxDist = 0.0;

      for (Vertex vtx = eyeFace.outside; vtx != null && vtx.face == eyeFace; vtx = vtx.next) {
         double dist = eyeFace.distanceToPlane(vtx.pnt);
         if (dist > maxDist) {
            maxDist = dist;
            eyeVtx = vtx;
         }
      }

      return eyeVtx;
   }

   protected void addPointToHull(Vertex eyeVtx) {
      this.horizon.clear();
      this.unclaimed.clear();
      if (LOG.isDebugEnabled()) {
         LOG.debug("Adding point: " + eyeVtx.index);
         LOG.debug(" which is " + eyeVtx.face.distanceToPlane(eyeVtx.pnt) + " above face " + eyeVtx.face.getVertexString());
      }

      this.removePointFromFace(eyeVtx, eyeVtx.face);
      this.calculateHorizon(eyeVtx.pnt, null, eyeVtx.face, this.horizon);
      this.newFaces.clear();
      this.addNewFaces(this.newFaces, eyeVtx, this.horizon);

      for (Face face = this.newFaces.first(); face != null; face = face.next) {
         if (face.mark == 1) {
            while (this.doAdjacentMerge(face, 1)) {
            }
         }
      }

      for (Face face = this.newFaces.first(); face != null; face = face.next) {
         if (face.mark == 2) {
            face.mark = 1;

            while (this.doAdjacentMerge(face, 2)) {
            }
         }
      }

      this.resolveUnclaimedPoints(this.newFaces);
   }

   protected void buildHull() {
      int cnt = 0;
      this.computeMaxAndMin();
      this.createInitialSimplex();

      Vertex eyeVtx;
      while ((eyeVtx = this.nextPointToAdd()) != null) {
         this.addPointToHull(eyeVtx);
         LOG.debug("iteration " + ++cnt + " done");
      }

      this.reindexFacesAndVertices();
      LOG.debug("hull done");
   }

   private void markFaceVertices(Face face, int mark) {
      HalfEdge he0 = face.getFirstEdge();
      HalfEdge he = he0;

      do {
         he.head().index = mark;
         he = he.next;
      } while (he != he0);
   }

   protected void reindexFacesAndVertices() {
      for (int i = 0; i < this.numPoints; i++) {
         this.pointBuffer[i].index = -1;
      }

      this.numFaces = 0;
      Iterator it = this.faces.iterator();

      while (it.hasNext()) {
         Face face = (Face)it.next();
         if (face.mark != 1) {
            it.remove();
         } else {
            this.markFaceVertices(face, 0);
            this.numFaces++;
         }
      }

      this.numVertices = 0;

      for (int i = 0; i < this.numPoints; i++) {
         Vertex vtx = this.pointBuffer[i];
         if (vtx.index == 0) {
            this.vertexPointIndices[this.numVertices] = i;
            vtx.index = this.numVertices++;
         }
      }
   }

   protected boolean checkFaceConvexity(Face face, double tol, PrintStream ps) {
      HalfEdge he = face.he0;

      do {
         face.checkConsistency();
         double dist = this.oppFaceDistance(he);
         if (dist > tol) {
            if (ps != null) {
               ps.println("Edge " + he.getVertexString() + " non-convex by " + dist);
            }

            return false;
         }

         dist = this.oppFaceDistance(he.opposite);
         if (dist > tol) {
            if (ps != null) {
               ps.println("Opposite edge " + he.opposite.getVertexString() + " non-convex by " + dist);
            }

            return false;
         }

         if (he.next.oppositeFace() == he.oppositeFace()) {
            if (ps != null) {
               ps.println("Redundant vertex " + he.head().index + " in face " + face.getVertexString());
            }

            return false;
         }

         he = he.next;
      } while (he != face.he0);

      return true;
   }

   protected boolean checkFaces(double tol, PrintStream ps) {
      boolean convex = true;

      for (Face face : this.faces) {
         if (face.mark == 1 && !this.checkFaceConvexity(face, tol, ps)) {
            convex = false;
         }
      }

      return convex;
   }

   public boolean check(PrintStream ps) {
      return this.check(ps, this.getDistanceTolerance());
   }

   public boolean check(PrintStream ps, double tol) {
      double pointTol = 10.0 * tol;
      if (!this.checkFaces(this.tolerance, ps)) {
         return false;
      }

      for (int i = 0; i < this.numPoints; i++) {
         Point3d pnt = this.pointBuffer[i].pnt;

         for (Face face : this.faces) {
            if (face.mark == 1) {
               double dist = face.distanceToPlane(pnt);
               if (dist > pointTol) {
                  if (ps != null) {
                     ps.println("Point " + i + " " + dist + " above face " + face.getVertexString());
                  }

                  return false;
               }
            }
         }
      }

      return true;
   }
}

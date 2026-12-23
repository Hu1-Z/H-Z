package com.duffopuffo.weatherglass.client;

import java.util.ArrayList;
import java.util.List;

public final class FilmClip {
   private static final float NEAR = 0.02F;
   private static final float FLAT = 1.0E-4F;

   private FilmClip() {
   }

   public static void note(List<FilmClip.Rect> rects, FilmClip.Coord x, FilmClip.Coord y, FilmClip.Coord z) {
      float[] xyz = new float[12];

      for (int i = 0; i < 4; i++) {
         xyz[i * 3] = x.at(i);
         xyz[i * 3 + 1] = y.at(i);
         xyz[i * 3 + 2] = z.at(i);
      }

      FilmClip.Rect rect = rect(xyz);
      if (rect != null) {
         rects.add(rect);
      }
   }

   public static FilmClip.Rect rect(float[] xyz) {
      for (int axis = 0; axis < 3; axis++) {
         float p = xyz[axis];
         boolean flat = true;

         for (int i = 1; i < 4; i++) {
            if (Math.abs(xyz[i * 3 + axis] - p) > 1.0E-4F) {
               flat = false;
               break;
            }
         }

         if (flat) {
            int ua = axis == 0 ? 1 : 0;
            int va = axis == 2 ? 1 : 2;
            float u0 = Float.MAX_VALUE;
            float u1 = -Float.MAX_VALUE;
            float v0 = Float.MAX_VALUE;
            float v1 = -Float.MAX_VALUE;

            for (int i = 0; i < 4; i++) {
               u0 = Math.min(u0, xyz[i * 3 + ua]);
               u1 = Math.max(u1, xyz[i * 3 + ua]);
               v0 = Math.min(v0, xyz[i * 3 + va]);
               v1 = Math.max(v1, xyz[i * 3 + va]);
            }

            return u1 - u0 > 1.0E-4F && v1 - v0 > 1.0E-4F ? new FilmClip.Rect(axis, p, u0, u1, v0, v1) : null;
         }
      }

      return null;
   }

   public static void clip(float[] vertices, int[] light, List<FilmClip.Rect> glass, FilmClip.Sink sink) {
      if (glass.isEmpty()) {
         sink.piece(vertices, light);
      } else {
         float[] xyz = new float[12];

         for (int i = 0; i < 4; i++) {
            xyz[i * 3] = vertices[i * 5];
            xyz[i * 3 + 1] = vertices[i * 5 + 1];
            xyz[i * 3 + 2] = vertices[i * 5 + 2];
         }

         FilmClip.Rect film = rect(xyz);
         if (film == null) {
            sink.piece(vertices, light);
         } else {
            List<FilmClip.Rect> under = new ArrayList<>();

            for (FilmClip.Rect r : glass) {
               if (r.axis == film.axis && !(Math.abs(r.plane - film.plane) > 0.02F)) {
                  float cu0 = Math.max(film.u0, r.u0);
                  float cu1 = Math.min(film.u1, r.u1);
                  float cv0 = Math.max(film.v0, r.v0);
                  float cv1 = Math.min(film.v1, r.v1);
                  if (!(cu1 - cu0 <= 1.0E-4F) && !(cv1 - cv0 <= 1.0E-4F)) {
                     if (cu0 <= film.u0 + 1.0E-4F && cu1 >= film.u1 - 1.0E-4F && cv0 <= film.v0 + 1.0E-4F && cv1 >= film.v1 - 1.0E-4F) {
                        sink.piece(vertices, light);
                        return;
                     }

                     under.add(new FilmClip.Rect(film.axis, film.plane, cu0, cu1, cv0, cv1));
                  }
               }
            }

            if (under.isEmpty()) {
               sink.piece(vertices, light);
            } else {
               List<FilmClip.Rect> pieces = new ArrayList<>(under);
               float[] us = edges(film.u0, film.u1, under, true);
               float[] vs = edges(film.v0, film.v1, under, false);

               for (int i = 0; i + 1 < us.length; i++) {
                  for (int j = 0; j + 1 < vs.length; j++) {
                     float mu = (us[i] + us[i + 1]) / 2.0F;
                     float mv = (vs[j] + vs[j + 1]) / 2.0F;
                     boolean bare = true;

                     for (FilmClip.Rect r : under) {
                        if (mu > r.u0 && mu < r.u1 && mv > r.v0 && mv < r.v1) {
                           bare = false;
                           break;
                        }
                     }

                     if (bare) {
                        pieces.add(new FilmClip.Rect(film.axis, film.plane, us[i], us[i + 1], vs[j], vs[j + 1]));
                     }
                  }
               }

               under = pieces;
               int ua = film.axis == 0 ? 1 : 0;
               int va = film.axis == 2 ? 1 : 2;
               int[] s = new int[4];
               int[] t = new int[4];
               int[] corner = new int[4];

               for (int i = 0; i < 4; corner[s[i] + 2 * t[i]] = i++) {
                  s[i] = xyz[i * 3 + ua] > (film.u0 + film.u1) / 2.0F ? 1 : 0;
                  t[i] = xyz[i * 3 + va] > (film.v0 + film.v1) / 2.0F ? 1 : 0;
               }

               for (FilmClip.Rect piece : under) {
                  float ps0 = (piece.u0 - film.u0) / (film.u1 - film.u0);
                  float ps1 = (piece.u1 - film.u0) / (film.u1 - film.u0);
                  float pt0 = (piece.v0 - film.v0) / (film.v1 - film.v0);
                  float pt1 = (piece.v1 - film.v0) / (film.v1 - film.v0);
                  float[] out = new float[20];
                  int[] outLight = new int[4];

                  for (int i = 0; i < 4; i++) {
                     float ps = s[i] == 0 ? ps0 : ps1;
                     float pt = t[i] == 0 ? pt0 : pt1;

                     for (int k = 0; k < 5; k++) {
                        out[i * 5 + k] = lerp2(vertices, corner, k, ps, pt);
                     }

                     outLight[i] = lerpLight(light, corner, ps, pt);
                  }

                  sink.piece(out, outLight);
               }
            }
         }
      }
   }

   private static float[] edges(float from, float to, List<FilmClip.Rect> rects, boolean alongU) {
      List<Float> out = new ArrayList<>();
      out.add(from);
      out.add(to);

      for (FilmClip.Rect r : rects) {
         out.add(alongU ? r.u0 : r.v0);
         out.add(alongU ? r.u1 : r.v1);
      }

      out.sort(null);
      List<Float> unique = new ArrayList<>();

      for (float f : out) {
         if (f >= from - 1.0E-4F && f <= to + 1.0E-4F && (unique.isEmpty() || f - unique.get(unique.size() - 1) > 1.0E-4F)) {
            unique.add(f);
         }
      }

      float[] edges = new float[unique.size()];

      for (int i = 0; i < edges.length; i++) {
         edges[i] = unique.get(i);
      }

      return edges;
   }

   private static float lerp2(float[] v, int[] corner, int k, float s, float t) {
      float a = v[corner[0] * 5 + k];
      float b = v[corner[1] * 5 + k];
      float c = v[corner[2] * 5 + k];
      float d = v[corner[3] * 5 + k];
      return (a * (1.0F - s) + b * s) * (1.0F - t) + (c * (1.0F - s) + d * s) * t;
   }

   private static int lerpLight(int[] light, int[] corner, float s, float t) {
      int block = Math.round(channel(light, corner, 0, s, t));
      int sky = Math.round(channel(light, corner, 16, s, t));
      return block & 65535 | (sky & 65535) << 16;
   }

   private static float channel(int[] light, int[] corner, int shift, float s, float t) {
      float a = light[corner[0]] >>> shift & 65535;
      float b = light[corner[1]] >>> shift & 65535;
      float c = light[corner[2]] >>> shift & 65535;
      float d = light[corner[3]] >>> shift & 65535;
      return (a * (1.0F - s) + b * s) * (1.0F - t) + (c * (1.0F - s) + d * s) * t;
   }

   @FunctionalInterface
   public interface Coord {
      float at(int var1);
   }

   public record Rect(int axis, float plane, float u0, float u1, float v0, float v1) {
   }

   @FunctionalInterface
   public interface Sink {
      void piece(float[] var1, int[] var2);
   }
}

package com.yuushya.collision.data;

import java.util.List;

public class Model {
   public String parent;
   public List<Model.Element> elements;

   public static class Element {
      public List<Float> from;
      public List<Float> to;
      public Model.Element.Rotation rotation;

      public static class Rotation {
         public Float angle;
         public String axis;
         public List<Float> origin;
      }
   }
}

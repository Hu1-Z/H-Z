package com.moulberry.axiom.gizmo;

import com.moulberry.axiom.render.AxiomVertexData;
import java.util.Objects;

public final class GizmoAxesVertexDatas {
   private final AxiomVertexData lines;
   private final AxiomVertexData positionColor;

   GizmoAxesVertexDatas(AxiomVertexData lines, AxiomVertexData positionColor) {
      this.lines = lines;
      this.positionColor = positionColor;
   }

   public AxiomVertexData lines() {
      return this.lines;
   }

   public AxiomVertexData positionColor() {
      return this.positionColor;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (obj != null && obj.getClass() == this.getClass()) {
         GizmoAxesVertexDatas that = (GizmoAxesVertexDatas)obj;
         return Objects.equals(this.lines, that.lines) && Objects.equals(this.positionColor, that.positionColor);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.lines, this.positionColor);
   }
}

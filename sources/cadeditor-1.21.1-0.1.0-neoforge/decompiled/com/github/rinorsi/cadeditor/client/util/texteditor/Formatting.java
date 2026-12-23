package com.github.rinorsi.cadeditor.client.util.texteditor;

import java.util.Objects;
import net.minecraft.network.chat.MutableComponent;

public abstract class Formatting {
   private int start;
   private int end;

   public Formatting(int start, int end) {
      this.start = start;
      this.end = end;
   }

   public int getStart() {
      return this.start;
   }

   public void setStart(int start) {
      this.start = start;
   }

   public int getEnd() {
      return this.end;
   }

   public void setEnd(int end) {
      this.end = end;
   }

   public abstract void apply(MutableComponent var1);

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         Formatting that = (Formatting)o;
         return this.start == that.start && this.end == that.end;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.start, this.end);
   }
}

package org.luaj.vm2.ast;

import java.util.ArrayList;
import java.util.List;

public class Block extends Stat {
   public List<Stat> stats = new ArrayList<>();
   public NameScope scope;

   public void add(Stat s) {
      if (s != null) {
         this.stats.add(s);
      }
   }

   @Override
   public void accept(Visitor visitor) {
      visitor.visit(this);
   }
}

package org.apache.bcel.verifier.structurals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.bcel.generic.ASTORE;
import org.apache.bcel.generic.ATHROW;
import org.apache.bcel.generic.BranchInstruction;
import org.apache.bcel.generic.CodeExceptionGen;
import org.apache.bcel.generic.GotoInstruction;
import org.apache.bcel.generic.IndexedInstruction;
import org.apache.bcel.generic.Instruction;
import org.apache.bcel.generic.InstructionHandle;
import org.apache.bcel.generic.JsrInstruction;
import org.apache.bcel.generic.LocalVariableInstruction;
import org.apache.bcel.generic.MethodGen;
import org.apache.bcel.generic.RET;
import org.apache.bcel.generic.ReturnInstruction;
import org.apache.bcel.generic.Select;
import org.apache.bcel.verifier.exc.AssertionViolatedException;
import org.apache.bcel.verifier.exc.StructuralCodeConstraintException;

public class Subroutines {
   private final Map<InstructionHandle, Subroutine> subroutines = new HashMap<>();
   public final Subroutine TOPLEVEL;

   private static InstructionHandle[] getSuccessors(InstructionHandle instruction) {
      InstructionHandle[] single = new InstructionHandle[1];
      Instruction inst = instruction.getInstruction();
      if (inst instanceof RET || inst instanceof ReturnInstruction || inst instanceof ATHROW) {
         return InstructionHandle.EMPTY_ARRAY;
      } else if (inst instanceof JsrInstruction) {
         single[0] = instruction.getNext();
         return single;
      } else if (inst instanceof GotoInstruction) {
         single[0] = ((GotoInstruction)inst).getTarget();
         return single;
      } else if (!(inst instanceof BranchInstruction)) {
         single[0] = instruction.getNext();
         return single;
      } else if (inst instanceof Select) {
         InstructionHandle[] matchTargets = ((Select)inst).getTargets();
         InstructionHandle[] ret = new InstructionHandle[matchTargets.length + 1];
         ret[0] = ((Select)inst).getTarget();
         System.arraycopy(matchTargets, 0, ret, 1, matchTargets.length);
         return ret;
      } else {
         return new InstructionHandle[]{instruction.getNext(), ((BranchInstruction)inst).getTarget()};
      }
   }

   public Subroutines(MethodGen mg) {
      this(mg, true);
   }

   public Subroutines(MethodGen mg, boolean enableJustIceCheck) {
      InstructionHandle[] all = mg.getInstructionList().getInstructionHandles();
      CodeExceptionGen[] handlers = mg.getExceptionHandlers();
      this.TOPLEVEL = new Subroutines.SubroutineImpl();
      Set<InstructionHandle> subLeaders = new HashSet<>();

      for (InstructionHandle element : all) {
         Instruction inst = element.getInstruction();
         if (inst instanceof JsrInstruction) {
            subLeaders.add(((JsrInstruction)inst).getTarget());
         }
      }

      for (InstructionHandle astore : subLeaders) {
         Subroutines.SubroutineImpl sr = new Subroutines.SubroutineImpl();
         sr.setLocalVariable(((ASTORE)astore.getInstruction()).getIndex());
         this.subroutines.put(astore, sr);
      }

      this.subroutines.put(all[0], this.TOPLEVEL);
      subLeaders.add(all[0]);

      for (InstructionHandle element : all) {
         Instruction inst = element.getInstruction();
         if (inst instanceof JsrInstruction) {
            InstructionHandle leader = ((JsrInstruction)inst).getTarget();
            ((Subroutines.SubroutineImpl)this.getSubroutine(leader)).addEnteringJsrInstruction(element);
         }
      }

      Set<InstructionHandle> instructionsAssigned = new HashSet<>();
      Map<InstructionHandle, Subroutines.ColourConstants> colors = new HashMap<>();
      List<InstructionHandle> qList = new ArrayList<>();

      for (InstructionHandle actual : subLeaders) {
         for (InstructionHandle element : all) {
            colors.put(element, Subroutines.ColourConstants.WHITE);
         }

         colors.put(actual, Subroutines.ColourConstants.GRAY);
         qList.clear();
         qList.add(actual);
         if (actual == all[0]) {
            for (CodeExceptionGen handler : handlers) {
               colors.put(handler.getHandlerPC(), Subroutines.ColourConstants.GRAY);
               qList.add(handler.getHandlerPC());
            }
         }

         while (!qList.isEmpty()) {
            InstructionHandle u = qList.remove(0);
            InstructionHandle[] successors = getSuccessors(u);

            for (InstructionHandle successor : successors) {
               if (colors.get(successor) == Subroutines.ColourConstants.WHITE) {
                  colors.put(successor, Subroutines.ColourConstants.GRAY);
                  qList.add(successor);
               }
            }

            colors.put(u, Subroutines.ColourConstants.BLACK);
         }

         for (InstructionHandle element : all) {
            if (colors.get(element) == Subroutines.ColourConstants.BLACK) {
               ((Subroutines.SubroutineImpl)(actual == all[0] ? this.getTopLevel() : this.getSubroutine(actual))).addInstruction(element);
               if (instructionsAssigned.contains(element)) {
                  throw new StructuralCodeConstraintException(
                     "Instruction '" + element + "' is part of more than one subroutine (or of the top level and a subroutine)."
                  );
               }

               instructionsAssigned.add(element);
            }
         }

         if (actual != all[0]) {
            ((Subroutines.SubroutineImpl)this.getSubroutine(actual)).setLeavingRET();
         }
      }

      if (enableJustIceCheck) {
         for (CodeExceptionGen handler : handlers) {
            for (InstructionHandle _protected = handler.getStartPC(); _protected != handler.getEndPC().getNext(); _protected = _protected.getNext()) {
               for (Subroutine sub : this.subroutines.values()) {
                  if (sub != this.subroutines.get(all[0]) && sub.contains(_protected)) {
                     throw new StructuralCodeConstraintException(
                        "Subroutine instruction '"
                           + _protected
                           + "' is protected by an exception handler, '"
                           + handler
                           + "'. This is forbidden by the JustIce verifier due to its clear definition of subroutines."
                     );
                  }
               }
            }
         }
      }

      this.noRecursiveCalls(this.getTopLevel(), new HashSet<>());
   }

   public Subroutine getSubroutine(InstructionHandle leader) {
      Subroutine ret = this.subroutines.get(leader);
      if (ret == null) {
         throw new AssertionViolatedException("Subroutine requested for an InstructionHandle that is not a leader of a subroutine.");
      } else if (ret == this.TOPLEVEL) {
         throw new AssertionViolatedException("TOPLEVEL special subroutine requested; use getTopLevel().");
      } else {
         return ret;
      }
   }

   public Subroutine getTopLevel() {
      return this.TOPLEVEL;
   }

   private void noRecursiveCalls(Subroutine sub, Set<Integer> set) {
      Subroutine[] subs = sub.subSubs();

      for (Subroutine sub2 : subs) {
         int index = ((RET)sub2.getLeavingRET().getInstruction()).getIndex();
         if (!set.add(index)) {
            Subroutines.SubroutineImpl si = (Subroutines.SubroutineImpl)sub2;
            throw new StructuralCodeConstraintException(
               "Subroutine with local variable '"
                  + si.localVariable
                  + "', JSRs '"
                  + si.theJSRs
                  + "', RET '"
                  + si.theRET
                  + "' is called by a subroutine which uses the same local variable index as itself; maybe even a recursive call? JustIce's clean definition of a subroutine forbids both."
            );
         }

         this.noRecursiveCalls(sub2, set);
         set.remove(index);
      }
   }

   public Subroutine subroutineOf(InstructionHandle any) {
      for (Subroutine s : this.subroutines.values()) {
         if (s.contains(any)) {
            return s;
         }
      }

      System.err.println("DEBUG: Please verify '" + any.toString(true) + "' lies in dead code.");
      return null;
   }

   @Override
   public String toString() {
      return "---\n" + this.subroutines + "\n---\n";
   }

   private enum ColourConstants {
      WHITE,
      GRAY,
      BLACK;
   }

   private class SubroutineImpl implements Subroutine {
      private static final int UNSET = -1;
      private final Subroutines.SubroutineImpl[] EMPTY_ARRAY = new Subroutines.SubroutineImpl[0];
      private int localVariable = -1;
      private final Set<InstructionHandle> instructions = new HashSet<>();
      private final Set<InstructionHandle> theJSRs = new HashSet<>();
      private InstructionHandle theRET;

      public SubroutineImpl() {
      }

      private void _getRecursivelyAccessedLocalsIndicesHelper(Set<Integer> set, Subroutine[] subs) {
         for (Subroutine sub : subs) {
            int[] lvs = sub.getAccessedLocalsIndices();

            for (int lv : lvs) {
               set.add(lv);
            }

            if (sub.subSubs().length != 0) {
               this._getRecursivelyAccessedLocalsIndicesHelper(set, sub.subSubs());
            }
         }
      }

      public void addEnteringJsrInstruction(InstructionHandle jsrInst) {
         if (jsrInst == null || !(jsrInst.getInstruction() instanceof JsrInstruction)) {
            throw new AssertionViolatedException("Expecting JsrInstruction InstructionHandle.");
         }

         if (this.localVariable == -1) {
            throw new AssertionViolatedException("Set the localVariable first!");
         }

         if (this.localVariable != ((ASTORE)((JsrInstruction)jsrInst.getInstruction()).getTarget().getInstruction()).getIndex()) {
            throw new AssertionViolatedException("Setting a wrong JsrInstruction.");
         }

         this.theJSRs.add(jsrInst);
      }

      void addInstruction(InstructionHandle ih) {
         if (this.theRET != null) {
            throw new AssertionViolatedException("All instructions must have been added before invoking setLeavingRET().");
         }

         this.instructions.add(ih);
      }

      @Override
      public boolean contains(InstructionHandle inst) {
         return this.instructions.contains(inst);
      }

      @Override
      public int[] getAccessedLocalsIndices() {
         Set<Integer> acc = new HashSet<>();
         if (this.theRET == null && this != Subroutines.this.getTopLevel()) {
            throw new AssertionViolatedException("This subroutine object must be built up completely before calculating accessed locals.");
         }

         for (InstructionHandle ih : this.instructions) {
            if (ih.getInstruction() instanceof LocalVariableInstruction || ih.getInstruction() instanceof RET) {
               int idx = ((IndexedInstruction)ih.getInstruction()).getIndex();
               acc.add(idx);

               try {
                  if (ih.getInstruction() instanceof LocalVariableInstruction) {
                     int s = ((LocalVariableInstruction)ih.getInstruction()).getType(null).getSize();
                     if (s == 2) {
                        acc.add(idx + 1);
                     }
                  }
               } catch (RuntimeException re) {
                  throw new AssertionViolatedException("BCEL did not like NULL as a ConstantPoolGen object.", re);
               }
            }
         }

         int[] ret = new int[acc.size()];
         int j = -1;

         for (Integer accessedLocal : acc) {
            ret[++j] = accessedLocal;
         }

         return ret;
      }

      @Override
      public InstructionHandle[] getEnteringJsrInstructions() {
         if (this == Subroutines.this.getTopLevel()) {
            throw new AssertionViolatedException("getLeavingRET() called on top level pseudo-subroutine.");
         } else {
            return this.theJSRs.toArray(InstructionHandle.EMPTY_ARRAY);
         }
      }

      @Override
      public InstructionHandle[] getInstructions() {
         return this.instructions.toArray(InstructionHandle.EMPTY_ARRAY);
      }

      @Override
      public InstructionHandle getLeavingRET() {
         if (this == Subroutines.this.getTopLevel()) {
            throw new AssertionViolatedException("getLeavingRET() called on top level pseudo-subroutine.");
         } else {
            return this.theRET;
         }
      }

      @Override
      public int[] getRecursivelyAccessedLocalsIndices() {
         Set<Integer> s = new HashSet<>();
         int[] lvs = this.getAccessedLocalsIndices();

         for (int lv : lvs) {
            s.add(lv);
         }

         this._getRecursivelyAccessedLocalsIndicesHelper(s, this.subSubs());
         int[] ret = new int[s.size()];
         int j = -1;

         for (Integer index : s) {
            ret[++j] = index;
         }

         return ret;
      }

      void setLeavingRET() {
         if (this.localVariable == -1) {
            throw new AssertionViolatedException("setLeavingRET() called for top-level 'subroutine' or forgot to set local variable first.");
         }

         InstructionHandle ret = null;

         for (InstructionHandle actual : this.instructions) {
            if (actual.getInstruction() instanceof RET) {
               if (ret != null) {
                  throw new StructuralCodeConstraintException("Subroutine with more then one RET detected: '" + ret + "' and '" + actual + "'.");
               }

               ret = actual;
            }
         }

         if (ret == null) {
            throw new StructuralCodeConstraintException("Subroutine without a RET detected.");
         }

         if (((RET)ret.getInstruction()).getIndex() != this.localVariable) {
            throw new StructuralCodeConstraintException(
               "Subroutine uses '" + ret + "' which does not match the correct local variable '" + this.localVariable + "'."
            );
         }

         this.theRET = ret;
      }

      void setLocalVariable(int i) {
         if (this.localVariable != -1) {
            throw new AssertionViolatedException("localVariable set twice.");
         }

         this.localVariable = i;
      }

      @Override
      public Subroutine[] subSubs() {
         Set<Subroutine> h = new HashSet<>();

         for (InstructionHandle ih : this.instructions) {
            Instruction inst = ih.getInstruction();
            if (inst instanceof JsrInstruction) {
               InstructionHandle targ = ((JsrInstruction)inst).getTarget();
               h.add(Subroutines.this.getSubroutine(targ));
            }
         }

         return h.toArray(this.EMPTY_ARRAY);
      }

      @Override
      public String toString() {
         StringBuilder ret = new StringBuilder();
         ret.append("Subroutine: Local variable is '").append(this.localVariable);
         ret.append("', JSRs are '").append(this.theJSRs);
         ret.append("', RET is '").append(this.theRET);
         ret.append("', Instructions: '").append(this.instructions).append("'.");
         ret.append(" Accessed local variable slots: '");
         int[] alv = this.getAccessedLocalsIndices();

         for (int element : alv) {
            ret.append(element);
            ret.append(" ");
         }

         ret.append("'.");
         ret.append(" Recursively (via subsub...routines) accessed local variable slots: '");
         alv = this.getRecursivelyAccessedLocalsIndices();

         for (int element : alv) {
            ret.append(element);
            ret.append(" ");
         }

         ret.append("'.");
         return ret.toString();
      }
   }
}

package org.luaj.vm2.luajc;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Hashtable;
import org.luaj.vm2.Lua;
import org.luaj.vm2.LuaString;
import org.luaj.vm2.Print;
import org.luaj.vm2.Prototype;
import org.luaj.vm2.Upvaldesc;

public class ProtoInfo {
   public final String name;
   public final Prototype prototype;
   public final ProtoInfo[] subprotos;
   public final BasicBlock[] blocks;
   public final BasicBlock[] blocklist;
   public final VarInfo[] params;
   public final VarInfo[][] vars;
   public final UpvalInfo[] upvals;
   public final UpvalInfo[][] openups;

   public ProtoInfo(Prototype p, String name) {
      this(p, name, null);
   }

   private ProtoInfo(Prototype p, String name, UpvalInfo[] u) {
      this.name = name;
      this.prototype = p;
      this.upvals = u != null ? u : new UpvalInfo[]{new UpvalInfo(this)};
      this.subprotos = p.p != null && p.p.length > 0 ? new ProtoInfo[p.p.length] : null;
      this.blocks = BasicBlock.findBasicBlocks(p);
      this.blocklist = BasicBlock.findLiveBlocks(this.blocks);
      this.params = new VarInfo[p.maxstacksize];

      for (int slot = 0; slot < p.maxstacksize; slot++) {
         VarInfo v = VarInfo.PARAM(slot);
         this.params[slot] = v;
      }

      this.vars = this.findVariables();
      this.replaceTrivialPhiVariables();
      this.openups = new UpvalInfo[p.maxstacksize][];
      this.findUpvalues();
   }

   @Override
   public String toString() {
      StringBuffer sb = new StringBuffer();
      sb.append("proto '" + this.name + "'\n");
      int i = 0;

      for (int n = this.upvals != null ? this.upvals.length : 0; i < n; i++) {
         sb.append(" up[" + i + "]: " + this.upvals[i] + "\n");
      }

      for (BasicBlock b : this.blocklist) {
         int pc0 = b.pc0;
         sb.append("  block " + b.toString());
         this.appendOpenUps(sb, -1);

         for (int pc = pc0; pc <= b.pc1; pc++) {
            this.appendOpenUps(sb, pc);
            sb.append("     ");

            for (int j = 0; j < this.prototype.maxstacksize; j++) {
               VarInfo v = this.vars[j][pc];
               String u = v == null ? "" : (v.upvalue != null ? (!v.upvalue.rw ? "[C] " : (v.allocupvalue && v.pc == pc ? "[*] " : "[]  ")) : "    ");
               String s = v == null ? "null   " : String.valueOf(v);
               sb.append(s + u);
            }

            sb.append("  ");
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PrintStream ops = Print.ps;
            Print.ps = new PrintStream(baos);

            try {
               Print.printOpCode(this.prototype, pc);
            } finally {
               Print.ps.close();
               Print.ps = ops;
            }

            sb.append(baos.toString());
            sb.append("\n");
         }
      }

      i = 0;

      for (int n = this.subprotos != null ? this.subprotos.length : 0; i < n; i++) {
         sb.append(this.subprotos[i].toString());
      }

      return sb.toString();
   }

   private void appendOpenUps(StringBuffer sb, int pc) {
      for (int j = 0; j < this.prototype.maxstacksize; j++) {
         VarInfo v = pc < 0 ? this.params[j] : this.vars[j][pc];
         if (v != null && v.pc == pc && v.allocupvalue) {
            sb.append("    open: " + v.upvalue + "\n");
         }
      }
   }

   private VarInfo[][] findVariables() {
      int n = this.prototype.code.length;
      int m = this.prototype.maxstacksize;
      VarInfo[][] v = new VarInfo[m][];

      for (int i = 0; i < v.length; i++) {
         v[i] = new VarInfo[n];
      }

      for (BasicBlock element : this.blocklist) {
         BasicBlock b0 = element;
         int nprev = b0.prev != null ? b0.prev.length : 0;

         for (int slot = 0; slot < m; slot++) {
            VarInfo var = null;
            if (nprev == 0) {
               var = this.params[slot];
            } else if (nprev == 1) {
               var = v[slot][b0.prev[0].pc1];
            } else {
               for (int i = 0; i < nprev; i++) {
                  BasicBlock bp = b0.prev[i];
                  if (v[slot][bp.pc1] == VarInfo.INVALID) {
                     var = VarInfo.INVALID;
                  }
               }
            }

            if (var == null) {
               var = VarInfo.PHI(this, slot, b0.pc0);
            }

            v[slot][b0.pc0] = var;
         }

         for (int pc = b0.pc0; pc <= b0.pc1; pc++) {
            if (pc > b0.pc0) {
               propogateVars(v, pc - 1, pc);
            }

            int ins = this.prototype.code[pc];
            int op = Lua.GET_OPCODE(ins);
            switch (op) {
               case 0:
               case 19:
               case 20:
               case 21:
               case 28: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);
                  v[b][pc].isreferenced = true;
                  v[a][pc] = new VarInfo(a, pc);
                  break;
               }
               case 1:
               case 3:
               case 5:
               case 11: {
                  int a = Lua.GETARG_A(ins);
                  v[a][pc] = new VarInfo(a, pc);
                  break;
               }
               case 2:
               default:
                  throw new IllegalStateException("unhandled opcode: " + ins);
               case 4: {
                  int a = Lua.GETARG_A(ins);

                  for (int b = Lua.GETARG_B(ins); b-- >= 0; a++) {
                     v[a][pc] = new VarInfo(a, pc);
                  }
                  break;
               }
               case 6: {
                  int a = Lua.GETARG_A(ins);
                  int c = Lua.GETARG_C(ins);
                  if (!Lua.ISK(c)) {
                     v[c][pc].isreferenced = true;
                  }

                  v[a][pc] = new VarInfo(a, pc);
                  break;
               }
               case 7: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);
                  int c = Lua.GETARG_C(ins);
                  v[b][pc].isreferenced = true;
                  if (!Lua.ISK(c)) {
                     v[c][pc].isreferenced = true;
                  }

                  v[a][pc] = new VarInfo(a, pc);
                  break;
               }
               case 8: {
                  int b = Lua.GETARG_B(ins);
                  int c = Lua.GETARG_C(ins);
                  if (!Lua.ISK(b)) {
                     v[b][pc].isreferenced = true;
                  }

                  if (!Lua.ISK(c)) {
                     v[c][pc].isreferenced = true;
                  }
                  break;
               }
               case 9:
               case 27: {
                  int a = Lua.GETARG_A(ins);
                  v[a][pc].isreferenced = true;
                  break;
               }
               case 10: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);
                  int c = Lua.GETARG_C(ins);
                  v[a][pc].isreferenced = true;
                  if (!Lua.ISK(b)) {
                     v[b][pc].isreferenced = true;
                  }

                  if (!Lua.ISK(c)) {
                     v[c][pc].isreferenced = true;
                  }
                  break;
               }
               case 12: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);
                  int c = Lua.GETARG_C(ins);
                  v[b][pc].isreferenced = true;
                  if (!Lua.ISK(c)) {
                     v[c][pc].isreferenced = true;
                  }

                  v[a][pc] = new VarInfo(a, pc);
                  v[a + 1][pc] = new VarInfo(a + 1, pc);
                  break;
               }
               case 13:
               case 14:
               case 15:
               case 16:
               case 17:
               case 18: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);
                  int c = Lua.GETARG_C(ins);
                  if (!Lua.ISK(b)) {
                     v[b][pc].isreferenced = true;
                  }

                  if (!Lua.ISK(c)) {
                     v[c][pc].isreferenced = true;
                  }

                  v[a][pc] = new VarInfo(a, pc);
                  break;
               }
               case 22: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);

                  for (int c = Lua.GETARG_C(ins); b <= c; b++) {
                     v[b][pc].isreferenced = true;
                  }

                  v[a][pc] = new VarInfo(a, pc);
                  break;
               }
               case 23: {
                  int a = Lua.GETARG_A(ins);
                  if (a > 0) {
                     a--;

                     while (a < m) {
                        v[a][pc] = VarInfo.INVALID;
                        a++;
                     }
                  }
                  break;
               }
               case 24:
               case 25:
               case 26: {
                  int b = Lua.GETARG_B(ins);
                  int c = Lua.GETARG_C(ins);
                  if (!Lua.ISK(b)) {
                     v[b][pc].isreferenced = true;
                  }

                  if (!Lua.ISK(c)) {
                     v[c][pc].isreferenced = true;
                  }
                  break;
               }
               case 29: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);
                  int c = Lua.GETARG_C(ins);
                  v[a][pc].isreferenced = true;
                  v[a][pc].isreferenced = true;

                  for (int i = 1; i <= b - 1; i++) {
                     v[a + i][pc].isreferenced = true;
                  }

                  for (int j = 0; j <= c - 2; a++) {
                     v[a][pc] = new VarInfo(a, pc);
                     j++;
                  }

                  while (a < m) {
                     v[a][pc] = VarInfo.INVALID;
                     a++;
                  }
                  break;
               }
               case 30: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);
                  v[a][pc].isreferenced = true;

                  for (int i = 1; i <= b - 1; i++) {
                     v[a + i][pc].isreferenced = true;
                  }
                  break;
               }
               case 31: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);

                  for (int i = 0; i <= b - 2; i++) {
                     v[a + i][pc].isreferenced = true;
                  }
                  break;
               }
               case 32: {
                  int a = Lua.GETARG_A(ins);
                  v[a][pc].isreferenced = true;
                  v[a + 2][pc].isreferenced = true;
                  v[a][pc] = new VarInfo(a, pc);
                  v[a][pc].isreferenced = true;
                  v[a + 1][pc].isreferenced = true;
                  v[a + 3][pc] = new VarInfo(a + 3, pc);
                  break;
               }
               case 33: {
                  int a = Lua.GETARG_A(ins);
                  v[a + 2][pc].isreferenced = true;
                  v[a][pc] = new VarInfo(a, pc);
                  break;
               }
               case 34: {
                  int a = Lua.GETARG_A(ins);
                  int c = Lua.GETARG_C(ins);
                  v[a++][pc].isreferenced = true;
                  v[a++][pc].isreferenced = true;
                  v[a++][pc].isreferenced = true;

                  for (int j = 0; j < c; a++) {
                     v[a][pc] = new VarInfo(a, pc);
                     j++;
                  }

                  while (a < m) {
                     v[a][pc] = VarInfo.INVALID;
                     a++;
                  }
                  break;
               }
               case 35: {
                  int a = Lua.GETARG_A(ins);
                  v[a + 1][pc].isreferenced = true;
                  v[a][pc] = new VarInfo(a, pc);
                  break;
               }
               case 36: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);
                  v[a][pc].isreferenced = true;

                  for (int i = 1; i <= b; i++) {
                     v[a + i][pc].isreferenced = true;
                  }
                  break;
               }
               case 37: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_Bx(ins);
                  Upvaldesc[] upvalues = this.prototype.p[b].upvalues;
                  int k = 0;

                  for (int nups = upvalues.length; k < nups; k++) {
                     if (upvalues[k].instack) {
                        v[upvalues[k].idx][pc].isreferenced = true;
                     }
                  }

                  v[a][pc] = new VarInfo(a, pc);
                  break;
               }
               case 38: {
                  int a = Lua.GETARG_A(ins);
                  int b = Lua.GETARG_B(ins);

                  for (int j = 1; j < b; a++) {
                     v[a][pc] = new VarInfo(a, pc);
                     j++;
                  }

                  if (b == 0) {
                     while (a < m) {
                        v[a][pc] = VarInfo.INVALID;
                        a++;
                     }
                  }
               }
            }
         }
      }

      return v;
   }

   private static void propogateVars(VarInfo[][] v, int pcfrom, int pcto) {
      int j = 0;

      for (int m = v.length; j < m; j++) {
         v[j][pcto] = v[j][pcfrom];
      }
   }

   private void replaceTrivialPhiVariables() {
      for (BasicBlock b0 : this.blocklist) {
         for (int slot = 0; slot < this.prototype.maxstacksize; slot++) {
            VarInfo vold = this.vars[slot][b0.pc0];
            VarInfo vnew = vold.resolvePhiVariableValues();
            if (vnew != null) {
               this.substituteVariable(slot, vold, vnew);
            }
         }
      }
   }

   private void substituteVariable(int slot, VarInfo vold, VarInfo vnew) {
      int i = 0;

      for (int n = this.prototype.code.length; i < n; i++) {
         this.replaceAll(this.vars[slot], this.vars[slot].length, vold, vnew);
      }
   }

   private void replaceAll(VarInfo[] v, int n, VarInfo vold, VarInfo vnew) {
      for (int i = 0; i < n; i++) {
         if (v[i] == vold) {
            v[i] = vnew;
         }
      }
   }

   private void findUpvalues() {
      int[] code = this.prototype.code;
      int n = code.length;
      String[] names = this.findInnerprotoNames();

      for (int pc = 0; pc < n; pc++) {
         if (Lua.GET_OPCODE(code[pc]) == 37) {
            int bx = Lua.GETARG_Bx(code[pc]);
            Prototype newp = this.prototype.p[bx];
            UpvalInfo[] newu = new UpvalInfo[newp.upvalues.length];
            String newname = this.name + "$" + names[bx];

            for (int j = 0; j < newp.upvalues.length; j++) {
               Upvaldesc u = newp.upvalues[j];
               newu[j] = u.instack ? this.findOpenUp(pc, u.idx) : this.upvals[u.idx];
            }

            this.subprotos[bx] = new ProtoInfo(newp, newname, newu);
         }
      }

      for (int pc = 0; pc < n; pc++) {
         if (Lua.GET_OPCODE(code[pc]) == 9) {
            this.upvals[Lua.GETARG_B(code[pc])].rw = true;
         }
      }
   }

   private UpvalInfo findOpenUp(int pc, int slot) {
      if (this.openups[slot] == null) {
         this.openups[slot] = new UpvalInfo[this.prototype.code.length];
      }

      if (this.openups[slot][pc] != null) {
         return this.openups[slot][pc];
      }

      UpvalInfo u = new UpvalInfo(this, pc, slot);
      int i = 0;

      for (int n = this.prototype.code.length; i < n; i++) {
         if (this.vars[slot][i] != null && this.vars[slot][i].upvalue == u) {
            this.openups[slot][i] = u;
         }
      }

      return u;
   }

   public boolean isUpvalueAssign(int pc, int slot) {
      VarInfo v = pc < 0 ? this.params[slot] : this.vars[slot][pc];
      return v != null && v.upvalue != null && v.upvalue.rw;
   }

   public boolean isUpvalueCreate(int pc, int slot) {
      VarInfo v = pc < 0 ? this.params[slot] : this.vars[slot][pc];
      return v != null && v.upvalue != null && v.upvalue.rw && v.allocupvalue && pc == v.pc;
   }

   public boolean isUpvalueRefer(int pc, int slot) {
      if (pc > 0 && this.vars[slot][pc] != null && this.vars[slot][pc].pc == pc && this.vars[slot][pc - 1] != null) {
         pc--;
      }

      VarInfo v = pc < 0 ? this.params[slot] : this.vars[slot][pc];
      return v != null && v.upvalue != null && v.upvalue.rw;
   }

   public boolean isInitialValueUsed(int slot) {
      VarInfo v = this.params[slot];
      return v.isreferenced;
   }

   public boolean isReadWriteUpvalue(UpvalInfo u) {
      return u.rw;
   }

   private String[] findInnerprotoNames() {
      if (this.prototype.p.length <= 0) {
         return null;
      }

      String[] names = new String[this.prototype.p.length];
      Hashtable used = new Hashtable();
      int[] code = this.prototype.code;
      int n = code.length;

      for (int pc = 0; pc < n; pc++) {
         if (Lua.GET_OPCODE(code[pc]) == 37) {
            int bx = Lua.GETARG_Bx(code[pc]);
            String name = null;
            int i = code[pc + 1];

            name = switch (Lua.GET_OPCODE(i)) {
               case 8, 10 -> {
                  int b = Lua.GETARG_B(i);
                  if (Lua.ISK(b)) {
                     yield this.prototype.k[b & 0xFF].tojstring();
                  }
               }
               case 9 -> {
                  int b = Lua.GETARG_B(i);
                  LuaString s = this.prototype.upvalues[b].name;
                  if (s != null) {
                     yield s.tojstring();
                  }
               }
               default -> {
                  int a = Lua.GETARG_A(code[pc]);
                  LuaString s = this.prototype.getlocalname(a + 1, pc + 1);
                  if (s != null) {
                     yield s.tojstring();
                  }
               }
            };
            name = name != null ? toJavaClassPart(name) : String.valueOf(bx);
            if (used.containsKey(name)) {
               String basename = name;
               int count = 1;

               do {
                  name = basename + "$" + count++;
               } while (used.containsKey(name));
            }

            used.put(name, Boolean.TRUE);
            names[bx] = name;
         }
      }

      return names;
   }

   private static String toJavaClassPart(String s) {
      int n = s.length();
      StringBuffer sb = new StringBuffer(n);

      for (int i = 0; i < n; i++) {
         sb.append(Character.isJavaIdentifierPart(s.charAt(i)) ? s.charAt(i) : '_');
      }

      return sb.toString();
   }
}

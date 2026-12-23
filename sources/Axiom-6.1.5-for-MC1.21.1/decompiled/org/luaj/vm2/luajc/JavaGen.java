package org.luaj.vm2.luajc;

import org.luaj.vm2.LocVars;
import org.luaj.vm2.Lua;
import org.luaj.vm2.Prototype;
import org.luaj.vm2.Upvaldesc;

public class JavaGen {
   public final String classname;
   public final byte[] bytecode;
   public final JavaGen[] inners;

   public JavaGen(Prototype p, String classname, String filename, boolean genmain) {
      this(new ProtoInfo(p, classname), classname, filename, genmain);
   }

   private JavaGen(ProtoInfo pi, String classname, String filename, boolean genmain) {
      this.classname = classname;
      JavaBuilder builder = new JavaBuilder(pi, classname, filename);
      this.scanInstructions(pi, classname, builder);

      for (int i = 0; i < pi.prototype.locvars.length; i++) {
         LocVars l = pi.prototype.locvars[i];
         builder.setVarStartEnd(i, l.startpc, l.endpc, l.varname.tojstring());
      }

      this.bytecode = builder.completeClass(genmain);
      if (pi.subprotos != null) {
         int n = pi.subprotos.length;
         this.inners = new JavaGen[n];

         for (int i = 0; i < n; i++) {
            this.inners[i] = new JavaGen(pi.subprotos[i], pi.subprotos[i].name, filename, false);
         }
      } else {
         this.inners = null;
      }
   }

   private void scanInstructions(ProtoInfo pi, String classname, JavaBuilder builder) {
      Prototype p = pi.prototype;
      int vresultbase = -1;

      for (BasicBlock b0 : pi.blocklist) {
         for (int slot = 0; slot < p.maxstacksize; slot++) {
            int pc = b0.pc0;
            boolean c = pi.isUpvalueCreate(pc, slot);
            if (c && pi.vars[slot][pc].isPhiVar()) {
               builder.convertToUpvalue(pc, slot);
            }
         }

         for (int pc = b0.pc0; pc <= b0.pc1; pc++) {
            int line;
            int pc0;
            pc0 = pc;
            int ins = p.code[pc];
            line = pc < p.lineinfo.length ? p.lineinfo[pc] : -1;
            int o = Lua.GET_OPCODE(ins);
            int a = Lua.GETARG_A(ins);
            int b = Lua.GETARG_B(ins);
            int bx = Lua.GETARG_Bx(ins);
            int sbx = Lua.GETARG_sBx(ins);
            int c = Lua.GETARG_C(ins);
            label234:
            switch (o) {
               case 0:
                  builder.loadLocal(pc, b);
                  builder.storeLocal(pc, a);
                  break;
               case 1:
                  builder.loadConstant(p.k[bx]);
                  builder.storeLocal(pc, a);
               case 2:
               default:
                  break;
               case 3:
                  builder.loadBoolean(b != 0);
                  builder.storeLocal(pc, a);
                  if (c != 0) {
                     builder.addBranch(pc, 1, pc + 2);
                  }
                  break;
               case 4:
                  builder.loadNil();

                  while (b >= 0) {
                     if (b > 0) {
                        builder.dup();
                     }

                     builder.storeLocal(pc, a);
                     a++;
                     b--;
                  }
                  break;
               case 5:
                  builder.loadUpvalue(b);
                  builder.storeLocal(pc, a);
                  break;
               case 6:
                  builder.loadUpvalue(b);
                  this.loadLocalOrConstant(p, builder, pc, c);
                  builder.getTable();
                  builder.storeLocal(pc, a);
                  break;
               case 7:
                  builder.loadLocal(pc, b);
                  this.loadLocalOrConstant(p, builder, pc, c);
                  builder.getTable();
                  builder.storeLocal(pc, a);
                  break;
               case 8:
                  builder.loadUpvalue(a);
                  this.loadLocalOrConstant(p, builder, pc, b);
                  this.loadLocalOrConstant(p, builder, pc, c);
                  builder.setTable();
                  break;
               case 9:
                  builder.storeUpvalue(pc, b, a);
                  break;
               case 10:
                  builder.loadLocal(pc, a);
                  this.loadLocalOrConstant(p, builder, pc, b);
                  this.loadLocalOrConstant(p, builder, pc, c);
                  builder.setTable();
                  break;
               case 11:
                  builder.newTable(b, c);
                  builder.storeLocal(pc, a);
                  break;
               case 12:
                  builder.loadLocal(pc, b);
                  builder.dup();
                  builder.storeLocal(pc, a + 1);
                  this.loadLocalOrConstant(p, builder, pc, c);
                  builder.getTable();
                  builder.storeLocal(pc, a);
                  break;
               case 13:
               case 14:
               case 15:
               case 16:
               case 17:
               case 18:
                  this.loadLocalOrConstant(p, builder, pc, b);
                  this.loadLocalOrConstant(p, builder, pc, c);
                  builder.binaryop(o);
                  builder.storeLocal(pc, a);
                  break;
               case 19:
               case 20:
               case 21:
                  builder.loadLocal(pc, b);
                  builder.unaryop(o);
                  builder.storeLocal(pc, a);
                  break;
               case 22:
                  for (int k = b; k <= c; k++) {
                     builder.loadLocal(pc, k);
                  }

                  if (c > b + 1) {
                     builder.tobuffer();
                     int k = c;

                     while (--k >= b) {
                        builder.concatbuffer();
                     }

                     builder.tovalue();
                  } else {
                     builder.concatvalue();
                  }

                  builder.storeLocal(pc, a);
                  break;
               case 23:
                  if (a > 0) {
                     for (int i = a - 1; i < pi.openups.length; i++) {
                        builder.closeUpvalue(pc, i);
                     }
                  }

                  builder.addBranch(pc, 1, pc + 1 + sbx);
                  break;
               case 24:
               case 25:
               case 26:
                  this.loadLocalOrConstant(p, builder, pc, b);
                  this.loadLocalOrConstant(p, builder, pc, c);
                  builder.compareop(o);
                  builder.addBranch(pc, a != 0 ? 3 : 2, pc + 2);
                  break;
               case 27:
                  builder.loadLocal(pc, a);
                  builder.toBoolean();
                  builder.addBranch(pc, c != 0 ? 3 : 2, pc + 2);
                  break;
               case 28:
                  builder.loadLocal(pc, b);
                  builder.toBoolean();
                  builder.addBranch(pc, c != 0 ? 3 : 2, pc + 2);
                  builder.loadLocal(pc, b);
                  builder.storeLocal(pc, a);
                  break;
               case 29:
                  builder.loadLocal(pc, a);
                  int narg = b - 1;

                  narg = switch (narg) {
                     case -1 -> {
                        this.loadVarargResults(builder, pc, a + 1, vresultbase);
                        yield -1;
                     }
                     case 0, 1, 2, 3 -> {
                        for (int i = 1; i < b; i++) {
                           builder.loadLocal(pc, a + i);
                        }
                     }
                     default -> {
                        builder.newVarargs(pc, a + 1, b - 1);
                        yield -1;
                     }
                  };
                  boolean useinvoke = narg < 0 || c < 1 || c > 2;
                  if (useinvoke) {
                     builder.invoke(narg);
                  } else {
                     builder.call(narg);
                  }

                  switch (c) {
                     case 0:
                        vresultbase = a;
                        builder.storeVarresult();
                        break label234;
                     case 1:
                        builder.pop();
                        break label234;
                     case 2:
                        if (useinvoke) {
                           builder.arg(1);
                        }

                        builder.storeLocal(pc, a);
                        break label234;
                     default:
                        int i = 1;

                        while (true) {
                           if (i >= c) {
                              break label234;
                           }

                           if (i + 1 < c) {
                              builder.dup();
                           }

                           builder.arg(i);
                           builder.storeLocal(pc, a + i - 1);
                           i++;
                        }
                  }
               case 30:
                  builder.loadLocal(pc, a);
                  switch (b) {
                     case 0:
                        this.loadVarargResults(builder, pc, a + 1, vresultbase);
                        break;
                     case 1:
                        builder.loadNone();
                        break;
                     case 2:
                        builder.loadLocal(pc, a + 1);
                        break;
                     default:
                        builder.newVarargs(pc, a + 1, b - 1);
                  }

                  builder.newTailcallVarargs();
                  builder.areturn();
                  break;
               case 31:
                  if (c == 1) {
                     builder.loadNone();
                  } else {
                     switch (b) {
                        case 0:
                           this.loadVarargResults(builder, pc, a, vresultbase);
                           break;
                        case 1:
                           builder.loadNone();
                           break;
                        case 2:
                           builder.loadLocal(pc, a);
                           break;
                        default:
                           builder.newVarargs(pc, a, b - 1);
                     }
                  }

                  builder.areturn();
                  break;
               case 32:
                  builder.loadLocal(pc, a);
                  builder.loadLocal(pc, a + 2);
                  builder.binaryop(13);
                  builder.dup();
                  builder.dup();
                  builder.storeLocal(pc, a);
                  builder.storeLocal(pc, a + 3);
                  builder.loadLocal(pc, a + 1);
                  builder.loadLocal(pc, a + 2);
                  builder.testForLoop();
                  builder.addBranch(pc, 2, pc + 1 + sbx);
                  break;
               case 33:
                  builder.loadLocal(pc, a);
                  builder.loadLocal(pc, a + 2);
                  builder.binaryop(14);
                  builder.storeLocal(pc, a);
                  builder.addBranch(pc, 1, pc + 1 + sbx);
                  break;
               case 34:
                  builder.loadLocal(pc, a);
                  builder.loadLocal(pc, a + 1);
                  builder.loadLocal(pc, a + 2);
                  builder.invoke(2);

                  for (int i = 1; i <= c; i++) {
                     if (i < c) {
                        builder.dup();
                     }

                     builder.arg(i);
                     builder.storeLocal(pc, a + 2 + i);
                  }
                  break;
               case 35:
                  builder.loadLocal(pc, a + 1);
                  builder.dup();
                  builder.storeLocal(pc, a);
                  builder.isNil();
                  builder.addBranch(pc, 3, pc + 1 + sbx);
                  break;
               case 36:
                  int index0 = (c - 1) * 50 + 1;
                  builder.loadLocal(pc, a);
                  if (b == 0) {
                     int nstack = vresultbase - (a + 1);
                     if (nstack > 0) {
                        builder.setlistStack(pc, a + 1, index0, nstack);
                        index0 += nstack;
                     }

                     builder.setlistVarargs(index0, vresultbase);
                  } else {
                     builder.setlistStack(pc, a + 1, index0, b);
                     builder.pop();
                  }
                  break;
               case 37:
                  Prototype newp = p.p[bx];
                  int nup = newp.upvalues.length;
                  String protoname = pi.subprotos[bx].name;
                  builder.closureCreate(protoname);
                  if (nup > 0) {
                     builder.dup();
                  }

                  builder.storeLocal(pc, a);

                  for (int up = 0; up < nup; up++) {
                     if (up + 1 < nup) {
                        builder.dup();
                     }

                     Upvaldesc u = newp.upvalues[up];
                     if (u.instack) {
                        builder.closureInitUpvalueFromLocal(protoname, up, pc, u.idx);
                     } else {
                        builder.closureInitUpvalueFromUpvalue(protoname, up, u.idx);
                     }
                  }
                  break;
               case 38:
                  if (b == 0) {
                     builder.loadVarargs();
                     builder.storeVarresult();
                     vresultbase = a;
                  } else {
                     for (int i = 1; i < b; i++) {
                        builder.loadVarargs(i);
                        builder.storeLocal(pc, a);
                        a++;
                     }
                  }
            }

            builder.onEndOfLuaInstruction(pc0, line);
         }
      }
   }

   private void loadVarargResults(JavaBuilder builder, int pc, int a, int vresultbase) {
      if (vresultbase <= a) {
         builder.loadVarresult();
         builder.subargs(a + 1 - vresultbase);
      } else if (vresultbase == a) {
         builder.loadVarresult();
      } else {
         builder.newVarargsVarresult(pc, a, vresultbase - a);
      }
   }

   private void loadLocalOrConstant(Prototype p, JavaBuilder builder, int pc, int borc) {
      if (borc <= 255) {
         builder.loadLocal(pc, borc);
      } else {
         builder.loadConstant(p.k[borc & 0xFF]);
      }
   }
}

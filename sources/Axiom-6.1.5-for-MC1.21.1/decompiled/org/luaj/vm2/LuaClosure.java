package org.luaj.vm2;

import org.luaj.vm2.lib.DebugLib;

public class LuaClosure extends LuaFunction {
   private static final UpValue[] NOUPVALUES = new UpValue[0];
   public final Prototype p;
   public UpValue[] upValues;
   final Globals globals;

   public LuaClosure(Prototype p, LuaValue env) {
      this.p = p;
      this.initupvalue1(env);
      this.globals = env instanceof Globals ? (Globals)env : null;
   }

   @Override
   public void initupvalue1(LuaValue env) {
      if (this.p.upvalues != null && this.p.upvalues.length != 0) {
         this.upValues = new UpValue[this.p.upvalues.length];
         this.upValues[0] = new UpValue(new LuaValue[]{env}, 0);
      } else {
         this.upValues = NOUPVALUES;
      }
   }

   @Override
   public boolean isclosure() {
      return true;
   }

   @Override
   public LuaClosure optclosure(LuaClosure defval) {
      return this;
   }

   @Override
   public LuaClosure checkclosure() {
      return this;
   }

   @Override
   public String tojstring() {
      return "function: " + this.p.toString();
   }

   private LuaValue[] getNewStack() {
      int max = this.p.maxstacksize;
      LuaValue[] stack = new LuaValue[max];
      System.arraycopy(NILS, 0, stack, 0, max);
      return stack;
   }

   @Override
   public final LuaValue call() {
      LuaValue[] stack = this.getNewStack();
      return this.execute(stack, NONE).arg1();
   }

   @Override
   public final LuaValue call(LuaValue arg) {
      LuaValue[] stack = this.getNewStack();
      switch (this.p.numparams) {
         case 0:
            return this.execute(stack, arg).arg1();
         default:
            stack[0] = arg;
            return this.execute(stack, NONE).arg1();
      }
   }

   @Override
   public final LuaValue call(LuaValue arg1, LuaValue arg2) {
      LuaValue[] stack = this.getNewStack();
      switch (this.p.numparams) {
         case 0:
            return this.execute(stack, this.p.is_vararg != 0 ? varargsOf(arg1, arg2) : NONE).arg1();
         case 1:
            stack[0] = arg1;
            return this.execute(stack, arg2).arg1();
         default:
            stack[0] = arg1;
            stack[1] = arg2;
            return this.execute(stack, NONE).arg1();
      }
   }

   @Override
   public final LuaValue call(LuaValue arg1, LuaValue arg2, LuaValue arg3) {
      LuaValue[] stack = this.getNewStack();
      switch (this.p.numparams) {
         case 0:
            return this.execute(stack, this.p.is_vararg != 0 ? varargsOf(arg1, arg2, arg3) : NONE).arg1();
         case 1:
            stack[0] = arg1;
            return this.execute(stack, this.p.is_vararg != 0 ? varargsOf(arg2, arg3) : NONE).arg1();
         case 2:
            stack[0] = arg1;
            stack[1] = arg2;
            return this.execute(stack, arg3).arg1();
         default:
            stack[0] = arg1;
            stack[1] = arg2;
            stack[2] = arg3;
            return this.execute(stack, NONE).arg1();
      }
   }

   @Override
   public final Varargs invoke(Varargs varargs) {
      return this.onInvoke(varargs).eval();
   }

   @Override
   public final Varargs onInvoke(Varargs varargs) {
      LuaValue[] stack = this.getNewStack();

      for (int i = 0; i < this.p.numparams; i++) {
         stack[i] = varargs.arg(i + 1);
      }

      return this.execute(stack, this.p.is_vararg != 0 ? varargs.subargs(this.p.numparams + 1) : NONE);
   }

   protected Varargs execute(LuaValue[] stack, Varargs varargs) {
      int pc = 0;
      int top = 0;
      Varargs v = NONE;
      int[] code = this.p.code;
      LuaValue[] k = this.p.k;
      UpValue[] openups = this.p.p.length > 0 ? new UpValue[stack.length] : null;
      if (this.globals != null && this.globals.debuglib != null) {
         this.globals.debuglib.onCall(this, varargs, stack);
      }

      try {
         while (true) {
            if (this.globals != null && this.globals.debuglib != null) {
               this.globals.debuglib.onInstruction(pc, v, top);
            }

            int i = code[pc];
            int a = i >> 6 & 0xFF;
            label856:
            switch (i & 63) {
               case 0:
                  stack[a] = stack[i >>> 23];
                  break;
               case 1:
                  stack[a] = k[i >>> 14];
                  break;
               case 2:
                  i = code[++pc];
                  if ((i & 63) != 39) {
                     int op = i & 63;
                     throw new LuaError("OP_EXTRAARG expected after OP_LOADKX, got " + (op < Print.OPNAMES.length - 1 ? Print.OPNAMES[op] : "UNKNOWN_OP_" + op));
                  }

                  stack[a] = k[i >>> 6];
                  break;
               case 3:
                  stack[a] = i >>> 23 != 0 ? LuaValue.TRUE : LuaValue.FALSE;
                  if ((i & 8372224) != 0) {
                     pc++;
                  }
                  break;
               case 4:
                  int bxxxxxxxxxxxxx = i >>> 23;

                  while (bxxxxxxxxxxxxx-- >= 0) {
                     stack[a++] = LuaValue.NIL;
                  }
                  break;
               case 5:
                  stack[a] = this.upValues[i >>> 23].getValue();
                  break;
               case 6:
                  int cxxxxxxxxxxxxx;
                  stack[a] = this.upValues[i >>> 23].getValue().get((cxxxxxxxxxxxxx = i >> 14 & 511) > 255 ? k[cxxxxxxxxxxxxx & 0xFF] : stack[cxxxxxxxxxxxxx]);
                  break;
               case 7:
                  int cxxxxxxxxxxxx;
                  stack[a] = stack[i >>> 23].get((cxxxxxxxxxxxx = i >> 14 & 511) > 255 ? k[cxxxxxxxxxxxx & 0xFF] : stack[cxxxxxxxxxxxx]);
                  break;
               case 8:
                  int bxxxxxxxxxx;
                  int cxxxxxxxxxxx;
                  this.upValues[a]
                     .getValue()
                     .set(
                        (bxxxxxxxxxx = i >>> 23) > 255 ? k[bxxxxxxxxxx & 0xFF] : stack[bxxxxxxxxxx],
                        (cxxxxxxxxxxx = i >> 14 & 511) > 255 ? k[cxxxxxxxxxxx & 0xFF] : stack[cxxxxxxxxxxx]
                     );
                  break;
               case 9:
                  this.upValues[i >>> 23].setValue(stack[a]);
                  break;
               case 10:
                  int bxxxxxxxxx;
                  int cxxxxxxxxxx;
                  stack[a]
                     .set(
                        (bxxxxxxxxx = i >>> 23) > 255 ? k[bxxxxxxxxx & 0xFF] : stack[bxxxxxxxxx],
                        (cxxxxxxxxxx = i >> 14 & 511) > 255 ? k[cxxxxxxxxxx & 0xFF] : stack[cxxxxxxxxxx]
                     );
                  break;
               case 11:
                  stack[a] = new LuaTable(i >>> 23, i >> 14 & 511);
                  break;
               case 12:
                  LuaValue ox;
                  stack[a + 1] = ox = stack[i >>> 23];
                  int cxxxxxxxxx;
                  stack[a] = ox.get((cxxxxxxxxx = i >> 14 & 511) > 255 ? k[cxxxxxxxxx & 0xFF] : stack[cxxxxxxxxx]);
                  break;
               case 13:
                  int bxxxxxxxx;
                  int cxxxxxxxx;
                  stack[a] = ((bxxxxxxxx = i >>> 23) > 255 ? k[bxxxxxxxx & 0xFF] : stack[bxxxxxxxx])
                     .add((cxxxxxxxx = i >> 14 & 511) > 255 ? k[cxxxxxxxx & 0xFF] : stack[cxxxxxxxx]);
                  break;
               case 14:
                  int bxxxxxxx;
                  int cxxxxxxx;
                  stack[a] = ((bxxxxxxx = i >>> 23) > 255 ? k[bxxxxxxx & 0xFF] : stack[bxxxxxxx])
                     .sub((cxxxxxxx = i >> 14 & 511) > 255 ? k[cxxxxxxx & 0xFF] : stack[cxxxxxxx]);
                  break;
               case 15:
                  int bxxxxxx;
                  int cxxxxxx;
                  stack[a] = ((bxxxxxx = i >>> 23) > 255 ? k[bxxxxxx & 0xFF] : stack[bxxxxxx])
                     .mul((cxxxxxx = i >> 14 & 511) > 255 ? k[cxxxxxx & 0xFF] : stack[cxxxxxx]);
                  break;
               case 16:
                  int bxxxxx;
                  int cxxxxx;
                  stack[a] = ((bxxxxx = i >>> 23) > 255 ? k[bxxxxx & 0xFF] : stack[bxxxxx])
                     .div((cxxxxx = i >> 14 & 511) > 255 ? k[cxxxxx & 0xFF] : stack[cxxxxx]);
                  break;
               case 17:
                  int bxxxx;
                  int cxxxx;
                  stack[a] = ((bxxxx = i >>> 23) > 255 ? k[bxxxx & 0xFF] : stack[bxxxx]).mod((cxxxx = i >> 14 & 511) > 255 ? k[cxxxx & 0xFF] : stack[cxxxx]);
                  break;
               case 18:
                  int bxxx;
                  int cxxx;
                  stack[a] = ((bxxx = i >>> 23) > 255 ? k[bxxx & 0xFF] : stack[bxxx]).pow((cxxx = i >> 14 & 511) > 255 ? k[cxxx & 0xFF] : stack[cxxx]);
                  break;
               case 19:
                  stack[a] = stack[i >>> 23].neg();
                  break;
               case 20:
                  stack[a] = stack[i >>> 23].not();
                  break;
               case 21:
                  stack[a] = stack[i >>> 23].len();
                  break;
               case 22:
                  int bxxxxxxxxxxxx = i >>> 23;
                  int cxxxxxxxxxxxxxx = i >> 14 & 511;
                  if (cxxxxxxxxxxxxxx > bxxxxxxxxxxxx + 1) {
                     Buffer sb = stack[cxxxxxxxxxxxxxx].buffer();

                     while (--cxxxxxxxxxxxxxx >= bxxxxxxxxxxxx) {
                        sb.concatTo(stack[cxxxxxxxxxxxxxx]);
                     }

                     stack[a] = sb.value();
                  } else {
                     stack[a] = stack[cxxxxxxxxxxxxxx - 1].concat(stack[cxxxxxxxxxxxxxx]);
                  }
                  break;
               case 23:
                  pc += (i >>> 14) - 131071;
                  if (a > 0) {
                     a--;
                     int bxxxxxxxxxxxx = openups.length;

                     while (--bxxxxxxxxxxxx >= 0) {
                        if (openups[bxxxxxxxxxxxx] != null && openups[bxxxxxxxxxxxx].index >= a) {
                           openups[bxxxxxxxxxxxx].close();
                           openups[bxxxxxxxxxxxx] = null;
                        }
                     }
                  }
                  break;
               case 24:
                  int bxx;
                  int cxx;
                  if (((bxx = i >>> 23) > 255 ? k[bxx & 0xFF] : stack[bxx]).eq_b((cxx = i >> 14 & 511) > 255 ? k[cxx & 0xFF] : stack[cxx]) != (a != 0)) {
                     pc++;
                  }
                  break;
               case 25:
                  int bx;
                  int cx;
                  if (((bx = i >>> 23) > 255 ? k[bx & 0xFF] : stack[bx]).lt_b((cx = i >> 14 & 511) > 255 ? k[cx & 0xFF] : stack[cx]) != (a != 0)) {
                     pc++;
                  }
                  break;
               case 26:
                  int b;
                  int c;
                  if (((b = i >>> 23) > 255 ? k[b & 0xFF] : stack[b]).lteq_b((c = i >> 14 & 511) > 255 ? k[c & 0xFF] : stack[c]) != (a != 0)) {
                     pc++;
                  }
                  break;
               case 27:
                  if (stack[a].toboolean() != ((i & 8372224) != 0)) {
                     pc++;
                  }
                  break;
               case 28:
                  LuaValue o;
                  if ((o = stack[i >>> 23]).toboolean() != ((i & 8372224) != 0)) {
                     pc++;
                  } else {
                     stack[a] = o;
                  }
                  break;
               case 29:
                  switch (i & -16384) {
                     case 8388608:
                        v = stack[a].invoke(NONE);
                        top = a + v.narg();
                        break label856;
                     case 8404992:
                        stack[a].call();
                        break label856;
                     case 8421376:
                        stack[a] = stack[a].call();
                        break label856;
                     case 16777216:
                        v = stack[a].invoke(stack[a + 1]);
                        top = a + v.narg();
                        break label856;
                     case 16793600:
                        stack[a].call(stack[a + 1]);
                        break label856;
                     case 16809984:
                        stack[a] = stack[a].call(stack[a + 1]);
                        break label856;
                     case 25182208:
                        stack[a].call(stack[a + 1], stack[a + 2]);
                        break label856;
                     case 25198592:
                        stack[a] = stack[a].call(stack[a + 1], stack[a + 2]);
                        break label856;
                     case 33570816:
                        stack[a].call(stack[a + 1], stack[a + 2], stack[a + 3]);
                        break label856;
                     case 33587200:
                        stack[a] = stack[a].call(stack[a + 1], stack[a + 2], stack[a + 3]);
                        break label856;
                     default:
                        int b = i >>> 23;
                        int c = i >> 14 & 511;
                        v = stack[a].invoke(b > 0 ? varargsOf(stack, a + 1, b - 1) : varargsOf(stack, a + 1, top - v.narg() - (a + 1), v));
                        if (c > 0) {
                           v.copyto(stack, a, c - 1);
                           v = NONE;
                        } else {
                           top = a + v.narg();
                           v = v.dealias();
                        }
                        break label856;
                  }
               case 30:
                  switch (i & -8388608) {
                     case 8388608:
                        return new TailcallVarargs(stack[a], NONE);
                     case 16777216:
                        return new TailcallVarargs(stack[a], stack[a + 1]);
                     case 25165824:
                        return new TailcallVarargs(stack[a], varargsOf(stack[a + 1], stack[a + 2]));
                     case 33554432:
                        return new TailcallVarargs(stack[a], varargsOf(stack[a + 1], stack[a + 2], stack[a + 3]));
                     default:
                        int b = i >>> 23;
                        v = b > 0 ? varargsOf(stack, a + 1, b - 1) : varargsOf(stack, a + 1, top - v.narg() - (a + 1), v);
                        return new TailcallVarargs(stack[a], v);
                  }
               case 31:
                  int b = i >>> 23;
                  switch (b) {
                     case 0:
                        return varargsOf(stack, a, top - v.narg() - a, v);
                     case 1:
                        return NONE;
                     case 2:
                        return stack[a];
                     default:
                        return varargsOf(stack, a, b - 1);
                  }
               case 32: {
                  LuaValue limit = stack[a + 1];
                  LuaValue step = stack[a + 2];
                  LuaValue idx = stack[a].add(step);
                  if (step.gt_b(0) ? idx.lteq_b(limit) : idx.gteq_b(limit)) {
                     stack[a] = idx;
                     stack[a + 3] = idx;
                     pc += (i >>> 14) - 131071;
                  }
                  break;
               }
               case 33: {
                  LuaValue init = stack[a].checknumber("'for' initial value must be a number");
                  LuaValue limit = stack[a + 1].checknumber("'for' limit must be a number");
                  LuaValue step = stack[a + 2].checknumber("'for' step must be a number");
                  stack[a] = init.sub(step);
                  stack[a + 1] = limit;
                  stack[a + 2] = step;
                  pc += (i >>> 14) - 131071;
                  break;
               }
               case 34:
                  v = stack[a].invoke(varargsOf(stack[a + 1], stack[a + 2]));
                  int cxxxxxxxxxxxxxx = i >> 14 & 511;

                  while (--cxxxxxxxxxxxxxx >= 0) {
                     stack[a + 3 + cxxxxxxxxxxxxxx] = v.arg(cxxxxxxxxxxxxxx + 1);
                  }

                  v = NONE;
                  break;
               case 35:
                  if (!stack[a + 1].isnil()) {
                     stack[a] = stack[a + 1];
                     pc += (i >>> 14) - 131071;
                  }
                  break;
               case 36:
                  int cxxxxxxxxxxxxxx;
                  if ((cxxxxxxxxxxxxxx = i >> 14 & 511) == 0) {
                     cxxxxxxxxxxxxxx = code[++pc];
                  }

                  int offset = (cxxxxxxxxxxxxxx - 1) * 50;
                  LuaValue oxx = stack[a];
                  int bxxxxxxxxxxxx;
                  if ((bxxxxxxxxxxxx = i >>> 23) == 0) {
                     bxxxxxxxxxxxx = top - a - 1;
                     int m = bxxxxxxxxxxxx - v.narg();

                     int j;
                     for (j = 1; j <= m; j++) {
                        oxx.set(offset + j, stack[a + j]);
                     }

                     while (j <= bxxxxxxxxxxxx) {
                        oxx.set(offset + j, v.arg(j - m));
                        j++;
                     }
                  } else {
                     oxx.presize(offset + bxxxxxxxxxxxx);

                     for (int j = 1; j <= bxxxxxxxxxxxx; j++) {
                        oxx.set(offset + j, stack[a + j]);
                     }
                  }
                  break;
               case 37:
                  Prototype newp = this.p.p[i >>> 14];
                  LuaClosure ncl = new LuaClosure(newp, this.globals);
                  Upvaldesc[] uv = newp.upvalues;
                  int j = 0;

                  for (int nup = uv.length; j < nup; j++) {
                     if (uv[j].instack) {
                        ncl.upValues[j] = this.findupval(stack, uv[j].idx, openups);
                     } else {
                        ncl.upValues[j] = this.upValues[uv[j].idx];
                     }
                  }

                  stack[a] = ncl;
                  break;
               case 38:
                  int bxxxxxxxxxxx = i >>> 23;
                  if (bxxxxxxxxxxx == 0) {
                     top = a + varargs.narg();
                     v = varargs;
                  } else {
                     for (int j = 1; j < bxxxxxxxxxxx; j++) {
                        stack[a + j - 1] = varargs.arg(j);
                     }
                  }
                  break;
               case 39:
                  throw new IllegalArgumentException("Uexecutable opcode: OP_EXTRAARG");
               default:
                  throw new IllegalArgumentException("Illegal opcode: " + (i & 63));
            }

            pc++;
         }
      } catch (LuaError le) {
         if (le.traceback == null) {
            this.processErrorHooks(le, this.p, pc);
         }

         throw le;
      } catch (Exception e) {
         LuaError le = new LuaError(e);
         this.processErrorHooks(le, this.p, pc);
         throw le;
      } finally {
         if (openups != null) {
            int u = openups.length;

            while (--u >= 0) {
               if (openups[u] != null) {
                  openups[u].close();
               }
            }
         }

         if (this.globals != null && this.globals.debuglib != null) {
            this.globals.debuglib.onReturn();
         }
      }
   }

   String errorHook(String msg, int level) {
      if (this.globals == null) {
         return msg;
      }

      LuaThread r = this.globals.running;
      if (r.errorfunc == null) {
         return this.globals.debuglib != null ? msg + "\n" + this.globals.debuglib.traceback(level) : msg;
      }

      LuaValue e = r.errorfunc;
      r.errorfunc = null;

      try {
         return e.call(LuaValue.valueOf(msg)).tojstring();
      } catch (Throwable t) {
         return "error in error handling";
      } finally {
         r.errorfunc = e;
      }
   }

   private void processErrorHooks(LuaError le, Prototype p, int pc) {
      String file = "?";
      int line = -1;
      DebugLib.CallFrame frame = null;
      if (this.globals != null && this.globals.debuglib != null) {
         frame = this.globals.debuglib.getCallFrame(le.level);
         if (frame != null) {
            String src = frame.shortsource();
            file = src != null ? src : "?";
            line = frame.currentline();
         }
      }

      if (frame == null) {
         file = p.source != null ? p.source.tojstring() : "?";
         line = p.lineinfo != null && pc >= 0 && pc < p.lineinfo.length ? p.lineinfo[pc] : -1;
      }

      le.fileline = file + ":" + line;
      le.traceback = this.errorHook(le.getMessage(), le.level);
   }

   private UpValue findupval(LuaValue[] stack, short idx, UpValue[] openups) {
      int n = openups.length;

      for (int i = 0; i < n; i++) {
         if (openups[i] != null && openups[i].index == idx) {
            return openups[i];
         }
      }

      for (int i = 0; i < n; i++) {
         if (openups[i] == null) {
            return openups[i] = new UpValue(stack, idx);
         }
      }

      error("No space for upvalue");
      return null;
   }

   protected LuaValue getUpvalue(int i) {
      return this.upValues[i].getValue();
   }

   protected void setUpvalue(int i, LuaValue v) {
      this.upValues[i].setValue(v);
   }

   @Override
   public String name() {
      return "<" + this.p.shortsource() + ":" + this.p.linedefined + ">";
   }
}

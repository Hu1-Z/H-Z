package org.luaj.vm2.lib;

import java.io.IOException;
import java.io.InputStream;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaString;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaThread;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

public class BaseLib extends TwoArgFunction implements ResourceFinder {
   Globals globals;

   @Override
   public LuaValue call(LuaValue modname, LuaValue env) {
      this.globals = env.checkglobals();
      this.globals.finder = this;
      this.globals.baselib = this;
      env.set("_G", env);
      env.set("_VERSION", "Luaj 0.0");
      env.set("assert", new BaseLib._assert());
      env.set("collectgarbage", new BaseLib.collectgarbage());
      env.set("dofile", new BaseLib.dofile());
      env.set("error", new BaseLib.error());
      env.set("getmetatable", new BaseLib.getmetatable());
      env.set("load", new BaseLib.load());
      env.set("loadfile", new BaseLib.loadfile());
      env.set("pcall", new BaseLib.pcall());
      env.set("print", new BaseLib.print(this));
      env.set("rawequal", new BaseLib.rawequal());
      env.set("rawget", new BaseLib.rawget());
      env.set("rawlen", new BaseLib.rawlen());
      env.set("rawset", new BaseLib.rawset());
      env.set("select", new BaseLib.select());
      env.set("setmetatable", new BaseLib.setmetatable());
      env.set("tonumber", new BaseLib.tonumber());
      env.set("tostring", new BaseLib.tostring());
      env.set("type", new BaseLib.type());
      env.set("xpcall", new BaseLib.xpcall());
      BaseLib.next next;
      env.set("next", next = new BaseLib.next());
      env.set("pairs", new BaseLib.pairs(next));
      env.set("ipairs", new BaseLib.ipairs());
      return env;
   }

   @Override
   public InputStream findResource(String filename) {
      return this.getClass().getResourceAsStream(filename.startsWith("/") ? filename : "/" + filename);
   }

   public Varargs loadFile(String filename, String mode, LuaValue env) {
      InputStream is = this.globals.finder.findResource(filename);
      if (is == null) {
         return varargsOf(NIL, valueOf("cannot open " + filename + ": No such file or directory"));
      }

      try {
         return this.loadStream(is, "@" + filename, mode, env);
      } finally {
         try {
            is.close();
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }

   public Varargs loadStream(InputStream is, String chunkname, String mode, LuaValue env) {
      try {
         return is == null ? varargsOf(NIL, valueOf("not found: " + chunkname)) : this.globals.load(is, chunkname, mode, env);
      } catch (Exception e) {
         return varargsOf(NIL, valueOf(e.getMessage()));
      }
   }

   private static class StringInputStream extends InputStream {
      final LuaValue func;
      byte[] bytes;
      int offset;
      int remaining = 0;

      StringInputStream(LuaValue func) {
         this.func = func;
      }

      @Override
      public int read() throws IOException {
         if (this.remaining < 0) {
            return -1;
         }

         if (this.remaining == 0) {
            LuaValue s = this.func.call();
            if (s.isnil()) {
               return this.remaining = -1;
            }

            LuaString ls = s.strvalue();
            this.bytes = ls.m_bytes;
            this.offset = ls.m_offset;
            this.remaining = ls.m_length;
            if (this.remaining <= 0) {
               return -1;
            }
         }

         this.remaining--;
         return 0xFF & this.bytes[this.offset++];
      }
   }

   static final class _assert extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         if (!args.arg1().toboolean()) {
            error(args.narg() > 1 ? args.optjstring(2, "assertion failed!") : "assertion failed!");
         }

         return args;
      }
   }

   static final class collectgarbage extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         String s = args.optjstring(1, "collect");
         if ("collect".equals(s)) {
            System.gc();
            return ZERO;
         } else if ("count".equals(s)) {
            Runtime rt = Runtime.getRuntime();
            long used = rt.totalMemory() - rt.freeMemory();
            return varargsOf(valueOf(used / 1024.0), valueOf(used % 1024L));
         } else if ("step".equals(s)) {
            System.gc();
            return LuaValue.TRUE;
         } else {
            argerror(1, "invalid option '" + s + "'");
            return NIL;
         }
      }
   }

   final class dofile extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         args.argcheck(args.isstring(1) || args.isnil(1), 1, "filename must be string or nil");
         String filename = args.isstring(1) ? args.tojstring(1) : null;
         Varargs v = filename == null
            ? BaseLib.this.loadStream(BaseLib.this.globals.STDIN, "=stdin", "bt", BaseLib.this.globals)
            : BaseLib.this.loadFile(args.checkjstring(1), "bt", BaseLib.this.globals);
         return v.isnil(1) ? error(v.tojstring(2)) : v.arg1().invoke();
      }
   }

   static final class error extends TwoArgFunction {
      @Override
      public LuaValue call(LuaValue arg1, LuaValue arg2) {
         if (arg1.isnil()) {
            throw new LuaError(NIL);
         } else if (arg1.isstring() && arg2.optint(1) != 0) {
            throw new LuaError(arg1.tojstring(), arg2.optint(1));
         } else {
            throw new LuaError(arg1);
         }
      }
   }

   static final class getmetatable extends LibFunction {
      @Override
      public LuaValue call() {
         return argerror(1, "value expected");
      }

      @Override
      public LuaValue call(LuaValue arg) {
         LuaValue mt = arg.getmetatable();
         return mt != null ? mt.rawget(METATABLE).optvalue(mt) : NIL;
      }
   }

   static final class inext extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         return args.checktable(1).inext(args.arg(2));
      }
   }

   static final class ipairs extends VarArgFunction {
      BaseLib.inext inext = new BaseLib.inext();

      @Override
      public Varargs invoke(Varargs args) {
         return varargsOf(this.inext, args.checktable(1), ZERO);
      }
   }

   final class load extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaValue ld = args.arg1();
         if (!ld.isstring() && !ld.isfunction()) {
            throw new LuaError("bad argument #1 to 'load' (string or function expected, got " + ld.typename() + ")");
         }

         String source = args.optjstring(2, ld.isstring() ? ld.tojstring() : "=(load)");
         String mode = args.optjstring(3, "bt");
         LuaValue env = args.optvalue(4, BaseLib.this.globals);
         return BaseLib.this.loadStream(ld.isstring() ? ld.strvalue().toInputStream() : new BaseLib.StringInputStream(ld.checkfunction()), source, mode, env);
      }
   }

   final class loadfile extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         args.argcheck(args.isstring(1) || args.isnil(1), 1, "filename must be string or nil");
         String filename = args.isstring(1) ? args.tojstring(1) : null;
         String mode = args.optjstring(2, "bt");
         LuaValue env = args.optvalue(3, BaseLib.this.globals);
         return filename == null ? BaseLib.this.loadStream(BaseLib.this.globals.STDIN, "=stdin", mode, env) : BaseLib.this.loadFile(filename, mode, env);
      }
   }

   static final class next extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         return args.checktable(1).next(args.arg(2));
      }
   }

   static final class pairs extends VarArgFunction {
      final BaseLib.next next;

      pairs(BaseLib.next next) {
         this.next = next;
      }

      @Override
      public Varargs invoke(Varargs args) {
         return varargsOf(this.next, args.checktable(1), NIL);
      }
   }

   final class pcall extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaValue func = args.checkvalue(1);
         if (BaseLib.this.globals != null && BaseLib.this.globals.debuglib != null) {
            BaseLib.this.globals.debuglib.onCall(this);
         }

         try {
            return varargsOf(TRUE, func.invoke(args.subargs(2)));
         } catch (LuaError le) {
            LuaValue m = le.getMessageObject();
            return varargsOf(FALSE, m != null ? m : NIL);
         } catch (Exception e) {
            String m = e.getMessage();
            return varargsOf(FALSE, valueOf(m != null ? m : e.toString()));
         } finally {
            if (BaseLib.this.globals != null && BaseLib.this.globals.debuglib != null) {
               BaseLib.this.globals.debuglib.onReturn();
            }
         }
      }
   }

   final class print extends VarArgFunction {
      final BaseLib baselib;

      print(BaseLib baselib) {
         this.baselib = baselib;
      }

      @Override
      public Varargs invoke(Varargs args) {
         LuaValue tostring = BaseLib.this.globals.get("tostring");
         int i = 1;

         for (int n = args.narg(); i <= n; i++) {
            if (i > 1) {
               BaseLib.this.globals.STDOUT.print('\t');
            }

            LuaString s = tostring.call(args.arg(i)).strvalue();
            BaseLib.this.globals.STDOUT.print(s.tojstring());
         }

         BaseLib.this.globals.STDOUT.print('\n');
         return NONE;
      }
   }

   static final class rawequal extends LibFunction {
      @Override
      public LuaValue call() {
         return argerror(1, "value expected");
      }

      @Override
      public LuaValue call(LuaValue arg) {
         return argerror(2, "value expected");
      }

      @Override
      public LuaValue call(LuaValue arg1, LuaValue arg2) {
         return valueOf(arg1.raweq(arg2));
      }
   }

   static final class rawget extends TableLibFunction {
      @Override
      public LuaValue call(LuaValue arg) {
         return argerror(2, "value expected");
      }

      @Override
      public LuaValue call(LuaValue arg1, LuaValue arg2) {
         return arg1.checktable().rawget(arg2);
      }
   }

   static final class rawlen extends LibFunction {
      @Override
      public LuaValue call(LuaValue arg) {
         return valueOf(arg.rawlen());
      }
   }

   static final class rawset extends TableLibFunction {
      @Override
      public LuaValue call(LuaValue table) {
         return argerror(2, "value expected");
      }

      @Override
      public LuaValue call(LuaValue table, LuaValue index) {
         return argerror(3, "value expected");
      }

      @Override
      public LuaValue call(LuaValue table, LuaValue index, LuaValue value) {
         LuaTable t = table.checktable();
         if (!index.isvalidkey()) {
            argerror(2, "table index is nil");
         }

         t.rawset(index, value);
         return t;
      }
   }

   static final class select extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         int n = args.narg() - 1;
         if (args.arg1().equals(valueOf("#"))) {
            return valueOf(n);
         }

         int i = args.checkint(1);
         if (i == 0 || i < -n) {
            argerror(1, "index out of range");
         }

         return args.subargs(i < 0 ? n + i + 2 : i + 1);
      }
   }

   static final class setmetatable extends TableLibFunction {
      @Override
      public LuaValue call(LuaValue table) {
         return argerror(2, "nil or table expected");
      }

      @Override
      public LuaValue call(LuaValue table, LuaValue metatable) {
         LuaValue mt0 = table.checktable().getmetatable();
         if (mt0 != null && !mt0.rawget(METATABLE).isnil()) {
            error("cannot change a protected metatable");
         }

         return table.setmetatable(metatable.isnil() ? null : metatable.checktable());
      }
   }

   static final class tonumber extends LibFunction {
      @Override
      public LuaValue call(LuaValue e) {
         return e.tonumber();
      }

      @Override
      public LuaValue call(LuaValue e, LuaValue base) {
         if (base.isnil()) {
            return e.tonumber();
         }

         int b = base.checkint();
         if (b < 2 || b > 36) {
            argerror(2, "base out of range");
         }

         return e.checkstring().tonumber(b);
      }
   }

   static final class tostring extends LibFunction {
      @Override
      public LuaValue call(LuaValue arg) {
         LuaValue h = arg.metatag(TOSTRING);
         if (!h.isnil()) {
            return h.call(arg);
         }

         LuaValue v = arg.tostring();
         return !v.isnil() ? v : valueOf(arg.tojstring());
      }
   }

   static final class type extends LibFunction {
      @Override
      public LuaValue call(LuaValue arg) {
         return valueOf(arg.typename());
      }
   }

   final class xpcall extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaThread t = BaseLib.this.globals.running;
         LuaValue preverror = t.errorfunc;
         t.errorfunc = args.checkvalue(2);

         try {
            if (BaseLib.this.globals != null && BaseLib.this.globals.debuglib != null) {
               BaseLib.this.globals.debuglib.onCall(this);
            }

            try {
               return varargsOf(TRUE, args.arg1().invoke(args.subargs(3)));
            } catch (LuaError le) {
               LuaValue m = le.getMessageObject();
               return varargsOf(FALSE, m != null ? m : NIL);
            } catch (Exception e) {
               String m = e.getMessage();
               return varargsOf(FALSE, valueOf(m != null ? m : e.toString()));
            } finally {
               if (BaseLib.this.globals != null && BaseLib.this.globals.debuglib != null) {
                  BaseLib.this.globals.debuglib.onReturn();
               }
            }
         } finally {
            t.errorfunc = preverror;
         }
      }
   }
}

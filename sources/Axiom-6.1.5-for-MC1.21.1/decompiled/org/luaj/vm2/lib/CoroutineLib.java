package org.luaj.vm2.lib;

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaThread;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

public class CoroutineLib extends TwoArgFunction {
   static int coroutine_count = 0;
   Globals globals;

   @Override
   public LuaValue call(LuaValue modname, LuaValue env) {
      this.globals = env.checkglobals();
      LuaTable coroutine = new LuaTable();
      coroutine.set("create", new CoroutineLib.Create());
      coroutine.set("resume", new CoroutineLib.Resume());
      coroutine.set("running", new CoroutineLib.Running());
      coroutine.set("status", new CoroutineLib.Status());
      coroutine.set("yield", new CoroutineLib.Yield());
      coroutine.set("wrap", new CoroutineLib.Wrap());
      env.set("coroutine", coroutine);
      if (!env.get("package").isnil()) {
         env.get("package").get("loaded").set("coroutine", coroutine);
      }

      return coroutine;
   }

   final class Create extends LibFunction {
      @Override
      public LuaValue call(LuaValue f) {
         return new LuaThread(CoroutineLib.this.globals, f.checkfunction());
      }
   }

   static final class Resume extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaThread t = args.checkthread(1);
         return t.resume(args.subargs(2));
      }
   }

   final class Running extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaThread r = CoroutineLib.this.globals.running;
         return varargsOf(r, valueOf(r.isMainThread()));
      }
   }

   static final class Status extends LibFunction {
      @Override
      public LuaValue call(LuaValue t) {
         LuaThread lt = t.checkthread();
         return valueOf(lt.getStatus());
      }
   }

   final class Wrap extends LibFunction {
      @Override
      public LuaValue call(LuaValue f) {
         LuaValue func = f.checkfunction();
         LuaThread thread = new LuaThread(CoroutineLib.this.globals, func);
         return new CoroutineLib.Wrapper(thread);
      }
   }

   static final class Wrapper extends VarArgFunction {
      final LuaThread luathread;

      Wrapper(LuaThread luathread) {
         this.luathread = luathread;
      }

      @Override
      public Varargs invoke(Varargs args) {
         Varargs result = this.luathread.resume(args);
         return result.arg1().toboolean() ? result.subargs(2) : error(result.arg(2).tojstring());
      }
   }

   final class Yield extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         return CoroutineLib.this.globals.yield(args);
      }
   }
}

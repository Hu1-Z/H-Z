package org.luaj.vm2.lib;

import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

public class TableLib extends TwoArgFunction {
   @Override
   public LuaValue call(LuaValue modname, LuaValue env) {
      LuaTable table = new LuaTable();
      table.set("concat", new TableLib.concat());
      table.set("insert", new TableLib.insert());
      table.set("pack", new TableLib.pack());
      table.set("remove", new TableLib.remove());
      table.set("sort", new TableLib.sort());
      table.set("unpack", new TableLib.unpack());
      env.set("table", table);
      if (!env.get("package").isnil()) {
         env.get("package").get("loaded").set("table", table);
      }

      return NIL;
   }

   static class concat extends TableLibFunction {
      @Override
      public LuaValue call(LuaValue list) {
         return list.checktable().concat(EMPTYSTRING, 1, list.length());
      }

      @Override
      public LuaValue call(LuaValue list, LuaValue sep) {
         return list.checktable().concat(sep.checkstring(), 1, list.length());
      }

      @Override
      public LuaValue call(LuaValue list, LuaValue sep, LuaValue i) {
         return list.checktable().concat(sep.checkstring(), i.checkint(), list.length());
      }

      @Override
      public LuaValue call(LuaValue list, LuaValue sep, LuaValue i, LuaValue j) {
         return list.checktable().concat(sep.checkstring(), i.checkint(), j.checkint());
      }
   }

   static class insert extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         switch (args.narg()) {
            case 2: {
               LuaTable table = args.checktable(1);
               table.insert(table.length() + 1, args.arg(2));
               return NONE;
            }
            case 3: {
               LuaTable table = args.checktable(1);
               int pos = args.checkint(2);
               int max = table.length() + 1;
               if (pos < 1 || pos > max) {
                  argerror(2, "position out of bounds: " + pos + " not between 1 and " + max);
               }

               table.insert(pos, args.arg(3));
               return NONE;
            }
            default:
               return error("wrong number of arguments to 'table.insert': " + args.narg() + " (must be 2 or 3)");
         }
      }
   }

   static class pack extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaValue t = tableOf(args, 1);
         t.set("n", args.narg());
         return t;
      }
   }

   static class remove extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaTable table = args.checktable(1);
         int size = table.length();
         int pos = args.optint(2, size);
         if (pos != size && (pos < 1 || pos > size + 1)) {
            argerror(2, "position out of bounds: " + pos + " not between 1 and " + (size + 1));
         }

         return table.remove(pos);
      }
   }

   static class sort extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         args.checktable(1).sort(args.isnil(2) ? NIL : args.checkfunction(2));
         return NONE;
      }
   }

   static class unpack extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaTable t = args.checktable(1);
         int len = args.arg(3).isnil() ? t.length() : 0;
         return t.unpack(args.optint(2, 1), args.optint(3, len));
      }
   }
}

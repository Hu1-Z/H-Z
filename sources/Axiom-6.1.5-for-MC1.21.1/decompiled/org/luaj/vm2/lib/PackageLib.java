package org.luaj.vm2.lib;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileSystems;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaString;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

public class PackageLib extends TwoArgFunction {
   public static final String DEFAULT_LUA_PATH;
   static final LuaString _LOADED;
   private static final LuaString _LOADLIB;
   static final LuaString _PRELOAD;
   static final LuaString _PATH;
   static final LuaString _SEARCHPATH;
   static final LuaString _SEARCHERS;
   static final LuaString _SEEALL;
   Globals globals;
   LuaTable package_;
   public PackageLib.preload_searcher preload_searcher;
   public PackageLib.lua_searcher lua_searcher;
   public PackageLib.java_searcher java_searcher;
   private static final LuaString _SENTINEL;
   private static final String FILE_SEP;

   @Override
   public LuaValue call(LuaValue modname, LuaValue env) {
      this.globals = env.checkglobals();
      this.globals.set("require", new PackageLib.require());
      this.package_ = new LuaTable();
      this.package_.set(_LOADED, new LuaTable());
      this.package_.set(_PRELOAD, new LuaTable());
      this.package_.set(_PATH, LuaValue.valueOf(DEFAULT_LUA_PATH));
      this.package_.set(_LOADLIB, new PackageLib.loadlib());
      this.package_.set(_SEARCHPATH, new PackageLib.searchpath());
      this.package_.set(_SEEALL, new PackageLib.seeall());
      LuaTable searchers = new LuaTable();
      searchers.set(1, this.preload_searcher = new PackageLib.preload_searcher());
      searchers.set(2, this.lua_searcher = new PackageLib.lua_searcher());
      searchers.set(3, this.java_searcher = new PackageLib.java_searcher());
      this.package_.set(_SEARCHERS, searchers);
      this.package_.set("config", FILE_SEP + "\n;\n?\n!\n-\n");
      this.package_.get(_LOADED).set("package", this.package_);
      env.set("package", this.package_);
      this.globals.package_ = this;
      return env;
   }

   public void setIsLoaded(String name, LuaTable value) {
      this.package_.get(_LOADED).set(name, value);
   }

   public void setLuaPath(String newLuaPath) {
      this.package_.set(_PATH, LuaValue.valueOf(newLuaPath));
   }

   @Override
   public String tojstring() {
      return "package";
   }

   public static final String toClassname(String filename) {
      int n = filename.length();
      int j = n;
      if (filename.endsWith(".lua")) {
         j -= 4;
      }

      for (int k = 0; k < j; k++) {
         char c = filename.charAt(k);
         if (!isClassnamePart(c) || c == '/' || c == '\\') {
            StringBuffer sb = new StringBuffer(j);

            for (int i = 0; i < j; i++) {
               c = filename.charAt(i);
               sb.append((char)(isClassnamePart(c) ? c : (c != '/' && c != '\\' ? '_' : '.')));
            }

            return sb.toString();
         }
      }

      return n == j ? filename : filename.substring(0, j);
   }

   private static final boolean isClassnamePart(char c) {
      if ((c < 'a' || c > 'z') && (c < 'A' || c > 'Z') && (c < '0' || c > '9')) {
         switch (c) {
            case '$':
            case '.':
            case '_':
               return true;
            default:
               return false;
         }
      } else {
         return true;
      }
   }

   static {
      String path = null;

      try {
         path = System.getProperty("luaj.package.path");
      } catch (Exception e) {
         System.out.println(e.toString());
      }

      if (path == null) {
         path = "?.lua";
      }

      DEFAULT_LUA_PATH = path;
      _LOADED = valueOf("loaded");
      _LOADLIB = valueOf("loadlib");
      _PRELOAD = valueOf("preload");
      _PATH = valueOf("path");
      _SEARCHPATH = valueOf("searchpath");
      _SEARCHERS = valueOf("searchers");
      _SEEALL = valueOf("seeall");
      _SENTINEL = valueOf("\u0001");
      FILE_SEP = FileSystems.getDefault().getSeparator();
   }

   public class java_searcher extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         String name = args.checkjstring(1);
         String classname = PackageLib.toClassname(name);
         Class c = null;
         LuaValue v = null;

         try {
            c = Class.forName(classname);
            v = (LuaValue)c.newInstance();
            if (v.isfunction()) {
               ((LuaFunction)v).initupvalue1(PackageLib.this.globals);
            }

            return varargsOf(v, PackageLib.this.globals);
         } catch (ClassNotFoundException cnfe) {
            return valueOf("\n\tno class '" + classname + "'");
         } catch (Exception e) {
            return valueOf("\n\tjava load failed on '" + classname + "', " + e);
         }
      }
   }

   public static class loadlib extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         args.checkstring(1);
         return varargsOf(NIL, valueOf("dynamic libraries not enabled"), valueOf("absent"));
      }
   }

   public class lua_searcher extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaString name = args.checkstring(1);
         LuaValue path = PackageLib.this.package_.get(PackageLib._PATH);
         if (!path.isstring()) {
            return valueOf("package.path is not a string");
         }

         Varargs v = PackageLib.this.package_.get(PackageLib._SEARCHPATH).invoke(varargsOf(name, path));
         if (!v.isstring(1)) {
            return v.arg(2).tostring();
         }

         LuaString filename = v.arg1().strvalue();
         v = PackageLib.this.globals.loadfile(filename.tojstring());
         return v.arg1().isfunction() ? LuaValue.varargsOf(v.arg1(), filename) : varargsOf(NIL, valueOf("'" + filename + "': " + v.arg(2).tojstring()));
      }
   }

   public class preload_searcher extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         LuaString name = args.checkstring(1);
         LuaValue val = PackageLib.this.package_.get(PackageLib._PRELOAD).get(name);
         return val.isnil() ? valueOf("\n\tno field package.preload['" + name + "']") : val;
      }
   }

   public class require extends OneArgFunction {
      @Override
      public LuaValue call(LuaValue arg) {
         LuaString name = arg.checkstring();
         LuaValue loaded = PackageLib.this.package_.get(PackageLib._LOADED);
         LuaValue result = loaded.get(name);
         if (result.toboolean()) {
            if (result == PackageLib._SENTINEL) {
               error("loop or previous error loading module '" + name + "'");
            }

            return result;
         } else {
            LuaTable tbl = PackageLib.this.package_.get(PackageLib._SEARCHERS).checktable();
            StringBuffer sb = new StringBuffer();
            Varargs loader = null;
            int i = 1;

            while (true) {
               LuaValue searcher = tbl.get(i);
               if (searcher.isnil()) {
                  error("module '" + name + "' not found: " + name + sb);
               }

               loader = searcher.invoke(name);
               if (loader.isfunction(1)) {
                  loaded.set(name, PackageLib._SENTINEL);
                  result = loader.arg1().call(name, loader.arg(2));
                  if (!result.isnil()) {
                     loaded.set(name, result);
                  } else if ((result = loaded.get(name)) == PackageLib._SENTINEL) {
                     result = LuaValue.TRUE;
                     loaded.set(name, LuaValue.TRUE);
                  }

                  return result;
               }

               if (loader.isstring(1)) {
                  sb.append(loader.tojstring(1));
               }

               i++;
            }
         }
      }
   }

   public class searchpath extends VarArgFunction {
      @Override
      public Varargs invoke(Varargs args) {
         String name = args.checkjstring(1);
         String path = args.checkjstring(2);
         String sep = args.optjstring(3, ".");
         String rep = args.optjstring(4, PackageLib.FILE_SEP);
         int e = -1;
         int n = path.length();
         StringBuffer sb = null;
         name = name.replace(sep.charAt(0), rep.charAt(0));

         while (e < n) {
            int b = e + 1;
            e = path.indexOf(59, b);
            if (e < 0) {
               e = path.length();
            }

            String template = path.substring(b, e);
            int q = template.indexOf(63);
            String filename = template;
            if (q >= 0) {
               filename = template.substring(0, q) + name + template.substring(q + 1);
            }

            InputStream is = PackageLib.this.globals.finder.findResource(filename);
            if (is != null) {
               try {
                  is.close();
               } catch (IOException var15) {
               }

               return valueOf(filename);
            }

            if (sb == null) {
               sb = new StringBuffer();
            }

            sb.append("\n\t" + filename);
         }

         return varargsOf(NIL, valueOf(sb.toString()));
      }
   }

   public class seeall extends OneArgFunction {
      @Override
      public LuaValue call(LuaValue arg) {
         LuaTable mt = new LuaTable();
         mt.set(LuaValue.INDEX, PackageLib.this.globals);
         arg.checktable().setmetatable(mt);
         return LuaValue.NONE;
      }
   }
}

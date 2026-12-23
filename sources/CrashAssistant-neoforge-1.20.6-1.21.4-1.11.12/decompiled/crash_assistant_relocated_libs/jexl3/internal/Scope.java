package crash_assistant_relocated_libs.jexl3.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class Scope {
   static final Object UNDECLARED = new Object() {
      @Override
      public String toString() {
         return "??";
      }
   };
   static final Object UNDEFINED = new Object() {
      @Override
      public String toString() {
         return "?";
      }
   };
   private static final String[] EMPTY_STRS = new String[0];
   private final Scope parent;
   private int parms;
   private int vars;
   private Map<String, Integer> namedVariables;
   private Map<Integer, Integer> capturedVariables;
   private LexicalScope lexicalVariables;

   public Scope(Scope scope, String... parameters) {
      if (parameters != null) {
         this.parms = parameters.length;
         this.namedVariables = new LinkedHashMap<>();

         for (int p = 0; p < this.parms; p++) {
            this.namedVariables.put(parameters[p], p);
         }
      } else {
         this.parms = 0;
      }

      this.vars = 0;
      this.parent = scope;
   }

   static Map<String, Integer> getSymbolsMap(Scope scope) {
      return scope != null && scope.namedVariables != null ? Collections.unmodifiableMap(scope.namedVariables) : Collections.emptyMap();
   }

   public boolean addLexical(int s) {
      if (this.lexicalVariables == null) {
         this.lexicalVariables = new LexicalScope();
      }

      return this.lexicalVariables.addSymbol(s);
   }

   public Frame createFrame(boolean ref, Frame frame, Object... args) {
      if (this.namedVariables == null) {
         return null;
      }

      Object[] arguments = new Object[this.namedVariables.size()];
      Arrays.fill(arguments, UNDECLARED);
      Frame newFrame;
      if (frame != null && this.capturedVariables != null && this.parent != null) {
         for (Entry<Integer, Integer> capture : this.capturedVariables.entrySet()) {
            Integer target = capture.getKey();
            Integer source = capture.getValue();
            boolean lexical = this.lexicalVariables != null && this.lexicalVariables.hasSymbol(target);
            Object arg = frame.capture(source, lexical);
            arguments[target] = arg;
         }

         newFrame = frame.newFrame(this, arguments, 0);
      } else {
         newFrame = ref ? new ReferenceFrame(this, arguments, 0) : new Frame(this, arguments, 0);
      }

      return newFrame.assign(args);
   }

   public int declareParameter(String param) {
      if (this.namedVariables == null) {
         this.namedVariables = new LinkedHashMap<>();
      } else if (this.vars > 0) {
         throw new IllegalStateException("cant declare parameters after variables");
      }

      return this.namedVariables.computeIfAbsent(param, name -> {
         int register = this.namedVariables.size();
         this.parms++;
         return register;
      });
   }

   public int declareVariable(String varName) {
      if (this.namedVariables == null) {
         this.namedVariables = new LinkedHashMap<>();
      }

      return this.namedVariables.computeIfAbsent(varName, name -> {
         int register = this.namedVariables.size();
         this.vars++;
         if (this.parent != null) {
            Integer pr = this.parent.getSymbol(name, true);
            if (pr != null) {
               if (this.capturedVariables == null) {
                  this.capturedVariables = new LinkedHashMap<>();
               }

               this.capturedVariables.put(register, pr);
            }
         }

         return register;
      });
   }

   public int getArgCount() {
      return this.parms;
   }

   public Integer getCaptured(int symbol) {
      if (this.capturedVariables != null) {
         for (Entry<Integer, Integer> capture : this.capturedVariables.entrySet()) {
            Integer source = capture.getValue();
            if (source == symbol) {
               return capture.getKey();
            }
         }
      }

      return null;
   }

   public int getCaptureDeclaration(int symbol) {
      Integer declared = this.capturedVariables != null ? this.capturedVariables.get(symbol) : null;
      return declared != null ? declared : -1;
   }

   public String[] getCapturedVariables() {
      if (this.capturedVariables != null) {
         List<String> captured = new ArrayList<>(this.vars);

         for (Entry<String, Integer> entry : this.namedVariables.entrySet()) {
            int symnum = entry.getValue();
            if (symnum >= this.parms && this.capturedVariables.containsKey(symnum)) {
               captured.add(entry.getKey());
            }
         }

         if (!captured.isEmpty()) {
            return captured.toArray(new String[0]);
         }
      }

      return EMPTY_STRS;
   }

   public String[] getLocalVariables() {
      if (this.namedVariables != null && this.vars > 0) {
         List<String> locals = new ArrayList<>(this.vars);

         for (Entry<String, Integer> entry : this.namedVariables.entrySet()) {
            int symnum = entry.getValue();
            if (symnum >= this.parms && (this.capturedVariables == null || !this.capturedVariables.containsKey(symnum))) {
               locals.add(entry.getKey());
            }
         }

         return locals.toArray(new String[0]);
      } else {
         return EMPTY_STRS;
      }
   }

   public String[] getParameters() {
      return this.getParameters(0);
   }

   String[] getParameters(int bound) {
      int unbound = this.parms - bound;
      if (this.namedVariables != null && unbound > 0) {
         String[] pa = new String[unbound];
         int p = 0;

         for (Entry<String, Integer> entry : this.namedVariables.entrySet()) {
            int argn = entry.getValue();
            if (argn >= bound && argn < this.parms) {
               pa[p++] = entry.getKey();
            }
         }

         return pa;
      } else {
         return EMPTY_STRS;
      }
   }

   Scope getParent() {
      return this.parent;
   }

   public Integer getSymbol(String name) {
      return this.getSymbol(name, true);
   }

   private Integer getSymbol(String name, boolean capture) {
      Integer register = this.namedVariables != null ? this.namedVariables.get(name) : null;
      if (register == null && capture && this.parent != null) {
         Integer pr = this.parent.getSymbol(name, true);
         if (pr != null) {
            if (this.capturedVariables == null) {
               this.capturedVariables = new LinkedHashMap<>();
            }

            if (this.namedVariables == null) {
               this.namedVariables = new LinkedHashMap<>();
            }

            register = this.namedVariables.size();
            this.namedVariables.put(name, register);
            this.capturedVariables.put(register, pr);
         }
      }

      return register;
   }

   public String[] getSymbols() {
      return this.namedVariables != null ? this.namedVariables.keySet().toArray(new String[0]) : EMPTY_STRS;
   }

   public boolean isCapturedSymbol(int symbol) {
      return this.capturedVariables != null && this.capturedVariables.containsKey(symbol);
   }

   public boolean isLexical(int s) {
      return this.lexicalVariables != null && s >= 0 && this.lexicalVariables.hasSymbol(s);
   }
}

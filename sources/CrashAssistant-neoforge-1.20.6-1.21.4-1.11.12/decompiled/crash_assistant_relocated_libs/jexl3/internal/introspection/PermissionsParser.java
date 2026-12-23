package crash_assistant_relocated_libs.jexl3.internal.introspection;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class PermissionsParser {
   private String src;
   private int size;
   private Map<String, Permissions.NoJexlPackage> packages;
   private Set<String> wildcards;

   private void clear() {
      this.src = null;
      this.size = 0;
      this.packages = null;
      this.wildcards = null;
   }

   synchronized Permissions parse(Set<String> wildcards, Map<String, Permissions.NoJexlPackage> packages, String... srcs) {
      try {
         if (srcs != null && srcs.length != 0) {
            this.packages = packages;
            this.wildcards = wildcards;

            for (String source : srcs) {
               this.src = source;
               this.size = source.length();
               this.readPackages();
            }

            return new Permissions(wildcards, packages);
         } else {
            return Permissions.UNRESTRICTED;
         }
      } finally {
         this.clear();
      }
   }

   public Permissions parse(String... srcs) {
      return this.parse(new LinkedHashSet<>(), new ConcurrentHashMap<>(), srcs);
   }

   private int readClass(Permissions.NoJexlPackage njpackage, boolean nojexl, String outer, String inner, int offset) {
      StringBuilder temp = new StringBuilder();
      Permissions.NoJexlClass njclass = null;
      String njname = null;
      String identifier = inner;
      boolean deny = nojexl;
      boolean classPositive = false;
      boolean memberNegative = false;
      int i = offset;
      int j = -1;
      boolean isMethod = false;

      label128:
      while (true) {
         while (i < this.size) {
            char c = this.src.charAt(i);
            if (j >= i) {
               throw new IllegalStateException(this.unexpected(c, i));
            }

            j = i;
            if (Character.isWhitespace(c)) {
               i = this.readSpaces(i + 1);
               continue label128;
            }

            if (c == '#') {
               i = this.readEol(i + 1);
            } else {
               if (njclass != null && c == '}') {
                  i++;
                  break;
               }

               if (identifier == null) {
                  if (c == '-') {
                     memberNegative = true;
                     i++;
                  } else if (c == '+') {
                     deny = false;
                     i++;
                  }

                  int next = this.readIdentifier(temp, i);
                  if (i != next) {
                     identifier = temp.toString();
                     temp.setLength(0);
                     i = next;
                     continue;
                  }
               }

               if (njclass == null) {
                  if (identifier == null || c != '{') {
                     throw new IllegalStateException(this.unexpected(c, i));
                  }

                  njclass = deny ? new Permissions.NoJexlClass() : new Permissions.JexlClass();
                  classPositive = !deny;
                  memberNegative = false;
                  njname = outer != null ? outer + "$" + identifier : identifier;
                  njpackage.addNoJexl(njname, njclass);
                  identifier = null;
               } else if (identifier != null) {
                  if (c == '{') {
                     i = this.readClass(njpackage, deny, njname, identifier, i - 1);
                     identifier = null;
                     memberNegative = false;
                     continue;
                  }

                  if (c == ';') {
                     if (memberNegative && classPositive && !(njclass instanceof Permissions.AllowedNoJexlClass)) {
                        Permissions.AllowedNoJexlClass anc = new Permissions.AllowedNoJexlClass(njclass.methodNames, njclass.fieldNames);
                        njpackage.addNoJexl(njname, anc);
                        njclass = anc;
                     }

                     if (isMethod) {
                        njclass.methodNames.add(identifier);
                        isMethod = false;
                     } else {
                        njclass.fieldNames.add(identifier);
                     }

                     identifier = null;
                     memberNegative = false;
                  } else if (c == '(' && !isMethod) {
                     isMethod = true;
                  } else if (c != ')' || this.src.charAt(i - 1) != '(') {
                     throw new IllegalStateException(this.unexpected(c, i));
                  }
               }

               i++;
            }
         }

         if (njname != null) {
            if (njclass.isEmpty()) {
               njpackage.addNoJexl(njname, njclass.isPositive() ? Permissions.JEXL_CLASS : Permissions.NOJEXL_CLASS);
            } else {
               njpackage.addNoJexl(njname, njclass);
            }
         }

         return i;
      }
   }

   private int readEol(int offset) {
      int i;
      for (i = offset; i < this.size; i++) {
         char c = this.src.charAt(i);
         if (c == '\n') {
            break;
         }
      }

      return i;
   }

   private int readIdentifier(StringBuilder id, int offset) {
      return this.readIdentifier(id, offset, false, false);
   }

   private int readIdentifier(StringBuilder id, int offset, boolean dot, boolean star) {
      int begin = -1;
      boolean starf = star;
      int i = offset;
      char c = 0;

      while (i < this.size) {
         c = this.src.charAt(i);
         if (Character.isJavaIdentifierStart(c) && begin < 0) {
            begin = i;
            id.append(c);
         } else if (Character.isJavaIdentifierPart(c) && begin >= 0) {
            id.append(c);
         } else if (dot && c == '.') {
            if (this.src.charAt(i - 1) == '.') {
               throw new IllegalStateException(this.unexpected(c, i));
            }

            id.append('.');
            begin = -1;
         } else {
            if (!starf || c != '*') {
               break;
            }

            id.append('*');
            starf = false;
         }

         i++;
      }

      if (dot && c == '.') {
         throw new IllegalStateException(this.unexpected(c, i));
      } else {
         return i;
      }
   }

   private void readPackages() {
      StringBuilder temp = new StringBuilder();
      Permissions.NoJexlPackage njpackage = null;
      int i = 0;
      int j = -1;
      String pname = null;
      Boolean negative = null;

      while (i < this.size) {
         char c = this.src.charAt(i);
         if (j >= i) {
            throw new IllegalStateException(this.unexpected(c, i));
         }

         j = i;
         if (Character.isWhitespace(c)) {
            i = this.readSpaces(i + 1);
         } else if (c == '#') {
            i = this.readEol(i + 1);
         } else {
            if (pname == null) {
               int next = this.readIdentifier(temp, i, true, true);
               if (i != next) {
                  pname = temp.toString();
                  temp.setLength(0);
                  i = next;
                  if (pname.endsWith(".*")) {
                     this.wildcards.add(pname);
                     pname = null;
                  }
                  continue;
               }
            }

            if (njpackage == null) {
               if (negative == null) {
                  if (c == '-') {
                     negative = true;
                     i++;
                     continue;
                  }

                  if (c == '+') {
                     negative = false;
                     i++;
                     continue;
                  }
               }

               if (c == '{') {
                  Boolean specified = negative;
                  njpackage = this.packages.compute(pname, (n, p) -> {
                     boolean deny = specified == null ? !(p instanceof Permissions.JexlPackage) : specified;
                     Map<String, Permissions.NoJexlClass> pkgMap = p == null ? null : p.nojexl;
                     return deny ? new Permissions.NoJexlPackage(pkgMap) : new Permissions.JexlPackage(pkgMap);
                  });
                  i++;
               }
            } else if (c != '}') {
               i = this.readClass(njpackage, true, null, null, i);
            } else {
               if (njpackage.isEmpty()) {
                  this.packages.put(pname, negative != null && !negative ? Permissions.JEXL_PACKAGE : Permissions.NOJEXL_PACKAGE);
               } else {
                  this.packages.put(pname, njpackage);
               }

               njpackage = null;
               pname = null;
               negative = null;
               i++;
            }
         }
      }
   }

   private int readSpaces(int offset) {
      for (int i = offset; i < this.size; i++) {
         char c = this.src.charAt(i);
         if (!Character.isWhitespace(c)) {
            break;
         }
      }

      return offset;
   }

   private String unexpected(char c, int i) {
      return "unexpected '" + c + "'@" + i;
   }
}

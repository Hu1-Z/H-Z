package crash_assistant_relocated_libs.jexl3.parser;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class NumberParser implements Serializable {
   private static final long serialVersionUID = 1L;
   static final DecimalFormat BIGDF = new DecimalFormat("0.0b", new DecimalFormatSymbols(Locale.ROOT));
   private Number literal;
   private Class<? extends Number> clazz;

   private static boolean isNegative(Token token) {
      return token != null && "-".equals(token.image);
   }

   static Number parseDouble(Token negative, Token s) {
      return new NumberParser().assignReal(isNegative(negative), s.image).getLiteralValue();
   }

   static Number parseInteger(Token negative, Token s) {
      return new NumberParser().assignNatural(isNegative(negative), s.image).getLiteralValue();
   }

   public NumberParser() {
      this(null);
   }

   public NumberParser(Number number) {
      if (number != null) {
         this.literal = number;
         this.clazz = (Class<? extends Number>)number.getClass();
      } else {
         this.literal = null;
         this.clazz = null;
      }
   }

   NumberParser assignNatural(boolean negative, String natural) {
      String s = natural;
      int base;
      if (s.charAt(0) == '0') {
         if (s.length() <= 1 || s.charAt(1) != 'x' && s.charAt(1) != 'X') {
            base = 8;
         } else {
            base = 16;
            s = s.substring(2);
         }
      } else {
         base = 10;
      }

      int last = s.length() - 1;
      Number result;
      Class<? extends Number> rclass;
      switch (s.charAt(last)) {
         case 'H':
         case 'h':
            rclass = BigInteger.class;
            BigInteger bi = new BigInteger(s.substring(0, last), base);
            result = negative ? bi.negate() : bi;
            break;
         case 'L':
         case 'l':
            rclass = Long.class;
            long l = Long.parseLong(s.substring(0, last), base);
            result = negative ? -l : l;
            break;
         default:
            rclass = Integer.class;

            try {
               int i = Integer.parseInt(s, base);
               result = negative ? -i : i;
            } catch (NumberFormatException take2) {
               try {
                  long lx = Long.parseLong(s, base);
                  result = negative ? -lx : lx;
               } catch (NumberFormatException take3) {
                  BigInteger bix = new BigInteger(s, base);
                  result = negative ? bix.negate() : bix;
               }
            }
      }

      this.literal = result;
      this.clazz = rclass;
      return this;
   }

   NumberParser assignNatural(String str) {
      String s;
      boolean negative;
      switch (str.charAt(0)) {
         case '+':
            negative = false;
            s = str.substring(1);
            break;
         case '-':
            negative = true;
            s = str.substring(1);
            break;
         default:
            negative = false;
            s = str;
      }

      return this.assignNatural(negative, s);
   }

   NumberParser assignReal(boolean negative, String s) {
      Number result;
      Class<? extends Number> rclass;
      if (!"#NaN".equals(s) && !"NaN".equals(s)) {
         int last = s.length() - 1;
         switch (s.charAt(last)) {
            case 'B':
            case 'b':
               rclass = BigDecimal.class;
               BigDecimal bd = new BigDecimal(s.substring(0, last));
               result = negative ? bd.negate() : bd;
               break;
            case 'D':
            case 'd':
               rclass = Double.class;
               double f8 = Double.parseDouble(s.substring(0, last));
               result = negative ? -f8 : f8;
               break;
            case 'F':
            case 'f':
               rclass = Float.class;
               float f4 = Float.parseFloat(s.substring(0, last));
               result = negative ? -f4 : f4;
               break;
            default:
               rclass = Double.class;

               try {
                  double d = Double.parseDouble(s);
                  result = negative ? -d : d;
               } catch (NumberFormatException take3) {
                  BigDecimal bdx = new BigDecimal(s);
                  result = negative ? bdx.negate() : bdx;
               }
         }
      } else {
         result = Double.NaN;
         rclass = Double.class;
      }

      this.literal = result;
      this.clazz = rclass;
      return this;
   }

   NumberParser assignReal(String str) {
      String s;
      boolean negative;
      switch (str.charAt(0)) {
         case '+':
            negative = false;
            s = str.substring(1);
            break;
         case '-':
            negative = true;
            s = str.substring(1);
            break;
         default:
            negative = false;
            s = str;
      }

      return this.assignReal(negative, s);
   }

   Class<? extends Number> getLiteralClass() {
      return this.clazz;
   }

   Number getLiteralValue() {
      return this.literal;
   }

   boolean isInteger() {
      return Integer.class.equals(this.clazz);
   }

   @Override
   public String toString() {
      if (this.literal == null || this.clazz == null || Double.isNaN(this.literal.doubleValue())) {
         return "NaN";
      }

      if (BigDecimal.class.equals(this.clazz)) {
         synchronized (BIGDF) {
            return BIGDF.format(this.literal);
         }
      } else {
         StringBuilder strb = new StringBuilder(this.literal.toString());
         if (Float.class.equals(this.clazz)) {
            strb.append('f');
         } else if (Double.class.equals(this.clazz)) {
            strb.append('d');
         } else if (BigInteger.class.equals(this.clazz)) {
            strb.append('h');
         } else if (Long.class.equals(this.clazz)) {
            strb.append('l');
         }

         return strb.toString();
      }
   }
}

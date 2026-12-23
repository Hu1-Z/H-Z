package org.apache.bcel.classfile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.CharArrayReader;
import java.io.CharArrayWriter;
import java.io.FilterReader;
import java.io.FilterWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import org.apache.bcel.Const;
import org.apache.bcel.util.ByteSequence;
import org.apache.commons.lang3.ArrayUtils;

public abstract class Utility {
   private static final ThreadLocal<Integer> CONSUMER_CHARS = ThreadLocal.withInitial(() -> 0);
   private static boolean wide;
   private static final int FREE_CHARS = 48;
   private static final int[] CHAR_MAP = new int[48];
   private static final int[] MAP_CHAR = new int[256];
   private static final char ESCAPE_CHAR = '$';

   public static String accessToString(int accessFlags) {
      return accessToString(accessFlags, false);
   }

   public static String accessToString(int accessFlags, boolean forClass) {
      StringBuilder buf = new StringBuilder();
      int p = 0;

      for (int i = 0; p < 32768; i++) {
         p = pow2(i);
         if ((accessFlags & p) != 0 && (!forClass || p != 32 && p != 512)) {
            buf.append(Const.getAccessName(i)).append(" ");
         }
      }

      return buf.toString().trim();
   }

   private static short byteToShort(byte b) {
      return b < 0 ? (short)(256 + b) : b;
   }

   public static String classOrInterface(int accessFlags) {
      return (accessFlags & 512) != 0 ? "interface" : "class";
   }

   public static int clearBit(int flag, int i) {
      int bit = pow2(i);
      return (flag & bit) == 0 ? flag : flag ^ bit;
   }

   public static String codeToString(byte[] code, ConstantPool constantPool, int index, int length) {
      return codeToString(code, constantPool, index, length, true);
   }

   public static String codeToString(byte[] code, ConstantPool constantPool, int index, int length, boolean verbose) {
      StringBuilder buf = new StringBuilder(code.length * 20);

      try (ByteSequence stream = new ByteSequence(code)) {
         for (int i = 0; i < index; i++) {
            codeToString(stream, constantPool, verbose);
         }

         for (int i = 0; stream.available() > 0; i++) {
            if (length < 0 || i < length) {
               String indices = fillup(stream.getIndex() + ":", 6, true, ' ');
               buf.append(indices).append(codeToString(stream, constantPool, verbose)).append('\n');
            }
         }
      } catch (IOException e) {
         throw new ClassFormatException("Byte code error: " + buf.toString(), e);
      }

      return buf.toString();
   }

   public static String codeToString(ByteSequence bytes, ConstantPool constantPool) throws IOException {
      return codeToString(bytes, constantPool, true);
   }

   public static String codeToString(ByteSequence bytes, ConstantPool constantPool, boolean verbose) throws IOException {
      short opcode = (short)bytes.readUnsignedByte();
      int defaultOffset = 0;
      int noPadBytes = 0;
      StringBuilder buf = new StringBuilder(Const.getOpcodeName(opcode));
      if (opcode == 170 || opcode == 171) {
         int remainder = bytes.getIndex() % 4;
         noPadBytes = remainder == 0 ? 0 : 4 - remainder;

         for (int i = 0; i < noPadBytes; i++) {
            byte b;
            if ((b = bytes.readByte()) != 0) {
               System.err.println("Warning: Padding byte != 0 in " + Const.getOpcodeName(opcode) + ":" + b);
            }
         }

         defaultOffset = bytes.readInt();
      }

      switch (opcode) {
         case 18: {
            int index = bytes.readUnsignedByte();
            buf.append("\t\t")
               .append(constantPool.constantToString(index, constantPool.<Constant>getConstant(index).getTag()))
               .append(verbose ? " (" + index + ")" : "");
            break;
         }
         case 19:
         case 20: {
            int index = bytes.readUnsignedShort();
            buf.append("\t\t")
               .append(constantPool.constantToString(index, constantPool.<Constant>getConstant(index).getTag()))
               .append(verbose ? " (" + index + ")" : "");
            break;
         }
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 54:
         case 55:
         case 56:
         case 57:
         case 58:
         case 169:
            int vindex;
            if (wide) {
               vindex = bytes.readUnsignedShort();
               wide = false;
            } else {
               vindex = bytes.readUnsignedByte();
            }

            buf.append("\t\t%").append(vindex);
            break;
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 59:
         case 60:
         case 61:
         case 62:
         case 63:
         case 64:
         case 65:
         case 66:
         case 67:
         case 68:
         case 69:
         case 70:
         case 71:
         case 72:
         case 73:
         case 74:
         case 75:
         case 76:
         case 77:
         case 78:
         case 79:
         case 80:
         case 81:
         case 82:
         case 83:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 90:
         case 91:
         case 92:
         case 93:
         case 94:
         case 95:
         case 96:
         case 97:
         case 98:
         case 99:
         case 100:
         case 101:
         case 102:
         case 103:
         case 104:
         case 105:
         case 106:
         case 107:
         case 108:
         case 109:
         case 110:
         case 111:
         case 112:
         case 113:
         case 114:
         case 115:
         case 116:
         case 117:
         case 118:
         case 119:
         case 120:
         case 121:
         case 122:
         case 123:
         case 124:
         case 125:
         case 126:
         case 127:
         case 128:
         case 129:
         case 130:
         case 131:
         case 133:
         case 134:
         case 135:
         case 136:
         case 137:
         case 138:
         case 139:
         case 140:
         case 141:
         case 142:
         case 143:
         case 144:
         case 145:
         case 146:
         case 147:
         case 148:
         case 149:
         case 150:
         case 151:
         case 152:
         case 172:
         case 173:
         case 174:
         case 175:
         case 176:
         case 177:
         case 190:
         case 191:
         case 194:
         case 195:
         default:
            if (Const.getNoOfOperands(opcode) > 0) {
               for (int i = 0; i < Const.getOperandTypeCount(opcode); i++) {
                  buf.append("\t\t");
                  switch (Const.getOperandType(opcode, i)) {
                     case 8:
                        buf.append(bytes.readByte());
                        break;
                     case 9:
                        buf.append(bytes.readShort());
                        break;
                     case 10:
                        buf.append(bytes.readInt());
                        break;
                     default:
                        throw new IllegalStateException("Unreachable default case reached!");
                  }
               }
            }
            break;
         case 132:
            int vindex;
            int constant;
            if (wide) {
               vindex = bytes.readUnsignedShort();
               constant = bytes.readShort();
               wide = false;
            } else {
               vindex = bytes.readUnsignedByte();
               constant = bytes.readByte();
            }

            buf.append("\t\t%").append(vindex).append("\t").append(constant);
            break;
         case 153:
         case 154:
         case 155:
         case 156:
         case 157:
         case 158:
         case 159:
         case 160:
         case 161:
         case 162:
         case 163:
         case 164:
         case 165:
         case 166:
         case 167:
         case 168:
         case 198:
         case 199:
            buf.append("\t\t#").append(bytes.getIndex() - 1 + bytes.readShort());
            break;
         case 170:
            int low = bytes.readInt();
            int high = bytes.readInt();
            int offset = bytes.getIndex() - 12 - noPadBytes - 1;
            defaultOffset += offset;
            buf.append("\tdefault = ").append(defaultOffset).append(", low = ").append(low).append(", high = ").append(high).append("(");
            int[] jumpTable = new int[high - low + 1];

            for (int i = 0; i < jumpTable.length; i++) {
               jumpTable[i] = offset + bytes.readInt();
               buf.append(jumpTable[i]);
               if (i < jumpTable.length - 1) {
                  buf.append(", ");
               }
            }

            buf.append(")");
            break;
         case 171:
            int npairs = bytes.readInt();
            int offset = bytes.getIndex() - 8 - noPadBytes - 1;
            int[] match = new int[npairs];
            int[] jumpTable = new int[npairs];
            defaultOffset += offset;
            buf.append("\tdefault = ").append(defaultOffset).append(", npairs = ").append(npairs).append(" (");

            for (int i = 0; i < npairs; i++) {
               match[i] = bytes.readInt();
               jumpTable[i] = offset + bytes.readInt();
               buf.append("(").append(match[i]).append(", ").append(jumpTable[i]).append(")");
               if (i < npairs - 1) {
                  buf.append(", ");
               }
            }

            buf.append(")");
            break;
         case 178:
         case 179:
         case 180:
         case 181: {
            int index = bytes.readUnsignedShort();
            buf.append("\t\t").append(constantPool.constantToString(index, (byte)9)).append(verbose ? " (" + index + ")" : "");
            break;
         }
         case 182: {
            int index = bytes.readUnsignedShort();
            buf.append("\t").append(constantPool.constantToString(index, (byte)10)).append(verbose ? " (" + index + ")" : "");
            break;
         }
         case 183:
         case 184: {
            int index = bytes.readUnsignedShort();
            Constant c = constantPool.getConstant(index);
            buf.append("\t").append(constantPool.constantToString(index, c.getTag())).append(verbose ? " (" + index + ")" : "");
            break;
         }
         case 185: {
            int index = bytes.readUnsignedShort();
            int nargs = bytes.readUnsignedByte();
            buf.append("\t")
               .append(constantPool.constantToString(index, (byte)11))
               .append(verbose ? " (" + index + ")\t" : "")
               .append(nargs)
               .append("\t")
               .append(bytes.readUnsignedByte());
            break;
         }
         case 186: {
            int index = bytes.readUnsignedShort();
            buf.append("\t")
               .append(constantPool.constantToString(index, (byte)18))
               .append(verbose ? " (" + index + ")\t" : "")
               .append(bytes.readUnsignedByte())
               .append(bytes.readUnsignedByte());
            break;
         }
         case 187:
         case 192:
            buf.append("\t");
         case 193: {
            int index = bytes.readUnsignedShort();
            buf.append("\t<").append(constantPool.constantToString(index, (byte)7)).append(">").append(verbose ? " (" + index + ")" : "");
            break;
         }
         case 188:
            buf.append("\t\t<").append(Const.getTypeName(bytes.readByte())).append(">");
            break;
         case 189: {
            int index = bytes.readUnsignedShort();
            buf.append("\t\t<")
               .append(compactClassName(constantPool.getConstantString(index, (byte)7), false))
               .append(">")
               .append(verbose ? " (" + index + ")" : "");
            break;
         }
         case 196:
            wide = true;
            buf.append("\t(wide)");
            break;
         case 197: {
            int index = bytes.readUnsignedShort();
            int dimensions = bytes.readUnsignedByte();
            buf.append("\t<")
               .append(compactClassName(constantPool.getConstantString(index, (byte)7), false))
               .append(">\t")
               .append(dimensions)
               .append(verbose ? " (" + index + ")" : "");
            break;
         }
         case 200:
         case 201:
            buf.append("\t\t#").append(bytes.getIndex() - 1 + bytes.readInt());
      }

      return buf.toString();
   }

   public static String compactClassName(String str) {
      return compactClassName(str, true);
   }

   public static String compactClassName(String str, boolean chopit) {
      return compactClassName(str, "java.lang.", chopit);
   }

   public static String compactClassName(String str, String prefix, boolean chopit) {
      int len = prefix.length();
      str = pathToPackage(str);
      if (chopit && str.startsWith(prefix) && str.substring(len).indexOf(46) == -1) {
         str = str.substring(len);
      }

      return str;
   }

   public static String pathToPackage(String str) {
      return str.replace('/', '.');
   }

   public static String convertString(String label) {
      char[] ch = label.toCharArray();
      StringBuilder buf = new StringBuilder();

      for (char element : ch) {
         switch (element) {
            case '\n':
               buf.append("\\n");
               break;
            case '\r':
               buf.append("\\r");
               break;
            case '"':
               buf.append("\\\"");
               break;
            case '\'':
               buf.append("\\'");
               break;
            case '\\':
               buf.append("\\\\");
               break;
            default:
               buf.append(element);
         }
      }

      return buf.toString();
   }

   private static int countBrackets(String brackets) {
      char[] chars = brackets.toCharArray();
      int count = 0;
      boolean open = false;

      for (char c : chars) {
         switch (c) {
            case '[':
               if (open) {
                  throw new IllegalArgumentException("Illegally nested brackets:" + brackets);
               }

               open = true;
               break;
            case ']':
               if (!open) {
                  throw new IllegalArgumentException("Illegally nested brackets:" + brackets);
               }

               open = false;
               count++;
         }
      }

      if (open) {
         throw new IllegalArgumentException("Illegally nested brackets:" + brackets);
      } else {
         return count;
      }
   }

   public static byte[] decode(String s, boolean uncompress) throws IOException {
      byte[] bytes;
      try (
         Utility.JavaReader jr = new Utility.JavaReader(new CharArrayReader(s.toCharArray()));
         ByteArrayOutputStream bos = new ByteArrayOutputStream();
      ) {
         int ch;
         while ((ch = jr.read()) >= 0) {
            bos.write(ch);
         }

         bytes = bos.toByteArray();
      }

      if (uncompress) {
         GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(bytes));
         byte[] tmp = new byte[bytes.length * 3];
         int count = 0;

         int b;
         while ((b = gis.read()) >= 0) {
            tmp[count++] = (byte)b;
         }

         bytes = Arrays.copyOf(tmp, count);
      }

      return bytes;
   }

   public static String encode(byte[] bytes, boolean compress) throws IOException {
      if (compress) {
         try (
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            GZIPOutputStream gos = new GZIPOutputStream(baos);
         ) {
            gos.write(bytes, 0, bytes.length);
            gos.close();
            bytes = baos.toByteArray();
         }
      }

      CharArrayWriter caw = new CharArrayWriter();

      try (Utility.JavaWriter jw = new Utility.JavaWriter(caw)) {
         for (byte b : bytes) {
            int in = b & 255;
            jw.write(in);
         }
      }

      return caw.toString();
   }

   static boolean equals(byte[] a, byte[] b) {
      int size;
      if ((size = a.length) != b.length) {
         return false;
      }

      for (int i = 0; i < size; i++) {
         if (a[i] != b[i]) {
            return false;
         }
      }

      return true;
   }

   public static String fillup(String str, int length, boolean leftJustify, char fill) {
      int len = length - str.length();
      char[] buf = new char[Math.max(len, 0)];
      Arrays.fill(buf, fill);
      return leftJustify ? str + new String(buf) : new String(buf) + str;
   }

   public static String format(int i, int length, boolean leftJustify, char fill) {
      return fillup(Integer.toString(i), length, leftJustify, fill);
   }

   public static String getSignature(String type) {
      StringBuilder buf = new StringBuilder();
      char[] chars = type.toCharArray();
      boolean charFound = false;
      boolean delim = false;
      int index = -1;

      label58:
      for (int i = 0; i < chars.length; i++) {
         switch (chars[i]) {
            case '\t':
            case '\n':
            case '\f':
            case '\r':
            case ' ':
               if (charFound) {
                  delim = true;
               }
               break;
            case '[':
               if (!charFound) {
                  throw new IllegalArgumentException("Illegal type: " + type);
               }

               index = i;
               break label58;
            default:
               charFound = true;
               if (!delim) {
                  buf.append(chars[i]);
               }
         }
      }

      int brackets = 0;
      if (index > 0) {
         brackets = countBrackets(type.substring(index));
      }

      type = buf.toString();
      buf.setLength(0);

      for (int i = 0; i < brackets; i++) {
         buf.append('[');
      }

      boolean found = false;

      for (int i = 4; i <= 12 && !found; i++) {
         if (Const.getTypeName(i).equals(type)) {
            found = true;
            buf.append(Const.getShortTypeName(i));
         }
      }

      if (!found) {
         buf.append('L').append(type.replace('.', '/')).append(';');
      }

      return buf.toString();
   }

   public static boolean isJavaIdentifierPart(char ch) {
      return ch >= 'a' && ch <= 'z' || ch >= 'A' && ch <= 'Z' || ch >= '0' && ch <= '9' || ch == '_';
   }

   public static boolean isSet(int flag, int i) {
      return (flag & pow2(i)) != 0;
   }

   public static String[] methodSignatureArgumentTypes(String signature) throws ClassFormatException {
      return methodSignatureArgumentTypes(signature, true);
   }

   public static String[] methodSignatureArgumentTypes(String signature, boolean chopit) throws ClassFormatException {
      List<String> vec = new ArrayList<>();

      try {
         int index = signature.indexOf(40) + 1;
         if (index <= 0) {
            throw new ClassFormatException("Invalid method signature: " + signature);
         }

         while (signature.charAt(index) != ')') {
            vec.add(typeSignatureToString(signature.substring(index), chopit));
            index += unwrap(CONSUMER_CHARS);
         }
      } catch (StringIndexOutOfBoundsException e) {
         throw new ClassFormatException("Invalid method signature: " + signature, e);
      }

      return vec.toArray(ArrayUtils.EMPTY_STRING_ARRAY);
   }

   public static String methodSignatureReturnType(String signature) throws ClassFormatException {
      return methodSignatureReturnType(signature, true);
   }

   public static String methodSignatureReturnType(String signature, boolean chopit) throws ClassFormatException {
      try {
         int index = signature.lastIndexOf(41) + 1;
         if (index <= 0) {
            throw new ClassFormatException("Invalid method signature: " + signature);
         } else {
            return typeSignatureToString(signature.substring(index), chopit);
         }
      } catch (StringIndexOutOfBoundsException e) {
         throw new ClassFormatException("Invalid method signature: " + signature, e);
      }
   }

   public static String methodSignatureToString(String signature, String name, String access) {
      return methodSignatureToString(signature, name, access, true);
   }

   public static String methodSignatureToString(String signature, String name, String access, boolean chopit) {
      return methodSignatureToString(signature, name, access, chopit, null);
   }

   public static String methodSignatureToString(String signature, String name, String access, boolean chopit, LocalVariableTable vars) throws ClassFormatException {
      StringBuilder buf = new StringBuilder("(");
      int varIndex = access.contains("static") ? 0 : 1;

      String type;
      try {
         int index = signature.indexOf(40) + 1;
         if (index <= 0) {
            throw new ClassFormatException("Invalid method signature: " + signature);
         }

         while (signature.charAt(index) != ')') {
            String paramType = typeSignatureToString(signature.substring(index), chopit);
            buf.append(paramType);
            if (vars != null) {
               LocalVariable l = vars.getLocalVariable(varIndex, 0);
               if (l != null) {
                  buf.append(" ").append(l.getName());
               }
            } else {
               buf.append(" arg").append(varIndex);
            }

            if (!"double".equals(paramType) && !"long".equals(paramType)) {
               varIndex++;
            } else {
               varIndex += 2;
            }

            buf.append(", ");
            index += unwrap(CONSUMER_CHARS);
         }

         type = typeSignatureToString(signature.substring(++index), chopit);
      } catch (StringIndexOutOfBoundsException e) {
         throw new ClassFormatException("Invalid method signature: " + signature, e);
      }

      if (buf.length() > 1) {
         buf.setLength(buf.length() - 2);
      }

      buf.append(")");
      return access + (!access.isEmpty() ? " " : "") + type + " " + name + buf.toString();
   }

   public static String methodTypeToSignature(String ret, String[] argv) throws ClassFormatException {
      StringBuilder buf = new StringBuilder("(");
      if (argv != null) {
         for (String element : argv) {
            String str = getSignature(element);
            if (str.endsWith("V")) {
               throw new ClassFormatException("Invalid type: " + element);
            }

            buf.append(str);
         }
      }

      String str = getSignature(ret);
      buf.append(")").append(str);
      return buf.toString();
   }

   private static int pow2(int n) {
      return 1 << n;
   }

   public static String printArray(Object[] obj) {
      return printArray(obj, true);
   }

   public static String printArray(Object[] obj, boolean braces) {
      return printArray(obj, braces, false);
   }

   public static String printArray(Object[] obj, boolean braces, boolean quote) {
      if (obj == null) {
         return null;
      }

      StringBuilder buf = new StringBuilder();
      if (braces) {
         buf.append('{');
      }

      for (int i = 0; i < obj.length; i++) {
         if (obj[i] != null) {
            buf.append(quote ? "\"" : "").append(obj[i]).append(quote ? "\"" : "");
         } else {
            buf.append("null");
         }

         if (i < obj.length - 1) {
            buf.append(", ");
         }
      }

      if (braces) {
         buf.append('}');
      }

      return buf.toString();
   }

   public static void printArray(PrintStream out, Object[] obj) {
      out.println(printArray(obj, true));
   }

   public static void printArray(PrintWriter out, Object[] obj) {
      out.println(printArray(obj, true));
   }

   public static String replace(String str, String old, String new_) {
      try {
         if (str.contains(old)) {
            StringBuilder buf = new StringBuilder();
            int oldIndex = 0;

            int index;
            while ((index = str.indexOf(old, oldIndex)) != -1) {
               buf.append(str, oldIndex, index);
               buf.append(new_);
               oldIndex = index + old.length();
            }

            buf.append(str.substring(oldIndex));
            str = buf.toString();
         }
      } catch (StringIndexOutOfBoundsException e) {
         System.err.println(e);
      }

      return str;
   }

   public static short searchOpcode(String name) {
      name = name.toLowerCase(Locale.ENGLISH);

      for (short i = 0; i < Const.OPCODE_NAMES_LENGTH; i++) {
         if (Const.getOpcodeName(i).equals(name)) {
            return i;
         }
      }

      return -1;
   }

   public static int setBit(int flag, int i) {
      return flag | pow2(i);
   }

   public static String signatureToString(String signature) {
      return signatureToString(signature, true);
   }

   public static String signatureToString(String signature, boolean chopit) {
      String type = "";
      String typeParams = "";
      int index = 0;
      if (signature.charAt(0) == '<') {
         typeParams = typeParamTypesToString(signature, chopit);
         index += unwrap(CONSUMER_CHARS);
      }

      if (signature.charAt(index) == '(') {
         type = typeParams + typeSignaturesToString(signature.substring(index), chopit, ')');
         index += unwrap(CONSUMER_CHARS);
         type = type + typeSignatureToString(signature.substring(index), chopit);
         index += unwrap(CONSUMER_CHARS);
         return type;
      }

      type = typeSignatureToString(signature.substring(index), chopit);
      index += unwrap(CONSUMER_CHARS);
      if (typeParams.isEmpty() && index == signature.length()) {
         return type;
      }

      StringBuilder typeClass = new StringBuilder(typeParams);
      typeClass.append(" extends ");
      typeClass.append(type);
      if (index < signature.length()) {
         typeClass.append(" implements ");
         typeClass.append(typeSignatureToString(signature.substring(index), chopit));
         index += unwrap(CONSUMER_CHARS);
      }

      while (index < signature.length()) {
         typeClass.append(", ");
         typeClass.append(typeSignatureToString(signature.substring(index), chopit));
         index += unwrap(CONSUMER_CHARS);
      }

      return typeClass.toString();
   }

   public static String toHexString(byte[] bytes) {
      StringBuilder buf = new StringBuilder();

      for (int i = 0; i < bytes.length; i++) {
         short b = byteToShort(bytes[i]);
         String hex = Integer.toHexString(b);
         if (b < 16) {
            buf.append('0');
         }

         buf.append(hex);
         if (i < bytes.length - 1) {
            buf.append(' ');
         }
      }

      return buf.toString();
   }

   public static byte typeOfMethodSignature(String signature) throws ClassFormatException {
      try {
         if (signature.charAt(0) != '(') {
            throw new ClassFormatException("Invalid method signature: " + signature);
         }

         int index = signature.lastIndexOf(41) + 1;
         return typeOfSignature(signature.substring(index));
      } catch (StringIndexOutOfBoundsException e) {
         throw new ClassFormatException("Invalid method signature: " + signature, e);
      }
   }

   public static byte typeOfSignature(String signature) throws ClassFormatException {
      try {
         switch (signature.charAt(0)) {
            case '!':
            case '*':
            case '+':
               return typeOfSignature(signature.substring(1));
            case '"':
            case '#':
            case '$':
            case '%':
            case '&':
            case '\'':
            case '(':
            case ')':
            case ',':
            case '-':
            case '.':
            case '/':
            case '0':
            case '1':
            case '2':
            case '3':
            case '4':
            case '5':
            case '6':
            case '7':
            case '8':
            case '9':
            case ':':
            case ';':
            case '<':
            case '=':
            case '>':
            case '?':
            case '@':
            case 'A':
            case 'E':
            case 'G':
            case 'H':
            case 'K':
            case 'M':
            case 'N':
            case 'O':
            case 'P':
            case 'Q':
            case 'R':
            case 'U':
            case 'W':
            case 'X':
            case 'Y':
            default:
               throw new ClassFormatException("Invalid method signature: " + signature);
            case 'B':
               return 8;
            case 'C':
               return 5;
            case 'D':
               return 7;
            case 'F':
               return 6;
            case 'I':
               return 10;
            case 'J':
               return 11;
            case 'L':
            case 'T':
               return 14;
            case 'S':
               return 9;
            case 'V':
               return 12;
            case 'Z':
               return 4;
            case '[':
               return 13;
         }
      } catch (StringIndexOutOfBoundsException e) {
         throw new ClassFormatException("Invalid method signature: " + signature, e);
      }
   }

   private static String typeParamTypesToString(String signature, boolean chopit) {
      StringBuilder typeParams = new StringBuilder("<");
      int index = 1;
      typeParams.append(typeParamTypeToString(signature.substring(index), chopit));

      for (index += unwrap(CONSUMER_CHARS); signature.charAt(index) != '>'; index += unwrap(CONSUMER_CHARS)) {
         typeParams.append(", ");
         typeParams.append(typeParamTypeToString(signature.substring(index), chopit));
      }

      wrap(CONSUMER_CHARS, index + 1);
      return typeParams.append(">").toString();
   }

   private static String typeParamTypeToString(String signature, boolean chopit) {
      int index = signature.indexOf(58);
      if (index <= 0) {
         throw new ClassFormatException("Invalid type parameter signature: " + signature);
      }

      StringBuilder typeParam = new StringBuilder(signature.substring(0, index));
      if (signature.charAt(++index) != ':') {
         typeParam.append(" extends ");
         typeParam.append(typeSignatureToString(signature.substring(index), chopit));
         index += unwrap(CONSUMER_CHARS);
      }

      while (signature.charAt(index) == ':') {
         index++;
         typeParam.append(" & ");
         typeParam.append(typeSignatureToString(signature.substring(index), chopit));
         index += unwrap(CONSUMER_CHARS);
      }

      wrap(CONSUMER_CHARS, index);
      return typeParam.toString();
   }

   private static String typeSignaturesToString(String signature, boolean chopit, char term) {
      StringBuilder typeList = new StringBuilder(signature.substring(0, 1));
      int index = 1;
      if (signature.charAt(index) != term) {
         typeList.append(typeSignatureToString(signature.substring(index), chopit));
         index += unwrap(CONSUMER_CHARS);
      }

      while (signature.charAt(index) != term) {
         typeList.append(", ");
         typeList.append(typeSignatureToString(signature.substring(index), chopit));
         index += unwrap(CONSUMER_CHARS);
      }

      wrap(CONSUMER_CHARS, index + 1);
      return typeList.append(term).toString();
   }

   public static String typeSignatureToString(String signature, boolean chopit) throws ClassFormatException {
      wrap(CONSUMER_CHARS, 1);

      try {
         switch (signature.charAt(0)) {
            case 'B':
               return "byte";
            case 'C':
               return "char";
            case 'D':
               return "double";
            case 'E':
            case 'G':
            case 'H':
            case 'K':
            case 'M':
            case 'N':
            case 'O':
            case 'P':
            case 'Q':
            case 'R':
            case 'U':
            case 'W':
            case 'X':
            case 'Y':
            default:
               throw new ClassFormatException("Invalid signature: `" + signature + "'");
            case 'F':
               return "float";
            case 'I':
               return "int";
            case 'J':
               return "long";
            case 'L':
               int fromIndex = signature.indexOf(60);
               if (fromIndex < 0) {
                  fromIndex = 0;
               } else {
                  fromIndex = signature.indexOf(62, fromIndex);
                  if (fromIndex < 0) {
                     throw new ClassFormatException("Invalid signature: " + signature);
                  }
               }

               int index = signature.indexOf(59, fromIndex);
               if (index < 0) {
                  throw new ClassFormatException("Invalid signature: " + signature);
               } else {
                  int bracketIndex = signature.substring(0, index).indexOf(60);
                  if (bracketIndex < 0) {
                     wrap(CONSUMER_CHARS, index + 1);
                     return compactClassName(signature.substring(1, index), chopit);
                  } else {
                     fromIndex = signature.indexOf(59);
                     if (fromIndex < 0) {
                        throw new ClassFormatException("Invalid signature: " + signature);
                     } else if (fromIndex < bracketIndex) {
                        wrap(CONSUMER_CHARS, fromIndex + 1);
                        return compactClassName(signature.substring(1, fromIndex), chopit);
                     } else {
                        StringBuilder type = new StringBuilder(compactClassName(signature.substring(1, bracketIndex), chopit)).append("<");
                        int consumedChars = bracketIndex + 1;
                        if (signature.charAt(consumedChars) == '+') {
                           type.append("? extends ");
                           consumedChars++;
                        } else if (signature.charAt(consumedChars) == '-') {
                           type.append("? super ");
                           consumedChars++;
                        }

                        if (signature.charAt(consumedChars) == '*') {
                           type.append("?");
                           consumedChars++;
                        } else {
                           type.append(typeSignatureToString(signature.substring(consumedChars), chopit));
                           consumedChars += unwrap(CONSUMER_CHARS);
                           wrap(CONSUMER_CHARS, consumedChars);
                        }

                        while (signature.charAt(consumedChars) != '>') {
                           type.append(", ");
                           if (signature.charAt(consumedChars) == '+') {
                              type.append("? extends ");
                              consumedChars++;
                           } else if (signature.charAt(consumedChars) == '-') {
                              type.append("? super ");
                              consumedChars++;
                           }

                           if (signature.charAt(consumedChars) == '*') {
                              type.append("?");
                              consumedChars++;
                           } else {
                              type.append(typeSignatureToString(signature.substring(consumedChars), chopit));
                              consumedChars += unwrap(CONSUMER_CHARS);
                              wrap(CONSUMER_CHARS, consumedChars);
                           }
                        }

                        consumedChars++;
                        type.append(">");
                        if (signature.charAt(consumedChars) == '.') {
                           type.append(".");
                           type.append(typeSignatureToString("L" + signature.substring(consumedChars + 1), chopit));
                           consumedChars = unwrap(CONSUMER_CHARS) + consumedChars;
                           wrap(CONSUMER_CHARS, consumedChars);
                           return type.toString();
                        } else {
                           if (signature.charAt(consumedChars) != ';') {
                              throw new ClassFormatException("Invalid signature: " + signature);
                           }

                           wrap(CONSUMER_CHARS, consumedChars + 1);
                           return type.toString();
                        }
                     }
                  }
               }
            case 'S':
               return "short";
            case 'T':
               int index = signature.indexOf(59);
               if (index < 0) {
                  throw new ClassFormatException("Invalid type variable signature: " + signature);
               }

               wrap(CONSUMER_CHARS, index + 1);
               return compactClassName(signature.substring(1, index), chopit);
            case 'V':
               return "void";
            case 'Z':
               return "boolean";
            case '[':
               StringBuilder brackets = new StringBuilder();

               int n;
               for (n = 0; signature.charAt(n) == '['; n++) {
                  brackets.append("[]");
               }

               int consumedChars = n;
               String type = typeSignatureToString(signature.substring(n), chopit);
               int temp = unwrap(CONSUMER_CHARS) + consumedChars;
               wrap(CONSUMER_CHARS, temp);
               return type + brackets.toString();
         }
      } catch (StringIndexOutOfBoundsException e) {
         throw new ClassFormatException("Invalid signature: " + signature, e);
      }
   }

   private static int unwrap(ThreadLocal<Integer> tl) {
      return tl.get();
   }

   private static void wrap(ThreadLocal<Integer> tl, int value) {
      tl.set(value);
   }

   static {
      int j = 0;

      for (int i = 65; i <= 90; i++) {
         CHAR_MAP[j] = i;
         MAP_CHAR[i] = j++;
      }

      for (int i = 103; i <= 122; i++) {
         CHAR_MAP[j] = i;
         MAP_CHAR[i] = j++;
      }

      CHAR_MAP[j] = 36;
      MAP_CHAR[36] = j++;
      CHAR_MAP[j] = 95;
      MAP_CHAR[95] = j;
   }

   private static class JavaReader extends FilterReader {
      public JavaReader(Reader in) {
         super(in);
      }

      @Override
      public int read() throws IOException {
         int b = this.in.read();
         if (b != 36) {
            return b;
         }

         int i = this.in.read();
         if (i < 0) {
            return -1;
         }

         if (i >= 48 && i <= 57 || i >= 97 && i <= 102) {
            int j = this.in.read();
            if (j < 0) {
               return -1;
            }

            char[] tmp = new char[]{(char)i, (char)j};
            return Integer.parseInt(new String(tmp), 16);
         } else {
            return Utility.MAP_CHAR[i];
         }
      }

      @Override
      public int read(char[] cbuf, int off, int len) throws IOException {
         for (int i = 0; i < len; i++) {
            cbuf[off + i] = (char)this.read();
         }

         return len;
      }
   }

   private static class JavaWriter extends FilterWriter {
      public JavaWriter(Writer out) {
         super(out);
      }

      @Override
      public void write(char[] cbuf, int off, int len) throws IOException {
         for (int i = 0; i < len; i++) {
            this.write(cbuf[off + i]);
         }
      }

      @Override
      public void write(int b) throws IOException {
         if (Utility.isJavaIdentifierPart((char)b) && b != 36) {
            this.out.write(b);
         } else {
            this.out.write(36);
            if (b >= 0 && b < 48) {
               this.out.write(Utility.CHAR_MAP[b]);
            } else {
               char[] tmp = Integer.toHexString(b).toCharArray();
               if (tmp.length == 1) {
                  this.out.write(48);
                  this.out.write(tmp[0]);
               } else {
                  this.out.write(tmp[0]);
                  this.out.write(tmp[1]);
               }
            }
         }
      }

      @Override
      public void write(String str, int off, int len) throws IOException {
         this.write(str.toCharArray(), off, len);
      }
   }
}

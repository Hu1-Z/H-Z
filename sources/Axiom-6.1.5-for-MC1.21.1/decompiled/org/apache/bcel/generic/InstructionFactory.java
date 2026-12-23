package org.apache.bcel.generic;

public class InstructionFactory implements InstructionConstants {
   private static final String APPEND = "append";
   private static final String FQCN_STRING_BUFFER = "java.lang.StringBuffer";
   private static final String[] shortNames = new String[]{"C", "F", "D", "B", "S", "I", "L"};
   private static final InstructionFactory.MethodObject[] appendMethodObjects = new InstructionFactory.MethodObject[]{
      new InstructionFactory.MethodObject("java.lang.StringBuffer", "append", Type.STRINGBUFFER, new Type[]{Type.STRING}),
      new InstructionFactory.MethodObject("java.lang.StringBuffer", "append", Type.STRINGBUFFER, new Type[]{Type.OBJECT}),
      null,
      null,
      new InstructionFactory.MethodObject("java.lang.StringBuffer", "append", Type.STRINGBUFFER, new Type[]{Type.BOOLEAN}),
      new InstructionFactory.MethodObject("java.lang.StringBuffer", "append", Type.STRINGBUFFER, new Type[]{Type.CHAR}),
      new InstructionFactory.MethodObject("java.lang.StringBuffer", "append", Type.STRINGBUFFER, new Type[]{Type.FLOAT}),
      new InstructionFactory.MethodObject("java.lang.StringBuffer", "append", Type.STRINGBUFFER, new Type[]{Type.DOUBLE}),
      new InstructionFactory.MethodObject("java.lang.StringBuffer", "append", Type.STRINGBUFFER, new Type[]{Type.INT}),
      new InstructionFactory.MethodObject("java.lang.StringBuffer", "append", Type.STRINGBUFFER, new Type[]{Type.INT}),
      new InstructionFactory.MethodObject("java.lang.StringBuffer", "append", Type.STRINGBUFFER, new Type[]{Type.INT}),
      new InstructionFactory.MethodObject("java.lang.StringBuffer", "append", Type.STRINGBUFFER, new Type[]{Type.LONG})
   };
   @Deprecated
   protected ClassGen cg;
   @Deprecated
   protected ConstantPoolGen cp;

   public static ArrayInstruction createArrayLoad(Type type) {
      switch (type.getType()) {
         case 4:
         case 8:
            return InstructionConst.BALOAD;
         case 5:
            return InstructionConst.CALOAD;
         case 6:
            return InstructionConst.FALOAD;
         case 7:
            return InstructionConst.DALOAD;
         case 9:
            return InstructionConst.SALOAD;
         case 10:
            return InstructionConst.IALOAD;
         case 11:
            return InstructionConst.LALOAD;
         case 12:
         default:
            throw new IllegalArgumentException("Invalid type " + type);
         case 13:
         case 14:
            return InstructionConst.AALOAD;
      }
   }

   public static ArrayInstruction createArrayStore(Type type) {
      switch (type.getType()) {
         case 4:
         case 8:
            return InstructionConst.BASTORE;
         case 5:
            return InstructionConst.CASTORE;
         case 6:
            return InstructionConst.FASTORE;
         case 7:
            return InstructionConst.DASTORE;
         case 9:
            return InstructionConst.SASTORE;
         case 10:
            return InstructionConst.IASTORE;
         case 11:
            return InstructionConst.LASTORE;
         case 12:
         default:
            throw new IllegalArgumentException("Invalid type " + type);
         case 13:
         case 14:
            return InstructionConst.AASTORE;
      }
   }

   private static ArithmeticInstruction createBinaryDoubleOp(char op) {
      switch (op) {
         case '%':
            return InstructionConst.DREM;
         case '&':
         case '\'':
         case '(':
         case ')':
         case ',':
         case '.':
         default:
            throw new IllegalArgumentException("Invalid operand " + op);
         case '*':
            return InstructionConst.DMUL;
         case '+':
            return InstructionConst.DADD;
         case '-':
            return InstructionConst.DSUB;
         case '/':
            return InstructionConst.DDIV;
      }
   }

   private static ArithmeticInstruction createBinaryFloatOp(char op) {
      switch (op) {
         case '%':
            return InstructionConst.FREM;
         case '&':
         case '\'':
         case '(':
         case ')':
         case ',':
         case '.':
         default:
            throw new IllegalArgumentException("Invalid operand " + op);
         case '*':
            return InstructionConst.FMUL;
         case '+':
            return InstructionConst.FADD;
         case '-':
            return InstructionConst.FSUB;
         case '/':
            return InstructionConst.FDIV;
      }
   }

   private static ArithmeticInstruction createBinaryIntOp(char first, String op) {
      switch (first) {
         case '%':
            return InstructionConst.IREM;
         case '&':
            return InstructionConst.IAND;
         case '*':
            return InstructionConst.IMUL;
         case '+':
            return InstructionConst.IADD;
         case '-':
            return InstructionConst.ISUB;
         case '/':
            return InstructionConst.IDIV;
         case '<':
            return InstructionConst.ISHL;
         case '>':
            return op.equals(">>>") ? InstructionConst.IUSHR : InstructionConst.ISHR;
         case '^':
            return InstructionConst.IXOR;
         case '|':
            return InstructionConst.IOR;
         default:
            throw new IllegalArgumentException("Invalid operand " + op);
      }
   }

   private static ArithmeticInstruction createBinaryLongOp(char first, String op) {
      switch (first) {
         case '%':
            return InstructionConst.LREM;
         case '&':
            return InstructionConst.LAND;
         case '*':
            return InstructionConst.LMUL;
         case '+':
            return InstructionConst.LADD;
         case '-':
            return InstructionConst.LSUB;
         case '/':
            return InstructionConst.LDIV;
         case '<':
            return InstructionConst.LSHL;
         case '>':
            return op.equals(">>>") ? InstructionConst.LUSHR : InstructionConst.LSHR;
         case '^':
            return InstructionConst.LXOR;
         case '|':
            return InstructionConst.LOR;
         default:
            throw new IllegalArgumentException("Invalid operand " + op);
      }
   }

   public static ArithmeticInstruction createBinaryOperation(String op, Type type) {
      char first = op.charAt(0);
      switch (type.getType()) {
         case 5:
         case 8:
         case 9:
         case 10:
            return createBinaryIntOp(first, op);
         case 6:
            return createBinaryFloatOp(first);
         case 7:
            return createBinaryDoubleOp(first);
         case 11:
            return createBinaryLongOp(first, op);
         default:
            throw new IllegalArgumentException("Invalid type " + type);
      }
   }

   public static BranchInstruction createBranchInstruction(short opcode, InstructionHandle target) {
      switch (opcode) {
         case 153:
            return new IFEQ(target);
         case 154:
            return new IFNE(target);
         case 155:
            return new IFLT(target);
         case 156:
            return new IFGE(target);
         case 157:
            return new IFGT(target);
         case 158:
            return new IFLE(target);
         case 159:
            return new IF_ICMPEQ(target);
         case 160:
            return new IF_ICMPNE(target);
         case 161:
            return new IF_ICMPLT(target);
         case 162:
            return new IF_ICMPGE(target);
         case 163:
            return new IF_ICMPGT(target);
         case 164:
            return new IF_ICMPLE(target);
         case 165:
            return new IF_ACMPEQ(target);
         case 166:
            return new IF_ACMPNE(target);
         case 167:
            return new GOTO(target);
         case 168:
            return new JSR(target);
         case 169:
         case 170:
         case 171:
         case 172:
         case 173:
         case 174:
         case 175:
         case 176:
         case 177:
         case 178:
         case 179:
         case 180:
         case 181:
         case 182:
         case 183:
         case 184:
         case 185:
         case 186:
         case 187:
         case 188:
         case 189:
         case 190:
         case 191:
         case 192:
         case 193:
         case 194:
         case 195:
         case 196:
         case 197:
         default:
            throw new IllegalArgumentException("Invalid opcode: " + opcode);
         case 198:
            return new IFNULL(target);
         case 199:
            return new IFNONNULL(target);
         case 200:
            return new GOTO_W(target);
         case 201:
            return new JSR_W(target);
      }
   }

   public static StackInstruction createDup(int size) {
      return size == 2 ? InstructionConst.DUP2 : InstructionConst.DUP;
   }

   public static StackInstruction createDup_1(int size) {
      return size == 2 ? InstructionConst.DUP2_X1 : InstructionConst.DUP_X1;
   }

   public static StackInstruction createDup_2(int size) {
      return size == 2 ? InstructionConst.DUP2_X2 : InstructionConst.DUP_X2;
   }

   public static LocalVariableInstruction createLoad(Type type, int index) {
      switch (type.getType()) {
         case 4:
         case 5:
         case 8:
         case 9:
         case 10:
            return new ILOAD(index);
         case 6:
            return new FLOAD(index);
         case 7:
            return new DLOAD(index);
         case 11:
            return new LLOAD(index);
         case 12:
         default:
            throw new IllegalArgumentException("Invalid type " + type);
         case 13:
         case 14:
            return new ALOAD(index);
      }
   }

   public static Instruction createNull(Type type) {
      switch (type.getType()) {
         case 4:
         case 5:
         case 8:
         case 9:
         case 10:
            return InstructionConst.ICONST_0;
         case 6:
            return InstructionConst.FCONST_0;
         case 7:
            return InstructionConst.DCONST_0;
         case 11:
            return InstructionConst.LCONST_0;
         case 12:
            return InstructionConst.NOP;
         case 13:
         case 14:
            return InstructionConst.ACONST_NULL;
         default:
            throw new IllegalArgumentException("Invalid type: " + type);
      }
   }

   public static StackInstruction createPop(int size) {
      return size == 2 ? InstructionConst.POP2 : InstructionConst.POP;
   }

   public static ReturnInstruction createReturn(Type type) {
      switch (type.getType()) {
         case 4:
         case 5:
         case 8:
         case 9:
         case 10:
            return InstructionConst.IRETURN;
         case 6:
            return InstructionConst.FRETURN;
         case 7:
            return InstructionConst.DRETURN;
         case 11:
            return InstructionConst.LRETURN;
         case 12:
            return InstructionConst.RETURN;
         case 13:
         case 14:
            return InstructionConst.ARETURN;
         default:
            throw new IllegalArgumentException("Invalid type: " + type);
      }
   }

   public static LocalVariableInstruction createStore(Type type, int index) {
      switch (type.getType()) {
         case 4:
         case 5:
         case 8:
         case 9:
         case 10:
            return new ISTORE(index);
         case 6:
            return new FSTORE(index);
         case 7:
            return new DSTORE(index);
         case 11:
            return new LSTORE(index);
         case 12:
         default:
            throw new IllegalArgumentException("Invalid type " + type);
         case 13:
         case 14:
            return new ASTORE(index);
      }
   }

   public static Instruction createThis() {
      return new ALOAD(0);
   }

   private static boolean isString(Type type) {
      return type instanceof ObjectType && ((ObjectType)type).getClassName().equals("java.lang.String");
   }

   public InstructionFactory(ClassGen cg) {
      this(cg, cg.getConstantPool());
   }

   public InstructionFactory(ClassGen cg, ConstantPoolGen cp) {
      this.cg = cg;
      this.cp = cp;
   }

   public InstructionFactory(ConstantPoolGen cp) {
      this(null, cp);
   }

   public Instruction createAppend(Type type) {
      byte t = type.getType();
      if (isString(type)) {
         return this.createInvoke(appendMethodObjects[0], (short)182);
      }

      switch (t) {
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
            return this.createInvoke(appendMethodObjects[t], (short)182);
         case 12:
         default:
            throw new IllegalArgumentException("No append for this type? " + type);
         case 13:
         case 14:
            return this.createInvoke(appendMethodObjects[1], (short)182);
      }
   }

   public Instruction createCast(Type srcType, Type destType) {
      if (srcType instanceof BasicType && destType instanceof BasicType) {
         byte dest = destType.getType();
         byte src = srcType.getType();
         if (dest == 11 && (src == 5 || src == 8 || src == 9)) {
            src = 10;
         }

         String name = "org.apache.bcel.generic." + shortNames[src - 5] + "2" + shortNames[dest - 5];
         Instruction i = null;

         try {
            return (Instruction)Class.forName(name).newInstance();
         } catch (Exception e) {
            throw new IllegalArgumentException("Could not find instruction: " + name, e);
         }
      } else if (!(srcType instanceof ReferenceType) || !(destType instanceof ReferenceType)) {
         throw new IllegalArgumentException("Cannot cast " + srcType + " to " + destType);
      } else {
         return destType instanceof ArrayType
            ? new CHECKCAST(this.cp.addArrayClass((ArrayType)destType))
            : new CHECKCAST(this.cp.addClass(((ObjectType)destType).getClassName()));
      }
   }

   public CHECKCAST createCheckCast(ReferenceType t) {
      return t instanceof ArrayType ? new CHECKCAST(this.cp.addArrayClass((ArrayType)t)) : new CHECKCAST(this.cp.addClass((ObjectType)t));
   }

   public Instruction createConstant(Object value) {
      PUSH push;
      if (value instanceof Number) {
         push = new PUSH(this.cp, (Number)value);
      } else if (value instanceof String) {
         push = new PUSH(this.cp, (String)value);
      } else if (value instanceof Boolean) {
         push = new PUSH(this.cp, (Boolean)value);
      } else {
         if (!(value instanceof Character)) {
            throw new ClassGenException("Illegal type: " + value.getClass());
         }

         push = new PUSH(this.cp, (Character)value);
      }

      return push.getInstruction();
   }

   public FieldInstruction createFieldAccess(String className, String name, Type type, short kind) {
      String signature = type.getSignature();
      int index = this.cp.addFieldref(className, name, signature);
      switch (kind) {
         case 178:
            return new GETSTATIC(index);
         case 179:
            return new PUTSTATIC(index);
         case 180:
            return new GETFIELD(index);
         case 181:
            return new PUTFIELD(index);
         default:
            throw new IllegalArgumentException("Unknown getfield kind:" + kind);
      }
   }

   public GETFIELD createGetField(String className, String name, Type t) {
      return new GETFIELD(this.cp.addFieldref(className, name, t.getSignature()));
   }

   public GETSTATIC createGetStatic(String className, String name, Type t) {
      return new GETSTATIC(this.cp.addFieldref(className, name, t.getSignature()));
   }

   public INSTANCEOF createInstanceOf(ReferenceType t) {
      return t instanceof ArrayType ? new INSTANCEOF(this.cp.addArrayClass((ArrayType)t)) : new INSTANCEOF(this.cp.addClass((ObjectType)t));
   }

   private InvokeInstruction createInvoke(InstructionFactory.MethodObject m, short kind) {
      return this.createInvoke(m.className, m.name, m.resultType, m.argTypes, kind);
   }

   public InvokeInstruction createInvoke(String className, String name, Type retType, Type[] argTypes, short kind) {
      return this.createInvoke(className, name, retType, argTypes, kind, kind == 185);
   }

   public InvokeInstruction createInvoke(String className, String name, Type retType, Type[] argTypes, short kind, boolean useInterface) {
      if (kind != 183 && kind != 182 && kind != 184 && kind != 185 && kind != 186) {
         throw new IllegalArgumentException("Unknown invoke kind: " + kind);
      }

      int nargs = 0;
      String signature = Type.getMethodSignature(retType, argTypes);

      for (Type argType : argTypes) {
         nargs += argType.getSize();
      }

      int index;
      if (useInterface) {
         index = this.cp.addInterfaceMethodref(className, name, signature);
      } else {
         index = this.cp.addMethodref(className, name, signature);
      }

      switch (kind) {
         case 182:
            return new INVOKEVIRTUAL(index);
         case 183:
            return new INVOKESPECIAL(index);
         case 184:
            return new INVOKESTATIC(index);
         case 185:
            return new INVOKEINTERFACE(index, nargs + 1);
         case 186:
            return new INVOKEDYNAMIC(index);
         default:
            throw new IllegalStateException("Unknown invoke kind: " + kind);
      }
   }

   public NEW createNew(ObjectType t) {
      return new NEW(this.cp.addClass(t));
   }

   public NEW createNew(String s) {
      return this.createNew(ObjectType.getInstance(s));
   }

   public Instruction createNewArray(Type t, short dim) {
      if (dim == 1) {
         if (t instanceof ObjectType) {
            return new ANEWARRAY(this.cp.addClass((ObjectType)t));
         } else {
            return t instanceof ArrayType ? new ANEWARRAY(this.cp.addArrayClass((ArrayType)t)) : new NEWARRAY(t.getType());
         }
      } else {
         ArrayType at;
         if (t instanceof ArrayType) {
            at = (ArrayType)t;
         } else {
            at = new ArrayType(t, dim);
         }

         return new MULTIANEWARRAY(this.cp.addArrayClass(at), dim);
      }
   }

   public InstructionList createPrintln(String s) {
      InstructionList il = new InstructionList();
      int out = this.cp.addFieldref("java.lang.System", "out", "Ljava/io/PrintStream;");
      int println = this.cp.addMethodref("java.io.PrintStream", "println", "(Ljava/lang/String;)V");
      il.append(new GETSTATIC(out));
      il.append(new PUSH(this.cp, s));
      il.append(new INVOKEVIRTUAL(println));
      return il;
   }

   public PUTFIELD createPutField(String className, String name, Type t) {
      return new PUTFIELD(this.cp.addFieldref(className, name, t.getSignature()));
   }

   public PUTSTATIC createPutStatic(String className, String name, Type t) {
      return new PUTSTATIC(this.cp.addFieldref(className, name, t.getSignature()));
   }

   public ClassGen getClassGen() {
      return this.cg;
   }

   public ConstantPoolGen getConstantPool() {
      return this.cp;
   }

   public void setClassGen(ClassGen c) {
      this.cg = c;
   }

   public void setConstantPool(ConstantPoolGen c) {
      this.cp = c;
   }

   private static class MethodObject {
      final Type[] argTypes;
      final Type resultType;
      final String className;
      final String name;

      MethodObject(String c, String n, Type r, Type[] a) {
         this.className = c;
         this.name = n;
         this.resultType = r;
         this.argTypes = a;
      }
   }
}

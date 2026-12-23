package org.apache.bcel.classfile;

import java.io.DataInput;
import java.io.IOException;

public class RuntimeInvisibleParameterAnnotations extends ParameterAnnotations {
   public RuntimeInvisibleParameterAnnotations(int nameIndex, int length, DataInput input, ConstantPool constantPool) throws IOException {
      super((byte)15, nameIndex, length, input, constantPool);
   }
}

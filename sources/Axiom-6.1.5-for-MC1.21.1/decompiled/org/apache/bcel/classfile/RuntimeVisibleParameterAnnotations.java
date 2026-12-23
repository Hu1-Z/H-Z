package org.apache.bcel.classfile;

import java.io.DataInput;
import java.io.IOException;

public class RuntimeVisibleParameterAnnotations extends ParameterAnnotations {
   public RuntimeVisibleParameterAnnotations(int nameIndex, int length, DataInput input, ConstantPool constantPool) throws IOException {
      super((byte)14, nameIndex, length, input, constantPool);
   }
}

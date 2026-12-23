package org.apache.bcel.classfile;

import java.io.DataInput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ParameterAnnotationEntry implements Node {
   static final ParameterAnnotationEntry[] EMPTY_ARRAY = new ParameterAnnotationEntry[0];
   private final AnnotationEntry[] annotationTable;

   public static ParameterAnnotationEntry[] createParameterAnnotationEntries(Attribute[] attrs) {
      List<ParameterAnnotationEntry> accumulatedAnnotations = new ArrayList<>(attrs.length);

      for (Attribute attribute : attrs) {
         if (attribute instanceof ParameterAnnotations) {
            ParameterAnnotations runtimeAnnotations = (ParameterAnnotations)attribute;
            Collections.addAll(accumulatedAnnotations, runtimeAnnotations.getParameterAnnotationEntries());
         }
      }

      return accumulatedAnnotations.toArray(EMPTY_ARRAY);
   }

   ParameterAnnotationEntry(DataInput input, ConstantPool constantPool) throws IOException {
      int annotationTableLength = input.readUnsignedShort();
      this.annotationTable = new AnnotationEntry[annotationTableLength];

      for (int i = 0; i < annotationTableLength; i++) {
         this.annotationTable[i] = AnnotationEntry.read(input, constantPool, false);
      }
   }

   @Override
   public void accept(Visitor v) {
      v.visitParameterAnnotationEntry(this);
   }

   public void dump(DataOutputStream dos) throws IOException {
      dos.writeShort(this.annotationTable.length);

      for (AnnotationEntry entry : this.annotationTable) {
         entry.dump(dos);
      }
   }

   public AnnotationEntry[] getAnnotationEntries() {
      return this.annotationTable;
   }
}

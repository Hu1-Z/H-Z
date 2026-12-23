package org.apache.bcel.verifier.structurals;

import org.apache.bcel.Constants;
import org.apache.bcel.generic.ObjectType;
import org.apache.bcel.generic.ReferenceType;

public class UninitializedObjectType extends ReferenceType implements Constants {
   private final ObjectType initialized;

   public UninitializedObjectType(ObjectType t) {
      super((byte)15, "<UNINITIALIZED OBJECT OF TYPE '" + t.getClassName() + "'>");
      this.initialized = t;
   }

   @Override
   public boolean equals(Object o) {
      return !(o instanceof UninitializedObjectType) ? false : this.initialized.equals(((UninitializedObjectType)o).initialized);
   }

   public ObjectType getInitialized() {
      return this.initialized;
   }

   @Override
   public int hashCode() {
      return this.initialized.hashCode();
   }
}

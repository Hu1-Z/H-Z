package com.fasterxml.jackson.axiom.databind.type;

import com.fasterxml.jackson.axiom.databind.JavaType;
import java.lang.reflect.Type;

public abstract class TypeModifier {
   public abstract JavaType modifyType(JavaType var1, Type var2, TypeBindings var3, TypeFactory var4);
}

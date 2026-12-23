package org.apache.bcel.classfile;

public interface Visitor {
   void visitAnnotation(Annotations var1);

   void visitAnnotationDefault(AnnotationDefault var1);

   void visitAnnotationEntry(AnnotationEntry var1);

   void visitBootstrapMethods(BootstrapMethods var1);

   void visitCode(Code var1);

   void visitCodeException(CodeException var1);

   void visitConstantClass(ConstantClass var1);

   void visitConstantDouble(ConstantDouble var1);

   default void visitConstantDynamic(ConstantDynamic constantDynamic) {
   }

   void visitConstantFieldref(ConstantFieldref var1);

   void visitConstantFloat(ConstantFloat var1);

   void visitConstantInteger(ConstantInteger var1);

   void visitConstantInterfaceMethodref(ConstantInterfaceMethodref var1);

   void visitConstantInvokeDynamic(ConstantInvokeDynamic var1);

   void visitConstantLong(ConstantLong var1);

   void visitConstantMethodHandle(ConstantMethodHandle var1);

   void visitConstantMethodref(ConstantMethodref var1);

   void visitConstantMethodType(ConstantMethodType var1);

   void visitConstantModule(ConstantModule var1);

   void visitConstantNameAndType(ConstantNameAndType var1);

   void visitConstantPackage(ConstantPackage var1);

   void visitConstantPool(ConstantPool var1);

   void visitConstantString(ConstantString var1);

   void visitConstantUtf8(ConstantUtf8 var1);

   void visitConstantValue(ConstantValue var1);

   void visitDeprecated(Deprecated var1);

   void visitEnclosingMethod(EnclosingMethod var1);

   void visitExceptionTable(ExceptionTable var1);

   void visitField(Field var1);

   void visitInnerClass(InnerClass var1);

   void visitInnerClasses(InnerClasses var1);

   void visitJavaClass(JavaClass var1);

   void visitLineNumber(LineNumber var1);

   void visitLineNumberTable(LineNumberTable var1);

   void visitLocalVariable(LocalVariable var1);

   void visitLocalVariableTable(LocalVariableTable var1);

   void visitLocalVariableTypeTable(LocalVariableTypeTable var1);

   void visitMethod(Method var1);

   default void visitMethodParameter(MethodParameter obj) {
   }

   void visitMethodParameters(MethodParameters var1);

   default void visitModule(Module constantModule) {
   }

   default void visitModuleExports(ModuleExports constantModule) {
   }

   default void visitModuleMainClass(ModuleMainClass obj) {
   }

   default void visitModuleOpens(ModuleOpens constantModule) {
   }

   default void visitModulePackages(ModulePackages constantModule) {
   }

   default void visitModuleProvides(ModuleProvides constantModule) {
   }

   default void visitModuleRequires(ModuleRequires constantModule) {
   }

   default void visitNestHost(NestHost obj) {
   }

   default void visitNestMembers(NestMembers obj) {
   }

   void visitParameterAnnotation(ParameterAnnotations var1);

   void visitParameterAnnotationEntry(ParameterAnnotationEntry var1);

   void visitSignature(Signature var1);

   void visitSourceFile(SourceFile var1);

   void visitStackMap(StackMap var1);

   void visitStackMapEntry(StackMapEntry var1);

   void visitSynthetic(Synthetic var1);

   void visitUnknown(Unknown var1);
}

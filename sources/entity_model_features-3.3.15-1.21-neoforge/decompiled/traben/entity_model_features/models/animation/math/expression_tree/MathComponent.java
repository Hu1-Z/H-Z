package traben.entity_model_features.models.animation.math.expression_tree;

import org.objectweb.asm.MethodVisitor;
import traben.entity_model_features.models.animation.math.EMFMathException;
import traben.entity_model_features.models.animation.math.asm.ASMVariableHandler;
import traben.entity_model_features.models.animation.math.asm.ASMVisitable;

public interface MathComponent extends ASMVisitable {
   float getResult();

   default boolean isConstant() {
      return false;
   }

   @Override
   void asmVisit(MethodVisitor var1, ASMVariableHandler var2) throws EMFMathException;

   default MathConstant toConstant() {
      return new MathConstant(this.getResult());
   }

   static MathComponent negativeDelegate(MathComponent delegate) {
      if (delegate instanceof MathConstant constant) {
         return new MathConstant(-constant.getResult());
      } else {
         return delegate instanceof MathComponent.Negated negated ? negated.delegate : new MathComponent.Negated(delegate);
      }
   }

   static MathComponent invertedBooleanDelegate(MathComponent delegate) {
      if (delegate instanceof MathConstant constant && MathValue.isBoolean(constant.getResult())) {
         return new MathConstant(MathValue.invertBoolean(constant.getResult()));
      } else {
         return delegate instanceof MathComponent.InvertedBoolean inverted ? inverted.delegate : new MathComponent.InvertedBoolean(delegate);
      }
   }

   static MathComponent validateBooleanDelegate(MathComponent delegate) {
      return new MathComponent() {
         @Override
         public float getResult() {
            return MathValue.validateBoolean(delegate.getResult());
         }

         @Override
         public void asmVisit(MethodVisitor mv, ASMVariableHandler varNames) throws EMFMathException {
            delegate.asmVisit(mv, varNames);
         }

         @Override
         public boolean isConstant() {
            return delegate.isConstant();
         }
      };
   }

   final class InvertedBoolean implements MathComponent {
      private final MathComponent delegate;

      private InvertedBoolean(MathComponent delegate) {
         this.delegate = delegate;
      }

      @Override
      public float getResult() {
         return MathValue.invertBoolean(this.delegate.getResult());
      }

      @Override
      public void asmVisit(MethodVisitor mv, ASMVariableHandler vars) throws EMFMathException {
         this.delegate.asmVisit(mv, vars);
         vars.asmInvertBoolean(mv);
      }

      @Override
      public boolean isConstant() {
         return this.delegate.isConstant();
      }

      @Override
      public String toString() {
         return "!(" + this.delegate + ")";
      }
   }

   final class Negated implements MathComponent {
      private final MathComponent delegate;

      private Negated(MathComponent delegate) {
         this.delegate = delegate;
      }

      @Override
      public float getResult() {
         return -this.delegate.getResult();
      }

      @Override
      public void asmVisit(MethodVisitor mv, ASMVariableHandler vars) throws EMFMathException {
         this.delegate.asmVisit(mv, vars);
         vars.asmNegateFloat(mv);
      }

      @Override
      public boolean isConstant() {
         return this.delegate.isConstant();
      }

      @Override
      public String toString() {
         return "-(" + this.delegate + ")";
      }
   }
}

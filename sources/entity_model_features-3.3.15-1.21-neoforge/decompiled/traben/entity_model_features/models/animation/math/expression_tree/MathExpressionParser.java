package traben.entity_model_features.models.animation.math.expression_tree;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import traben.entity_model_features.EMF;
import traben.entity_model_features.EMFException;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.models.animation.AnimSetupContext;
import traben.entity_model_features.models.animation.math.EMFMathException;
import traben.entity_model_features.utils.EMFUtils;

public class MathExpressionParser {
   public static final MathComponent NULL_EXPRESSION = new MathConstant(Float.NaN) {
      @Override
      public float getResult() {
         EMFUtils.logError("ERROR: NULL_EXPRESSION was called, this should not happen.");
         return super.getResult();
      }
   };
   private static final Set<MathOperator> MULTIPLICATION_ACTIONS = EnumSet.of(MathOperator.MULTIPLY, MathOperator.DIVIDE, MathOperator.DIVISION_REMAINDER);
   private static final Set<MathOperator> ADDITION_ACTIONS = EnumSet.of(MathOperator.ADD, MathOperator.SUBTRACT);
   private static final Set<MathOperator> BOOLEAN_COMPARATOR_ACTIONS = EnumSet.of(
      MathOperator.EQUALS,
      MathOperator.SMALLER_THAN_OR_EQUALS,
      MathOperator.SMALLER_THAN,
      MathOperator.LARGER_THAN_OR_EQUALS,
      MathOperator.LARGER_THAN,
      MathOperator.NOT_EQUALS
   );
   private static final Set<MathOperator> BOOLEAN_LOGICAL_ACTIONS = EnumSet.of(MathOperator.AND, MathOperator.OR);
   private static final List<Set<MathOperator>> PRECEDENCE_PASSES = List.of(
      MULTIPLICATION_ACTIONS, ADDITION_ACTIONS, BOOLEAN_COMPARATOR_ACTIONS, BOOLEAN_LOGICAL_ACTIONS
   );
   private final String originalExpression;
   private final boolean wasInvertedBooleanExpression;
   private final boolean isNegative;
   private final AnimSetupContext context;
   private MathComponent optimizedComponent = null;
   private MathExpressionParser.CalculationList components;
   private boolean nextValueIsNegative = false;
   private String caughtExceptionString = null;

   private MathExpressionParser(String expressionString, boolean isNegative, AnimSetupContext context, boolean invertBoolean) {
      this.isNegative = isNegative;
      this.context = context;
      this.wasInvertedBooleanExpression = invertBoolean;
      String expr = expressionString.trim();
      this.originalExpression = expr;
      this.components = new MathExpressionParser.CalculationList();

      try {
         StringBuilder rollingReader = new StringBuilder();
         int length = expr.length();
         int index = 0;
         char firstBooleanChar = 0;

         while (index < length) {
            char currentChar = expr.charAt(index++);
            if (!Character.isWhitespace(currentChar)) {
               MathOperator asAction = MathOperator.getAction(currentChar);
               if (firstBooleanChar != 0) {
                  char pending = firstBooleanChar;
                  firstBooleanChar = 0;
                  if (asAction == MathOperator.BOOLEAN_CHAR) {
                     this.components.add(this.readDoubleBooleanAction(pending, currentChar));
                     if (index >= length) {
                        throw new EMFMathException(
                           "ERROR: boolean operator ["
                              + pending
                              + currentChar
                              + "] at end of expression for ["
                              + this.context.animKey
                              + "] in ["
                              + this.context.modelName
                              + "]."
                        );
                     }
                     continue;
                  }

                  this.readLastSingleBooleanAction(pending, rollingReader);
               }

               if (asAction == MathOperator.BOOLEAN_CHAR) {
                  firstBooleanChar = currentChar;
               }

               if (asAction != MathOperator.SUBTRACT
                  || !rollingReader.isEmpty()
                  || !this.components.isEmpty() && !(this.components.getLast() instanceof MathOperator)) {
                  if (asAction == MathOperator.NONE) {
                     rollingReader.append(currentChar);
                  } else if (asAction == MathOperator.OPEN_BRACKET) {
                     int close = findClosingBracket(expr, index);
                     this.readMethodOrBrackets(rollingReader, expr.substring(index, close));
                     index = close + 1;
                  } else {
                     this.readVariableOrConstant(rollingReader);
                     if (asAction != MathOperator.BOOLEAN_CHAR) {
                        this.components.add(asAction);
                     }
                  }
               } else {
                  this.nextValueIsNegative = true;
               }
            }
         }

         this.readVariableOrConstant(rollingReader);
         if (this.components.isEmpty()) {
            throw new EMFMathException("ERROR: math components found to be empty for [" + this.context.animKey + "] in [" + this.context.modelName + "]");
         }

         MathExpressionParser.CalculationList newComponents = new MathExpressionParser.CalculationList(this.components.size());
         MathComponent lastComponent = null;

         for (MathComponent component : this.components) {
            boolean redundantAdd = component == MathOperator.ADD && (lastComponent == null || lastComponent instanceof MathOperator);
            if (!redundantAdd) {
               newComponents.add(component);
            }

            lastComponent = component;
         }

         if (newComponents.size() != this.components.size()) {
            this.components = newComponents;
         }

         this.validateAndOptimize();
      } catch (EMFMathException e) {
         this.caughtExceptionString = e.toString();
      } catch (Exception e) {
         this.caughtExceptionString = "EMF animation ERROR: for [" + this.context.animKey + "] in [" + this.context.modelName + "] cause [" + e + "].";
         e.printStackTrace();
      }
   }

   public static MathComponent getOptimizedExpression(String expressionString, boolean isNegative, AnimSetupContext context) {
      return getOptimizedExpression(expressionString, isNegative, context, false);
   }

   private static MathComponent getOptimizedExpression(String expressionString, boolean isNegative, AnimSetupContext context, boolean invertBoolean) {
      try {
         MathExpressionParser expression = new MathExpressionParser(expressionString, isNegative, context, invertBoolean);
         MathComponent optimized = expression.optimizedComponent;
         if (optimized == null) {
            EMFUtils.logError("EMF animation ERROR: for [" + context.animKey + "] in [" + context.modelName + "] because " + expression.caughtExceptionString);
            return NULL_EXPRESSION;
         } else {
            return expression.wasInvertedBooleanExpression ? MathComponent.invertedBooleanDelegate(optimized) : optimized;
         }
      } catch (Exception e) {
         EMFUtils.logError("EMF animation ERROR: for [" + context.animKey + "] in [" + context.modelName + "] because [" + e + "].");
         return NULL_EXPRESSION;
      }
   }

   private static int findClosingBracket(String expr, int start) {
      int nesting = 0;
      int length = expr.length();

      for (int i = start; i < length; i++) {
         char ch = expr.charAt(i);
         if (ch == '(') {
            nesting++;
         } else if (ch == ')') {
            if (nesting == 0) {
               return i;
            }

            nesting--;
         }
      }

      return length;
   }

   private void readLastSingleBooleanAction(char firstBooleanChar, StringBuilder rollingReader) throws EMFMathException {
      if (firstBooleanChar == '!') {
         rollingReader.append('!');
      } else {
         this.components
            .add(
               switch (firstBooleanChar) {
                  case '&' -> MathOperator.AND;
                  case '<' -> MathOperator.SMALLER_THAN;
                  case '=' -> MathOperator.EQUALS;
                  case '>' -> MathOperator.LARGER_THAN;
                  case '|' -> MathOperator.OR;
                  default -> throw new EMFMathException(
                     "ERROR: with boolean processing for operator ["
                        + firstBooleanChar
                        + "] for ["
                        + this.context.animKey
                        + "] in ["
                        + this.context.modelName
                        + "]."
                  );
               }
            );
      }
   }

   private MathOperator readDoubleBooleanAction(char firstBooleanChar, char currentChar) throws EMFMathException {
      MathOperator doubleAction = switch (firstBooleanChar) {
         case '!' -> currentChar == '=' ? MathOperator.NOT_EQUALS : null;
         case '&' -> currentChar == '&' ? MathOperator.AND : null;
         case '<' -> currentChar == '=' ? MathOperator.SMALLER_THAN_OR_EQUALS : null;
         case '=' -> currentChar == '=' ? MathOperator.EQUALS : null;
         case '>' -> currentChar == '=' ? MathOperator.LARGER_THAN_OR_EQUALS : null;
         case '|' -> currentChar == '|' ? MathOperator.OR : null;
         default -> null;
      };
      if (doubleAction == null) {
         throw new EMFMathException(
            "ERROR: with boolean processing for operator ["
               + firstBooleanChar
               + currentChar
               + "] for ["
               + this.context.animKey
               + "] in ["
               + this.context.modelName
               + "]."
         );
      } else {
         return doubleAction;
      }
   }

   private void readMethodOrBrackets(StringBuilder rollingReader, String bracketContents) throws EMFMathException {
      String functionName = rollingReader.toString();
      rollingReader.setLength(0);
      switch (functionName) {
         case "":
            this.components.add(getOptimizedExpression(bracketContents, this.getNegativeNext(), this.context, false));
            break;
         case "!":
            this.components.add(getOptimizedExpression(bracketContents, this.getNegativeNext(), this.context, true));
            break;
         case "-":
            this.getNegativeNext();
            this.components.add(getOptimizedExpression(bracketContents, true, this.context, false));
            break;
         default:
            this.components.add(MathMethod.getOptimizedExpression(functionName, bracketContents, this.getNegativeNext(), this.context));
      }
   }

   private static boolean isDigit(char ch) {
      return ch >= '0' && ch <= '9';
   }

   private static boolean mightBeNumber(String read) {
      char first = read.charAt(0);
      return isDigit(first) || first == '.';
   }

   private void readVariableOrConstant(StringBuilder rollingReader) throws EMFMathException {
      if (!rollingReader.isEmpty()) {
         String read = rollingReader.toString();
         rollingReader.setLength(0);
         if (mightBeNumber(read)) {
            try {
               float number = Float.parseFloat(read);
               if (read.charAt(0) == '.' && ((EMFConfig)EMF.config().getConfig()).enforceOptiFineAnimSyntaxLimits) {
                  throw new EMFMathException(
                     "ERROR: number ["
                        + read
                        + "] in expression ["
                        + this.originalExpression
                        + "] for ["
                        + this.context.animKey
                        + "] in ["
                        + this.context.modelName
                        + "] is not valid in OptiFine. It must not start with '.' please add a zero"
                  );
               }

               this.components.add(new MathConstant(number, this.getNegativeNext()));
               return;
            } catch (NumberFormatException var4) {
            }
         }

         char first = read.charAt(0);
         if ((isDigit(first) || first == '_') && ((EMFConfig)EMF.config().getConfig()).enforceOptiFineAnimSyntaxLimits) {
            throw new EMFMathException(
               "ERROR: variable ["
                  + read
                  + "] in expression ["
                  + this.originalExpression
                  + "] for ["
                  + this.context.animKey
                  + "] in ["
                  + this.context.modelName
                  + "] is not valid in OptiFine. Variable names must not start with a digit or '_'"
            );
         }

         this.components.add(MathVariable.getOptimizedVariable(read, this.getNegativeNext(), this.context));
      }
   }

   protected void validateAndOptimize() {
      if (this.caughtExceptionString != null) {
         EMFUtils.logWarn(this.caughtExceptionString);
         new EMFMathException(this.caughtExceptionString).record();
      } else {
         if (Float.isNaN(this.validateCalculationAndOptimize())) {
            EMFUtils.logWarn("result was NaN, expression not valid: " + this.originalExpression);
            new EMFMathException("result was NaN, expression not valid: " + this.originalExpression).record();
         }
      }
   }

   private boolean getNegativeNext() {
      boolean neg = this.nextValueIsNegative;
      this.nextValueIsNegative = false;
      return neg;
   }

   private float validateCalculationAndOptimize() {
      if (this.components.size() == 1) {
         MathComponent comp = this.isNegative ? MathComponent.negativeDelegate(this.components.getLast()) : this.components.getLast();
         this.optimizedComponent = comp;
         return comp.getResult();
      }

      try {
         MathExpressionParser.CalculationList optimised = this.components;

         for (Set<MathOperator> pass : PRECEDENCE_PASSES) {
            optimised = optimiseTheseActionsIntoBinaryComponents(pass, optimised);
         }

         if (optimised.size() == 1) {
            float result = optimised.getLast().getResult();
            if (Float.isNaN(result)) {
               EMFUtils.logError(" result was NaN in [" + this.context.modelName + "] for expression: " + this.originalExpression + " as " + this.components);
            } else {
               this.optimizedComponent = this.isNegative ? MathComponent.negativeDelegate(optimised.getLast()) : optimised.getLast();
            }

            return result;
         }

         EMFUtils.logError(
            "ERROR: calculation did not result in 1 component, found: " + optimised + " in [" + this.context.animKey + "] in [" + this.context.modelName + "]."
         );
         EMFUtils.logError("\texpression was [" + this.originalExpression + "].");
      } catch (Exception e) {
         String message = "EMF animation ERROR: expression error in [" + this.context.animKey + "] in [" + this.context.modelName + "] caused by [" + e + "].";
         EMFUtils.logError(message);
         new EMFException(message).record();
      }

      return Float.NaN;
   }

   private static MathExpressionParser.CalculationList optimiseTheseActionsIntoBinaryComponents(
      Set<MathOperator> actionsForThisPass, MathExpressionParser.CalculationList componentsOptimized
   ) {
      MathExpressionParser.CalculationList newComponents = null;
      int size = componentsOptimized.size();

      for (int i = 0; i < size; i++) {
         MathComponent component = componentsOptimized.get(i);
         if (component instanceof MathOperator action && actionsForThisPass.contains(action)) {
            if (newComponents == null) {
               newComponents = new MathExpressionParser.CalculationList(size);
               newComponents.addAll(componentsOptimized.subList(0, i));
            }

            if (newComponents.isEmpty() || i + 1 >= size) {
               throw new IllegalStateException("operator [" + action + "] is missing a value on one side");
            }

            MathComponent last = newComponents.removeLast();
            MathComponent next = componentsOptimized.get(++i);
            newComponents.add(MathBinaryExpressionComponent.getOptimizedExpression(last, action, next));
         } else if (newComponents != null) {
            newComponents.add(component);
         }
      }

      return newComponents == null ? componentsOptimized : newComponents;
   }

   @Override
   public String toString() {
      StringBuilder builder = new StringBuilder();
      builder.append("{");

      for (MathComponent comp : this.components) {
         builder.append(comp.toString()).append(" ");
      }

      builder.append("}");
      return builder.toString();
   }

   private static class CalculationList extends ArrayList<MathComponent> {
      public CalculationList(int initialCapacity) {
         super(initialCapacity);
      }

      public CalculationList() {
      }

      public MathComponent getLast() {
         return (MathComponent)super.get(this.size() - 1);
      }

      public MathComponent removeLast() {
         return (MathComponent)super.remove(this.size() - 1);
      }
   }
}

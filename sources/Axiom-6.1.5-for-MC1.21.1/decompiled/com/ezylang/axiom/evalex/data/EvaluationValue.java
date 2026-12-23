package com.ezylang.axiom.evalex.data;

import com.ezylang.axiom.evalex.parser.ASTNode;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import lombok.Generated;

public final class EvaluationValue implements Comparable<EvaluationValue> {
   private final Object value;
   private final EvaluationValue.DataType dataType;

   public EvaluationValue(Object value) {
      BigDecimal number = this.convertToBigDecimal(value);
      if (number != null) {
         this.dataType = EvaluationValue.DataType.NUMBER;
         this.value = number;
      } else if (value instanceof CharSequence) {
         this.dataType = EvaluationValue.DataType.STRING;
         this.value = ((CharSequence)value).toString();
      } else if (value instanceof Character) {
         this.dataType = EvaluationValue.DataType.STRING;
         this.value = ((Character)value).toString();
      } else if (value instanceof Boolean) {
         this.dataType = EvaluationValue.DataType.BOOLEAN;
         this.value = value;
      } else if (value instanceof ASTNode) {
         this.dataType = EvaluationValue.DataType.EXPRESSION_NODE;
         this.value = value;
      } else if (value instanceof List) {
         this.dataType = EvaluationValue.DataType.ARRAY;
         this.value = this.convertToList((List<?>)value);
      } else {
         if (!(value instanceof Map)) {
            throw new IllegalArgumentException("Unsupported data type '" + value.getClass().getName() + "'");
         }

         this.dataType = EvaluationValue.DataType.STRUCTURE;
         this.value = this.convertMapStructure((Map<?, ?>)value);
      }
   }

   public EvaluationValue(double value, MathContext mathContext) {
      this.dataType = EvaluationValue.DataType.NUMBER;
      this.value = new BigDecimal(Double.toString(value), mathContext);
   }

   private Map<String, EvaluationValue> convertMapStructure(Map<?, ?> value) {
      Map<String, EvaluationValue> structure = new HashMap<>();

      for (Entry<?, ?> entry : value.entrySet()) {
         String name = entry.getKey().toString();
         structure.put(name, new EvaluationValue(entry.getValue()));
      }

      return structure;
   }

   private List<EvaluationValue> convertToList(List<?> value) {
      List<EvaluationValue> array = new ArrayList<>();
      value.forEach(element -> array.add(new EvaluationValue(element)));
      return array;
   }

   private BigDecimal convertToBigDecimal(Object value) {
      if (value instanceof BigDecimal) {
         return (BigDecimal)value;
      } else if (value instanceof Double) {
         return BigDecimal.valueOf((Double)value);
      } else if (value instanceof Float) {
         return BigDecimal.valueOf(((Float)value).floatValue());
      } else if (value instanceof Integer) {
         return BigDecimal.valueOf(((Integer)value).intValue());
      } else if (value instanceof Long) {
         return BigDecimal.valueOf((Long)value);
      } else if (value instanceof Short) {
         return BigDecimal.valueOf(((Short)value).shortValue());
      } else {
         return value instanceof Byte ? BigDecimal.valueOf(((Byte)value).byteValue()) : null;
      }
   }

   public boolean isNumberValue() {
      return this.getDataType() == EvaluationValue.DataType.NUMBER;
   }

   public boolean isStringValue() {
      return this.getDataType() == EvaluationValue.DataType.STRING;
   }

   public boolean isBooleanValue() {
      return this.getDataType() == EvaluationValue.DataType.BOOLEAN;
   }

   public boolean isArrayValue() {
      return this.getDataType() == EvaluationValue.DataType.ARRAY;
   }

   public boolean isStructureValue() {
      return this.getDataType() == EvaluationValue.DataType.STRUCTURE;
   }

   public boolean isExpressionNode() {
      return this.getDataType() == EvaluationValue.DataType.EXPRESSION_NODE;
   }

   public static EvaluationValue numberOfString(String value, MathContext mathContext) {
      if (!value.startsWith("0x") && !value.startsWith("0X")) {
         return new EvaluationValue(new BigDecimal(value, mathContext));
      }

      BigInteger hexToInteger = new BigInteger(value.substring(2), 16);
      return new EvaluationValue(new BigDecimal(hexToInteger, mathContext));
   }

   public BigDecimal getNumberValue() {
      switch (this.getDataType()) {
         case NUMBER:
            return (BigDecimal)this.value;
         case BOOLEAN:
            return Boolean.TRUE.equals(this.value) ? BigDecimal.ONE : BigDecimal.ZERO;
         case STRING:
            return Boolean.parseBoolean((String)this.value) ? BigDecimal.ONE : BigDecimal.ZERO;
         default:
            return BigDecimal.ZERO;
      }
   }

   public String getStringValue() {
      return this.getDataType() == EvaluationValue.DataType.NUMBER ? ((BigDecimal)this.value).toPlainString() : this.value.toString();
   }

   public Boolean getBooleanValue() {
      switch (this.getDataType()) {
         case NUMBER:
            return !this.value.equals(BigDecimal.ZERO);
         case BOOLEAN:
            return (Boolean)this.value;
         case STRING:
            return Boolean.parseBoolean((String)this.value);
         default:
            return false;
      }
   }

   public List<EvaluationValue> getArrayValue() {
      return this.isArrayValue() ? (List)this.value : Collections.emptyList();
   }

   public Map<String, EvaluationValue> getStructureValue() {
      return this.isStructureValue() ? (Map)this.value : Collections.emptyMap();
   }

   public ASTNode getExpressionNode() {
      return this.isExpressionNode() ? (ASTNode)this.getValue() : null;
   }

   public int compareTo(EvaluationValue toCompare) {
      switch (this.getDataType()) {
         case NUMBER:
            return this.getNumberValue().compareTo(toCompare.getNumberValue());
         case BOOLEAN:
            return this.getBooleanValue().compareTo(toCompare.getBooleanValue());
         default:
            return this.getStringValue().compareTo(toCompare.getStringValue());
      }
   }

   @Generated
   public Object getValue() {
      return this.value;
   }

   @Generated
   public EvaluationValue.DataType getDataType() {
      return this.dataType;
   }

   @Generated
   @Override
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof EvaluationValue)) {
         return false;
      } else {
         EvaluationValue other = (EvaluationValue)o;
         Object this$value = this.getValue();
         Object other$value = other.getValue();
         if (this$value == null ? other$value == null : this$value.equals(other$value)) {
            Object this$dataType = this.getDataType();
            Object other$dataType = other.getDataType();
            return this$dataType == null ? other$dataType == null : this$dataType.equals(other$dataType);
         } else {
            return false;
         }
      }
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $value = this.getValue();
      result = result * 59 + ($value == null ? 43 : $value.hashCode());
      Object $dataType = this.getDataType();
      return result * 59 + ($dataType == null ? 43 : $dataType.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "EvaluationValue(value=" + this.getValue() + ", dataType=" + this.getDataType() + ")";
   }

   public enum DataType {
      STRING,
      NUMBER,
      BOOLEAN,
      ARRAY,
      STRUCTURE,
      EXPRESSION_NODE;
   }
}

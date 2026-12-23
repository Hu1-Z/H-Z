package crash_assistant_relocated_libs.nightconfig.core.conversion;

public interface Converter<FieldType, ConfigValueType> {
   FieldType convertToField(ConfigValueType var1);

   ConfigValueType convertFromField(FieldType var1);
}

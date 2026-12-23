package com.github.franckyi.databindings.api.factory;

import com.github.franckyi.databindings.api.BooleanProperty;
import com.github.franckyi.databindings.api.DoubleProperty;
import com.github.franckyi.databindings.api.IntegerProperty;
import com.github.franckyi.databindings.api.ObjectProperty;
import com.github.franckyi.databindings.api.ObservableBooleanValue;
import com.github.franckyi.databindings.api.ObservableDoubleValue;
import com.github.franckyi.databindings.api.ObservableIntegerValue;
import com.github.franckyi.databindings.api.ObservableObjectValue;
import com.github.franckyi.databindings.api.ObservableStringValue;
import com.github.franckyi.databindings.api.StringProperty;

public interface PropertyFactory {
   <T> ObjectProperty<T> createObjectProperty();

   <T> ObjectProperty<T> createObjectProperty(T var1);

   StringProperty createStringProperty();

   StringProperty createStringProperty(String var1);

   BooleanProperty createBooleanProperty();

   BooleanProperty createBooleanProperty(boolean var1);

   IntegerProperty createIntegerProperty();

   IntegerProperty createIntegerProperty(int var1);

   DoubleProperty createDoubleProperty();

   DoubleProperty createDoubleProperty(double var1);

   <T> ObservableObjectValue<T> createReadOnlyProperty(ObjectProperty<T> var1);

   ObservableStringValue createReadOnlyProperty(StringProperty var1);

   ObservableBooleanValue createReadOnlyProperty(BooleanProperty var1);

   ObservableIntegerValue createReadOnlyProperty(IntegerProperty var1);

   ObservableDoubleValue createReadOnlyProperty(DoubleProperty var1);
}

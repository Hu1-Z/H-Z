package com.github.franckyi.databindings.api.factory;

import com.github.franckyi.databindings.api.ObservableList;
import java.util.Collection;

public interface ObservableListFactory {
   <E> ObservableList<E> createObservableArrayList();

   <E> ObservableList<E> createObservableArrayList(Collection<? extends E> var1);
}

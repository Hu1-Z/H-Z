package com.euphoriapatches.shadow.com.google.gson;

import com.euphoriapatches.shadow.com.google.gson.reflect.TypeToken;

public interface TypeAdapterFactory {
   <T> TypeAdapter<T> create(Gson var1, TypeToken<T> var2);
}

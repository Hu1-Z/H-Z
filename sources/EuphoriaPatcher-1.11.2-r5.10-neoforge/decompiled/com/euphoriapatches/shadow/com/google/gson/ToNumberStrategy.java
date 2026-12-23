package com.euphoriapatches.shadow.com.google.gson;

import com.euphoriapatches.shadow.com.google.gson.stream.JsonReader;
import java.io.IOException;

public interface ToNumberStrategy {
   Number readNumber(JsonReader var1) throws IOException;
}

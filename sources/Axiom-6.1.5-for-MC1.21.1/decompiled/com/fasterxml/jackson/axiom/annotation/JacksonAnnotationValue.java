package com.fasterxml.jackson.axiom.annotation;

import java.lang.annotation.Annotation;

public interface JacksonAnnotationValue<A extends Annotation> {
   Class<A> valueFor();
}

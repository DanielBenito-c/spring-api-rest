package es.upm.app.data.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = MinBirthYearValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MinBirthYear {

    int value(); // año mínimo permitido

    String message() default "Indica tu año de nacimiento con un número a partir de {value}";

    // Los dos siguientes son obligatorios en cualquier anotación de validación
    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
package es.upm.app.data.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class MinBirthYearValidator implements ConstraintValidator<MinBirthYear, LocalDate> {

    private int minYear;

    @Override
    public void initialize(MinBirthYear annotation) {
        this.minYear = annotation.value();
    }

    @Override
    public boolean isValid(LocalDate date, ConstraintValidatorContext context) {
        return date == null || date.getYear() >= minYear;
    }
}

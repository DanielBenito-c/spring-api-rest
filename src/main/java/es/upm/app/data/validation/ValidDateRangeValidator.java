package es.upm.app.data.validation;

import es.upm.app.data.model.Ticket;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class ValidDateRangeValidator implements ConstraintValidator<ValidDateRange, Ticket> {

    @Override
    public boolean isValid(Ticket ticket, ConstraintValidatorContext context) {
        if (ticket == null) {
            return true;
        }

        LocalDate purchaseDate = ticket.getPurchaseDate();
        LocalDate validDate = ticket.getValidDate();

        // Los @NotNull de cada fecha se encargan de los valores ausentes.
        if (purchaseDate == null || validDate == null) {
            return true;
        }

        if (purchaseDate.isAfter(validDate)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            context.getDefaultConstraintMessageTemplate() + ": " + purchaseDate)
                    .addPropertyNode("purchaseDate")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}

package coursework.ui;

import java.math.BigDecimal;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.TableColumn;

import coursework.exception.ValidationException;

public final class Fields {
    private Fields() {
    }

    public static int parseInt(String text, String field) {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException("Поле \"" + field + "\" не може бути порожнім");
        }

        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Поле \"" + field + "\" має бути цілим числом");
        }
    }

    public static BigDecimal parseMoney(String text, String field, boolean required) {
        if (text == null || text.trim().isEmpty()) {
            if (required) {
                throw new ValidationException("Поле \"" + field + "\" не може бути порожнім");
            }
            return null;
        }

        try {
            return new BigDecimal(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidationException("Поле \"" + field + "\" має бути числом");
        }
    }

    public static String money(BigDecimal value) {
        return value == null ? "" : value.toPlainString();
    }

    public static <S, T> TableColumn<S, T> column(String title, Function<S, T> getter,
                                                  double width) {
        TableColumn<S, T> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(
                getter.apply(cell.getValue())));
        column.setPrefWidth(width);
        return column;
    }
}

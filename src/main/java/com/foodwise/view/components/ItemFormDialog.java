package com.foodwise.view.components;

import com.foodwise.entity.FoodCategory;
import com.foodwise.entity.FoodItem;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Add / edit form. Validation rules come from the annotations on {@link FoodItem}
 * (checked with Jakarta Bean Validation) plus "expiry not before purchase" (also a SQL CHECK).
 * The item is only changed when every field is valid, so Cancel leaves it untouched.
 */
public class ItemFormDialog extends AppDialog {

    private static final DateTimeFormatter SHOW = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter READ = DateTimeFormatter.ofPattern("d/M/uuuu");

    private final FoodItem item;
    private final Validator validator;
    private final Consumer<FoodItem> onSave;

    private final TextField name = Ui.textField("e.g. Milk");
    private final ComboBox<FoodCategory> category = new ComboBox<>();
    private final TextField quantity = Ui.textField("1");
    private final ComboBox<String> unit = new ComboBox<>();
    private final TextField price = Ui.textField("₹ (optional)");
    private final DatePicker purchaseDate = new DatePicker();
    private final DatePicker expiryDate = new DatePicker();
    /** Error line under each field, keyed by the FoodItem property it checks. */
    private final Map<String, Label> errors = new LinkedHashMap<>();
    private final Map<String, Node> inputs = new LinkedHashMap<>();
    private boolean expiryTouched;
    private boolean suggesting;

    public ItemFormDialog(Window owner, FoodItem item, Validator validator, Consumer<FoodItem> onSave) {
        super(owner, item.getId() == null ? "Add food item" : "Edit " + item.getName(), 560);
        this.item = item;
        this.validator = validator;
        this.onSave = onSave;
        boolean isNew = item.getId() == null;

        category.getItems().setAll(FoodCategory.values());
        category.setConverter(new StringConverter<>() {
            @Override public String toString(FoodCategory c) { return c == null ? "" : c.getLabel(); }
            @Override public FoodCategory fromString(String s) { return null; }
        });
        category.setPromptText("Pick a category");
        unit.getItems().setAll("pcs", "g", "kg", "ml", "L", "pack", "dozen");
        for (DatePicker picker : new DatePicker[]{purchaseDate, expiryDate}) {
            picker.setConverter(dates());
            picker.setPromptText("dd/mm/yyyy");
            picker.getEditor().setFont(Theme.font(Theme.TEXT_M - 1));
            Ui.styleInput(picker);
        }
        Ui.styleInput(category);
        Ui.styleInput(unit);

        // Current values (edit) or sensible defaults (new).
        name.setText(item.getName());
        category.setValue(item.getCategory());
        quantity.setText(isNew ? "1" : item.getQuantity().stripTrailingZeros().toPlainString());
        unit.setValue(isNew ? "pcs" : item.getUnit());
        price.setText(item.getPrice() == null ? "" : item.getPrice().stripTrailingZeros().toPlainString());
        purchaseDate.setValue(isNew ? LocalDate.now() : item.getPurchaseDate());
        expiryDate.setValue(item.getExpiryDate());
        expiryTouched = !isNew;

        // Shelf-life defaults: picking a category fills the expiry date until the user changes it.
        category.valueProperty().addListener(o -> suggestExpiry());
        purchaseDate.valueProperty().addListener(o -> suggestExpiry());
        expiryDate.valueProperty().addListener(o -> {
            if (!suggesting) expiryTouched = true;
        });

        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(14);
        ColumnConstraints half = new ColumnConstraints();
        half.setPercentWidth(50);
        form.getColumnConstraints().addAll(half, half);
        form.add(field("name", "Name", name), 0, 0, 2, 1);
        form.add(field("category", "Category", category), 0, 1);
        form.add(field("quantity", "Quantity", quantity), 1, 1);
        form.add(field("unit", "Unit", unit), 0, 2);
        form.add(field("price", "Price in ₹ (optional)", price), 1, 2);
        form.add(field("purchaseDate", "Purchase date", purchaseDate), 0, 3);
        var expiry = field("expiryDate", "Expiry date", expiryDate);
        expiry.getChildren().add(2, Ui.muted("Filled in from the category; change it if the pack says otherwise"));
        form.add(expiry, 1, 3);
        addContent(form);

        var save = Ui.primary(isNew ? "Add to pantry" : "Save changes", null, this::save);
        save.setDefaultButton(true);
        addButtons(Ui.ghost("Cancel", null, this::close), save);
        Platform.runLater(name::requestFocus);
    }

    private javafx.scene.layout.VBox field(String property, String label, javafx.scene.control.Control input) {
        Label error = Ui.errorLabel();
        errors.put(property, error);
        inputs.put(property, input);
        return Ui.field(label, input, error);
    }

    private void suggestExpiry() {
        if (!expiryTouched && category.getValue() != null && purchaseDate.getValue() != null) {
            suggesting = true;
            expiryDate.setValue(purchaseDate.getValue().plusDays(category.getValue().getDefaultShelfDays()));
            suggesting = false;
        }
    }

    private void save() {
        errors.values().forEach(e -> e.setText(""));
        FoodItem draft = new FoodItem();
        draft.setName(name.getText() == null ? null : name.getText().trim());
        draft.setCategory(category.getValue());
        draft.setQuantity(number(quantity, "quantity", true));
        draft.setUnit(unit.getValue());
        draft.setPrice(number(price, "price", false));
        draft.setPurchaseDate(purchaseDate.getValue());
        draft.setExpiryDate(expiryDate.getValue());

        for (ConstraintViolation<FoodItem> violation : validator.validate(draft)) {
            error(violation.getPropertyPath().toString(), violation.getMessage());
        }
        if (draft.getPurchaseDate() != null && draft.getExpiryDate() != null
                && draft.getExpiryDate().isBefore(draft.getPurchaseDate())) {
            error("expiryDate", "Expiry date can't be before the purchase date");
        }
        var firstError = errors.entrySet().stream().filter(e -> !e.getValue().getText().isEmpty()).findFirst();
        if (firstError.isPresent()) {
            fitToContent();
            inputs.get(firstError.get().getKey()).requestFocus();
            return;
        }

        item.setName(draft.getName());
        item.setCategory(draft.getCategory());
        item.setQuantity(draft.getQuantity());
        item.setUnit(draft.getUnit());
        item.setPrice(draft.getPrice());
        item.setPurchaseDate(draft.getPurchaseDate());
        item.setExpiryDate(draft.getExpiryDate());
        onSave.accept(item);
        close();
    }

    /** Shows the first error for a field (later ones would only repeat the problem). */
    private void error(String property, String message) {
        Label label = errors.get(property);
        if (label != null && label.getText().isEmpty()) {
            label.setText(message);
        }
    }

    private BigDecimal number(TextField field, String property, boolean required) {
        String text = field.getText() == null ? "" : field.getText().trim().replace(",", "");
        if (text.isEmpty()) {
            return null; // @NotNull reports it if the field is required
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            error(property, required ? "Enter a number, e.g. 2 or 0.5" : "Enter a number, or leave it empty");
            return null;
        }
    }

    /** Dates shown as 25/12/2026; typing 25/12/2026 or 5/1/2026 both work. */
    private static StringConverter<LocalDate> dates() {
        return new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : SHOW.format(date);
            }

            @Override
            public LocalDate fromString(String text) {
                try {
                    return text == null || text.isBlank() ? null : LocalDate.parse(text.trim(), READ);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        };
    }
}

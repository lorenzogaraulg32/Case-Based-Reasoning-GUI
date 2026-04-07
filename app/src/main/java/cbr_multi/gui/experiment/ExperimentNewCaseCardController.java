package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.managers.ConfigManager;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.default_type.MetadataString;
import cbrlib.plugin_components.type_feature.metadata_feature.MetadataComposit;
import cbrlib.plugin_components.type_feature.metadata_feature.MetadataDouble;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.function.UnaryOperator;

public class ExperimentNewCaseCardController extends ControllerGUI {

    public Label feature_name;
    public VBox value_container;

    public Label warning_label;
    private Object featureValue = null;
    private ConfigManager configManager;

    private boolean isOpzionale = false;


    @Override
    public void init() {
        //do nothing
    }

    @Override
    public void refresh() {
        //do nothing
    }


    public void setFields(String feature, ConfigManager configManager) {
        warning_label.setVisible(false);
        feature_name.setText(feature);
        this.configManager = configManager;
        Metadata metadata = configManager.getPackData().getMetadataByNome(feature);
        isOpzionale = metadata.opzionale();

        Node inputNode = createInputNode(feature, metadata);
        if (inputNode != null) {
            value_container.getChildren().clear();
            value_container.getChildren().add(inputNode);
        } else {
            warning_label.setVisible(true);
            warning_label.setText("Errore critico");
            warning_label.setTooltip(new Tooltip("Il tipo della feature è sconosciuto."));
        }

    }


    /*
     * creazione dinamica degli elementi della view:
     * 1) se è double -> Spinner con minimo e massimo in base al range definito dal metadata
     * 2) se è stringa -> ChoicheBox contenente tutti i valori del range, selezionabile massimo 1
     * 3) se è composito -> TextField con validazione, devono essere tutti valori presenti nel range
     */
    private Node createInputNode(String feature, Metadata metadata) {
        //se è un double il valore viene impostato tramite uno spinner
        if (metadata instanceof MetadataDouble md) {
            return createSpinner(md);
        }
        if (metadata instanceof MetadataString ms) {
            return createChoiceBox(ms);
        }
        if (metadata instanceof MetadataComposit mc) {
            return createTextField(mc);
        }
        return null;
    }

    private TextField createTextField(MetadataComposit mc) {
        TextField field = new TextField();
        field.setPromptText("separatore : - ");
        opzionaleCheck();

        ArrayList<Object> range = mc.getRange();
        if (range == null || range.size() < 2) {
            warning_label.setVisible(true);
            setBadLabel(warning_label);
            warning_label.setText("Range metadato non valido");
            return new TextField();
        }
        ArrayList<String> rangeAsString = new ArrayList<>();
        for (Object o : range) {
            rangeAsString.add(String.valueOf(o));
        }
        field.textProperty().addListener((obs, oldVal, newVal) -> {

            if (newVal == null || newVal.isBlank()) {
                opzionaleCheck();
                featureValue = null;
                return;
            }

            String[] values = newVal.split("-");

            //sanificazione input
            ArrayList<String> cleaned = new ArrayList<>();

            for (String v : values) {
                String trimmed = v.trim();
                if (!trimmed.isEmpty()) {
                    cleaned.add(trimmed);
                }
            }

            if (cleaned.isEmpty()) {
                warning_label.setVisible(true);
                setBadLabel(warning_label);
                warning_label.setText("Formato non valido");
                warning_label.setTooltip(new Tooltip("Formato non valido, Hai usato il separatore '-' ?"));
                featureValue = null;
                return;
            }

            boolean allValid = true;
            for (String v : cleaned) {
                if (!rangeAsString.contains(v)) {
                    allValid = false;
                    break;
                }
            }

            // salvo come stringa originale (compatibile con engine)
            if (allValid) {
                warning_label.setVisible(false);
                featureValue = String.join("-", cleaned);
            } else {
                featureValue = null;
                setBadLabel(warning_label);
                warning_label.setVisible(true);
                warning_label.setText("Valori incompatibili");
                warning_label.setTooltip(new Tooltip("I valori selezionati non rientrano nel range."));
            }
        });

        return field;
    }

    private Spinner<Double> createSpinner(MetadataDouble md) {
        Spinner<Double> spinner = new Spinner<>();
        ArrayList<Object> range = md.getRange();

        if (range == null || range.size() < 2) {
            warning_label.setVisible(true);
            setBadLabel(warning_label);
            warning_label.setText("Range metadato non valido");
            return new Spinner<>();
        }

        double min = (Double) range.get(0);
        double max = (Double) range.get(1);
        double step = Math.max((max - min) / 100, 0.1);

        SpinnerValueFactory.DoubleSpinnerValueFactory valueFactory = new SpinnerValueFactory.DoubleSpinnerValueFactory(min, max, min, step);

        spinner.setValueFactory(valueFactory);
        spinner.setEditable(true);

        TextField editor = spinner.getEditor();

        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();

            if (newText.isEmpty()) {
                return change;
            }

            // solo numeri positivi con decimali opzionali
            if (newText.matches("-?\\d*(\\.\\d*)?")) {
                return change;
            }

            return null;
        };

        editor.setTextFormatter(new TextFormatter<>(filter));

        valueFactory.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Double value) {
                return value == null ? "" : value.toString();
            }

            @Override
            public Double fromString(String text) {
                if (text == null || text.isBlank()) {
                    return min;
                }
                return Double.parseDouble(text);
            }
        });

        featureValue = spinner.getValue();

        spinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                if (newVal < min || newVal > max) {
                    warning_label.setVisible(true);
                    warning_label.setText("Out of range");
                } else {
                    warning_label.setVisible(false);
                    featureValue = newVal;
                }
            }
        });

        editor.setOnAction(e -> {
            try {
                spinner.increment(0);
            } catch (Exception ex) {
                spinner.getValueFactory().setValue((Double) featureValue);
            }
        });

        editor.focusedProperty().addListener((obs, oldVal, focused) -> {
            if (!focused) {
                try {
                    spinner.increment(0);
                } catch (Exception ex) {
                    spinner.getValueFactory().setValue((Double) featureValue);
                }
            }
        });

        return spinner;
    }

    private ChoiceBox<String> createChoiceBox(MetadataString ms) {


        opzionaleCheck();
        ChoiceBox<String> choiceBox = new ChoiceBox<>();
        ArrayList<Object> range = ms.getRange();
        ArrayList<String> rangeAsString = new ArrayList<>(range.size());
        for (Object o : range) {
            choiceBox.getItems().add(String.valueOf(o));
            rangeAsString.add(String.valueOf(o));
        }

        //anche qua validazione aggiuntiva solo per sicurezza aggiuntiva, non dovremmo mai ricadere nell'else interno
        choiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (rangeAsString.contains(newValue)) {
                    featureValue = newValue;
                    warning_label.setVisible(false);
                } else {
                    featureValue = null;
                    setBadLabel(warning_label);
                    warning_label.setVisible(true);
                    warning_label.setText("Valore incompatibile");
                }
            } else {
                featureValue = null;
                opzionaleCheck();
            }
        });

        return choiceBox;
    }


    private void opzionaleCheck() {
        Tooltip tooltip = new Tooltip();
        tooltip.setStyle("-fx-font-size: 16px;");
        warning_label.setVisible(true);
        if (isOpzionale) {
            setGoodLabel(warning_label);
            warning_label.setText("Valori vuoti ammessi");
            tooltip.setText("Essendo opzionale puo' rimanere vuoto");
            warning_label.setTooltip(tooltip);
        } else {
            setBadLabel(warning_label);
            warning_label.setText("Selezionare un valore");
            tooltip.setText("Non opzionale, non puo' rimanere vuoto");
            warning_label.setTooltip(tooltip);
        }
    }

    public Object getFeatureValue() {
        return featureValue;
    }


    public String getFeature_name() {
        return feature_name.getText();
    }

    public boolean isOpzionale() {
        return isOpzionale;
    }
}

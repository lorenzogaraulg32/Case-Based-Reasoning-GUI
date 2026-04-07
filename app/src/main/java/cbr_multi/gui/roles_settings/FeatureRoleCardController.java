package cbr_multi.gui.roles_settings;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.managers.ConfigManager;
import cbr_multi.gui.utility.ControllerBridge;
import cbrlib.metadata.Metadata;
import cbrlib.plugincomponentssystem.annotation.SupportedFeature;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

public class FeatureRoleCardController extends ControllerGUI implements ControllerBridge {


    private static final String ESCLUSA = "Esclusa";
    private static final String DESCRIZIONE = "Descrizione";
    private static final String SOLUZIONE = "Soluzione";
    private final double minValue = 0.1;
    private final double maxValue = 10.0;
    private final double step = 0.1;
    private final Map<String, Class<?>> tipiConsentiti = LoaderPluginable.getComponents(PluginableType.MetadataType.label);
    private final Map<String, Class<?>> distanceConsentiti = LoaderPluginable.getComponents(PluginableType.FeatureDistanceFunction.label);
    public Label feature_name;
    //ruolo
    public ChoiceBox<String> role_box;
    //distanza
    public ChoiceBox<String> dist_box;
    //peso
    public Spinner<Double> weight;
    private ConfigManager configManager;
    //valori della feature
    private Metadata metadata;
    private Integer role;
    private String nome;

    @Override
    public void init() {
        //do nothing
    }

    @Override
    public void refresh() {
        //do nothing
    }


    public void setFields(Integer role, String nome, ConfigManager configManager) {
        this.role = role;
        this.nome = nome;
        this.configManager = configManager;
        this.metadata = configManager.getPackData().getMetadataByNome(nome);
        setGraphics();
    }





    /*---------------------------------/
              INIZIALIZZAZIONE
    /---------------------------------*/

    private void setGraphics() {
        feature_name.setText(this.nome);
        weigthSetUp();
        roleSetUp();
        loadDistanceChoices();
    }


    //gestione dello spinner del peso, con listener e init
    private void weigthSetUp() {

        double initialWeight = metadata.getPeso() != null ? metadata.getPeso() : 1.0;


        SpinnerValueFactory.DoubleSpinnerValueFactory valueFactory =
                new SpinnerValueFactory.DoubleSpinnerValueFactory(
                        minValue, maxValue, initialWeight, step
                );

        weight.setValueFactory(valueFactory);
        weight.setEditable(true);

        TextField editor = weight.getEditor();

        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();

            if (newText.isEmpty()) {
                return change;
            }

            if (newText.matches("\\d*(\\.\\d*)?")) {
                return change;
            }

            return null;
        };

        editor.setTextFormatter(new TextFormatter<>(filter));

        valueFactory.setConverter(new StringConverter<>() {
            @Override
            public String toString(Double value) {
                return value == null ? "" : value.toString();
            }

            @Override
            public Double fromString(String text) {
                if (text == null || text.isBlank()) {
                    return metadata.getPeso() != null ? metadata.getPeso() : 1.0;
                }
                return Double.parseDouble(text);
            }
        });

        weight.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                metadata.setPeso(newVal);
            }
        });

        editor.setOnAction(e -> {
            try {
                weight.increment(0);
            } catch (Exception ignored) {
                weight.getValueFactory().setValue(
                        metadata.getPeso() != null ? metadata.getPeso() : 1.0
                );
            }
        });

        editor.focusedProperty().addListener((obs, oldVal, isNowFocused) -> {
            if (!isNowFocused) {
                try {
                    weight.increment(0);
                } catch (Exception ignored) {
                    weight.getValueFactory().setValue(
                            metadata.getPeso() != null ? metadata.getPeso() : 1.0
                    );
                }
            }
        });
    }

    //gestione del choichebox del ruolo, con listener e init
    private void roleSetUp() {
        role_box.getItems().clear();
        role_box.getItems().addAll(ESCLUSA, DESCRIZIONE, SOLUZIONE);
        role_box.getSelectionModel().select(mapRoleToString(this.role));

        role_box.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean isDescrizione = DESCRIZIONE.equals(newVal);
            //se non è una feature descrittiva non ha senso poter modificare i campi
            dist_box.setDisable(!isDescrizione);
            weight.setDisable(!isDescrizione);

            switch (newVal) {
                case "Esclusa" -> this.role = 0;
                case "Descrizione" -> this.role = 1;
                case "Soluzione" -> this.role = 2;
                default -> this.role = 0;
            }
            configManager.getPackData().setUsageFeature(this.nome, this.role);
            refreshFeaturesViewFromCard(getNav());
            updateExperimentNewCaseTable(getNav());
        });
    }

    private String mapRoleToString(Integer role) {
        if (role == null) return ESCLUSA;

        return switch (role) {
            case 0 -> ESCLUSA;
            case 1 -> DESCRIZIONE;
            case 2 -> SOLUZIONE;
            default -> ESCLUSA;
        };
    }

    //gestione della funzione di distanza, con listener e init
    private void loadDistanceChoices() {
        dist_box.getItems().clear();

        List<String> allowed = distanceConsentiti.keySet().stream().filter(df -> isDistanceCompatible(metadata.getTipo(), df)).toList();

        dist_box.getItems().setAll(allowed);
        dist_box.getItems().add(0, "default"); // default sempre disponibile

        // se la distanza corrente non è più valida -> default
        String current = metadata.getDistanceFncToString();
        if (current == null || !dist_box.getItems().contains(current)) {
            dist_box.getSelectionModel().select("default");
            metadata.setDistanceFnc("default");
        } else {
            dist_box.getSelectionModel().select(current);
        }

        dist_box.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                metadata.setDistanceFnc(newVal);
            }
        });
    }

    /**
     * Validazione compatibilità tipo - funzione di distanza
     *
     * @param tipo     tipo del metadato
     * @param distFunc funzione di distanza
     * @return {@code true} se compatibili, {@code false} altrimenti
     */
    public boolean isDistanceCompatible(String tipo, String distFunc) {
        if (tipo == null || distFunc == null) return false;
        //se default è per forza compatibile
        if ("default".equalsIgnoreCase(distFunc)) return true;

        //recupero la classe che rappresenta tipo e funzione di distanza correnti
        Class<?> distanceClass = distanceConsentiti.get(distFunc);
        if (distanceClass == null) return false;

        SupportedFeature supportedTypes = distanceClass.getAnnotation(SupportedFeature.class);
        if (supportedTypes == null) return false;

        //recupero le annotazioni della classe
        for (String supported : supportedTypes.value()) {
            if (tipo.equalsIgnoreCase(supported)) {
                return true;
            }
        }
        return false;
    }


}

package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.appState.ConfigManager;
import cbr_multi.gui.cambio_scene.Navigator;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.logging.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.SupportedFeature;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus.*;


public class MetadataSettingsCardController extends ControllerGUI {


    private Map<String, Class<?>> tipiConsentiti = LoaderPluginable.getComponents(PluginableType.MetadataType.label);
    private Map<String, Class<?>> distanceConsentiti = LoaderPluginable.getComponents(PluginableType.FeatureDistanceFunction.label);

    @Override
    public void init() {

    }

    //enum per lo stato di un metadata proprietà
    public enum metadataStatus {
        MISSING, AUTO_GENERATED, ERROR, WARNING
    }


    //reference al config managfer
    private ConfigManager configManager;

    //dati necessari
    private MetadataProprieta metadataProprieta;
    private Node card;
    private ArrayList<metadataStatus> status;
    private String oldRange = null;
    private Navigator navigator;

    //campi grafici
    public Label nome_label;
    public Button autoIcon;
    public Button missingCsvIcon;
    public ChoiceBox<String> tipo_box;
    public CheckBox opzionale_box;
    public HBox range_hBox;
    public Label range_label;
    public Button edit_range_btn;
    public CheckBox strong_range_box;
    public ChoiceBox<String> dist_func_box;
    public Label stato_label;


    /*---------------------------------/
             INIZIALIZZAZIONE
   /---------------------------------*/

    /**
     * Impostazione iniziale della card
     *
     * @param metadataProprieta metadato da visualizzare
     * @param card              nodo grafico della card
     * @param status            stato iniziale del metadato (vedi enum {@link metadataStatus})
     */
    public void setFields(MetadataProprieta metadataProprieta, Node card, ArrayList<metadataStatus> status, ConfigManager configManager) {
        this.card = card;
        this.status = status;
        this.metadataProprieta = metadataProprieta;
        this.configManager = configManager;
        this.nome_label.setText(metadataProprieta.nome);
        this.tipo_box.getItems().setAll(tipiConsentiti.keySet());
        tipo_box.getSelectionModel().select(metadataProprieta.tipo);
        initStrongRange();
        initOpzionale();
        initRange();
        refreshDistanceChoicesForType(metadataProprieta.tipo);
        listenersSetUp();
        statusVisualizer();
    }

    private void initStrongRange() {
        if (metadataProprieta.strongRange) {
            this.strong_range_box.setSelected(true);
        } else {
            this.strong_range_box.setSelected(false);
        }
    }

    private void initOpzionale() {
        if (metadataProprieta.opzionale) {
            this.opzionale_box.setSelected(true);
        } else {
            this.opzionale_box.setSelected(false);
        }
    }

    private void initRange() {
        FontIcon pencil = new FontIcon("fas-pencil-alt");
        pencil.setIconSize(14);
        edit_range_btn.setGraphic(pencil);
        if (metadataProprieta.range == null || metadataProprieta.range.isBlank()) {
            this.range_label.setText("unset");
            range_label.setTooltip(null);
        } else {
            this.range_label.setText(metadataProprieta.range);
            range_label.setTooltip(new Tooltip(metadataProprieta.range));
        }
    }




    /*---------------------------------/
              EDITING RANGE
   /---------------------------------*/

    public void editRange() {
        String oldValue = metadataProprieta.range == null ? "" : metadataProprieta.range;
        Dialog<String> dialog = rangeDialogInit();

        ButtonType saveBtn = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancBtn = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(saveBtn, cancBtn);

        TextArea oldValueArea = rangeOldValueArea(oldValue);

        Label errorLabel = rangeErrLabel();

        TextField newField = new TextField(oldValue);
        newField.setPromptText("Valori separati da ';' (es: a;b;c)");

        VBox layout = rangeLayoutBuilder(oldValueArea, newField, errorLabel);
        dialog.getDialogPane().setContent(layout);

        Node saveNode = dialog.getDialogPane().lookupButton(saveBtn);

        rangeValidation(newField, errorLabel, saveNode);

        dialog.setResultConverter(button -> {
            if (button.equals(saveBtn)) {
                return newField.getText().trim();
            }
            return null;
        });

        //aggiorno variabili al click
        dialog.showAndWait().ifPresent(newValue -> {
            rangeApplyMod(newValue.toString());
            updateMetadataView(true);
        });
    }

    private void rangeApplyMod(String newValue) {
        metadataProprieta.range = newValue;
        range_label.setText(newValue);
        range_label.setTooltip(new Tooltip(newValue));
        oldRange = null;
        statusVisualizer();
    }

    private Dialog<String> rangeDialogInit() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Modifica range");
        dialog.setHeaderText("Aggiorna il range del metadato");
        return dialog;
    }

    private TextArea rangeOldValueArea(String oldValue) {
        TextArea oldValueArea;
        if (metadataProprieta.range == null || metadataProprieta.range.isBlank()) {
            if (oldRange == null) {
                oldValueArea = new TextArea("unset");
            } else {
                oldValueArea = new TextArea(oldRange);
            }
        } else {
            oldValueArea = new TextArea(oldValue);
        }
        oldValueArea.setEditable(false);
        oldValueArea.setWrapText(true);
        oldValueArea.setPrefRowCount(3);
        return oldValueArea;
    }

    private Label rangeErrLabel() {
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        return errorLabel;
    }

    private void rangeValidation(TextField newField, Label errorLabel, Node saveNode) {
        //validazione live (non chiude il dialog)
        Runnable validate = () -> {
            String err = isRangeCompatible(metadataProprieta.tipo, newField.getText());
            if (err == null || err.isEmpty()) {
                saveNode.setDisable(false);
                errorLabel.setVisible(false);
                errorLabel.setText("");
            } else {
                saveNode.setDisable(true);
                errorLabel.setVisible(true);
                errorLabel.setText(err);
            }
        };

        validate.run();
        newField.textProperty().addListener((obs, oldV, newV) -> validate.run());

    }

    private VBox rangeLayoutBuilder(TextArea oldValueArea, TextField newField, Label errorLabel) {
        Label oldLabel = new Label("Valore precedente:");
        Label newLabel = new Label("Nuovo valore:");

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(10));
        layout.getChildren().addAll(
                oldLabel,
                oldValueArea,
                newLabel,
                newField,
                errorLabel
        );
        return layout;
    }

    private void updateMetadataView(boolean isModified) {
        Navigator.CachedView cachedView = getNav().getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            metadataSettingsController.setModified(isModified);
            metadataSettingsController.init();
        }
    }



    /*---------------------------------/
                LISTENERS
   /---------------------------------*/

    /**
     * Gestisce i listenere dei vari choiceBox e selectionBox
     */
    private void listenersSetUp() {
        //il tipo selezionabile d
        tipo_box.valueProperty().addListener((obs, oldValue, newValue) -> {
            onTypeChanged(newValue);
            statusVisualizer();
            updateMetadataView(true);
        });
        dist_func_box.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) return;
            metadataProprieta.funzionedistanza = newValue.toString();
            statusVisualizer();
            updateMetadataView(true);
        });
        opzionale_box.selectedProperty().addListener((obs, oldValue, newValue) -> {
            metadataProprieta.opzionale = newValue;
            statusVisualizer();
            updateMetadataView(true);
        });

        strong_range_box.selectedProperty().addListener((obs, oldValue, newValue) -> {
            metadataProprieta.strongRange = newValue;
            statusVisualizer();
            updateMetadataView(true);
        });
    }

    /**
     * Modifica i parametri range e funzione di distanza al cambio del tipo
     *
     * @param newValue Nuovo tipo selezionato
     */
    private void onTypeChanged(String newValue) {
        if (newValue == null) return;
        metadataProprieta.tipo = newValue.toString();
        refreshDistanceChoicesForType(metadataProprieta.tipo);
        statusVisualizer();
    }





   /*---------------------------------/
            VALIDAZIONE METADATI
    /---------------------------------*/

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
        Class<?> tipoClass = tipiConsentiti.get(tipo);
        Class<?> distanceClass = distanceConsentiti.get(distFunc);
        if (tipoClass == null || distanceClass == null) return false;

        //recupero le annotazioni della classe
        CommonName tipoAnnotation = tipoClass.getAnnotation(CommonName.class);
        SupportedFeature supportedTypes = distanceClass.getAnnotation(SupportedFeature.class);

        if (tipoAnnotation == null || supportedTypes == null) return false;

        //controllo se nei tipi supportati dalla funzione c'è il tipo selezionato
        String metaName = tipoAnnotation.name();
        for (String s : supportedTypes.value()) {
            if (metaName.equalsIgnoreCase(s)) return true;
        }
        return false;
    }

    /**
     * Validazione del range di un metadato
     *
     * @param tipo  tipo del metadato
     * @param range range del metadato
     * @return {@code null} se compatibili, messaggio di errore altirmenti
     */
    public String isRangeCompatible(String tipo, String range) {
        // dovrebbe essere impossibile questo caso, messo solo per sicurezza
        if (tipo == null) return "Tipo non selezionato";

        if (range == null || range.isBlank() || range.equals("unset")) return "Range non impostato";

        // recupero i valori del range
        String[] raw = range.split(";");
        List<String> parts = new ArrayList<>();
        for (String p : raw) {
            String t = p.trim();
            if (t.isEmpty()) return "Range non valido: valori vuoti (es. 'a;;b' o ';a').";
            parts.add(t);
        }

        String t = tipo.trim().toLowerCase();

        switch (t) {
            case "numero" -> {
                //atteso min;max
                if (parts.size() < 2) return "Formato richiesto : min;max, i valori devono essere numeri";
                Double min = parseDouble(parts.get(0));
                Double max = parseDouble(parts.get(1));
                if (min == null || max == null) return "Formato richiesto : min;max, con due numeri (es. '0;100')";
                if (min > max) return "Formato richiesto : min;max, il minimo non può superare il massimo";
                return null;
            }
            case "stringa", "composito" -> {
                //atteso val1;val2;val3;...
                if (parts.size() < 2) return "Formato richiesto : val1;val2;val3, sono necessari almeno due valori";
                if (new HashSet<>(parts).size() != parts.size())
                    return "Formato richiesto : val1;val2;val3, senza duplicati";
                for (String p : parts) {
                    if (p.isBlank()) return "Formato richiesto : val1;val2;val3, non sono ammessi campi vuoti";
                }
                return null;
            }
            default -> {
                return null;
            }
        }
    }

    /**
     * Si occupa di aggiornare il choice box della funzione di distanza in base al tipo selezionato
     * NOTA: Il contrario non accade mai!
     */
    private void refreshDistanceChoicesForType(String tipo) {
        //filtro la mappa tramite il metodo che verifica la compatibilità
        List<String> allowed = distanceConsentiti.keySet().stream().filter(df -> isDistanceCompatible(tipo, df)).toList();

        dist_func_box.getItems().setAll(allowed);
        dist_func_box.getItems().add(0, "default"); // default sempre disponibile

        // se la distanza corrente non è più valida -> default
        String current = metadataProprieta.funzionedistanza;
        if (current == null || !dist_func_box.getItems().contains(current)) {
            dist_func_box.getSelectionModel().select("default");
            metadataProprieta.funzionedistanza = "default";
        } else {
            dist_func_box.getSelectionModel().select(current);
        }
    }




    /*---------------------------------/
           DISPLAY STATO ED ERRORI
    /---------------------------------*/

    //orchestratore di visualizzazione stato
    public void statusVisualizer() {
        resetStatus();
        addIcons();
        validateMetadata();
        parserLoggerToStatusLabel();
        colorCards();
    }

    //resetta lo stato del metadato
    private void resetStatus() {
        resetIcons();
        if (!card.getStyleClass().contains("meta")) card.getStyleClass().add("meta");
        card.getStyleClass().removeAll("ok", "error", "war");
    }

    //aggiunge icone missing/autogenerated
    private void addIcons() {
        if (status.contains(MISSING)) showMissingCsvIcon();
        if (status.contains(AUTO_GENERATED)) showAutoIcon();
    }

    //colorazione della card in base allo stato
    private void colorCards() {
        if (status.contains(ERROR)) {
            card.getStyleClass().add("error");
        } else if (status.contains(WARNING)) {
            card.getStyleClass().add("war");
        } else {
            card.getStyleClass().add("ok");
        }
    }

    //parser del logger per recuperare il msg di errore
    private void parserLoggerToStatusLabel() {
        //c'è un warning relativo al metadata
        status.remove(WARNING);
        status.remove(ERROR);

        ArrayList<String> errori = Logger.getErrLogs();
        ArrayList<String> warning = Logger.getWarningLogs();

        if (!errori.isEmpty()) {
            String err = errori.get(0);
            for (String classe : configManager.errorsClassNames) {
                //c'è un errore relativo al metadato nel logger, ritorno
                if (err.contains(classe)) {
                    if (err.contains("ERRORE PARSING")) {
                        stato_label.setText("Tipo incompatibile");
                        stato_label.setTooltip(new Tooltip("Il tipo non e' compatibile con il range"));
                    } else if (err.contains("value not in range")) {
                        stato_label.setText("Range Incompatibile");
                        stato_label.setTooltip(new Tooltip("Il range e' incompatibile con i valori del CSV"));
                    } else {
                        stato_label.setText("Errore Sconosciuto");
                        stato_label.setTooltip(new Tooltip(err));
                    }
                    if (!status.contains(ERROR)) status.add(ERROR);
                }
            }
        } else if (!Logger.getWarningLogs().isEmpty()) {
            String warn = warning.get(0);
            for (String classe : configManager.errorsClassNames) {
                //c'è un warning relativo al metadato nel logger, ritorno
                if (warn.contains(classe)) {
                    if (warn.contains("range non è settato")) {
                        stato_label.setText("Range vuoto, verra' adattato");
                        stato_label.setTooltip(new Tooltip("Il range vuoto viene adattato automaticamente"));
                    } else if (warn.contains("value not in range")) {
                        stato_label.setText("Il range verra' adattato");
                        stato_label.setTooltip(new Tooltip("Il range non comprende tutti i valori del CVS, verra' adattato"));
                    }
                    if (!status.contains(WARNING)) status.add(WARNING);
                }
            }
        } else {
            stato_label.setText("Valido");
            stato_label.setTooltip(new Tooltip("Valido"));
        }
    }

    //validazione del metadato per riempire il logger
    private void validateMetadata() {
        //se non è nel csv non ha bisogno di validazione
        if (status.contains(MISSING)) {
            return;
        }
        Logger.clearWarnLogs();
        Logger.clearErrLogs();
        try {
            // costruzione metadata runtime
            Metadata runtimeMetadata = Metadata.newMetadataFromConfiguration(metadataProprieta);

            // lettura csv
            CaseLoaderCSV loader = new CaseLoaderCSV(configManager.getFileCSV());
            ArrayList<ArrayList<String>> rows = loader.readHeaderANDFirstLineData();

            ArrayList<String> header = rows.get(0);
            int columnIndex = header.indexOf(metadataProprieta.nome);

            if (columnIndex == -1) {
                return;
            }

            for (int i = 1; i < rows.size(); i++) {
                ArrayList<String> row = rows.get(i);
                if (columnIndex >= row.size()) {
                    continue;
                }

                String value = row.get(columnIndex);
                runtimeMetadata.newCBRfeature(value);
            }

        } catch (Exception e) {
            e.getMessage();
        }
    }


    /*---------------------------------/
             GESTIONE ICONE
    /---------------------------------*/
    private void resetIcons() {
        autoIcon.setVisible(false);
        autoIcon.setManaged(false);
        autoIcon.setGraphic(null);
        autoIcon.setTooltip(null);

        missingCsvIcon.setVisible(false);
        missingCsvIcon.setManaged(false);
        missingCsvIcon.setGraphic(null);
        missingCsvIcon.setTooltip(null);
    }

    private void showAutoIcon() {
        autoIcon.setVisible(true);
        autoIcon.setManaged(true);
        FontIcon ico = new FontIcon("fas-plus-circle");
        ico.setIconSize(14);
        autoIcon.setGraphic(ico);
        autoIcon.setTooltip(new Tooltip("Aggiunto automaticamente dal CSV (mancava nel config)."));
    }

    private void showMissingCsvIcon() {
        missingCsvIcon.setVisible(true);
        missingCsvIcon.setManaged(true);
        FontIcon ico = new FontIcon("fas-exclamation-triangle");
        ico.setIconSize(14);
        missingCsvIcon.setGraphic(ico);
        missingCsvIcon.setTooltip(new Tooltip("Non presente nel CSV: verra' ignorato."));
    }




    /*---------------------------------/
                 UTILITY
    /---------------------------------*/

    private void saveOldRange() {
        if (!(metadataProprieta.range == null || metadataProprieta.range.isBlank())) {
            oldRange = metadataProprieta.range;
        }
    }

    private Double parseDouble(String s) {
        try {
            return Double.parseDouble(s.replace(",", "."));
        } catch (Exception e) {
            return null;
        }
    }


    /*---------------------------------/
             Getter e setter
    /---------------------------------*/
    public MetadataProprieta getMetadataProprieta() {
        return metadataProprieta;
    }

    public ArrayList<metadataStatus> getStatus() {
        return status;
    }

    public void setStatus(ArrayList<metadataStatus> status) {
        this.status = status;
    }
}

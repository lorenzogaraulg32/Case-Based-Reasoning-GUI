package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.managers.ConfigManager;
import cbr_multi.gui.managers.MainManager;
import cbrlib.logging_exception.logger.Logger;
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

import java.util.*;

import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus.*;
import static cbrlib.logging_exception.logger.ErrorMsg.ERRORE_OUT_OF_RANGE;


public class MetadataSettingsCardController extends ControllerGUI {


    //enum per lo stato di un metadata proprietà
    public enum metadataStatus {
        MISSING, AUTO_GENERATED, ERROR, WARNING, DUPLICATE
    }
    

    private final Map<String, Class<?>> tipiConsentiti = LoaderPluginable.getComponents(PluginableType.MetadataType.label);
    private final Map<String, Class<?>> distanceConsentiti = LoaderPluginable.getComponents(PluginableType.FeatureDistanceFunction.label);
    //campi grafici
    public Label nome_label;
    public ChoiceBox<String> tipo_box;
    public CheckBox opzionale_box;
    public HBox range_hBox;
    public Label range_label;
    public Button edit_range_btn;
    public CheckBox strong_range_box;
    public ChoiceBox<String> dist_func_box;
    public Label stato_label;
    public Button autoIcon;
    public Button missingCsvIcon;
    public Button dupeIcon;
    //dati necessari
    private MetadataProprieta metadataProprieta;
    private Node card;
    private EnumSet<metadataStatus> status;
    private String oldRange = null;

    @Override
    public void init() {
        //do nothing
    }

    public void refresh() {
        resetStatus();
        addIcons();
        getMainManager().getConfigManager().validateMetadata(this.metadataProprieta, getMainManager().getFileManager());
        parserLoggerToStatusLabel();
        colorCards();
    }

    /**
     * Impostazione iniziale della card
     *
     * @param metadataProprieta metadato da visualizzare
     * @param card              nodo grafico della card
     * @param status            stato iniziale del metadato (vedi enum {@link metadataStatus})
     */
    public void setFields(MetadataProprieta metadataProprieta, Node card, EnumSet<metadataStatus> status, MainManager mainManager) {
        this.card = card;
        this.status = status;
        this.metadataProprieta = metadataProprieta;
        this.nome_label.setText(metadataProprieta.nome);
        this.tipo_box.getItems().setAll(tipiConsentiti.keySet());
        this.setMainManager(mainManager);
        tipo_box.getSelectionModel().select(metadataProprieta.tipo);
        initStrongRange();
        initOpzionale();
        initRange();
        refreshDistanceChoicesForType(metadataProprieta.tipo);
        listenersSetUp();
        refresh();
    }


    /*---------------------------------/
             INIZIALIZZAZIONE
   /---------------------------------*/

    private void initStrongRange() {
        this.strong_range_box.setSelected(metadataProprieta.strongRange);
    }

    private void initOpzionale() {
        this.opzionale_box.setSelected(metadataProprieta.opzionale);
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
            rangeApplyMod(newValue);
            updateMetadataView(true);
        });
    }




    /*---------------------------------/
              EDITING RANGE
   /---------------------------------*/

    private void rangeApplyMod(String newValue) {
        if (newValue.equals("unset")) metadataProprieta.range = null;
        else metadataProprieta.range = newValue;
        range_label.setText(newValue);
        range_label.setTooltip(new Tooltip(newValue));
        oldRange = null;
        refresh();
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
            saveOldRange();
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
            metadataSettingsController.refresh();
        }
    }

    /**
     * Gestisce i listenere dei vari choiceBox e selectionBox
     */
    private void listenersSetUp() {
        //il tipo selezionabile d
        tipo_box.valueProperty().addListener((obs, oldValue, newValue) -> {
            onTypeChanged(newValue);
            refresh();
            updateMetadataView(true);
        });
        dist_func_box.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) return;
            metadataProprieta.funzionedistanza = newValue;
            refresh();
            updateMetadataView(true);
        });
        opzionale_box.selectedProperty().addListener((obs, oldValue, newValue) -> {
            metadataProprieta.opzionale = newValue;
            refresh();
            updateMetadataView(true);
        });

        strong_range_box.selectedProperty().addListener((obs, oldValue, newValue) -> {
            metadataProprieta.strongRange = newValue;
            refresh();
            updateMetadataView(true);
        });
    }



    /*---------------------------------/
                LISTENERS
   /---------------------------------*/

    /**
     * Modifica i parametri range e funzione di distanza al cambio del tipo
     *
     * @param newValue Nuovo tipo selezionato
     */
    private void onTypeChanged(String newValue) {
        if (newValue == null) return;
        metadataProprieta.tipo = newValue;
        refreshDistanceChoicesForType(metadataProprieta.tipo);
        refresh();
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





   /*---------------------------------/
            VALIDAZIONE METADATI
    /---------------------------------*/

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

        if (range == null || range.isBlank()) return "Range non impostato, usare 'unset' per lasciarlo vuoto";

        if (range.equals("unset")) return null;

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

    //resetta lo stato del metadato
    private void resetStatus() {
        resetIcons();
        if (!card.getStyleClass().contains("meta")) card.getStyleClass().add("meta");
        card.getStyleClass().removeAll("ok", "error", "war");
    }




    /*---------------------------------/
           DISPLAY STATO ED ERRORI
    /---------------------------------*/

    //parser del logger per recuperare il msg di errore
    //Da toccare solo se per qualche strana ragione viene modificato il logger, si rompe tutto
    private void parserLoggerToStatusLabel() {
        ConfigManager configManager = getMainManager().getConfigManager();

        status.remove(WARNING);
        status.remove(ERROR);


        if (status.contains(DUPLICATE)) {
            stato_label.setText("Duplicato, verra' ignorato");
            stato_label.setTooltip(new Tooltip("Duplicato, verra' ignorato"));
            return;
        } else if (status.contains(MISSING)) {
            stato_label.setText("Mancante nel CSV, verra' ignorato");
            stato_label.setTooltip(new Tooltip("Mancante, verra' ignorato"));
            return;
        }

        ArrayList<String> errori = Logger.getErrLogs();
        String err = "";
        if (!errori.isEmpty()) {
            err = errori.get(0);
        }

        String warn = "";
        ArrayList<String> warning = Logger.getWarningLogs();
        if (!warning.isEmpty()) {
            warn = warning.get(0);
        }

        //errori (bloccanti)
        for (String classe : configManager.errorsClassNames) {
            if (err.contains(classe)) {
                //*errore 1: parsing, il tipo ed il range selezionati non sono compatibili
                if (err.contains("ERRORE PARSING")) {
                    stato_label.setText("Tipo incompatibile");
                    stato_label.setTooltip(new Tooltip("Il tipo non e' compatibile con il range"));
                }
                //*errore 2: value not in range, nel csv è presente un valore che non è rappresentato nel range del metadato
                else if (err.contains(ERRORE_OUT_OF_RANGE)) {
                    Set<String> missing = configManager.getMissingRangeValues(metadataProprieta.nome);
                    stato_label.setText("Range incompatibile");
                    if (!missing.isEmpty()) {
                        stato_label.setTooltip(new Tooltip("Valori mancanti nel range: " + String.join(", ", missing)));
                    } else {
                        stato_label.setTooltip(new Tooltip("Il range non comprende tutti i valori del CSV!"));
                    }
                }
                /*
                 *  errore 3: valore nullo anche se richiesto
                 *
                 *   per i tipi compositi c'è un trattamento diverso, si rientra qui in due casi :
                 *          1) se il valore è davvero nullo, e opzionale è false -> caso base ramo else
                 *          2) se ci sono dei valori fuori range, a causa della logica interna della classe vengono creati con null e viene lanciato un errore bloccante -> caso if
                 *  Per questo motivo risulterà comunque un errore da risolvere, però, seocondo me, toglie un po di senso a strongRange nel caso in cui Opzionale è falso.
                 *  Viene trattato come un errore comunque e viene richiesto di mettere tutti i valori nel range, come errore 2
                 *
                 */
                else if (err.contains("valore nullo anche se richiesto")) {
                    if (classe.equals("MetadataComposit") || metadataProprieta.opzionale) {
                        Set<String> missing = configManager.getMissingRangeValues(metadataProprieta.nome);
                        stato_label.setText("Range incompatibile");
                        if (!missing.isEmpty()) {
                            stato_label.setTooltip(new Tooltip("Valori mancanti nel range: " + String.join(", ", missing) + ". Il tipo 'Composito' richiede un range completo"));
                        } else {
                            stato_label.setTooltip(new Tooltip("Il range non comprende tutti i valori del CSV! Il tipo 'Composito' richiede un range completo"));
                        }
                    } else {
                        stato_label.setText("Non opzionale");
                        stato_label.setTooltip(new Tooltip("Il metadato non è opzionale e richiede un range valorizzato"));
                    }
                }
                //*errore 4 - se il tipo è composito allora range null non è accettabile -> fonte classe MetadataComposit
                //In caso la parte "Da commentare" venga modificata questo errore può essere rimosso, ma lasciarlo non dovrebbe creare problemi
                else if (err.contains("il range deve essere settato")) {
                    stato_label.setText("Range Obbligatorio");
                    stato_label.setTooltip(new Tooltip("Per i tipi Compositi il range e' obbligatorio"));
                }

                //fallback per errori non gestiti -> non dovremmo mai finire qua
                else {
                    stato_label.setText("Errore Sconosciuto");
                    stato_label.setTooltip(new Tooltip(err));
                    System.out.println("LOG NON MAPPATO: " + err);
                }
                if (!status.contains(ERROR)) status.add(ERROR);
                return;
            }
        }

        //warnings (non bloccanti)
        for (String classe : configManager.errorsClassNames) {
            if (warn.contains(classe)) {
                if (warn.contains("range non è settato")) {
                    stato_label.setText("Range vuoto, verra' adattato");
                    stato_label.setTooltip(new Tooltip("Il range vuoto viene adattato automaticamente"));
                } else if (warn.contains("value not in range")) {
                    stato_label.setText("Il range verra' adattato");
                    stato_label.setTooltip(new Tooltip("Il range non comprende tutti i valori del CSV, verra' adattato"));
                } else {
                    stato_label.setText("Warning");
                    stato_label.setTooltip(new Tooltip(warn));
                }
                if (!status.contains(WARNING)) status.add(WARNING);
                return;
            }
        }

        stato_label.setText("Valido");
        stato_label.setTooltip(new Tooltip("Valido"));

    }

    //colorazione della card in base allo stato
    private void colorCards() {
        if (status.contains(ERROR) || status.contains(DUPLICATE)) {
            card.getStyleClass().add("error");
        } else if (status.contains(WARNING) || status.contains(MISSING)) {
            card.getStyleClass().add("war");
        } else {
            card.getStyleClass().add("ok");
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

        dupeIcon.setVisible(false);
        dupeIcon.setManaged(false);
        dupeIcon.setGraphic(null);
        dupeIcon.setTooltip(null);
    }

    //aggiunge icone missing/autogenerated/duplicato
    private void addIcons() {
        if (status.contains(MISSING)) showMissingCsvIcon();
        if (status.contains(AUTO_GENERATED)) showAutoIcon();
        if (status.contains(DUPLICATE)) showDupIcon();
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

    private void showDupIcon() {
        dupeIcon.setVisible(true);
        dupeIcon.setManaged(true);
        FontIcon ico = new FontIcon("fas-clone");
        ico.setIconSize(14);
        dupeIcon.setGraphic(ico);
        dupeIcon.setTooltip(new Tooltip("Duplicato: verra' ignorato."));
    }

    private void saveOldRange() {
        if (!(metadataProprieta.range == null || metadataProprieta.range.isBlank())) {
            oldRange = metadataProprieta.range;
        }
    }



    /*---------------------------------/
                 UTILITY
    /---------------------------------*/

    private Double parseDouble(String s) {
        try {
            return Double.parseDouble(s.replace(",", "."));
        } catch (Exception e) {
            return null;
        }
    }

    private boolean valueInRange(MetadataProprieta metadata, String value) {
        if (metadata.range == null) return true;

        List<String> allowed = Arrays.asList(metadata.range.split(";"));
        return allowed.contains(value);
    }

    /*---------------------------------/
             Getter e setter
    /---------------------------------*/
    public MetadataProprieta getMetadataProprieta() {
        return metadataProprieta;
    }

    public EnumSet<metadataStatus> getStatus() {
        return status;
    }

    public void setStatus(EnumSet<metadataStatus> status) {
        this.status = status;
    }


}

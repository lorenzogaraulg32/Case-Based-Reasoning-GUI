package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbrlib.packagedata.strategy.inference.InferenceBase;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;

import static cbrlib.packagedata.strategy.retrival.RetrivalStrategy.getAllSupportedTypes;
import static cbrlib.packagedata.strategy.retrival.RetrivalStrategy.newRetrivalStrategy;


//! PackData contiene il ruolo della feature
//! Metadata contiene le proprietà della feature

public class ExperimentController extends ControllerGUI {


    public Label warn_label;

    //gestione nuovo caso
    public VBox new_case_section;
    public HBox new_case_table;
    public ScrollPane new_case_scroll;

    //gestione retrival strategy
    public VBox retrival_section;
    public ChoiceBox<String> retrival_strategy_choiche_box;
    public VBox retrival_param_container;
    public Button retrival_conf_btn;
    public Label warn_label_retrival_strategy;

    //gestione inferenza
    public VBox inference_section;
    public ChoiceBox<String> inference_choiche_box;
    public RadioButton radio_classificazione;
    public RadioButton radio_regressione;
    public Label warn_label_inference_strategy;
    public VBox inference_param_container;
    public Button inference_conf_btn;
    public Button experiment_btn;


    private HashMap<String, String> getNewCaseFromTable() {
        HashMap<String, String> newCaseValues = new HashMap<String, String>();
        for (Node card : new_case_table.getChildren()) {
            ExperimentNewCaseCardController cardController = (ExperimentNewCaseCardController) card.getProperties().get("controller");
            newCaseValues.put(cardController.getFeature_name(), cardController.getFeatureValue().toString());
        }
        return newCaseValues;
    }

    @Override
    public void init() {
        scrollBehaviour();
        retrivalStrategySectionInit();
        inferenceSectionInit();
        refresh();
    }




    /*---------------------------------/
        GESTIONE TABELLA "NUOVO CASO"
    /---------------------------------*/

    @Override
    public void refresh() {
        if (getMainManager().getConfigManager().getPackData() == null) {
            warn_label.setText("Non e' stato generato alcun datapack");
            warn_label.setStyle("-fx-font-size: 20px;");
            new_case_section.setDisable(true);
            retrival_section.setDisable(true);
            inference_section.setDisable(true);
            experiment_btn.setDisable(true);
        } else {
            warn_label.setVisible(false);
            new_case_section.setDisable(false);
            retrival_section.setDisable(false);
            inference_section.setDisable(false);
            experiment_btn.setDisable(false);
        }
    }

    public void loadNewCaseTable() {
        //mappa con nume feature - rulo
        Hashtable<String, Integer> featureRoles = getMainManager().getConfigManager().getPackData().getAllFeaturesUsage();
        int count = 0;
        for (String feature : featureRoles.keySet()) {
            if (featureRoles.get(feature) == 1) {
                try {
                    new_case_table.getChildren().add(createNewCaseCard(feature, count));
                    addSeparatorToNewCaseTable();
                    count++;
                } catch (Exception e) {
                    System.out.println("Percorso file della card sbagliato, experiment view");
                    e.printStackTrace();
                }
            }
        }
    }

    private VBox createNewCaseCard(String feature, int count) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/experiment/experiment-new-case-card.fxml"));
        VBox card = fxmlLoader.load();
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        ExperimentNewCaseCardController cardController = fxmlLoader.getController();
        if (count % 2 == 0) {
            card.getStyleClass().add("card-even");
        } else {
            card.getStyleClass().add("card-odd");
        }
        cardController.setFields(feature, getMainManager().getConfigManager());
        cardController.setNav(getNav());
        card.getProperties().put("controller", cardController);
        return card;
    }




    /*---------------------------------/
        GESTIONE RETRIVAL STRATEGY
    /---------------------------------*/

    private void addSeparatorToNewCaseTable() {
        Separator separator = new Separator(Orientation.VERTICAL);
        separator.getStyleClass().add("black");
        separator.setMaxHeight(Double.MAX_VALUE);
        new_case_table.getChildren().add(separator);
    }

    /**
     * init del choichebox con i valori all'interno + listener per aggiornare la retrival strategy
     */
    private void retrivalStrategySectionInit() {
        retrival_strategy_choiche_box.getItems().clear();
        retrival_strategy_choiche_box.getItems().addAll(getAllSupportedTypes());
        warn_label_retrival_strategy.setVisible(false);
        warn_label_retrival_strategy.setText("");

        if (retrival_strategy_choiche_box.getItems().isEmpty()) {
            warn_label_retrival_strategy.setVisible(true);
            warn_label_retrival_strategy.setText("Nessuna retrieval strategy disponibile");
            retrival_conf_btn.setDisable(true);
            return;
        }

        retrival_strategy_choiche_box.getSelectionModel().select(0);
        getMainManager().getExperimentManager().setRetrivalStrategy(safeNewRetrivalStrategy(retrival_strategy_choiche_box.getValue()));

        //check in caso di null, ma non dovrebbe mai succedere

        if (getMainManager().getExperimentManager().getRetrivalStrategy() == null) {
            warn_label_retrival_strategy.setVisible(true);
            warn_label_retrival_strategy.setText("Errore selezione retrival strategy");
            return;
        }
        retrivalStrategyParameterSectionRefresh();

        retrival_strategy_choiche_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                getMainManager().getExperimentManager().setRetrivalStrategy(safeNewRetrivalStrategy(newValue));
                // anche in questo caso controllo ridondante per sicurezza, non dovrebbe mai succedere
                if (getMainManager().getExperimentManager().getRetrivalStrategy() == null) {
                    retrival_param_container.getChildren().clear();
                    getMainManager().getExperimentManager().getRetrivalParameterFields().clear();
                    warn_label_retrival_strategy.setVisible(true);
                    warn_label_retrival_strategy.setText("Errore selezione retrival strategy");
                    return;
                }
                retrivalStrategyParameterSectionRefresh();
            }
        });
    }

    /**
     * Crea la nuova retrivbal strategy in base a quella scelta nel choiche box
     * in teoria recuperando i tipi direttamente qua non dovrei mai trovarmi
     */
    private RetrivalStrategy safeNewRetrivalStrategy(String tipo) {
        try {
            return newRetrivalStrategy(tipo);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(("Errore nella creazione della retrieval strategy"));
            return null;
        }
    }

    /**
     * Aggiunge i campi "parametri" in base al tipo di retrival strategy selezionata
     * I parametri sono salvati globalmente nel manager
     */
    private void retrivalStrategyParameterSectionRefresh() {
        //pulizia stato precedente
        retrival_param_container.getChildren().clear();
        getMainManager().getExperimentManager().getRetrivalParameterFields().clear();

        //recupero parametri
        ArrayList<String> parametri = getMainManager().getExperimentManager().getRetrivalStrategy().getParameter();

        if (parametri.isEmpty()) {
            retrival_param_container.getChildren().clear();
            retrival_param_container.getChildren().add(new Label("Non ci sono valori da impostare!"));
            return;
        }


        //creazione container parametri e aggiornamento mappa
        for (String parametro : parametri) {
            HBox hbox = createParameterSetter(parametro, warn_label_retrival_strategy);
            TextField tf = getTextFieldFromHBox(hbox);
            if (tf == null) {
                //non dovremmo mai essere qua
                System.out.println("RETRIVAL | il recupero del textField non è andato a buon fine");
                return;
            }
            getMainManager().getExperimentManager().getRetrivalParameterFields().put(parametro, tf);
            retrival_param_container.getChildren().add(hbox);
        }
    }

    /**
     * Salva i parametri impostati dall'utente se validi, warning text altrimenti
     */
    public void onSaveRetrival() {
        HashMap<String, String> values = new HashMap<>();
        for (Map.Entry<String, TextField> entry : getMainManager().getExperimentManager().getRetrivalParameterFields().entrySet()) {
            values.put(entry.getKey(), entry.getValue().getText());
        }
        try {
            getMainManager().getExperimentManager().getRetrivalStrategy().setParameter(values);
            warn_label_retrival_strategy.setVisible(false);
        } catch (Exception e) {
            warn_label_retrival_strategy.setVisible(true);
            warn_label_retrival_strategy.setText("Valori invalidi");
        }
    }

    /*---------------------------------/
            GESTIONE INFERENZA
   /---------------------------------*/
    private void inferenceSectionInit() {

        warn_label_inference_strategy.setVisible(false);
        warn_label_inference_strategy.setText("");
        onClassificazioneSelected();
        if (inference_choiche_box.getItems().isEmpty()) {
            warn_label_inference_strategy.setVisible(true);
            warn_label_inference_strategy.setText("Nessuna inference strategy disponibile");
            inference_conf_btn.setDisable(true);
            return;
        }

        inference_choiche_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            //gestisce l'eccezzione quando si fa il .clear()
            if (newValue == null) {
                return;
            }
            setInference();
            inferenceStrategyParameterSectionRefresh();
        });
    }

    /**
     * Aggiunge i campi "parametri" in base al tipo di inference strategy selezionata
     * I parametri sono salvati globalmente nel manager
     */
    private void inferenceStrategyParameterSectionRefresh() {
        //pulizia stato precedente
        inference_param_container.getChildren().clear();
        getMainManager().getExperimentManager().getInferenceParameterFields().clear();


        //recupero parametri
        ArrayList<String> parametri = getMainManager().getExperimentManager().getInference().getParameter();
        if (parametri.isEmpty()) {
            inference_param_container.getChildren().clear();
            inference_param_container.getChildren().add(new Label("Non ci sono valori da impostare!"));
            return;
        }
        //creazione container parametri e aggiornamento mappa
        for (String parametro : parametri) {
            HBox hbox = createParameterSetter(parametro, warn_label_inference_strategy);
            TextField tf = getTextFieldFromHBox(hbox);
            if (tf == null) {
                //non dovremmo mai essere qua
                System.out.println("INFERENCE | il recupero del textField non è andato a buon fine");
                return;
            }
            getMainManager().getExperimentManager().getInferenceParameterFields().put(parametro, tf);
            inference_param_container.getChildren().add(hbox);

        }
    }

    @FXML
    public void onClassificazioneSelected() {
        radio_classificazione.setSelected(true);
        radio_regressione.setSelected(false);
        inference_choiche_box.getItems().clear();
        inference_choiche_box.getItems().addAll(Classification.getAllSupportedTypes());
        inferenceSelectFirst();
    }

    @FXML
    public void onRegressioneSelected() {
        radio_classificazione.setSelected(false);
        radio_regressione.setSelected(true);
        inference_choiche_box.getItems().clear();
        inference_choiche_box.getItems().addAll(Regression.getAllSupportedTypes());
        inferenceSelectFirst();
    }

    //seleziona la prima scelta nel choichebox delle inferenza, aggiorna la warning label altrimenti
    private void inferenceSelectFirst() {
        if (!inference_choiche_box.getItems().isEmpty()) {
            inference_choiche_box.getSelectionModel().select(0);
        } else {
            warn_label_inference_strategy.setVisible(true);
            warn_label_inference_strategy.setText("Errore selezione inferenza");
        }
    }

    private void setInference() {
        InferenceBase inference = safeNewInference();
        if (inference == null) {
            warn_label_inference_strategy.setVisible(true);
            warn_label_inference_strategy.setText("Errore selezione inferenza");
            return;
        }
        getMainManager().getExperimentManager().setInference(inference);
    }

    private InferenceBase safeNewInference() {
        String tipo = inference_choiche_box.getValue();

        if (tipo == null) {
            return null;
        }

        try {
            if (radio_classificazione.isSelected()) {
                return Classification.newClassificationStrategy(tipo);
            }

            if (radio_regressione.isSelected()) {
                return Regression.newRegressionStrategy(tipo);
            }

            return null;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Errore nella creazione dell'inferenza");
            return null;
        }
    }

    public void onSaveInference() {
        HashMap<String, String> values = new HashMap<>();
        for (Map.Entry<String, TextField> entry : getMainManager().getExperimentManager().getInferenceParameterFields().entrySet()) {
            values.put(entry.getKey(), entry.getValue().getText());
        }
        try {
            getMainManager().getExperimentManager().getInference().setParameter(values);
            warn_label_inference_strategy.setVisible(false);
        } catch (Exception e) {
            warn_label_inference_strategy.setVisible(true);
            warn_label_inference_strategy.setText("Valori invalidi");
        }
    }

    public void onExperimentClick() {

        HashMap<String, String> caso = getNewCaseFromTable();
        String result = getMainManager().getExperimentManager().checkExperiment(caso);

        if (result == null) {
            warn_label.setText("");
           // getMainManager().getExperimentManager().runExperiment();
        } else {
            //showError();
        }

    }




    /*---------------------------------/
                  GRAFICA
    /---------------------------------*/

    /**
     * @return L'hbox che contiene gli elementi grafici utili per impostare i settings di tipo inferenza/retrival
     */
    private HBox createParameterSetter(String parametro, Label warningLabel) {
        HBox hbox = new HBox();
        hbox.getStyleClass().add("strategy_settings_card");

        Label label = new Label(parametro);
        label.getStyleClass().add("strategy_settings_card_label");

        TextField field = new TextField();
        field.getStyleClass().add("strategy_settings_card_field");


        field.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                warningLabel.setVisible(true);
                warningLabel.setText("Parametro vuoto");
                return;
            }
            if (!newVal.equals(oldVal)) {
                warningLabel.setVisible(true);
                warningLabel.setText("Salvare prima di continuare");
            }

        });

        hbox.getChildren().add(label);
        hbox.getChildren().add(field);
        return hbox;
    }

    private TextField getTextFieldFromHBox(HBox hbox) {
        return hbox.getChildren().stream()
                .filter(node -> node instanceof TextField)
                .map(node -> (TextField) node)
                .findFirst()
                .orElse(null);
    }

    //blocca lo scrolling verticale e abilita quello orizzontale
    private void scrollBehaviour() {
        new_case_scroll.addEventFilter(ScrollEvent.SCROLL, event -> {
            double delta = event.getDeltaY();
            if (delta == 0) return;

            double current = new_case_scroll.getHvalue();
            double range = new_case_scroll.getHmax() - new_case_scroll.getHmin();

            if (range <= 0) return;

            double step = 0.05;
            double newValue = current - Math.signum(delta) * step;

            newValue = Math.max(new_case_scroll.getHmin(), Math.min(new_case_scroll.getHmax(), newValue));
            new_case_scroll.setHvalue(newValue);

            event.consume();
        });
    }


}

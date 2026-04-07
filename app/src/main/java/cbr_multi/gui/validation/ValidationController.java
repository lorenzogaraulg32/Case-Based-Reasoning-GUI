package cbr_multi.gui.validation;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.managers.ValidationManager;
import cbr_multi.gui.utility.Collapser;
import cbr_multi.gui.utility.SettingsModel;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.Regression.validation.ValidationRegressionFoldsResults;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.inference.classificazione.validation.ValidationClassificationFoldsResults;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.packagedata.strategy.validation.ValidationStrategy;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Orientation;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Hashtable;

import static cbr_multi.gui.validation.ValidationHelper.*;
import static cbrlib.packagedata.strategy.retrival.RetrivalStrategy.newRetrivalStrategy;

/**
 * Per la validazione è possibile scegeliere un unico tipo di inferenza
 */

public class ValidationController extends ControllerGUI {

    public VBox main_container;
    public Label warn_label;
    public Label collapse_all;

    //target feature
    public VBox target_feature_container;
    public ChoiceBox<String> target_feature_box;
    public Label warn_label_selected_feature;
    public Button target_feature_conf_btn;

    SettingsModel targetSettingsModel;
    Collapser targetCollapser;

    //retrival
    public VBox retrival_container;
    public ChoiceBox<String> retrival_choice_box;
    public Label warn_label_retrival;
    public Button retrival_conf_btn;
    public VBox retrival_param_container;
    SettingsModel retrivalSettingsModel;
    Collapser retrivalCollapser;

    //inferenza
    public VBox inference_container;
    public ChoiceBox<String> inference_choice_box;
    public Button inference_conf_btn;
    public Label warn_label_inference;
    public VBox inference_param_container;
    public RadioButton radio_regressione;
    public RadioButton radio_classificazione;
    SettingsModel inferenceSettingsModel;
    Collapser inferenceCollapser;

    //validazione
    public VBox validation_container;
    public ChoiceBox<String> validation_strategy_choice_box;
    public Button validation_conf_btn;
    public Label warn_label_validation_strategy;
    public VBox validation_param_container;
    SettingsModel validationSettingsModel;
    Collapser validationCollapser;
    //misc
    public VBox button_container;
    public VBox result_container;

    ArrayList<Collapser> allCollapser = new ArrayList<>();


    //collapse
    public Button vc_btn;
    public Button ic_btn;
    public Button rc_btn;
    public Button fc_btn;


    @Override
    public void init() {
        validationSectionInit();
        retrivalStrategySectionInit();
        inferenceSectionInit();
        initCollapseBehaviour();
    }


    @Override
    public void refresh() {
        disableOrEnableView();
        if (getMainManager().getConfigManager().getPackData() != null) {
            targetFeatureSectionInit();
        }
    }


    public void onValidationClicked(ActionEvent actionEvent) {
        ValidationManager validationManager = getMainManager().getValidationManager();

        if (validationManager.checkValidationRequisites(warn_label, getMainManager())) {

            Hashtable<String, Integer> oldRoles = new Hashtable<>();
            PackData packData = getMainManager().getConfigManager().getPackData();

            try {
                //1 reset del packdata con salvataggio vecchi valori
                oldRoles = packData.getAllFeaturesUsage();

                //imposto come soluzione quella scelta dall'utente in questa pagina
                packData.resetAllFeaturesUsage();
                packData.setUsageFeature(getMainManager().getValidationManager().getTargetFeature(), 2);

                //2 run della validazione
                Object result = getMainManager().getValidationManager().runValidation(
                        packData,
                        getMainManager().getValidationManager().getValidationStrategy());

                if (result == null) {
                    warn_label.setVisible(true);
                    setGoodLabel(warn_label);
                    warn_label.setText("Errore nel rilevamento della classe inferenza (class or reg");
                }

                //pulizia dei container post risultato ricevuto
                result_container.getChildren().clear();
                main_container.getChildren().remove(result_container);

                //display parametri validazione
                showValidationParameters(getMainManager(),
                        getMainManager().getValidationManager().getTargetFeature(),
                        validation_strategy_choice_box.getSelectionModel().getSelectedItem(),
                        getMainManager().getValidationManager().getRetrivalStrategyName(),
                        getMainManager().getValidationManager().getInferenceStrategyName(),
                        result_container);

                //display risultati della validazione in base al tipo di inferenza
                if (result instanceof ValidationClassificationFoldsResults res) {

                    showValidationClassificationResultsGenerics(res, result_container);
                    result_container.getChildren().add(new Separator(Orientation.HORIZONTAL));
                    result_container.getChildren().add(showClassAndMatrix(res));
                } else if (result instanceof ValidationRegressionFoldsResults res) {
                    showValidationRegressionResults(res, result_container);
                } else {
                    System.out.println("ERRORE: inferenceStrategy non è né Classification né Regression");
                    throw new Exception("Errore durante il rilevamento delle classe dei risultati");
                }

                main_container.getChildren().add(result_container);
                warn_label.setVisible(true);
                setGoodLabel(warn_label);
                warn_label.setText("Validazione eseguita correttamente");

            } catch (Exception e) {
                String msg = e.getMessage();
                if (msg == null && e.getCause() != null) {
                    msg = e.getCause().getMessage();
                }
                if ("this Feature is not supported for ValidationForClassification".equals(msg)) {
                    warn_label.setText("La feature selezionata non e' supportata per la validazione");
                } else if ("Error testSetSize Greater of dataset size".equals(msg)) {
                    warn_label.setText("Il test size e' piu' grande del dataset");
                } else if ("Errore durante il rilevamento delle classe dei risultati".equals(msg)) {
                    warn_label.setText("Errore di recupero risultati, riprovare con altre impostazioni");
                } else {
                    warn_label.setText("Errore Interno");
                    e.printStackTrace();
                }
                warn_label.setVisible(true);
                setBadLabel(warn_label);
            } finally {
                //infine indipendentemente dall'esito devo ripristinare lo stato del datapack così da rimanere coerente con la schermata esperimento e ruolo features!
                packData.resetAllFeaturesUsage();
                for (String feature : packData.getNomiFeature()) {
                    Integer oldValue = oldRoles.get(feature);
                    if (oldValue != null) {
                        packData.setUsageFeature(feature, oldValue);
                    }
                }
            }
        } else {
            //do nothing, i messaggi di errore vengono già stampati
        }

    }


    /*------------------------------------/
              SEZIONE VALIDAZIONE
    /------------------------------------*/
    private void validationSectionInit() {
        validation_strategy_choice_box.getItems().clear();
        validation_strategy_choice_box.getItems().addAll(ValidationStrategy.getAllSupportedTypes());
        validation_strategy_choice_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.equals(oldValue)) {
                    try {
                        getMainManager().getValidationManager().setValidationStrategy(ValidationStrategy.newValidationStrategy(newValue));
                        getMainManager().getValidationManager().setValidationStrategyName(newValue);

                        validationSettingsModel = new SettingsModel(validation_param_container, validation_conf_btn, warn_label_validation_strategy);

                        validationSettingsModel.showSettings(getMainManager().getValidationManager().getValidationParametersSaved(),
                                getMainManager().getValidationManager().getValidationParamFields(),
                                getMainManager().getValidationManager().getValidationStrategy(),
                                true);

                    } catch (Exception e) {
                        //l'eccezione è solo quando arriva null al metodo che crea la nuova validation strategy
                        System.out.println("La strategia di validazione e' nulla!");
                        e.printStackTrace();
                    }
                }
            }

        });
        validation_strategy_choice_box.getSelectionModel().select(0);
    }

    public void onSaveValidation(MouseEvent mouseEvent) {
        validationSettingsModel.onSaveStrategy(getMainManager().getValidationManager().getValidationStrategy(),
                getMainManager().getValidationManager().getValidationParamFields(),
                getMainManager().getValidationManager().getValidationParametersSaved());

    }

    public void collapseValidationSection() {
        validationCollapser.collapseViewSection(vc_btn);
    }



    /*------------------------------------/
                SEZIONE TARGET
    /------------------------------------*/

    private void targetFeatureSectionInit() {
        targetSettingsModel = new SettingsModel(target_feature_container, target_feature_conf_btn, warn_label);
        warn_label_selected_feature.setVisible(true);

        target_feature_box.getItems().clear();
        target_feature_box.getItems().addAll(getMainManager().getConfigManager().getPackData().getNomiFeature());

        target_feature_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.equals(oldValue)) {
                getMainManager().getValidationManager().setTargetFeature(newValue);
                getMainManager().getValidationManager().setTargetFeatureSaved(false);
                warn_label_selected_feature.setText("Target non salvato!");
                setBadLabel(warn_label_selected_feature);
                warn_label_selected_feature.setVisible(true);
                target_feature_conf_btn.setDisable(false);
            }
        });
        if (!target_feature_box.getItems().isEmpty()) {
            target_feature_box.getSelectionModel().select(0);
        }
    }

    public void onSaveTarget(MouseEvent mouseEvent) {
        String targetFeature = getMainManager().getValidationManager().getTargetFeature();
        if (targetFeature == null || targetFeature.isBlank()) {
            warn_label_selected_feature.setText("Nessun valore selezionato");
            setBadLabel(warn_label_selected_feature);
            warn_label_selected_feature.setVisible(true);
            getMainManager().getValidationManager().setTargetFeatureSaved(false);
            target_feature_conf_btn.setDisable(false);
        } else {
            warn_label_selected_feature.setText("Salvataggio completato!");
            setGoodLabel(warn_label_selected_feature);
            warn_label_selected_feature.setVisible(true);
            getMainManager().getValidationManager().setTargetFeatureSaved(true);
            target_feature_conf_btn.setDisable(true);
        }
    }

    public void collapseFeatureSection() {
        targetCollapser.collapseViewSection(fc_btn);
    }



    /*---------------------------------/
        GESTIONE RETRIVAL STRATEGY
    /---------------------------------*/

    /**
     * init del choichebox con i valori all'interno + listener per aggiornare la retrival strategy
     */
    private void retrivalStrategySectionInit() {
        retrival_choice_box.getItems().clear();
        retrival_choice_box.getItems().addAll(RetrivalStrategy.getAllSupportedTypes());
        retrival_choice_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.equals(oldValue)) {
                    //imposto la nuova strategia
                    try {
                        getMainManager().getValidationManager().setRetrivalStrategy(newRetrivalStrategy(newValue));
                        getMainManager().getValidationManager().setRetrivalStrategyName(newValue);
                        retrivalSettingsModel = new SettingsModel(retrival_param_container, retrival_conf_btn, warn_label_retrival);
                        retrivalSettingsModel.showSettings(getMainManager().getValidationManager().getRetrivalParametersSaved(),
                                getMainManager().getValidationManager().getRetrivalParameterFields(),
                                getMainManager().getValidationManager().getRetrivalStrategy(),
                                true);
                    } catch (Exception e) {
                        System.out.println("La strategia di retrival e' nulla!");
                        e.printStackTrace();
                    }


                }
            }
        });
        retrival_choice_box.getSelectionModel().select(0);
    }

    /**
     * Salva i parametri impostati dall'utente se validi, warning text altrimenti
     */
    public void onSaveRetrival() {
        retrivalSettingsModel.onSaveStrategy(getMainManager().getValidationManager().getRetrivalStrategy(),
                getMainManager().getValidationManager().getRetrivalParameterFields(),
                getMainManager().getValidationManager().getRetrivalParametersSaved()
        );
    }

    public void collapseRetrivalSection() {
        retrivalCollapser.collapseViewSection(rc_btn);
    }


    /*---------------------------------/
             GESTIONE INFERENZA
     /---------------------------------*/
    private void inferenceSectionInit() {
        inference_choice_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.equals(oldValue)) {
                    try {
                        if (radio_classificazione.isSelected()) {
                            getMainManager().getValidationManager().setInferenceStrategy(Classification.newClassificationStrategy(newValue));
                        } else if (radio_regressione.isSelected()) {
                            getMainManager().getValidationManager().setInferenceStrategy(Regression.newRegressionStrategy(newValue));
                        }
                        getMainManager().getValidationManager().setInferenceStrategyName(newValue);
                        inferenceSettingsModel = new SettingsModel(inference_param_container, inference_conf_btn, warn_label_inference);
                        inferenceSettingsModel.showSettings(getMainManager().getValidationManager().getInferenceParametersSaved(),
                                getMainManager().getValidationManager().getInferenceParameterFields(),
                                getMainManager().getValidationManager().getInferenceStrategy(),
                                true
                        );
                    } catch (Exception e) {
                        System.out.println("La strategia di inferenza è nulla!");
                        e.printStackTrace();
                    }
                }
            }
        });
        //di default selezioniamo la classificazione
        onClassificazioneSelected();
    }

    @FXML
    public void onClassificazioneSelected() {
        radio_classificazione.setSelected(true);
        radio_regressione.setSelected(false);
        inference_choice_box.getItems().clear();
        inference_choice_box.getItems().addAll(Classification.getAllSupportedTypes(true));
        inference_choice_box.getSelectionModel().select(0);
    }

    @FXML
    public void onRegressioneSelected() {
        radio_classificazione.setSelected(false);
        radio_regressione.setSelected(true);
        inference_choice_box.getItems().clear();
        inference_choice_box.getItems().addAll(Regression.getAllSupportedTypes(true));
        inference_choice_box.getSelectionModel().select(0);
    }

    public void onSaveInference() {

        inferenceSettingsModel.onSaveStrategy(getMainManager().getValidationManager().getInferenceStrategy(),
                getMainManager().getValidationManager().getInferenceParameterFields(),
                getMainManager().getValidationManager().getInferenceParametersSaved());
    }

    public void collapseInferenceSection() {
        inferenceCollapser.collapseViewSection(ic_btn);
    }



    /*------------------------------------/
                   GRAFICA
    /------------------------------------*/

    private void disableOrEnableView() {
        if (getMainManager().getConfigManager().getPackData() == null) {
            warn_label.setText("Non e' stato generato alcun datapack");
            warn_label.setVisible(true);
            main_container.setDisable(true);
            button_container.setDisable(true);
        } else {
            warn_label.setVisible(false);
            main_container.setDisable(false);
            button_container.setDisable(false);
        }
    }

    private void initCollapseBehaviour() {
        //di default sono collapsed
        retrivalCollapser = new Collapser(retrival_container);
        inferenceCollapser = new Collapser(inference_container);
        targetCollapser = new Collapser(target_feature_container);
        validationCollapser = new Collapser(validation_container);

        allCollapser.add(retrivalCollapser);
        allCollapser.add(inferenceCollapser);
        allCollapser.add(targetCollapser);
        allCollapser.add(validationCollapser);

        retrivalCollapser.collapseViewSection(rc_btn);
        inferenceCollapser.collapseViewSection(ic_btn);
        targetCollapser.collapseViewSection(fc_btn);
        validationCollapser.collapseViewSection(vc_btn);
    }

    public void collapseBehaviourAll(MouseEvent mouseEvent) {
        boolean atLeastOneExtended = false;
        for (Collapser collapser : allCollapser) {
            if (!collapser.isCollapsed()) {
                atLeastOneExtended = true;
                break;
            }
        }

        for (Collapser collapser : allCollapser) {
            collapser.setCollapsed(!atLeastOneExtended);
        }

        retrivalCollapser.collapseViewSection(rc_btn);
        inferenceCollapser.collapseViewSection(ic_btn);
        targetCollapser.collapseViewSection(fc_btn);
        validationCollapser.collapseViewSection(vc_btn);
    }
}

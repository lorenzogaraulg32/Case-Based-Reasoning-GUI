package cbr_multi.gui.validation;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.managers.ConfigManager;
import cbr_multi.gui.managers.ExperimentManager;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.InferenceBase;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.Regression.validation.ValidationRegressionFoldsResults;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.inference.classificazione.validation.ValidationClassificationFoldsResults;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.packagedata.strategy.validation.ValidationStrategy;
import javafx.event.ActionEvent;
import javafx.geometry.Orientation;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static cbr_multi.gui.validation.ValidationHelper.*;

public class ValidationController extends ControllerGUI {

    public VBox main_container;
    public Label warn_label;


    String point = "\u2022 ";
    //sezione valori selezionati prima
    public Label label_selected_feature;
    private final String featurePrefix = point + "\"Feature Soluzione\" attuale = ";
    public Label label_selected_retrieval;
    private final String retrivalPrefix = point + "\"Strategia di Recupero\" attuale = ";
    public Label label_selected_inference;
    private final String inferencePrefix = point + "\"Strategia di Inferenza\" attuale = ";

    //sezione scelta del tipo di validazione
    public VBox retrival_section;
    public ChoiceBox<String> validation_strategy_choice_box;
    public Label warn_label_validation_strategy;
    public Button validation_conf_btn;
    public VBox validation_param_container;


    //campi globali utili per la validazione
    ValidationStrategy validationStrategy;
    private final HashMap<String, TextField> validationParamFields = new HashMap<>();
    private final AtomicBoolean validationParametersSaved = new AtomicBoolean(false);


    public VBox button_container;

    public VBox result_container;


    @Override
    public void init() {

        validationSectionInit();
        selectedValuesLabelsRefresh();
        refresh();
    }


    @Override
    public void refresh() {
        disableOrEnableView();
        if (getMainManager().getConfigManager().getPackData() == null) return;
        selectedValuesLabelsRefresh();
    }


    public void onValidationClicked(ActionEvent actionEvent) {
        if (checkValidationRequisites()) {

            try {
                Object result = runValidation(getMainManager().getConfigManager().getPackData(), validationStrategy);

                //pulizia dei container post risultato ricevuto
                result_container.getChildren().clear();
                main_container.getChildren().remove(result_container);

                //Mostro da dove nasce la validazione
                showValidationParameters(getMainManager(),
                        getTargetFeature(getMainManager().getConfigManager().getPackData()),
                        validation_strategy_choice_box.getSelectionModel().getSelectedItem(),
                        result_container);

                //mostro i risultati della validazione in base al tipo di inferenza
                if (result instanceof ValidationClassificationFoldsResults res) {
                    showValidationClassificationResultsGenerics(res, result_container);
                    result_container.getChildren().add(new Separator(Orientation.HORIZONTAL));
                    result_container.getChildren().add(showClassAndMatrix(res));
                } else if (result instanceof ValidationRegressionFoldsResults res) {
                    showValidationRegressionResults(res, result_container);
                } else {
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
                        validationStrategy = ValidationStrategy.newValidationStrategy(newValue);
                        showSettings(validation_param_container,
                                warn_label_validation_strategy,
                                validation_conf_btn,
                                validationParametersSaved,
                                validationParamFields,
                                validationStrategy);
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
        onSaveStrategy(validationStrategy,
                validationParamFields,
                validationParametersSaved,
                warn_label_validation_strategy,
                validation_conf_btn);
    }

    /**
     * Verifica se la validazione è eseguibile
     * Mostra messaggi di errore per notifica all'utente
     *
     * @return {@code true} se è possibile eseguire la validazione, {@code false} altrimenti
     */
    private boolean checkValidationRequisites() {
        ExperimentManager experimentManager = getMainManager().getExperimentManager();
        warn_label.setVisible(true);
        setBadLabel(warn_label);
        String warning = "";


        //check 1 feature target
        warning = experimentManager.checkTarget(getMainManager().getConfigManager().getPackData());
        if (!experimentManager.isCheckTarget()) {
            warn_label.setText(warning);
            return false;
        }


        //check 2 retrival Strategy e parametri
        warning = experimentManager.checkretrival();
        if (!experimentManager.isCheckRetrival()) {
            warn_label.setText(warning);
            return false;
        }

        //check 3 inference Stategy e parametri
        warning = experimentManager.checkInference(getMainManager().getConfigManager().getPackData());
        if (!experimentManager.isCheckInference()) {
            warn_label.setText(warning);
            return false;
        }


        //check 4 validation Strategy e parametri
        if (validationStrategy == null || !validationParametersSaved.get()) {
            warn_label.setText("Errore nella strategia di validazione");
            return false;
        }

        //tutti i check passati
        setGoodLabel(warn_label);
        warn_label.setText("La validazione puo' essere eseguita");
        return true;
    }

    /**
     * Esegue la validazione e ritorna l'oggetto risultato
     */
    public Object runValidation(PackData packData, ValidationStrategy validationStrategy) {
        String targetFeature = getTargetFeature(packData);
        InferenceBase inferenceStrategy = getMainManager().getExperimentManager().getInferenceStrategy();
        RetrivalStrategy retrivalStrategy = getMainManager().getExperimentManager().getRetrivalStrategy();

        if (inferenceStrategy instanceof Classification) {
            return packData.ValidationForClassification(
                    targetFeature,
                    retrivalStrategy,
                    validationStrategy,
                    (Classification) inferenceStrategy
            );
        }

        if (inferenceStrategy instanceof Regression) {
            return packData.ValidationForRegression(
                    targetFeature,
                    retrivalStrategy,
                    validationStrategy,
                    (Regression) inferenceStrategy
            );
        }

        return null;
    }



    /*------------------------------------/
                   GRAFICA
    /------------------------------------*/

    private void selectedValuesLabelsRefresh() {
        ExperimentManager experimentManager = getMainManager().getExperimentManager();
        ConfigManager configManager = getMainManager().getConfigManager();

        if (!experimentManager.isSolutionSelected() || configManager.getPackData() == null) {
            label_selected_feature.setText(featurePrefix + "nessuna");
            setBadLabel(label_selected_feature);
        } else {
            label_selected_feature.setText(featurePrefix + getTargetFeature(configManager.getPackData()));
            setGoodLabel(label_selected_feature);
        }

        if (experimentManager.getRetrivalStrategy() == null) {
            label_selected_retrieval.setText(retrivalPrefix + "nessuna");
            setBadLabel(label_selected_retrieval);
        } else {
            label_selected_retrieval.setText(retrivalPrefix + experimentManager.getRetrivalStrategyName());
            setGoodLabel(label_selected_retrieval);
        }

        if (experimentManager.getInferenceStrategy() == null) {
            label_selected_inference.setText(inferencePrefix + "nessuna");
            setBadLabel(label_selected_inference);
        } else {
            label_selected_inference.setText(inferencePrefix + experimentManager.getInferenceStrategyName());
            setGoodLabel(label_selected_inference);
        }


    }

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





    /*------------------------------------/
                   UTILITY
    /------------------------------------*/

    private String getTargetFeature(PackData packData) {
        Hashtable<String, Integer> roles = packData.getAllFeaturesUsage();

        for (Map.Entry<String, Integer> entry : roles.entrySet()) {
            if (entry.getValue() != null && entry.getValue() == 2) {
                return entry.getKey();
            }
        }
        return null;
    }


}

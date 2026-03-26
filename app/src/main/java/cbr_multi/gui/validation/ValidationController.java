package cbr_multi.gui.validation;

import cbr_multi.gui.ControllerGUI;
import cbrlib.packagedata.strategy.validation.ValidationStrategy;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class ValidationController extends ControllerGUI {


    //sezione valori selezionati prima
    public Label label_selected_feature;
    public Label label_selected_retrieval;
    public Label label_selected_inference;


    //sezione scelta del tipo di validazione
    public VBox retrival_section;
    public ChoiceBox<String> validation_strategy_choice_box;
    public Label warn_label_validation_strategy;
    public Button validaztion_conf_btn;
    public VBox validation_param_container;


    //campi globali utili per la validazione
    ValidationStrategy validationStrategy;
    private final HashMap<String, TextField> validationParamFields = new HashMap<>();
    private final AtomicBoolean validationParametersSaved = new AtomicBoolean(false);

    @Override
    public void init() {
        //carico il choichebox con le possibili strategie di validazione
        initValidationChoicheBox();
        refresh();
    }

    //todo
    @Override
    public void refresh() {
        // check se il datapack è caricato, se si mostro validazione, altrimenti disattivo le sezioni

        //check se i campi sono impostati ( feature soluzione, tipo di retrival, tipo di inferenza) e aggiungere classi grafiche alle label di conseguenza
    }




    /*------------------------------------/
      Selezione strategia ed impostazioni
    /------------------------------------*/
    private void initValidationChoicheBox() {
        validation_strategy_choice_box.getItems().clear();
        validation_strategy_choice_box.getItems().addAll(ValidationStrategy.getAllSupportedTypes());
        validation_strategy_choice_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.equals(oldValue)) {
                    try {
                        validationStrategy = ValidationStrategy.newValidationStrategy(newValue);
                        showSettings(validation_param_container,
                                warn_label_validation_strategy,
                                validaztion_conf_btn,
                                validationParametersSaved,
                                validationParamFields,
                                validationStrategy);
                    } catch (Exception e) {
                        //l'eccezione è solo quando arriva null al metodo che crea la nuova validation strategy
                        System.out.println("La strategia di validazione è nulla!");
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
                validaztion_conf_btn);
    }


}

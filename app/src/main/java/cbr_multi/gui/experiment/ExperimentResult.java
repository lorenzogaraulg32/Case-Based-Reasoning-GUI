package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbrlib.caso.CaseResult;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Hashtable;

public class ExperimentResult extends ControllerGUI {

    public ChoiceBox<String> inference_box;
    public VBox main_container;
    public VBox case_numbers_container;
    public VBox case_container;
    ArrayList<InferenceModel> inferences;
    ArrayList<CaseResult> retrived;
    InferenceModel activeInference;
    ViewMode viewMode;

    private enum ViewMode {
        RAW_VALUES,
        OMOGENEITY,
    }

    @Override
    public void init() {

    }

    @Override
    public void refresh() {

    }

    public void setFields(ArrayList<InferenceModel> inferences, ArrayList<CaseResult> retrived) {
        // risultato numerico/stringa che metto nella cella della tabella
        // la tabella avrà più righe in base al numero di inferenzze scelte
        main_container.setVisible(false);
        this.inferences = inferences;
        this.retrived = retrived;
        choicheBoxInit();
        inference_box.getSelectionModel().select(0);
        viewMode = ViewMode.RAW_VALUES;
    }

    private void choicheBoxInit() {
        inference_box.getItems().clear();

        for (InferenceModel i : inferences) {
            inference_box.getItems().add(i.getStrategyName());
        }

        inference_box.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            //in base alla strategia scelta carico la tabella
            for (InferenceModel i : inferences) {
                if (i.getStrategyName().equals(newVal)) {
                    activeInference = i;
                }
            }
            loadTable();
        });

    }

    private void loadTable() {
        case_numbers_container.getChildren().clear();
        case_container.getChildren().clear();

        InferenceResult<?> risultato = activeInference.getResults();

        //creare header tabella, sono tutte label con lo stile specificato
        HBox header = new HBox();
        ArrayList<String> nomiFeature = getMainManager().getConfigManager().getPackData().getNomiFeature();
        for (String nome : nomiFeature) {
            Label nLabel = new Label(nome);
            nLabel.getStyleClass().addAll("value", "header");
            header.getChildren().add(nLabel);
        }

        case_container.getChildren().add(header);

        //todo
        int i = 0;
        for (CaseResult retrivedCase : retrived) {
            if (i == 0) {
                //aggiungo l'angolo
                Label corner = new Label("CASI / FEATURE");
                corner.getStyleClass().addAll("value", "header");
                case_numbers_container.getChildren().add(corner);
            } else {
                //aggiungo header verticale
                Label number = new Label("CASO #" + i);
                number.getStyleClass().addAll("value", "header");
                case_numbers_container.getChildren().add(number);

                HBox card = new HBox();

                switch (viewMode) {
                    case RAW_VALUES: {
                        for (String nome : nomiFeature) {
                            Label Value = new Label(retrivedCase.getFeature(nome).getValoreToString());
                            Value.getStyleClass().addAll("value");
                            card.getChildren().add(Value);
                        }
                        return;
                    }
                    case OMOGENEITY:
                        for (String nome : nomiFeature) {

                            Label Value = new Label(risultato.getNumericResultInfo().get(nome).toString());
                            String color =  risultato.getStringResultInfo().get(nome);
                            Value.getStyleClass().addAll("value");

                        }
                        //colorazione
                        Hashtable<String, String> stringResultInfo = risultato.getStringResultInfo();

                        //risultato numerico
                        Hashtable<String, Double> numericResultInfo = risultato.getNumericResultInfo();

                        return;

                }
            }
            //info: popolazione analizzata
            int numberOfCaseAnalized = risultato.getAnalyzedPopulationInc();
            Object resultValue = risultato.getResult();
            i++;
        }


    }
}

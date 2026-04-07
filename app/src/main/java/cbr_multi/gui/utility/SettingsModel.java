package cbr_multi.gui.utility;

import cbrlib.packagedata.strategy.Strategy;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static cbr_multi.gui.ControllerGUI.setBadLabel;
import static cbr_multi.gui.ControllerGUI.setGoodLabel;

/*------------------------------------------------------/
          Generalizzazione della zona sessione
/------------------------------------------------------*/

public class SettingsModel {


    private final VBox param_container;
    private final Label warn_label;
    private final Button saveBtn;


    public SettingsModel(VBox param_container, Button saveBtn, Label warn_label) {
        this.param_container = param_container;
        this.saveBtn = saveBtn;
        this.warn_label = warn_label;


    }


    public void showSettings(AtomicBoolean isSaved, HashMap<String, TextField> mappaSettings, Strategy strategy, boolean label) {
        //clear del container e della mappa
        param_container.getChildren().clear();
        mappaSettings.clear();

        if (strategy == null) {
            isSaved.set(false);
            paramsNotSaved(saveBtn, "Strategia non disponibile");
            return;
        }

        //recupero dei parametri
        ArrayList<String> parametri = new ArrayList<>(strategy.getParameter());
        parametri.sort((a, b) -> {
            int cmp = Integer.compare(getPriority(a), getPriority(b));
            if (cmp != 0) return cmp;
            return a.compareToIgnoreCase(b);
        });
        //caso 1 - non ci sono parametri da settare, allora imposto già come salvato
        if (parametri.isEmpty()) {
            onSaveStrategy(strategy, mappaSettings, isSaved);
            param_container.getChildren().add(new Label("Non ci sono valori da impostare!"));
            isSaved.set(paramsSaved(saveBtn, "Strategia salvata!"));
            return;
        }

        //default richiedere salvataggio
        isSaved.set(paramsNotSaved(saveBtn, "Salvare prima di continuare!"));

        //creazione dei cmapi che compongono la sezione setttings con i loro listener
        for (String param : parametri) {
            HBox hbox = createParameterSection(param, label);
            TextField tf = getTextFieldFromHBox(hbox);
            if (tf == null) {
                System.out.println("Errore impossibile, il tf è null!");
                continue;
            }
            tf.textProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal == null || newVal.isBlank()) {
                    isSaved.set(paramsNotSaved(saveBtn, "Valori vuoti"));
                    return;
                }
                if (!newVal.equals(oldVal)) {
                    isSaved.set(paramsNotSaved(saveBtn, "Salvare prima di continuare!"));
                }
            });
            mappaSettings.put(param, tf);
            param_container.getChildren().add(hbox);
        }
    }


    /**
     * @return L'hbox che contiene gli elementi grafici utili per impostare i settings di tipo inferenza/retrival/validazione
     */
    private HBox createParameterSection(String parametro, boolean isLabel) {
        HBox hbox = new HBox();
        hbox.getStyleClass().add("strategy_card");
        TextField field = new TextField();
        if (isLabel) {
            field.getStyleClass().add("strategy_card_field");
            Label label = new Label(parametro);
            label.getStyleClass().add("strategy_card_label");
            hbox.getChildren().add(label);
        } else {
            field.getStyleClass().add("strategy_card_field_small");
            field.setPromptText(parametro);
        }
        hbox.getChildren().add(field);
        return hbox;
    }


    /**
     * Metodo ad hoc per recuperare un textField da un Hbox
     *
     * @param hbox dove cercare il textField
     * @return il textField trovato, solo il primo!
     */
    private TextField getTextFieldFromHBox(HBox hbox) {
        return hbox.getChildren().stream()
                .filter(node -> node instanceof TextField)
                .map(node -> (TextField) node)
                .findFirst()
                .orElse(null);
    }


    /**
     * @param btn il bottone di salvataggio
     * @return se è salvato o meno
     */
    private boolean paramsSaved(Button btn, String text) {
        warn_label.setText(text);
        setGoodLabel(warn_label);
        btn.setDisable(true);
        return true;
    }


    /**
     * @param btn il bottone di salvataggio
     * @return se è salvato o meno
     */
    private boolean paramsNotSaved(Button btn, String text) {
        setBadLabel(warn_label);
        warn_label.setText(text);
        btn.setDisable(false);
        return false;
    }

    /**
     * @param strategy      strategia su cui salvare i parametri
     * @param mappaSettings parametri da salvare
     * @param isSaved       variabile da aggiornare
     */
    public void onSaveStrategy(Strategy strategy, HashMap<String, TextField> mappaSettings, AtomicBoolean isSaved) {
        HashMap<String, String> values = new HashMap<>();

        System.out.println("===== DEBUG SALVATAGGIO STRATEGIA =====");
        System.out.println("Strategy object: " + strategy);
        System.out.println("Strategy class: " + (strategy != null ? strategy.getClass().getName() : "null"));

        for (Map.Entry<String, TextField> entry : mappaSettings.entrySet()) {
            values.put(entry.getKey(), entry.getValue().getText());
            System.out.println("Parametro GUI -> " + entry.getKey() + " = " + entry.getValue().getText());
        }

        try {
            strategy.setParameter(values);
            isSaved.set(paramsSaved(saveBtn, "Strategia salvata!"));
        } catch (Exception e) {
            isSaved.set(paramsNotSaved(saveBtn, "Valori invalidi"));
        }
        System.out.println("Parametri salvati correttamente? " + isSaved.get());
    }

    private int getPriority(String s) {
        String x = s.toLowerCase();
        if (x.contains("low")) return 3;
        if (x.contains("medium")) return 2;
        if (x.contains("high")) return 1;
        return 0;
    }


}

package cbr_multi.gui;

import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.managers.MainManager;
import cbrlib.packagedata.strategy.Strategy;
import javafx.geometry.Orientation;
import javafx.scene.control.*;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;


/**
 * Superclasse per tutti i controller, definisce variabili comuni e comportamenti comuni da implementare
 */
public abstract class ControllerGUI {

    private Navigator nav;
    private MainManager mainManager;

    //viene eseguito dal navigator una sola volta qunado carica la scena
    public abstract void init();

    public abstract void refresh();






    /*------------------------------------------------------/
     Impostazioni di:  " inferenza / validazione / retrival "

     Generalizzazione della creazione della sezione per
     mostrare i settings in base alla strategia

    /------------------------------------------------------*/

    protected void showSettings(VBox container, Label warn_label, Button saveBtn, AtomicBoolean isSaved, HashMap<String, TextField> mappaSettings, Strategy strategy) {
        //clear del container e della mappa
        container.getChildren().clear();
        mappaSettings.clear();

        //recupero dei parametri
        ArrayList<String> parametri = new ArrayList<>(strategy.getParameter());
        parametri.sort((a, b) -> {
            int cmp = Integer.compare(getPriority(a), getPriority(b));
            if (cmp != 0) return cmp;
            return a.compareToIgnoreCase(b);
        });
        //caso 1 - non ci sono parametri da settare, allora imposto già come salvato
        if (parametri.isEmpty()) {
            onSaveStrategy(strategy, mappaSettings, isSaved, warn_label, saveBtn);
            container.getChildren().add(new Label("Non ci sono valori da impostare!"));
            isSaved.set(paramsSaved(warn_label, saveBtn, "Strategia salvata!"));
            return;
        }

        //default richiedere salvataggio
        isSaved.set(paramsNotSaved(warn_label, saveBtn, "Salvare prima di continuare!"));

        //creazione dei cmapi che compongono la sezione setttings con i loro listener
        for (String param : parametri) {
            HBox hbox = createParameterSection(param, warn_label);
            TextField tf = getTextFieldFromHBox(hbox);
            if (tf == null) {
                System.out.println("Errore impossibile, il tf è null!");
                continue;
            }
            tf.textProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal == null || newVal.isBlank()) {
                    isSaved.set(paramsNotSaved(warn_label, saveBtn, "Valori vuoti"));
                    return;
                }
                if (!newVal.equals(oldVal)) {
                    isSaved.set(paramsNotSaved(warn_label, saveBtn, "Salvare prima di continuare!"));
                }
            });
            mappaSettings.put(param, tf);
            container.getChildren().add(hbox);
        }
    }


    /**
     * @return L'hbox che contiene gli elementi grafici utili per impostare i settings di tipo inferenza/retrival/validazione
     */
    protected HBox createParameterSection(String parametro, Label warningLabel) {
        HBox hbox = new HBox();
        hbox.getStyleClass().add("strategy_card");

        Label label = new Label(parametro);
        label.getStyleClass().add("strategy_card_label");

        TextField field = new TextField();
        field.getStyleClass().add("strategy_card_field");

        hbox.getChildren().add(label);
        hbox.getChildren().add(field);
        return hbox;
    }


    /**
     * Metodo ad hoc per recuperare un textField da un Hbox
     *
     * @param hbox dove cercare il textField
     * @return il textField trovato, solo il primo!
     */
    protected TextField getTextFieldFromHBox(HBox hbox) {
        return hbox.getChildren().stream()
                .filter(node -> node instanceof TextField)
                .map(node -> (TextField) node)
                .findFirst()
                .orElse(null);
    }


    /**
     * @param warn_label la label dove mostrare il warning
     * @param btn        il bottone di salvataggio
     * @return se è salvato o meno
     */
    protected boolean paramsSaved(Label warn_label, Button btn, String text) {
        warn_label.setText(text);
        setGoodLabel(warn_label);
        btn.setDisable(true);
        return true;
    }


    /**
     * @param warn_label la label dove mostrare il warning
     * @param btn        il bottone di salvataggio
     * @return se è salvato o meno
     */
    protected boolean paramsNotSaved(Label warn_label, Button btn, String text) {
        setBadLabel(warn_label);
        warn_label.setText(text);
        btn.setDisable(false);
        return false;
    }

    /**
     * @param strategy      strategia su cui salvare i parametri
     * @param mappaSettings parametri da salvare
     * @param isSaved       variabile da aggiornare
     * @param warnLabel     display informazioni
     * @param saveBtn       bottone di salvataggio
     */
    public void onSaveStrategy(Strategy strategy, HashMap<String, TextField> mappaSettings, AtomicBoolean isSaved, Label warnLabel, Button saveBtn) {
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
            isSaved.set(paramsSaved(warnLabel, saveBtn, "Strategia salvata!"));
        } catch (Exception e) {
            isSaved.set(paramsNotSaved(warnLabel, saveBtn, "Valori invalidi"));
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


    /*---------------------------------/
              GESTIONE GRAFICA
    /---------------------------------*/
    //todo: potenzialmente isolare

    public static void setGoodLabel(Label label) {
        label.getStyleClass().removeAll("good", "bad");
        label.getStyleClass().add("good");
    }

    public static void setBadLabel(Label label) {
        label.getStyleClass().removeAll("good", "bad");
        label.getStyleClass().add("bad");
    }

    public static void addVerticalBlackSeparator(HBox table) {
        Separator separator = new Separator(Orientation.VERTICAL);
        separator.getStyleClass().add("vertical_black");
        separator.setMaxHeight(Double.MAX_VALUE);
        table.getChildren().add(separator);
    }

    public static void addHorizontalBlackSeparator(VBox table) {
        Separator separator = new Separator(Orientation.HORIZONTAL);
        separator.getStyleClass().add("horizontal_black");
        table.getChildren().add(separator);
    }

    public static void addHorizontalWhiteSeparator(VBox table) {
        Separator separator = new Separator(Orientation.HORIZONTAL);
        separator.getStyleClass().add("horizontal_white");
        table.getChildren().add(separator);
    }

    public static void addVerticalWhiteSeparator(HBox table) {
        Separator separator = new Separator(Orientation.VERTICAL);
        separator.getStyleClass().add("vertical_white");
        table.getChildren().add(separator);
    }

    //blocca lo scrolling verticale e abilita quello orizzontale
    public static void horizontalScrollingEnabler(ScrollPane scroll) {
        scroll.addEventFilter(ScrollEvent.SCROLL, event -> {
            double delta = event.getDeltaY();
            if (delta == 0) return;

            double current = scroll.getHvalue();
            double range = scroll.getHmax() - scroll.getHmin();

            if (range <= 0) return;

            double step = 0.05;
            double newValue = current - Math.signum(delta) * step;

            newValue = Math.max(scroll.getHmin(), Math.min(scroll.getHmax(), newValue));
            scroll.setHvalue(newValue);

            event.consume();
        });

    }




    /*---------------------------------/
             GETTER E SETTER
    /---------------------------------*/

    public Navigator getNav() {
        return this.nav;
    }

    public void setNav(Navigator nav) {
        this.nav = nav;
    }

    public MainManager getMainManager() {
        return mainManager;
    }

    public void setMainManager(MainManager mainManager) {
        this.mainManager = mainManager;
    }
}

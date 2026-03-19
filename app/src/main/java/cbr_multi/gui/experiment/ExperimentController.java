package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.Hashtable;

//! PackData contiene il ruolo della feature
//! Metadata contiene le proprietà della feature

public class ExperimentController extends ControllerGUI {


    //gestione nuovo caso
    public VBox new_case_section;
    public HBox new_case_table;
    public ScrollPane new_case_scroll;
    public boolean isScrollbehaviorActive = false;

    public Label warn_label;

    @Override
    public void init() {
        refresh();

    }

    @Override
    public void refresh() {
        if (!isScrollbehaviorActive) scrollBehaviour();
        warningTextRefresh();
    }

    /*---------------------------------/
        GESTIONE TABELLA "NUOVO CASO"
    /---------------------------------*/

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

    private void addSeparatorToNewCaseTable() {
        Separator separator = new Separator(Orientation.VERTICAL);
        separator.getStyleClass().add("black");
        separator.setMaxHeight(Double.MAX_VALUE);
        new_case_table.getChildren().add(separator);
    }



    /*---------------------------------/
              UPDATE GRAFICI
    /---------------------------------*/

    private void warningTextRefresh() {
        //check 1: il datapack è generato? si carico la pagina, no mostro warning
        if (getMainManager().getConfigManager().getPackData() == null) {
            warn_label.setText("Non e' stato generato alcun datapack");
            warn_label.setStyle("-fx-font-size: 20px;");
            new_case_section.setDisable(true);
            //todo: aggiungere le altre sezioni quando saranno create
        }

        warn_label.setVisible(false);
        new_case_section.setDisable(false);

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
        isScrollbehaviorActive = true;
    }
}

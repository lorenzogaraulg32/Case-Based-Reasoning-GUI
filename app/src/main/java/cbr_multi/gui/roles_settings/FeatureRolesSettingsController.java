package cbr_multi.gui.roles_settings;

import cbr_multi.gui.ControllerGUI;
import cbrlib.packagedata.PackData;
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
import java.util.ArrayList;
import java.util.Hashtable;

public class FeatureRolesSettingsController extends ControllerGUI {

    public HBox feature_table;
    public ScrollPane feature_scroll;
    public boolean isScrollbehaviorActive = false;
    public Label warn_label;
    public VBox main_container;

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
              GESTIONE TABELLA
    /---------------------------------*/

    /**
     * Viene chiamata solo quando viene generato un nuovo datapack
     */
    public void loadTable() {
        PackData datapack = getMainManager().getConfigManager().getPackData();
        if (datapack == null) return;
        feature_table.getChildren().clear();
        ArrayList<String> nomiFeature = datapack.getNomiFeature();
        Hashtable<String, Integer> featureRoles = datapack.getAllFeaturesUsage();
        //count serve solo per definire se sono pari o dispari
        int count = 0;
        try {
            for (String feature : nomiFeature) {
                Integer role = featureRoles.get(feature);
                feature_table.getChildren().add(createFeatureCard(role, feature, count));
                addSeparator();
                count++;
            }
        } catch (Exception e) {
            System.out.println("FXML PATH IS INCORRECT - feature roles");
            System.out.println(e.getMessage());
        }

    }

    private VBox createFeatureCard(Integer role, String nome, int count) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/features-roles/feature-role-card.fxml"));
        VBox card = fxmlLoader.load();
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        FeatureRoleCardController cardController = fxmlLoader.getController();

        if (count % 2 == 0) {
            card.getStyleClass().add("card-even");
        } else {
            card.getStyleClass().add("card-odd");
        }
        cardController.setFields(role, nome, getMainManager().getConfigManager());
        cardController.setNav(getNav());
        card.getProperties().put("controller", cardController);

        return card;
    }


    private void addSeparator() {
        Separator separator = new Separator(Orientation.VERTICAL);
        separator.getStyleClass().add("black");
        separator.setMaxHeight(Double.MAX_VALUE);
        feature_table.getChildren().add(separator);
    }

    /*---------------------------------/
              UPDATE GRAFICI
    /---------------------------------*/

    private void warningTextRefresh() {
        //caso 1 : packdata è null
        if (getMainManager().getConfigManager().getPackData() == null) {
            warn_label.setText("Non e' stato generato alcun datapack");
            warn_label.setStyle("-fx-font-size: 20px;");
            main_container.setDisable(true);
            return;
        }
        //se il dapack non è null abilito la schermata per permettere modifiche alle features

        main_container.setDisable(false);

        //Importante: L' engine non solleva errore se ci sono più features soluzione, però gli esperimenti ne prevedono una sola,
        //Per rispecchiare l'esperimento, permetto solo una features soluzione.
        Hashtable<String, Integer> featureRoles = getMainManager().getConfigManager().getPackData().getAllFeaturesUsage();

        int countExcluded = 0;
        int countDescription = 0;
        int countSolution = 0;

        for (Integer role : featureRoles.values()) {
            if (role == null) continue;

            switch (role) {
                case 0 -> countExcluded++;
                case 1 -> countDescription++;
                case 2 -> countSolution++;
            }
        }

        if (countSolution == 0) {
            warn_label.setText("Errore: deve essere presente una feature soluzione");
            warn_label.setStyle("-fx-font-size: 16px;");
            getMainManager().getExperimentManager().setCanRunExperiment(false);
            return;
        }

        if (countSolution > 1) {
            warn_label.setText("Errore: e' consentita una sola feature soluzione per esperimento");
            warn_label.setStyle("-fx-font-size: 16px;");
            getMainManager().getExperimentManager().setCanRunExperiment(false);
            return;
        }

        getMainManager().getExperimentManager().setCanRunExperiment(true);
        warn_label.setText("Impostazione acccettabile, eventuali modifiche verranno applicate solo ad un nuovo esperimento");
        warn_label.setStyle("-fx-font-size: 16px; -fx-text-fill: green");

    }


    //blocca lo scrolling verticale e abilita quello orizzontale
    private void scrollBehaviour() {
        feature_scroll.addEventFilter(ScrollEvent.SCROLL, event -> {
            double delta = event.getDeltaY();
            if (delta == 0) return;

            double current = feature_scroll.getHvalue();
            double range = feature_scroll.getHmax() - feature_scroll.getHmin();

            if (range <= 0) return;

            double step = 0.05;
            double newValue = current - Math.signum(delta) * step;

            newValue = Math.max(feature_scroll.getHmin(), Math.min(feature_scroll.getHmax(), newValue));
            feature_scroll.setHvalue(newValue);

            event.consume();
        });
        isScrollbehaviorActive = true;
    }

}

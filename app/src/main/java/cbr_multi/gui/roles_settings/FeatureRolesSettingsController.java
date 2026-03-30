package cbr_multi.gui.roles_settings;

import cbr_multi.gui.ControllerGUI;
import cbrlib.packagedata.PackData;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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
        horizontalScrollingEnabler(feature_scroll);
        refresh();
    }

    @Override
    public void refresh() {
        warningTextRefresh();
        disableOrEnableView();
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
                addVerticalBlackSeparator(feature_table);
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




    /*---------------------------------/
              UPDATE GRAFICI
    /---------------------------------*/

    private void disableOrEnableView() {
        if (getMainManager().getConfigManager().getPackData() == null) {
            warn_label.setText("Non e' stato generato alcun datapack");
            setBadLabel(warn_label);
            main_container.setDisable(true);
        } else {
            main_container.setDisable(false);
        }
    }

    private void warningTextRefresh() {
        setBadLabel(warn_label);

        if (getMainManager().getConfigManager().getPackData() == null) return;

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

            getMainManager().getExperimentManager().setSolutionSelected(false);
            return;
        }

        if (countSolution > 1) {
            warn_label.setText("Errore: e' consentita una sola feature soluzione per esperimento");

            getMainManager().getExperimentManager().setSolutionSelected(false);
            return;
        }

        getMainManager().getExperimentManager().setSolutionSelected(true);
        warn_label.setText("Impostazione acccettabile, eventuali modifiche verranno applicate solo ad un nuovo esperimento");
        setGoodLabel(warn_label);

    }


}



package cbr_multi.gui.roles_settings;

import cbr_multi.gui.ControllerGUI;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.PackData;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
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

    @Override
    public void init() {
        PackData datapack = getAppState().getConfigManager().getPackData();
        if (!(datapack == null)) {
            if (feature_table.getChildren().isEmpty()) {
                loadTable(datapack);
            }
        }
        refreshGui();
    }


    private void loadTable(PackData datapack) {
        feature_table.getChildren().clear();
        ArrayList<String> nomiFeature = datapack.getNomiFeature();
        Hashtable<String, Integer> featureRoles = datapack.getAllFeaturesUsage();
        int count = 0;
        try {
            for (String feature : nomiFeature) {
                //ciclo tutte le features e recupero i dati utili
                Integer role = featureRoles.get(feature);
                Metadata metadata = datapack.getMetadataByNome(feature);

                //costruisco la card

                feature_table.getChildren().add(createFeatureCard(metadata, role, feature, datapack, count));
                Separator separator = new Separator(Orientation.VERTICAL);
                separator.getStyleClass().add("black");
                separator.setMaxHeight(Double.MAX_VALUE);
                feature_table.getChildren().add(separator);
                count++;
            }
        } catch (Exception e) {
            System.out.println("FXML PATH IS INCORRECT - feature roles");
            System.out.println(e.getMessage());
        }

    }

    private VBox createFeatureCard(Metadata metadata, Integer role, String nome, PackData datapack, int count) throws IOException {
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

        cardController.setFields(datapack, metadata, role, nome, getAppState().getConfigManager());
        cardController.setNav(getNav());
        card.getProperties().put("controller", cardController);

        return card;
    }


    //todo: gestire casi si datapack o no datapack
    private void refreshGui() {

        if (!isScrollbehaviorActive) scrollBehaviour();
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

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
                String nome = feature;
                Integer role = featureRoles.get(feature);
                Metadata metadata = datapack.getMetadataByNome(feature);

                //costruisco la card

                feature_table.getChildren().add(createFeatureCard(metadata, role, nome, datapack, count));
                Separator separator = new Separator(Orientation.VERTICAL);
                separator.getStyleClass().add("black");
                separator.setMaxHeight(Double.MAX_VALUE);
                feature_table.getChildren().add(separator);
                count++;
            }
        } catch (Exception IOException) {
            System.out.println("FXML PATH IS INCORRECT - feature roles");
            IOException.printStackTrace();
        }

    }

    private VBox createFeatureCard(Metadata metadata, Integer role, String nome, PackData datapack, int count) throws IOException {
        System.out.println(
                getClass().getResource("/ui/feature-roles/feature-role-card.fxml")
        );
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/features-roles/feature-role-card.fxml"));
        VBox card = fxmlLoader.load();
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        FeatureRoleCardController cardController = fxmlLoader.getController();

        if (count % 2 == 0) {
            card.getStyleClass().add("card-even");
        }

        cardController.setFields(datapack, metadata, role, nome, getAppState().getConfigManager());
        cardController.setNav(getNav());
        card.getProperties().put("controller", cardController);

        return card;
    }


    //todo: gestire casi si datapack o no datapack
    private void refreshGui() {
        //blocca lo scrolling verticale
        feature_scroll.addEventFilter(ScrollEvent.SCROLL, event -> {
            if (event.getDeltaY() != 0) {
                event.consume();
            }
        });
    }

}

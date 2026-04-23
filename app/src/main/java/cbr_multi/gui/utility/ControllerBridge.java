package cbr_multi.gui.utility;

import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.experiment.ExperimentController;
import cbr_multi.gui.experiment.ExperimentResult;
import cbr_multi.gui.experiment.InferenceModel;
import cbr_multi.gui.metadata_settings.MetadataSettingsController;
import cbr_multi.gui.roles_settings.FeatureRolesSettingsController;
import cbrlib.caso.CaseResult;
import cbrlib.metadata.MetadataProprieta;

import java.util.ArrayList;
import java.util.List;

public interface ControllerBridge {

    /*
     * Metodi "Bridge" per il controller della view "Modifica ai metadati"
     */

    default void updateMetadataConfigTable(Navigator nav) {
        Navigator.CachedView cachedView = nav.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            metadataSettingsController.loadTableForNewConfig();
            metadataSettingsController.refresh();
        } else {
            nav.showMetadataSettings();
            nav.showFiles();
            updateMetadataConfigTable(nav);
        }

    }

    default List<MetadataProprieta> getMetadataForUploadedFileSave(Navigator navigator) {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            return metadataSettingsController.collectMetadataFromCardsForSaveUploadedFile();
        } else {
            return null;
        }
    }

    default List<MetadataProprieta> getMetadataForWorkingFileSave(Navigator navigator) {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            return metadataSettingsController.collectMetadataFromCardsForWorkingFile();
        } else {
            return null;
        }
    }

    default List<MetadataProprieta> getMetadataForCheck(Navigator navigator) {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            return metadataSettingsController.collectMetadataFromCardsForCheck();
        } else {
            return null;
        }
    }

    default void resetModified(Navigator navigator) {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            metadataSettingsController.setModified(false);
        }
    }


    /*
     * Metodi "Bridge" per il controller della view "Definizione ruoli delle features"
     */
    default void updateFeaturesRolesTable(Navigator navigator) {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/features-roles/features-role.fxml");
        if (cachedView != null) {
            FeatureRolesSettingsController featureRolesSettingsController = (FeatureRolesSettingsController) cachedView.getController();
            featureRolesSettingsController.loadTable();
        } else {
            navigator.showFeaturesRoles();
            navigator.showFiles();
            updateFeaturesRolesTable(navigator);
        }
    }

    default void refreshFeaturesViewFromCard(Navigator navigator) {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/features-roles/features-role.fxml");
        if (cachedView != null) {
            FeatureRolesSettingsController featureRolesSettingsController = (FeatureRolesSettingsController) cachedView.getController();
            featureRolesSettingsController.refresh();
        } else {
            navigator.showFeaturesRoles();
            navigator.showFiles();
            refreshFeaturesViewFromCard(navigator);
        }
    }


    /*
     * Metodi "Bridge" per il controller della view "Esperimento"
     */
    default void updateExperimentNewCaseTable(Navigator navigator) {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/experiment/experiment.fxml");
        if (cachedView != null) {
            ExperimentController experimentController = (ExperimentController) cachedView.getController();
            experimentController.loadNewCaseTable();
        } else {
            navigator.showExperiment();
            navigator.showFiles();
            updateExperimentNewCaseTable(navigator);
        }
    }

    /*
     * Metodi "Bridge" per il controller della view "Risultati esperimento"
     */

    default void experimentResultValuesInit(Navigator navigator, ArrayList<InferenceModel> inferences, ArrayList<CaseResult> retrived) {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/experiment/experiment_result.fxml");
        if (cachedView != null) {
            ExperimentResult experimentResultController = (ExperimentResult) cachedView.getController();
            experimentResultController.setFields(inferences, retrived);
            experimentResultController.resetWarn();
            navigator.getContainerLayoutController().getMenuController().enableExperimentResultBtn();
            navigator.getContainerLayoutController().getMenuController().onResultClicked();
        } else {
            navigator.getContainerLayoutController().getMenuController().onResultClicked();
            experimentResultValuesInit(navigator, inferences, retrived);
        }
    }
}

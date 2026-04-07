package cbr_multi.gui.validation;

import cbr_multi.gui.managers.ExperimentManager;
import cbr_multi.gui.managers.MainManager;
import cbrlib.packagedata.strategy.inference.Regression.validation.ValidationRegressionFoldsResults;
import cbrlib.packagedata.strategy.inference.classificazione.validation.MulticlassConfusionMatrix;
import cbrlib.packagedata.strategy.inference.classificazione.validation.ValidationClassificationFoldsResults;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Tooltip;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.util.ArrayList;

public class ValidationHelper {

    static final double CELL_W = 64;
    static final double CELL_H = 34;
    static final double ROW_HEADER_W = 96;
    static final double COL_HEADER_H = 44;


    /**
     * visualizza i parametri usati per l'ultima validazione
     */
    static void showValidationParameters(MainManager mainManager, String targetFeature, String validationStrategy, String retrivalStrategy, String inferenceStrategy ,VBox result_container) {
        ExperimentManager experimentManager = mainManager.getExperimentManager();

        //titolo e separator
        Label title = new Label("RISULTATI DELLA VALIDAZIONE");
        title.getStyleClass().add("res_title");
        VBox.setMargin(title, new Insets(20, 0, 0, 0));
        result_container.getChildren().add(title);
        Separator sep = new Separator(Orientation.HORIZONTAL);
        VBox.setMargin(sep, new Insets(-10, 0, 10, 0));
        result_container.getChildren().add(sep);


        //contenitore parametri utilizzati
        VBox parametersContainer = parametersContainerCreator();
        parametersContainer.spacingProperty().set(10);
        result_container.getChildren().add(parametersContainer);

        //sotto-titolo parametri utilizzati
        Label st1 = subTitle("Parametri utilizzati:", parametersContainer);


        // lista di parametri utilizzati
        Label tf = new Label("Feature target: " + targetFeature);
        tf.getStyleClass().add("result_label");
        Label rs = new Label("Strategia di recupero: " + retrivalStrategy);
        rs.getStyleClass().add("result_label");
        Label is = new Label("Strategia di Inferenza: " + inferenceStrategy);
        is.getStyleClass().add("result_label");

        Label vs = new Label("Strategia di Validazione: " + validationStrategy);
        vs.getStyleClass().add("result_label");
        parametersContainer.getChildren().addAll(tf, rs, is, vs);
        sep = new Separator(Orientation.HORIZONTAL);
        VBox.setMargin(sep, new Insets(10, 0, 10, 0));
        result_container.getChildren().add(sep);
    }







    /*------------------------------------/
             RISULTATI REGRESSIONE
    /------------------------------------*/

    /**
     * Visualizza i risultati della validazione se questa è una regressione
     */
    static void showValidationRegressionResults(ValidationRegressionFoldsResults res, VBox result_container) {

        VBox genericResultsContainer = parametersContainerCreator();


        Label st2 = subTitle("Risultati Regressione", genericResultsContainer);

        String coc;
        String mae;
        String sme;
        String rsme;
        try {
            mae = String.valueOf(res.getAverageMAE());
        } catch (Exception e) {
            mae = "Non disponibile";
        }

        try {
            sme = String.valueOf(res.getAverageSME());
        } catch (Exception e) {
            sme = "Non disponibile";
        }

        try {
            rsme = String.valueOf(res.getAverageRSME());
        } catch (Exception e) {
            rsme = "Non disponibile";
        }

        try {
            coc = String.valueOf(res.getAverageCOC());
        } catch (Exception e) {
            coc = "Non disponibile";
        }


        genericResultsContainer.getChildren().add(resultsContainerCreator(
                "Mean Absolute Error (MAE): " + mae,
                "Indica di quanto, in media, le predizioni si discostano dai valori reali"
        ));

        genericResultsContainer.getChildren().add(resultsContainerCreator(
                "Scarto medio del risultato (SME): " + sme,
                "Indica se il modello tende a sovrastimare o sottostimare"
        ));

        genericResultsContainer.getChildren().add(resultsContainerCreator(
                "Scarto quadratico medio del risultato (RSME): " + rsme,
                "media dei valori ottenuti nei singoli fold della validazione"
        ));


        genericResultsContainer.getChildren().add(resultsContainerCreator(
                "Coefficiente di correlazione: " + coc,
                "Indica quanto bene il modello segue l'andamento dei dati"
        ));


        result_container.getChildren().add(genericResultsContainer);
    }






    /*------------------------------------/
           RISULTATI CLASSIFICAZIONE
    /------------------------------------*/

    /**
     * Visualizza i risultati della validazione se questa è una classificazione
     */
    static void showValidationClassificationResultsGenerics(ValidationClassificationFoldsResults classResults, VBox result_container) {
        //contenitore dei "risultati generici"
        VBox genericResultsContainer = parametersContainerCreator();


        //sotto-titolo risultati generici
        Label st2 = subTitle("Risultati Generici", genericResultsContainer);


        //*lista dei risultati generici
        genericResultsContainer.getChildren().add(resultsContainerCreator(
                "Accuratezza generale: " + classResults.getAverageAccuracy(),
                "Rapporto previsioni corrette sul totale"
        ));
        genericResultsContainer.getChildren().add(resultsContainerCreator(
                "Deviazione standard: " + classResults.getDeviationAccuracy(),
                ""
        ));
        genericResultsContainer.getChildren().add(resultsContainerCreator(
                "Accuratezza pesata: " + classResults.getAverageWeightedAccuracy(),
                "Accuratezza basata sul peso"
        ));
        genericResultsContainer.getChildren().add(resultsContainerCreator(
                "Deviazione standard: " + classResults.getDeviationWeightedAccuracy(),
                ""
        ));
        genericResultsContainer.getChildren().add(resultsContainerCreator(
                "Accuratezza bilanciata: " + classResults.getAverageBalancedAccuracy(),
                "Valuta quanto il modello e' equo fra tutte le categorie"
        ));
        genericResultsContainer.getChildren().add(resultsContainerCreator(
                "Deviazione standard: " + classResults.getDeviationBalancedAccuracy(),
                ""
        ));

        result_container.getChildren().add(genericResultsContainer);
    }


    /**
     * Visualizza i risultati delle singole classi e la matrice
     */
    static VBox showClassAndMatrix(ValidationClassificationFoldsResults classResults) {

        VBox externalContainer = new VBox();
        externalContainer.setAlignment(Pos.CENTER_LEFT);
        externalContainer.setSpacing(20);

        ArrayList<HBox> internalContainerList = new ArrayList<>();

        int i = 0;
        while (true) {
            MulticlassConfusionMatrix confusionMatt = classResults.getMulticlassConfusionMatrix(i);
            if (confusionMatt == null) break;

            HBox internalContainer = new HBox();
            internalContainer.setAlignment(Pos.CENTER_LEFT);
            internalContainer.setSpacing(50);
            //sotto titolo


            //class result table
            VBox classResultValuesContaier = new VBox();
            classResultValuesContaier.getStyleClass().add("class_res_container");
            // classResultValuesContaier.maxHeight()
            //sottotitolo tabella
            Label st1 = new Label("Risultati classi");
            st1.getStyleClass().add("sub_title");
            classResultValuesContaier.getChildren().add(st1);
            VBox.setMargin(st1, new Insets(10, 0, 10, 0));

            //header della tabella
            try {
                HBox header = createClassResultCard("Classe", "Precisione", "Sensibilita'", "F1 Score");
                header.getStyleClass().add("header");

                // recupero controller
                ValidationResultsCard controller =
                        (ValidationResultsCard) header.getProperties().get("controller");

                // aggiungo tooltip con icona
                addTooltipToHeader(controller.precision, "Indica quanto sono corrette le predizioni di questa classe");
                addTooltipToHeader(controller.sensitivity, "Indica quanti casi reali vengono identificati correttamente");
                addTooltipToHeader(controller.f1_score, "Media armonica tra precisione e sensibilita'");

                boolean first = true;
                for (Node n : header.getChildren()) {
                    if (n instanceof Separator separator) {
                        if (!first) {
                            separator.getStyleClass().remove("vertical_black");
                            separator.getStyleClass().add("vertical_white");
                        }
                        if (first) first = false;
                    }
                }
                classResultValuesContaier.getChildren().add(header);
            } catch (Exception e) {
                e.printStackTrace();
            }


            ScrollPane classResultScroll = showValidationClassificationResultsClass(confusionMatt, classResults);
            classResultScroll.fitToWidthProperty().set(true);
            classResultScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            classResultScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
            classResultValuesContaier.getChildren().add(classResultScroll);

            //separator
            Separator sep = new Separator(Orientation.VERTICAL);

            //Confusion Matrix container
            VBox confusionMattContaier = new VBox();
            Label st2 = new Label("Matrice di confusione");
            VBox.setMargin(st2, new Insets(10, 0, 10, 0));
            st2.getStyleClass().add("sub_title");
            confusionMattContaier.getChildren().add(st2);

            HBox.setHgrow(classResultValuesContaier, Priority.ALWAYS);
            HBox.setHgrow(confusionMattContaier, Priority.ALWAYS);

            BorderPane confusionMatrix = showConfusionMatrix(confusionMatt);
            confusionMattContaier.getChildren().add(confusionMatrix);

            //aggiungo i container all'hbox
            internalContainer.getChildren().add(classResultValuesContaier);
            internalContainer.getChildren().add(sep);
            internalContainer.getChildren().add(confusionMattContaier);

            internalContainerList.add(internalContainer);
            i++;
        }

        i = 1;
        for (HBox hbox : internalContainerList) {
            Label st3 = new Label("Iterazione " + i);
            VBox.setMargin(st3, new Insets(10, 0, 10, 0));
            st3.getStyleClass().add("sub_title");
            externalContainer.getChildren().add(st3);
            externalContainer.getChildren().add(hbox);
            if (i < internalContainerList.size()) {
                Separator sep = new Separator(Orientation.HORIZONTAL);
                externalContainer.getChildren().add(sep);
            }
            i++;
        }

        return externalContainer;
    }


    /**
     * Visualizza i risultati delle singole classi
     *
     * @return scrollpane contenente i risultati
     */
    public static ScrollPane showValidationClassificationResultsClass(MulticlassConfusionMatrix confusionMatt, ValidationClassificationFoldsResults results) {
        ScrollPane scroll = new ScrollPane();
        scroll.getStyleClass().add("scroll_class_result");

        VBox table = new VBox();
        table.getStyleClass().add("scroll_class_result");
        try {
            var classLabels = confusionMatt.getArrayListOfClassLabel();

            for (int i = 0; i < classLabels.size(); i++) {
                String classe = classLabels.get(i);
                HBox card = createClassResultCard(
                        classe,
                        String.valueOf(results.getAverageClassPrecision(classe)),
                        String.valueOf(results.getAverageClassRecall(classe)),
                        String.valueOf(results.getAverageClassF1Score(classe))
                );

                table.getChildren().add(card);
                Separator separator = new Separator(Orientation.HORIZONTAL);
                separator.getStyleClass().add("horizontal_black");
                table.getChildren().add(separator);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        scroll.setContent(table);
        return scroll;
    }

    /**
     * Visualizza la confusion matrix
     *
     * @param matrix matrice di confusione
     * @return borderPane con la matrice visualizzata
     */
    public static BorderPane showConfusionMatrix(MulticlassConfusionMatrix matrix) {
        var labels = matrix.getArrayListOfClassLabel();


        BorderPane root = new BorderPane();
        root.getStyleClass().add("matrix-wrapper");

        //celle delle matrice * lunghezza cella + dimensione header delle righe + numero di separator
        double maxWidth = (labels.size() * CELL_W) + ROW_HEADER_W;
        double minHeight = COL_HEADER_H + (labels.size() * CELL_H) + 10;
        root.setMaxWidth(maxWidth);
        root.setMinHeight(minHeight);

        Label corner = new Label("Reale\nPredetto");
        corner.getStyleClass().addAll("matrix-header", "matrix-corner");
        Tooltip.install(corner, new Tooltip("Reale / Predetto"));


        GridPane leftGrid = new GridPane();
        leftGrid.getStyleClass().add("matrix-grid");
        leftGrid.setHgap(0);
        leftGrid.setVgap(0);

        GridPane bodyGrid = new GridPane();
        bodyGrid.getStyleClass().add("matrix-grid");
        bodyGrid.setMaxWidth(Region.USE_PREF_SIZE);
        bodyGrid.setHgap(0);
        bodyGrid.setVgap(0);
        bodyGrid.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        bodyGrid.setPrefSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);

        Label[][] bodyCells = new Label[labels.size()][labels.size()];

        //metto l'angolo
        leftGrid.add(corner, 0, 0);

        // HEADER RIGHE
        for (int i = 0; i < labels.size(); i++) {
            String text = labels.get(i);
            Label rowHeader = new Label(text);
            rowHeader.getStyleClass().addAll("matrix-header", "matrix-row-header");
            rowHeader.setMinWidth(ROW_HEADER_W);
            rowHeader.setPrefWidth(ROW_HEADER_W);
            rowHeader.setMaxWidth(ROW_HEADER_W);
            Tooltip.install(rowHeader, new Tooltip(text));
            leftGrid.add(rowHeader, 0, i + 1);
        }
        for (int j = 0; j < labels.size(); j++) {
            String text = labels.get(j);
            Label header = new Label(text);
            header.getStyleClass().addAll("matrix-header", "matrix-col-header");
            header.setMinWidth(CELL_W);
            header.setPrefWidth(CELL_W);
            header.setMaxWidth(maxWidth);
            Tooltip.install(header, new Tooltip(text));
            bodyGrid.add(header, j, 0);

        }

        // CELLE
        for (int i = 0; i < labels.size(); i++) {
            for (int j = 0; j < labels.size(); j++) {
                int value = matrix.getMatrixCell(i, j);


                Label cell = new Label(String.valueOf(value));
                cell.getStyleClass().add("matrix-cell");

                if (i == j) {
                    cell.getStyleClass().add("matrix-diagonal");
                } else if (value > 0) {
                    cell.getStyleClass().add("matrix-error");
                }

                final int row = i;
                final int col = j;

                Tooltip.install(cell, new Tooltip(
                        "Reale: " + labels.get(i) +
                                "\nPredetto: " + labels.get(j) +
                                "\nValore: " + value
                ));

                cell.setOnMouseEntered(e -> {
                    for (int r = 0; r < labels.size(); r++) {
                        for (int c = 0; c < labels.size(); c++) {
                            bodyCells[r][c].getStyleClass().removeAll(
                                    "matrix-cell-row-highlight",
                                    "matrix-cell-col-highlight",
                                    "matrix-cell-hover"
                            );
                        }
                    }
                    for (int c = 0; c < labels.size(); c++) {
                        bodyCells[row][c].getStyleClass().add("matrix-cell-row-highlight");
                    }
                    for (int r = 0; r < labels.size(); r++) {
                        bodyCells[r][col].getStyleClass().add("matrix-cell-col-highlight");
                    }
                    cell.getStyleClass().add("matrix-cell-hover");
                });

                cell.setOnMouseExited(e -> {
                    for (int r = 0; r < labels.size(); r++) {
                        for (int c = 0; c < labels.size(); c++) {
                            bodyCells[r][c].getStyleClass().removeAll(
                                    "matrix-cell-row-highlight",
                                    "matrix-cell-col-highlight",
                                    "matrix-cell-hover"
                            );
                        }
                    }
                });
                bodyCells[i][j] = cell;
                bodyGrid.add(cell, j, i + 1);


            }
        }


        // LEFT VIEWPORT
        StackPane leftViewport = new StackPane(leftGrid);
        leftViewport.getStyleClass().add("matrix-left-viewport");
        leftViewport.setMinWidth(ROW_HEADER_W);
        leftViewport.setPrefWidth(ROW_HEADER_W);
        leftViewport.setMaxWidth(ROW_HEADER_W);
        leftViewport.setAlignment(Pos.TOP_LEFT);
        Rectangle leftClip = new Rectangle();
        leftViewport.setClip(leftClip);
        leftClip.widthProperty().bind(leftViewport.widthProperty());
        leftClip.heightProperty().bind(leftViewport.heightProperty());

        // BODY SCROLL
        ScrollPane bodyScroll = new ScrollPane(bodyGrid);
        bodyScroll.getStyleClass().add("scroll_matrix_result");
        bodyScroll.setFitToWidth(false);
        bodyScroll.setFitToHeight(false);
        bodyScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        bodyScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // SYNC SCROLL
        bodyScroll.hvalueProperty().addListener((obs, o, n) -> {
            double contentWidth = bodyGrid.getBoundsInLocal().getWidth();
            double viewportWidth = bodyScroll.getViewportBounds().getWidth();
            double maxX = Math.max(0, contentWidth - viewportWidth);
        });

        //scrolling orizzontale
        bodyScroll.addEventFilter(ScrollEvent.SCROLL, e -> {
            double delta = e.getDeltaY();

            if (delta != 0) {
                double contentWidth = bodyGrid.getBoundsInLocal().getWidth();
                double viewportWidth = bodyScroll.getViewportBounds().getWidth();
                double maxX = Math.max(0, contentWidth - viewportWidth);

                if (maxX > 0) {
                    // sensibilità scroll: aumenta/diminuisci il divisore se vuoi più o meno velocità
                    double pixelShift = -delta;
                    double hDelta = pixelShift / maxX;

                    double newHValue = Math.max(0, Math.min(1, bodyScroll.getHvalue() + hDelta));
                    bodyScroll.setHvalue(newHValue);
                }

                e.consume();
            }
        });

        // riallinea anche quando cambiano viewport o contenuto
        bodyGrid.layoutBoundsProperty().addListener((obs, oldB, newB) -> {
            double contentWidth = bodyGrid.getBoundsInLocal().getWidth();
            double viewportWidth = bodyScroll.getViewportBounds().getWidth();
            double maxX = Math.max(0, contentWidth - viewportWidth);

            double contentHeight = bodyGrid.getBoundsInLocal().getHeight();
            double viewportHeight = bodyScroll.getViewportBounds().getHeight();
            double maxY = Math.max(0, contentHeight - viewportHeight);
            leftGrid.setTranslateY(-bodyScroll.getVvalue() * maxY);
        });

        bodyScroll.viewportBoundsProperty().addListener((obs, oldB, newB) -> {
            double contentWidth = bodyGrid.getBoundsInLocal().getWidth();
            double maxX = Math.max(0, contentWidth - newB.getWidth());
            double contentHeight = bodyGrid.getBoundsInLocal().getHeight();
            double maxY = Math.max(0, contentHeight - newB.getHeight());
            leftGrid.setTranslateY(-bodyScroll.getVvalue() * maxY);
        });

        root.setLeft(leftViewport);
        root.setCenter(bodyScroll);

        return root;
    }

    /**
     * Crea la card
     */
    public static HBox createClassResultCard(String classe, String precision, String sensibility, String f1) throws
            IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ValidationHelper.class.getResource("/ui/validation/validation_results_card.fxml"));
        HBox card = fxmlLoader.load();
        ValidationResultsCard cardController = fxmlLoader.getController();
        cardController.setFields(classe, precision, sensibility, f1);
        card.getProperties().put("controller", cardController);
        return card;
    }

    private static HBox resultsContainerCreator(String text, String tooltipText) {
        HBox hBox = new HBox();
        hBox.setAlignment(Pos.CENTER_LEFT);
        hBox.setSpacing(10);
        hBox.getStyleClass().add("result_row");

        Label label = new Label(text);
        label.getStyleClass().add("result_label");
        hBox.getChildren().addAll(label);

        if (!tooltipText.equalsIgnoreCase("")) {
            FontIcon infoIcon = new FontIcon("fas-question-circle");
            infoIcon.getStyleClass().add("info-icon");
            Tooltip tooltip = new Tooltip(tooltipText);
            Tooltip.install(infoIcon, tooltip);
            hBox.getChildren().add(infoIcon);
        }

        return hBox;
    }

    private static VBox parametersContainerCreator() {
        VBox vbox = new VBox();
        vbox.setMaxWidth(Double.MAX_VALUE);
        vbox.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(vbox, Priority.NEVER);
        vbox.setSpacing(10);
        return vbox;
    }

    private static Label subTitle(String text, VBox container) {
        Label st = new Label(text);
        st.getStyleClass().add("sub_title");
        container.getChildren().add(st);
        Separator sep = new Separator(Orientation.HORIZONTAL);
        VBox.setMargin(sep, new Insets(-10, 0, 0, 0));
        container.getChildren().add(sep);
        return st;
    }

    private static void addTooltipToHeader(Label label, String tooltipText) {
        FontIcon infoIcon = new FontIcon("fas-question-circle");
        infoIcon.getStyleClass().add("info-icon");

        Tooltip tooltip = new Tooltip(tooltipText);
        Tooltip.install(infoIcon, tooltip);

        if (label.getParent() instanceof HBox parent) {
            int index = parent.getChildren().indexOf(label);
            parent.getChildren().add(index + 1, infoIcon);
        }
    }


}

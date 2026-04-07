package cbr_multi.gui.utility;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

public class Collapser {

    private final Region main_container;
    private boolean isCollapsed = false;
    private final double height;


    public Collapser(Region mainContainer) {
        main_container = mainContainer;
        height = mainContainer.getHeight();
    }

    //gestisce il comportamento e l'animazione del collapse
    public void collapseViewSection(Button btn) {
        btn.setDisable(true);
        if (isCollapsed) {
            Timeline expand = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(main_container.prefHeightProperty(), 0)
                    ),
                    new KeyFrame(Duration.millis(150),
                            new KeyValue(main_container.prefHeightProperty(), height)
                    )
            );

            expand.setOnFinished(e -> {
                btn.setGraphic(createUpIcon());
                main_container.setManaged(true);
                main_container.setVisible(true);
                btn.setDisable(false);

            });

            expand.play();
            isCollapsed = false;

        } else {
            Timeline collapse = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(main_container.prefHeightProperty(), height)
                    ),
                    new KeyFrame(Duration.millis(150),
                            new KeyValue(main_container.prefHeightProperty(), 0)
                    )
            );
            collapse.setOnFinished(e -> {
                btn.setGraphic(createDownIcon());
                main_container.setManaged(false);
                main_container.setVisible(false);
                btn.setDisable(false);

            });
            collapse.play();
            isCollapsed = true;
        }
    }


    private FontIcon createUpIcon() {
        FontIcon icon = new FontIcon("fas-angle-up");
        icon.setIconSize(18);
        return icon;
    }

    private FontIcon createDownIcon() {
        FontIcon icon = new FontIcon("fas-angle-down");
        icon.setIconSize(18);
        return icon;
    }

    public boolean isCollapsed() {
        return isCollapsed;
    }

    public void setCollapsed(boolean collapsed) {
        isCollapsed = collapsed;
    }
}

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main extends Application {

    private List<leltar> osszes = new ArrayList<>();
    private ObservableList<String> balLista  = FXCollections.observableArrayList();
    private ObservableList<String> jobbLista = FXCollections.observableArrayList();
    private ListView<String> balView  = new ListView<>(balLista);
    private ListView<String> jobbView = new ListView<>(jobbLista);
    private ComboBox<Integer> evCombo = new ComboBox<>();
    private Label osszesLabel = new Label();

    @Override
    public void start(Stage stage) {
        // Menü
        MenuBar menuBar = new MenuBar();

        Menu fajlMenu = new Menu("Fájl");
        MenuItem megnyitas = new MenuItem("Megnyitás");
        megnyitas.setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+O"));
        MenuItem kilepes = new MenuItem("Kilépés");
        fajlMenu.getItems().addAll(megnyitas, kilepes);

        Menu sugoMenu = new Menu("Súgó");
        MenuItem nevjegy = new MenuItem("Névjegy");
        sugoMenu.getItems().add(nevjegy);

        menuBar.getMenus().addAll(fajlMenu, sugoMenu);

        // Bal lista 300x300
        balView.setPrefSize(300, 300);

        // Jobb oldal: ComboBox felül, lista 300x250, összesítő alul
        evCombo.setPrefWidth(200);

        jobbView.setPrefSize(300, 250);

        VBox jobbPanel = new VBox(5, evCombo, jobbView, osszesLabel);
        jobbPanel.setPadding(new Insets(0));

        HBox kozep = new HBox(10, balView, jobbPanel);
        kozep.setPadding(new Insets(10));
        HBox.setHgrow(balView,   Priority.ALWAYS);
        HBox.setHgrow(jobbPanel, Priority.ALWAYS);

        VBox gyoker = new VBox(menuBar, kozep);
        VBox.setVgrow(kozep, Priority.ALWAYS);

        Scene scene = new Scene(gyoker, 660, 390);
        stage.setTitle("Leltár");
        stage.setScene(scene);
        stage.show();

        // Év választás → jobb lista frissül
        evCombo.setOnAction(e -> frissitJobb());

        megnyitas.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV fájlok", "*.csv"));
            File f = fc.showOpenDialog(stage);
            if (f != null) betolt(f);
        });

        kilepes.setOnAction(e -> stage.close());

        nevjegy.setOnAction(e -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Névjegy");
            a.setHeaderText("LeltárGUI");
            a.setContentText("Leltár nyilvántartó alkalmazás");
            a.showAndWait();
        });
    }

    private void betolt(File f) {
        osszes.clear();
        try (Scanner sc = new Scanner(f, StandardCharsets.UTF_8)) {
            sc.nextLine(); // fejléc
            while (sc.hasNextLine()) {
                String sor = sc.nextLine();
                if (!sor.isBlank()) osszes.add(new leltar(sor));
            }
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            return;
        }

        // Bal lista: minden tétel
        balLista.clear();
        for (leltar t : osszes) {
            balLista.add(String.format("%d: %s (%d x %,d,-Ft)",
                    t.ev, t.megnevezes, t.darab, t.egysegAr));
        }

        // ComboBox: évek ismétlés nélkül, növekvő sorrendben
        Set<Integer> evSet = new TreeSet<>();
        for (leltar t : osszes) evSet.add(t.ev);
        evCombo.getItems().clear();
        evCombo.getItems().addAll(evSet);

        // Első év automatikusan kiválasztva
        if (!evCombo.getItems().isEmpty()) {
            evCombo.getSelectionModel().selectFirst();
        }
        frissitJobb();
    }

    private void frissitJobb() {
        Integer valasztottEv = evCombo.getValue();
        jobbLista.clear();
        if (valasztottEv == null) return;

        evCombo.setPromptText(valasztottEv + " adatai:");

        int darabOssz = 0;
        long arOssz = 0;

        for (leltar t : osszes) {
            if (t.ev == valasztottEv) {
                jobbLista.add(String.format("%d x %s = %,d,-Ft",
                        t.darab, t.megnevezes, t.osszErtek()));
                darabOssz += t.darab;
                arOssz += t.osszErtek();
            }
        }
        osszesLabel.setText(String.format("%d darab / %,d,-Ft", darabOssz, arOssz));
    }

    public static void main(String[] args) {
        launch(args);
    }
}

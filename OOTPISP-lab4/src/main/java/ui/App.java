package ui;

import factory.TransportFactory;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.*;
import plugin.PluginManager;
import plugin.TransportPlugin;
import storage.TransportStorage;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JavaFX UI for managing transports. Plugin types appear automatically in the combo box.
 */
public class App extends Application {

    private final TransportStorage storage = new TransportStorage();
    private final ListView<Transport> listView = new ListView<>();
    private final PluginManager pluginManager = PluginManager.getInstance();

    private ComboBox<String> typeCombo;
    private Label extraLabel;
    private TextField extraField;

    @Override
    public void start(Stage stage) {

        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        TextField speedField = new TextField();
        speedField.setPromptText("Speed");

        extraField = new TextField();
        extraField.setPromptText("Extra");
        extraLabel = new Label("Seats / attribute");

        typeCombo = new ComboBox<>();
        refreshTypeCombo();
        typeCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateExtraLabel(newVal));

        Button addButton = new Button("Add");
        Button removeButton = new Button("Remove");
        Button saveButton = new Button("Save");
        Button loadButton = new Button("Load");
        Button loadPluginButton = new Button("Load plugin JAR");

        addButton.setOnAction(e -> handleAdd(nameField, speedField, extraField));
        removeButton.setOnAction(e -> handleRemove());
        saveButton.setOnAction(e -> handleSave());
        loadButton.setOnAction(e -> handleLoad());
        loadPluginButton.setOnAction(e -> handleLoadPlugin(stage));

        MenuBar menuBar = buildMenuBar(stage);

        VBox form = new VBox(5, menuBar, typeCombo, nameField, speedField, extraLabel, extraField,
                new HBox(5, addButton, removeButton, saveButton, loadButton, loadPluginButton),
                listView);

        stage.setTitle("OOTPISP Lab 4 — Transport + Plugins");
        stage.setScene(new Scene(form, 420, 480));
        stage.show();
        updateExtraLabel(typeCombo.getValue());
        refreshList();
    }

    private MenuBar buildMenuBar(Stage stage) {
        Menu pluginsMenu = new Menu("Plugins");
        MenuItem reloadItem = new MenuItem("Reload plugins folder");
        reloadItem.setOnAction(e -> reloadPlugins(stage));
        MenuItem loadJarItem = new MenuItem("Load plugin from file...");
        loadJarItem.setOnAction(e -> handleLoadPlugin(stage));
        pluginsMenu.getItems().addAll(reloadItem, loadJarItem);

        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("Loaded plugins");
        aboutItem.setOnAction(e -> showLoadedPlugins(stage));
        helpMenu.getItems().add(aboutItem);

        MenuBar bar = new MenuBar(pluginsMenu, helpMenu);
        return bar;
    }

    private void handleAdd(TextField nameField, TextField speedField, TextField extraField) {
        try {
            String typeName = typeCombo.getValue();
            String name = nameField.getText();
            int speed = Integer.parseInt(speedField.getText());
            int extra = Integer.parseInt(extraField.getText());

            Optional<Transport> fromPlugin =
                    pluginManager.create(typeName, name, speed, extra);
            if (fromPlugin.isPresent()) {
                storage.add(fromPlugin.get());
            } else {
                storage.add(createBuiltIn(typeName, name, speed, extra));
            }
            refreshList();
        } catch (Exception ex) {
            showError("Invalid input: " + ex.getMessage());
        }
    }

    private Transport createBuiltIn(String typeName, String name, int speed, int extra) {
        return switch (typeName) {
            case "Car" -> new Car(name, speed, extra);
            case "Train" -> new Train(name, speed, extra);
            case "Plane" -> new Plane(name, speed, extra);
            case "Ship" -> new Ship(name, speed, extra);
            default -> throw new IllegalArgumentException("Unknown type: " + typeName);
        };
    }

    private void handleRemove() {
        int index = listView.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            storage.remove(index);
            refreshList();
        }
    }

    private void handleSave() {
        try {
            storage.save("data.bson");
        } catch (Exception ex) {
            showError("Save failed: " + ex.getMessage());
        }
    }

    private void handleLoad() {
        try {
            storage.load("data.bson");
            refreshList();
        } catch (Exception ex) {
            showError("Load failed: " + ex.getMessage());
        }
    }

    private void handleLoadPlugin(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Plugin JAR", "*.jar"));
        File file = chooser.showOpenDialog(stage);
        if (file == null) {
            return;
        }
        try {
            pluginManager.loadJar(file.toPath());
            refreshTypeCombo();
            showInfo("Plugin loaded from " + file.getName());
        } catch (Exception ex) {
            showError("Plugin load failed: " + ex.getMessage());
        }
    }

    private void reloadPlugins(Stage stage) {
        try {
            pluginManager.loadDefaultDirectory();
            refreshTypeCombo();
            showInfo("Plugins reloaded from ./plugins");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshTypeCombo() {
        List<String> types = new ArrayList<>(TransportFactory.getTypeNames());
        typeCombo.getItems().setAll(types);
        if (!types.isEmpty()) {
            typeCombo.setValue(types.get(0));
        }
    }

    private void updateExtraLabel(String typeName) {
        if (typeName == null) {
            return;
        }
        String label = pluginManager.getExtraLabelFor(typeName);
        if ("Extra".equals(label)) {
            label = switch (typeName) {
                case "Car" -> "Seats";
                case "Train" -> "Wagons";
                case "Plane" -> "Altitude";
                case "Ship" -> "Tonnage";
                default -> "Extra";
            };
        }
        extraLabel.setText(label);
    }

    private void refreshList() {
        listView.getItems().setAll(storage.getList());
    }

    private void showLoadedPlugins(Stage stage) {
        StringBuilder sb = new StringBuilder("Loaded plugins:\n");
        for (TransportPlugin p : pluginManager.getPlugins()) {
            sb.append("- ").append(p.getPluginName())
                    .append(" types: ").append(p.getProvidedTypes()).append('\n');
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION, sb.toString(), ButtonType.OK);
        alert.initOwner(stage);
        alert.show();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message, ButtonType.OK).show();
    }

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK).show();
    }
}

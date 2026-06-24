package ui;

import factory.TransportFactory;
import javafx.application.Application;
import javafx.application.Platform;
import pattern.command.AddTransportCommand;
import pattern.command.CommandInvoker;
import pattern.command.RemoveTransportCommand;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.*;
import plugin.PluginManager;
import plugin.ProcessorPluginManager;
import plugin.StorageProcessor;
import plugin.TransportPlugin;
import storage.TransportStorage;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JavaFX UI (Lab 6): plugins, storage processors, Observer list refresh, Command undo/redo.
 */
public class App extends Application {

    private final TransportStorage storage = new TransportStorage();
    private final ListView<Transport> listView = new ListView<>();
    private final PluginManager pluginManager = PluginManager.getInstance();
    private final CommandInvoker commandInvoker = new CommandInvoker();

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
        Button undoButton = new Button("Undo");
        Button redoButton = new Button("Redo");

        storage.addListener(() -> Platform.runLater(this::refreshList));

        addButton.setOnAction(e -> handleAdd(nameField, speedField, extraField));
        removeButton.setOnAction(e -> handleRemove());
        saveButton.setOnAction(e -> handleSave());
        loadButton.setOnAction(e -> handleLoad());
        loadPluginButton.setOnAction(e -> handleLoadPlugin(stage));
        undoButton.setOnAction(e -> commandInvoker.undo());
        redoButton.setOnAction(e -> commandInvoker.redo());

        MenuBar menuBar = buildMenuBar(stage);

        VBox form = new VBox(5, menuBar, typeCombo, nameField, speedField, extraLabel, extraField,
                new HBox(5, addButton, removeButton, undoButton, redoButton, saveButton, loadButton, loadPluginButton),
                listView);

        stage.setTitle("OOTPISP Lab 6 — Patterns + Adapter");
        stage.setScene(new Scene(form, 520, 540));
        stage.show();
        updateExtraLabel(typeCombo.getValue());
        refreshList();
    }

    private MenuBar buildMenuBar(Stage stage) {
        Menu settingsMenu = new Menu("Settings");
        MenuItem storageSettings = new MenuItem("Storage processors...");
        storageSettings.setOnAction(e -> openStorageSettings(stage));
        MenuItem pluginSettings = new MenuItem("Checksum algorithm...");
        pluginSettings.setOnAction(e -> openChecksumSettings(stage));
        settingsMenu.getItems().addAll(storageSettings, pluginSettings);

        Menu pluginsMenu = new Menu("Plugins");
        MenuItem reloadItem = new MenuItem("Reload plugins folder");
        reloadItem.setOnAction(e -> reloadPlugins(stage));
        MenuItem loadJarItem = new MenuItem("Load plugin from file...");
        loadJarItem.setOnAction(e -> handleLoadPlugin(stage));
        pluginsMenu.getItems().addAll(reloadItem, loadJarItem);

        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("Loaded plugins");
        aboutItem.setOnAction(e -> showLoadedPlugins(stage));
        MenuItem patternsItem = new MenuItem("Design patterns used");
        patternsItem.setOnAction(e -> showPatternsHelp(stage));
        helpMenu.getItems().addAll(aboutItem, patternsItem);

        return new MenuBar(settingsMenu, pluginsMenu, helpMenu);
    }

    /**
     * Settings dialog: enable/disable processors provided by loaded plugins.
     */
    private void openStorageSettings(Stage stage) {
        VBox box = new VBox(8);
        for (StorageProcessor processor : storage.getProcessors()) {
            CheckBox checkBox = new CheckBox(processor.getDisplayName());
            checkBox.setSelected(processor.isEnabled());
            checkBox.selectedProperty().addListener((o, old, val) -> processor.setEnabled(val));
            box.getChildren().add(checkBox);
        }
        if (box.getChildren().isEmpty()) {
            box.getChildren().add(new Label("No storage plugins loaded. Put JARs into ./plugins"));
        }
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Storage processors");
        dialog.initOwner(stage);
        dialog.getDialogPane().setContent(box);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.setOnCloseRequest(e -> storage.refreshPipeline());
        dialog.showAndWait();
        storage.refreshPipeline();
    }

    /** Optional 10-pt task: configure checksum algorithm in plugin settings. */
    private void openChecksumSettings(Stage stage) {
        ComboBox<String> algo = new ComboBox<>();
        algo.getItems().addAll("SHA-256", "SHA-512", "MD5");
        algo.setValue(ProcessorPluginManager.getInstance()
                .getSettings().getOrDefault("checksum.algorithm", "SHA-256"));

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Checksum plugin settings");
        dialog.initOwner(stage);
        dialog.getDialogPane().setContent(new VBox(8, new Label("Hash algorithm:"), algo));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                ProcessorPluginManager.getInstance()
                        .putSetting("checksum.algorithm", algo.getValue());
                reloadProcessors(stage);
            }
        });
    }

    private void reloadProcessors(Stage stage) {
        try {
            ProcessorPluginManager.getInstance().loadFromDirectory(Path.of("plugins"));
            storage.refreshPipeline();
            showInfo("Storage processors reloaded");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAdd(TextField nameField, TextField speedField, TextField extraField) {
        try {
            String typeName = typeCombo.getValue();
            String name = nameField.getText();
            int speed = Integer.parseInt(speedField.getText());
            int extra = Integer.parseInt(extraField.getText());

            Transport transport = pluginManager.create(typeName, name, speed, extra)
                    .orElseGet(() -> createBuiltIn(typeName, name, speed, extra));
            commandInvoker.execute(new AddTransportCommand(storage, transport));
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
            commandInvoker.execute(new RemoveTransportCommand(storage, index));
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
            Path jar = file.toPath();
            pluginManager.loadJar(jar);
            ProcessorPluginManager.getInstance().loadJar(jar);
            storage.refreshPipeline();
            refreshTypeCombo();
            showInfo("Plugin loaded from " + file.getName());
        } catch (Exception ex) {
            showError("Plugin load failed: " + ex.getMessage());
        }
    }

    private void reloadPlugins(Stage stage) {
        try {
            pluginManager.loadDefaultDirectory();
            ProcessorPluginManager.getInstance().loadFromDirectory(Path.of("plugins"));
            storage.refreshPipeline();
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

    private void showPatternsHelp(Stage stage) {
        String text = """
                Adapter — PeerFileGuardAdapter wraps classmate plugin API (seal/unseal)
                into StorageProcessor (beforeSave/afterLoad).

                Observer — TransportStorage extends StorageSubject; UI listens and
                refreshes ListView when data changes.

                Command — AddTransportCommand / RemoveTransportCommand with undo/redo
                via CommandInvoker.
                """;
        Alert alert = new Alert(Alert.AlertType.INFORMATION, text, ButtonType.OK);
        alert.setHeaderText("Lab 6 patterns");
        alert.initOwner(stage);
        alert.show();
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

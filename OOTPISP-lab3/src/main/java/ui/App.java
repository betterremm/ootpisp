package ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.*;
import storage.TransportStorage;

public class App extends Application {

    private TransportStorage storage = new TransportStorage();
    private ListView<Transport> listView = new ListView<>();

    public void start(Stage stage) {

        TextField name = new TextField();
        TextField speed = new TextField();
        TextField extra = new TextField();

        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Car","Train","Plane","Ship");
        type.setValue("Car");

        Button add = new Button("Add");
        Button remove = new Button("Remove");
        Button save = new Button("Save");
        Button load = new Button("Load");

        add.setOnAction(e -> {
            String n = name.getText();
            int s = Integer.parseInt(speed.getText());
            int ex = Integer.parseInt(extra.getText());

            switch (type.getValue()) {
                case "Car" -> storage.add(new Car(n,s,ex));
                case "Train" -> storage.add(new Train(n,s,ex));
                case "Plane" -> storage.add(new Plane(n,s,ex));
                case "Ship" -> storage.add(new Ship(n,s,ex));
            }
            refresh();
        });

        remove.setOnAction(e -> {
            int i = listView.getSelectionModel().getSelectedIndex();
            if (i >= 0) storage.remove(i);
            refresh();
        });

        save.setOnAction(e -> {
            try { storage.save("data.bson"); } catch (Exception ignored) {}
        });

        load.setOnAction(e -> {
            try { storage.load("data.bson"); } catch (Exception ignored) {}
            refresh();
        });

        VBox root = new VBox(5,
                type, name, speed, extra,
                new HBox(5, add, remove, save, load),
                listView);

        stage.setScene(new Scene(root, 300, 400));
        stage.show();
    }

    private void refresh() {
        listView.getItems().setAll(storage.getList());
    }
}
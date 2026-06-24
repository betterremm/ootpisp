import factory.TransportFactory;
import javafx.application.Application;
import model.*;
import plugin.PluginManager;
import plugin.ProcessorPluginManager;
import ui.App;

import java.nio.file.Path;

/**
 * Application entry: registers built-in transports, loads plugins, starts JavaFX UI.
 */
public class Main {

    public static void main(String[] args) throws Exception {

        TransportFactory.register("Car", 1,
                Car::new,
                sc -> new Car(sc.next(), sc.nextInt(), sc.nextInt()));

        TransportFactory.register("Train", 2,
                Train::new,
                sc -> new Train(sc.next(), sc.nextInt(), sc.nextInt()));

        TransportFactory.register("Plane", 3,
                Plane::new,
                sc -> new Plane(sc.next(), sc.nextInt(), sc.nextInt()));

        TransportFactory.register("Ship", 4,
                Ship::new,
                sc -> new Ship(sc.next(), sc.nextInt(), sc.nextInt()));

        Path pluginsDir = Path.of("plugins");

        PluginManager manager = PluginManager.getInstance();
        manager.loadDefaultDirectory();

        ProcessorPluginManager processorManager = ProcessorPluginManager.getInstance();
        processorManager.loadFromDirectory(pluginsDir);

        if (args.length > 0) {
            manager.loadJar(Path.of(args[0]));
            processorManager.loadJar(Path.of(args[0]));
        }

        Application.launch(App.class, args);
    }
}

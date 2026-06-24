package bicycle;

import bicycle.model.Bicycle;
import factory.TransportFactory;
import model.Transport;
import plugin.TransportPlugin;

import java.util.List;
import java.util.Scanner;

/**
 * Dynamic plugin that registers the Bicycle type in the transport hierarchy.
 */
public class BicyclePlugin implements TransportPlugin {

    private static final String TYPE = "Bicycle";
    private static final int ID = 10;

    @Override
    public String getPluginName() {
        return "Bicycle Transport Plugin";
    }

    @Override
    public void registerTypes() {
        TransportFactory.register(TYPE, ID,
                Bicycle::new,
                sc -> new Bicycle(sc.next(), sc.nextInt(), sc.nextInt()));
    }

    @Override
    public String getExtraFieldLabel() {
        return "Gears";
    }

    @Override
    public Transport create(String typeName, String name, int speed, int extra) {
        if (!TYPE.equals(typeName)) {
            throw new IllegalArgumentException("Unsupported type: " + typeName);
        }
        return new Bicycle(name, speed, extra);
    }

    @Override
    public List<String> getProvidedTypes() {
        return List.of(TYPE);
    }
}

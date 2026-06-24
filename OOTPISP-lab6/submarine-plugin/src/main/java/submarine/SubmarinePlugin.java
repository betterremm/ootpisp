package submarine;

import factory.TransportFactory;
import model.Transport;
import plugin.TransportPlugin;
import submarine.model.Submarine;

import java.util.List;

/**
 * Second sample plugin — adds Submarine to the water transport branch.
 */
public class SubmarinePlugin implements TransportPlugin {

    private static final String TYPE = "Submarine";
    private static final int ID = 11;

    @Override
    public String getPluginName() {
        return "Submarine Transport Plugin";
    }

    @Override
    public void registerTypes() {
        TransportFactory.register(TYPE, ID,
                Submarine::new,
                sc -> new Submarine(sc.next(), sc.nextInt(), sc.nextInt()));
    }

    @Override
    public String getExtraFieldLabel() {
        return "Max depth (m)";
    }

    @Override
    public Transport create(String typeName, String name, int speed, int extra) {
        if (!TYPE.equals(typeName)) {
            throw new IllegalArgumentException("Unsupported type: " + typeName);
        }
        return new Submarine(name, speed, extra);
    }

    @Override
    public List<String> getProvidedTypes() {
        return List.of(TYPE);
    }
}

import factory.TransportFactory;
import javafx.application.Application;
import model.*;
import ui.App;

public class Main {
    public static void main(String[] args) {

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

        Application.launch(App.class, args);
    }
}
package fr.imta.smartgrid.server;

import java.net.DatagramSocket;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.persistence.config.TargetServer;

import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;
import io.vertx.ext.web.handler.BodyHandler;

import static org.eclipse.persistence.config.PersistenceUnitProperties.*;

import fr.imta.smartgrid.model.SolarPanel;
import fr.imta.smartgrid.model.WindTurbine;

public class VertxServer {
    private Vertx vertx;
    private EntityManager db; // database object

    public VertxServer() {
        this.vertx = Vertx.vertx();

        // setup database connexion
        Map<String, String> properties = new HashMap<>();

        properties.put(LOGGING_LEVEL, "FINE");
        properties.put(CONNECTION_POOL_MIN, "1");

        properties.put(TARGET_SERVER, TargetServer.None);

        var emf = Persistence.createEntityManagerFactory("smart-grid", properties);
        db = emf.createEntityManager();
    }

    public void start() {
        Router router = Router.router(vertx);
        router.route().handler(BodyHandler.create());

        router.get("/hello").handler(new ExampleHandler(this.db)); //ok

        router.get("/grids").handler(new GridHandler(this.db)); //ok
        router.get("/grid/:id").handler(new GridHandler(this.db)); //ok
        router.get("/grid/:id/production").handler(new GridHandler(this.db)); // ok
        router.get("/grid/:id/consumption").handler(new GridHandler(this.db)); // ok

        router.get("/persons").handler(new PersonHandler(this.db)); //ok
        router.get("/person/:id").handler(new PersonHandler(this.db)); //ok
        router.post("/person/:id").handler(new PersonHandler(this.db)); // ok
        router.delete("/person/:id").handler(new PersonHandler(this.db)); // ok
        router.put("/person").handler(new PersonHandler(this.db)); // ok

        router.get("/sensor/:id").handler(new SensorHandler(this.db)); //ok
        router.get("/sensors/:kind").handler(new SensorHandler(this.db)); //ok
        
        router.get("/consumers").handler(new ConsumerHandler(this.db)); // ok
        router.get("/producers").handler(new ProducerHandler(this.db)); // ok
        
        router.post("/sensor/:id").handler(new SensorHandler(this.db)); // MANQUE persistent de consumer (problème d'import de consumer je crois)
        
        router.get("/measurement/:id").handler(new MeasurementHandler(this.db)); //ok
        router.get("/measurement/:id/values").handler(new MeasurementHandler(this.db));

        router.post("/ingress/windturbine").handler(new WindturbineHandler(this.db)); // ne crée rien si la measure n'existe pas

        //UDP12345 plus bas
        
        // start the server
        vertx.createHttpServer().requestHandler(router).listen(8080).onFailure(e -> e.printStackTrace());

        //DatagramSocket socket = (DatagramSocket) vertx.createDatagramSocket();
        //socket.handler(new SolarPanelHandler(this.db));
        //socket.listen(12345, "0.0.0.0");
        System.out.println("Server started, cool");
    }

    public static void main(String[] args) {
        new VertxServer().start();
    }
}

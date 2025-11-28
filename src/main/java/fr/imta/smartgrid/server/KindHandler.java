package fr.imta.smartgrid.server;

import fr.imta.smartgrid.model.EVCharger;
import fr.imta.smartgrid.model.Sensor;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import jakarta.persistence.EntityManager;
import java.util.List;

public class KindHandler implements Handler<RoutingContext> {
    EntityManager db;

    public KindHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        String kind = event.pathParam("kind"); // ex: "EVCharger"
        List<Integer> ids;

        switch (kind) {
            case "SolarPanel":
                ids = db.createQuery("SELECT s.id FROM SolarPanel s", Integer.class).getResultList();
                break;
            case "WindTurbine":
                ids = db.createQuery("SELECT s.id FROM WindTurbine s", Integer.class).getResultList();
                break;
            case "EVCharger":
                ids = db.createQuery("SELECT s.id FROM EVCharger s", Integer.class).getResultList();
                break;
            default:
                event.response().setStatusCode(400).end("Invalid kind");
                return;
        }

        event.json(ids);
    }
    
}

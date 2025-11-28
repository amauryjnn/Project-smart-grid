package fr.imta.smartgrid.server;

import java.util.ArrayList;
import java.util.List;

import fr.imta.smartgrid.model.Consumer;
import fr.imta.smartgrid.model.EVCharger;
import fr.imta.smartgrid.model.Grid;
import fr.imta.smartgrid.model.Sensor;
import fr.imta.smartgrid.model.Producer;
import io.vertx.core.Handler;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import jakarta.persistence.EntityManager;

public class ProducerHandler implements Handler<RoutingContext> {
    EntityManager db;

    public ProducerHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        String method = event.request().method().name();

        if (method.equals("GET") && event.currentRoute().getName().equals("/producers")){
            //event.end("No implemented");
            List<Integer> ids = (List<Integer>) db.createNativeQuery("SELECT id FROM producer").getResultList();
            
            List<JsonObject> jsonList = new ArrayList<>();

            for (Integer id : ids) {
                Sensor s = (Sensor) db.find(Sensor.class, id);

                JsonObject localJson = s.toJson();
                //System.out.println("localJson: " + localJson.toString());
                jsonList.add(localJson);
            }
            JsonArray result = new JsonArray(jsonList);

            event.json(result);
        }
    }
}

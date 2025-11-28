package fr.imta.smartgrid.server;

import fr.imta.smartgrid.model.EVCharger;
import fr.imta.smartgrid.model.Grid;
import fr.imta.smartgrid.model.Sensor;

import java.util.ArrayList;
import java.util.List;

import javax.naming.spi.DirStateFactory;

import fr.imta.smartgrid.model.Consumer;
import io.vertx.core.Handler;
import io.vertx.core.json.Json;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import jakarta.persistence.EntityManager;
//import jdk.vm.ci.meta.Local; // bug avec grav ?

public class ConsumerHandler implements Handler<RoutingContext> {
    EntityManager db;

    public ConsumerHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        String method = event.request().method().name();

        if (method.equals("GET") && event.currentRoute().getName().equals("/consumers")){
            //event.end("No implemented");
            List<Integer> ids = (List<Integer>) db.createNativeQuery("SELECT id FROM consumer").getResultList();

            List<JsonObject> jsonList = new ArrayList<>();

            for (Integer id : ids) {
                Sensor s = (Sensor) db.find(Sensor.class, id);

                JsonObject localJson = s.toJson();
                jsonList.add(localJson);
            }
            JsonArray result = new JsonArray(jsonList);
            event.json(result);
        }
    }
}

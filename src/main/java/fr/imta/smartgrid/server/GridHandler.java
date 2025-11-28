package fr.imta.smartgrid.server;

import java.util.List;

import fr.imta.smartgrid.model.EVCharger;
import fr.imta.smartgrid.model.Grid;
import fr.imta.smartgrid.model.Sensor;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import jakarta.persistence.EntityManager;

public class GridHandler implements Handler<RoutingContext> {
    EntityManager db;

    public GridHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        String method = event.request().method().name();
        
        if (method.equals("GET") && event.currentRoute().getName().equals("/grids")){
            List<Integer> ids = (List<Integer>) db.createNativeQuery("SELECT id FROM grid").getResultList();
            event.json(ids);
        }


        if (method.equals("GET") && event.currentRoute().getName().equals("/grid/:id")){
            int id = Integer.parseInt(event.pathParam("id"));
            Grid g = (Grid) db.find(Grid.class, id);

            if (g == null) {
                event.response().setStatusCode(404).end("Person not found");
                return;
            }else{
                event.json(g.toJson());
            }

        }

        if (method.equals("GET") && event.currentRoute().getName().equals("/grid/:id/production")){
            int id = Integer.parseInt(event.pathParam("id"));

            double totalEnergyProduced = (Double) db.createNativeQuery(
                "SELECT sum(s.max) FROM Measurement as m2 JOIN " +
                "(SELECT DISTINCT m.id, max(d.value) FROM Datapoint as d JOIN Measurement as m ON m.id = d.measurement" +
                " JOIN Producer as p ON p.id = m.sensor WHERE m.name = 'total_energy_produced' GROUP BY m.id" +
                ") as s ON m2.id = s.id"
            ).getSingleResult();

            event.json(totalEnergyProduced);
        }

        if (method.equals("GET") && event.currentRoute().getName().equals("/grid/:id/consumption")){
            double totalEnergyConsumed = (Double) db.createNativeQuery(
                "SELECT sum(s.max) FROM Measurement as m2 JOIN " +
                "(SELECT DISTINCT m.id, max(d.value) FROM Datapoint as d JOIN Measurement as m ON m.id = d.measurement" +
                " JOIN Consumer as p ON p.id = m.sensor WHERE m.name = 'total_energy_consumed' GROUP BY m.id" +
                ") as s ON m2.id = s.id"
            ).getSingleResult();

            event.json(totalEnergyConsumed);
        }

        

    }
    
}

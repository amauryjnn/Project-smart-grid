package fr.imta.smartgrid.server;

import fr.imta.smartgrid.model.EVCharger;
import fr.imta.smartgrid.model.Measurement;
import fr.imta.smartgrid.model.Sensor;
import io.vertx.core.Handler;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import jakarta.persistence.EntityManager;
import java.util.List;

public class MeasurementHandler implements Handler<RoutingContext> {
    EntityManager db;

    public MeasurementHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        
        String method = event.request().method().name();

        if (method.equals("GET") && event.currentRoute().getName().equals("/measurement/:id")){
            
            Integer id = Integer.valueOf(event.pathParam("id"));

            Measurement m = (Measurement) db.find(Measurement.class, id);
            if (m == null){
                event.fail(404);
            }else{
                event.json(m.toJson());
            }
        }

        if (method.equals("GET") && event.currentRoute().getName().equals("/measurement/:id/values")){
            
            Integer id = Integer.valueOf(event.pathParam("id"));

            Measurement m = (Measurement) db.find(Measurement.class, id);
            if (m == null){
                event.fail(404);
            }else{

                long from = 0;
                long to = 2147483646L;
                String fromParam = event.request().getParam("from");
                String toParam = event.request().getParam("to");
                if (fromParam != null) {
                    try { from = Long.parseLong(fromParam); } catch (NumberFormatException ignored) {}
                }
                if (toParam != null) {
                    try { to = Long.parseLong(toParam); } catch (NumberFormatException ignored) {}
                }

                // Requête pour récupérer les datapoints associés à cette measurement et dans l'intervalle
                List<Object[]> datapoints = db.createQuery(
                    "SELECT d.timestamp, d.value FROM DataPoint d WHERE d.measurement.id = :mid AND d.timestamp >= :from AND d.timestamp <= :to ORDER BY d.timestamp ASC"
                )
                .setParameter("mid", id)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();

                JsonArray values = new JsonArray();
                for (Object[] row : datapoints) {
                    values.add(new JsonObject()
                        .put("timestamp", ((Number)row[0]).longValue())
                        .put("value", ((Number)row[1]).doubleValue())
                    );
                }

                JsonObject result = new JsonObject()
                    .put("sensor_id", m.getSensor().getId())
                    .put("measurement_id", m.getId())
                    .put("values", values);

                event.json(result);

            }
        }
    }
}

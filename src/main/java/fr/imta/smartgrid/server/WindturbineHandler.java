package fr.imta.smartgrid.server;

import java.util.List;

import javax.xml.crypto.Data;

//import org.checkerframework.checker.units.qual.m;

import fr.imta.smartgrid.model.DataPoint;
import fr.imta.smartgrid.model.EVCharger;
import fr.imta.smartgrid.model.Measurement;
import fr.imta.smartgrid.model.Sensor;
import io.vertx.core.Handler;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import jakarta.persistence.EntityManager;

public class WindturbineHandler implements Handler<RoutingContext> {
    EntityManager db;

    public WindturbineHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        String method = event.request().method().name();

        if (method.equals("POST") && event.currentRoute().getName().equals("/ingress/windturbine")){

            try{
                db.getTransaction().begin();

                JsonObject json_data = new JsonObject(event.body().asString());
                System.err.println("########## POST WINDTURBINE ##########");
                System.err.println(json_data.encodePrettily());

                // Calcul de total_ernegy_produced ?
                if (db.find(Sensor.class, json_data.getInteger("windturbine")) == null) {
                    event.fail(404);
                    return;
                }else{
                    Sensor sensor = db.find(Sensor.class, json_data.getInteger("windturbine"));
                    List<Measurement> measurements = sensor.getMeasurements();
                    
                    JsonObject data = json_data.getJsonObject("data"); // speed and power
                    
                    //new_measurement.setDatapoints(datapoints);(json_data.getInteger("timestamp"));
                    
                    //json_data.getInteger("timestamp");

                    for (Measurement measurement : measurements) {
                        if (measurement.getName().equals("speed")){
                            DataPoint new_datapoint = new DataPoint();
                            new_datapoint.setValue(data.getDouble("speed"));
                            new_datapoint.setTimestamp(json_data.getInteger("timestamp"));
                            new_datapoint.setMeasurement(measurement);

                            List<DataPoint> datapoints = measurement.getDatapoints();
                            datapoints.add(new_datapoint);
                            measurement.setDatapoints(datapoints);

                            db.persist(new_datapoint);
                            db.persist(measurement);
                        }

                        if (measurement.getName().equals("power")){
                            DataPoint new_datapoint = new DataPoint();
                            new_datapoint.setValue(data.getDouble("power"));
                            new_datapoint.setTimestamp(json_data.getInteger("timestamp"));
                            new_datapoint.setMeasurement(measurement);

                            List<DataPoint> datapoints = measurement.getDatapoints();
                            datapoints.add(new_datapoint);
                            measurement.setDatapoints(datapoints);

                            db.persist(new_datapoint);
                            db.persist(measurement);
                        }

                        if (measurement.getName().equals("total_energy_produced")){
                            DataPoint new_datapoint = new DataPoint();

                            Double last_total_energy_produced = db.createQuery("SELECT dp.value FROM DataPoint dp WHERE dp.measurement.id = :measurementId ORDER BY dp.timestamp DESC", Double.class)
                                    .setParameter("measurementId", measurement.getId())
                                    .getSingleResult();

                            new_datapoint.setValue(last_total_energy_produced + (data.getDouble("power")/60)); // 60s entre deux datapoints (toujours)
                            new_datapoint.setTimestamp(json_data.getInteger("timestamp"));
                            new_datapoint.setMeasurement(measurement);

                            List<DataPoint> datapoints = measurement.getDatapoints();
                            datapoints.add(new_datapoint);
                            measurement.setDatapoints(datapoints);

                            db.persist(new_datapoint);
                            db.persist(measurement);
                        }
                    }

                    db.persist(sensor);
                }

                JsonObject response = new JsonObject();
                response.put("status", "success");
                event.json(response);

                db.getTransaction().commit();
                event.fail(200);

            }catch (Exception e) {
                if (db.getTransaction().isActive()) {
                        db.getTransaction().rollback();
                }
                event.fail(404);
            }

        }
    }
    
}

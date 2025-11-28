
/*package fr.imta.smartgrid.server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.security.Timestamp;
import java.sql.Time;
import java.util.List;

import javax.xml.crypto.Data;

import org.checkerframework.checker.units.qual.m;

import fr.imta.smartgrid.model.DataPoint;
import fr.imta.smartgrid.model.EVCharger;
import fr.imta.smartgrid.model.Measurement;
import fr.imta.smartgrid.model.Sensor;
import io.vertx.core.Handler;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import jakarta.persistence.EntityManager;

import java.net.DatagramSocket;
import io.vertx.core.datagram.DatagramPacket;


public class SolarPanelHandler implements Handler<RoutingContext> {
    EntityManager db;

    public SolarPanelHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(DatagramPacket packet) {
        try{
            String inputLine = packet.data().toString();

            String[] parts = inputLine.split(":");
            Integer id = Integer.parseInt(parts[0]);
            Double temperature = Double.parseDouble(parts[1]);
            Double power = Double.parseDouble(parts[2]);
            long timestamp = Long.parseLong(parts[3]);

            Sensor sensor = db.find(Sensor.class, id);

            List<Measurement> measurements = sensor.getMeasurements();

            for (Measurement measurement : measurements) {
                if (measurement.getName().equals("temperature")) {
                    DataPoint new_datapoint = new DataPoint();
                    new_datapoint.setValue(temperature);
                    new_datapoint.setTimestamp(timestamp);
                    new_datapoint.setMeasurement(measurement);

                    List<DataPoint> datapoints = measurement.getDatapoints();
                    datapoints.add(new_datapoint);
                    measurement.setDatapoints(datapoints);

                    db.persist(new_datapoint);
                    db.persist(measurement);

                }
                if (measurement.getName().equals("power")) {
                    DataPoint new_datapoint = new DataPoint();
                    new_datapoint.setValue(power);
                    new_datapoint.setTimestamp(timestamp);
                    new_datapoint.setMeasurement(measurement);

                    List<DataPoint> datapoints = measurement.getDatapoints();
                    datapoints.add(new_datapoint);
                    measurement.setDatapoints(datapoints);

                    db.persist(new_datapoint);
                    db.persist(measurement);
                }

                if (measurement.getName().equals("total_energy_produced")) {
                    DataPoint new_datapoint = new DataPoint();

                    Double last_total_energy_produced = db.createQuery("SELECT dp.value FROM DataPoint dp WHERE dp.measurement.id = :measurementId ORDER BY dp.timestamp DESC", Double.class)
                                    .setParameter("measurementId", measurement.getId())
                                    .getSingleResult();

                    new_datapoint.setValue(last_total_energy_produced + (power / 60)); // Les mesure toute les 60s
                    new_datapoint.setTimestamp(timestamp);
                    new_datapoint.setMeasurement(measurement);

                    List<DataPoint> datapoints = measurement.getDatapoints();
                    datapoints.add(new_datapoint);
                    measurement.setDatapoints(datapoints);

                    db.persist(new_datapoint);
                    db.persist(measurement);
                }
            }

            db.persist(sensor);
            //event.fail(200);

        }catch (Exception e) {
            if (db.getTransaction().isActive()) {
                        db.getTransaction().rollback();
            }
            //event.fail(404);
        }
    }
    
}*/

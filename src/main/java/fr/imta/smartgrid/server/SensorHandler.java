package fr.imta.smartgrid.server;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import fr.imta.smartgrid.model.EVCharger;
import fr.imta.smartgrid.model.Grid;
import fr.imta.smartgrid.model.Person;
import fr.imta.smartgrid.model.Producer;
import fr.imta.smartgrid.model.Sensor;
import fr.imta.smartgrid.model.SolarPanel;
import fr.imta.smartgrid.model.WindTurbine;
import io.vertx.core.Handler;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import jakarta.persistence.EntityManager;

public class SensorHandler implements Handler<RoutingContext> {
    EntityManager db;

    public SensorHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        String method = event.request().method().name();

        if (method.equals("GET") && event.currentRoute().getName().equals("/sensor/:id")){
            int id = Integer.parseInt(event.pathParam("id"));
            Sensor s = (Sensor) db.find(Sensor.class, id);

            if (s == null) {
                event.response().setStatusCode(404).end("Person not found");
                return;
            }
            event.json(s.toJson());
        }

        if (method.equals("GET") && event.currentRoute().getName().equals("/sensors/:kind")){
            String kind = event.pathParam("kind");

            List<Integer> ids = new ArrayList<>();
            
            if (kind.equals("SolarPanel")) {
                ids = db.createNativeQuery("SELECT id FROM solar_panel").getResultList();
            } else if (kind.equals("WindTurbine")) {
                ids = db.createNativeQuery("SELECT id FROM wind_turbine").getResultList();
            } else if (kind.equals("EVCharger")) {
                ids = db.createNativeQuery("SELECT id FROM ev_charger").getResultList();
            }
            
            
            JsonArray json_result = new JsonArray(ids);
            
            event.json(json_result);
        }

        if (method.equals("POST") && event.currentRoute().getName().equals("/sensor/:id")){
            //System.out.println("########## POST SENSOR ##########");
            int id = Integer.parseInt(event.pathParam("id"));


            //System.out.println("##### OK1 #####");
            Sensor old_sensor = db.find(Sensor.class, id); // if null => create ?
            if (old_sensor == null){
                event.fail(404);
            }else{
                //System.out.println("##### OK2 #####");
                try {
                    //System.out.println("##### OK3 #####");
                    db.getTransaction().begin();

                    JsonObject json_new_sensor_data = new JsonObject(event.body().asString());
                    for (String key : new ArrayList<>(json_new_sensor_data.fieldNames())) {
                        if (json_new_sensor_data.getValue(key) == null) {
                            json_new_sensor_data.remove(key);
                        }
                    }
                    //System.out.println(json_new_sensor_data.toString());

                    //name, description, power_source, max_power, height, blade_length, type, voltage, maxAmp
                    // For all sensors
                    if (json_new_sensor_data.containsKey("name")) {
                        old_sensor.setName(json_new_sensor_data.getString("name"));
                    }
                    if (json_new_sensor_data.containsKey("description")) {
                        old_sensor.setDescription(json_new_sensor_data.getString("description"));
                    }
                    if (json_new_sensor_data.containsKey("owners")){
                        List<Person> old_owners = old_sensor.getOwners();

                        JsonArray owners_ids = json_new_sensor_data.getJsonArray("owners");
                        List<Person> new_owners = new ArrayList<>();
                        for (int i = 0; i < owners_ids.size(); i++) {
                            int owner_id = owners_ids.getInteger(i);
                            Person owner = db.find(Person.class, owner_id);
                            if (owner != null) {
                                new_owners.add(owner);
                            }
                        }

                        for (Person old_owner : old_owners) {
                            if (!new_owners.contains(old_owner)) {
                                // Si l'ancien owner n'est pas dans la nouvelle liste, on le retire
                                old_owner.getSensors().remove(old_sensor);
                                db.persist(old_owner);
                            }
                        }
                        old_sensor.setOwners(new_owners); // Met à jour les owners du sensor
                        for (Person new_owner : new_owners) {
                            if (!new_owner.getSensors().contains(old_sensor)) {
                                new_owner.getSensors().add(old_sensor);
                                db.persist(new_owner);
                            }
                        }
                    }

                    // For producers
                    if (old_sensor instanceof Producer) {
                        //System.out.println("##### OK3.1 #####");
                        if (json_new_sensor_data.containsKey("powerSource")) {
                            ((Producer) old_sensor).setPowerSource(json_new_sensor_data.getString("powerSource"));
                            //System.out.println("Now max power is: " + ((Producer) old_sensor).getMaxPower());
                        }
                        db.persist(((Producer) old_sensor));
                    }

                    if (old_sensor instanceof Consumer) {
                        //System.out.println("##### OK3.2 #####");
                        if (json_new_sensor_data.containsKey("max_power")) {
                            //((Consumer) old_sensor).setMaxPower(json_new_sensor_data.getDouble("max_power"));
                        }
                        db.persist(((Consumer) old_sensor));
                    }
                    
                    // Solar Panel
                    if (old_sensor instanceof SolarPanel) {
                        if (json_new_sensor_data.containsKey("efficiency")) {
                            ((SolarPanel) old_sensor).setEfficiency(json_new_sensor_data.getFloat("efficiency"));
                        }
                        db.persist(((SolarPanel) old_sensor));
                    }

                    // Wind Turbine
                    if (old_sensor instanceof WindTurbine) {
                        if (json_new_sensor_data.containsKey("height")) {
                            ((WindTurbine) old_sensor).setHeight(json_new_sensor_data.getDouble("height"));
                        }
                        if (json_new_sensor_data.containsKey("blade_length")) {
                            ((WindTurbine) old_sensor).setBladeLength(json_new_sensor_data.getDouble("blade_length"));
                        }
                        db.persist(((WindTurbine) old_sensor));
                    }

                    // EV Charger
                    if (old_sensor instanceof EVCharger) {
                        //System.out.println("##### OK3.3 #####");
                        if (json_new_sensor_data.containsKey("type")) {
                            ((EVCharger) old_sensor).setType(json_new_sensor_data.getString("type"));
                        }
                        if (json_new_sensor_data.containsKey("voltage")) {
                            ((EVCharger) old_sensor).setVoltage(json_new_sensor_data.getInteger("voltage").intValue());
                        }
                        if (json_new_sensor_data.containsKey("maxAmp")) {
                            ((EVCharger) old_sensor).setMaxAmp(json_new_sensor_data.getInteger("maxAmp").intValue());
                        }
                        db.persist(((EVCharger) old_sensor));
                    }

                    // Upload and finish the post
                    db.persist(old_sensor);
                    db.getTransaction().commit();
                    event.fail(200);

                }catch (Exception e) {
                    if (db.getTransaction().isActive()) {
                        db.getTransaction().rollback();
                    }
                    event.fail(500);
                }
            }
        }
    }
}

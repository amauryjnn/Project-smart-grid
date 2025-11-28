package fr.imta.smartgrid.server;

import java.util.List;

import fr.imta.smartgrid.model.EVCharger;
import fr.imta.smartgrid.model.Grid;
import fr.imta.smartgrid.model.Person;
import fr.imta.smartgrid.model.Sensor;
import io.vertx.core.Handler;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;

public class PersonHandler implements Handler<RoutingContext> {
    EntityManager db;

    public PersonHandler(EntityManager db) {
        this.db = db;
    }

    @Override
    public void handle(RoutingContext event) {
        String method = event.request().method().name();

        if (method.equals("GET") && event.currentRoute().getName().equals("/persons")){
            List<Integer> ids = (List<Integer>) db.createNativeQuery("SELECT id FROM person").getResultList();
            JsonArray ids_jsonarray = new JsonArray();
            for (Integer id : ids) {
                ids_jsonarray.add(id);
            }
            event.json(ids);
        }

        // ok
        if (method.equals("GET") && event.currentRoute().getName().equals("/person/:id")){
            
            Integer id = Integer.valueOf(event.pathParam("id"));

            Person p = (Person) db.find(Person.class, id);
            if (p == null){
                event.fail(404);
            }else{
                event.json(p.toJson());
            }
        }

        // A tester ...
        if (method.equals("POST") && event.currentRoute().getName().equals("/person/:id")){
            //System.out.println("##### OK0 #####");
            //System.out.println("We received these query parameters: " + event.queryParams());
            //System.out.println("We have these path params: " + event.pathParams());
            //System.out.println("We received this body: " + event.body().asString());

            Integer id = Integer.valueOf(event.pathParam("id"));

            Person old_person = db.find(Person.class, id); // if null => create*
            if (old_person == null){
                event.fail(404);
            }else{
                //System.out.println("##### OK1 #####");
                try {
                    //System.out.println("##### OK2 #####");
                    db.getTransaction().begin();
                    JsonObject json_old_person = old_person.toJson();

                    //System.out.println("##### OK2.1 #####");


                    //System.out.println("##### OK2.2 #####");
                    JsonObject json_new_person_data = new JsonObject(event.body().asString()); // A vérifier ...
                    for (String key : new ArrayList<>(json_new_person_data.fieldNames())) {
                        if (json_new_person_data.getValue(key) == null) {
                            json_new_person_data.remove(key);
                        }
                    }

                    //System.out.println("json_new_person_data: " + json_new_person_data.toString());

                    //System.out.println("##### OK2.3 #####");

                    //System.out.println("OK1");
                    if (json_new_person_data.containsKey("first_name")){
                        //json_old_person.put("first_name", json_new_person_data.getValue("first_name"));
                        old_person.setFirstName(json_new_person_data.getString("first_name"));
                    }
                    //System.out.println("OK2");
                    if (json_new_person_data.containsKey("last_name")){
                        //json_old_person.put("last_name", json_new_person_data.getValue("last_name"));
                        old_person.setLastName(json_new_person_data.getString("last_name"));
                    }
                    //System.out.println("OK3");
                    if (json_new_person_data.containsKey("grid") && json_new_person_data.getInteger("grid") != null){
                        Grid old_g = old_person.getGrid();
                        //System.out.println(" OK3.1");
                        Grid new_g = db.find(Grid.class, json_new_person_data.getInteger("grid"));
                        //System.out.println(" OK3.2");
                        if (new_g == null){
                            event.fail(404);
                        }else{
                            //System.out.println(" OK3.3");
                            List<Person> old_g_persons = old_g.getPersons();
                            old_g_persons.remove(old_person);
                            old_g.setPersons(old_g_persons);
                            List<Person> new_g_persons = new_g.getPersons();
                            new_g_persons.remove(old_person);
                            new_g_persons.add(old_person);
                            old_person.setGrid(new_g);

                            db.persist(old_g);
                            db.persist(new_g);
                        }
                    }
                    //System.out.println("OK4");
                    if (json_new_person_data.containsKey("owned_sensors")){
                        List<Sensor> old_sensors = old_person.getSensors();
                        JsonArray json_new_sensors = (JsonArray) json_new_person_data.getJsonArray("owned_sensors");
                        List<Sensor> new_sensors = new ArrayList<>();
                        for (int i = 0; i < json_new_sensors.size(); i++) {
                            Sensor s = db.find(Sensor.class, json_new_sensors.getInteger(i));
                            if (s == null){
                                event.fail(404);
                            }else{
                                new_sensors.add(s);
                            }
                        }

                        for (Sensor s: old_sensors){
                            List<Person> owners = s.getOwners();
                            owners.remove(old_person);
                            s.setOwners(owners);
                        }
                        for (Sensor s: new_sensors){
                            List<Person> owners = s.getOwners();
                            if (!owners.contains(old_person)) {
                                owners.add(old_person);
                            }
                            s.setOwners(owners);
                        }
                        old_person.setSensors(new_sensors);

                        for (Sensor s: old_sensors){
                            db.persist(s);
                        }
                        for (Sensor s: new_sensors){
                            db.persist(s);
                        }
                    }
                    
                    //json_old_person et pas old_person
                    db.persist(old_person);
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

        if (method.equals("DELETE") && event.currentRoute().getName().equals("/person/:id")){
            
            Integer id = Integer.valueOf(event.pathParam("id"));

            Person p = (Person) db.find(Person.class, id);
            if (p == null){
                event.fail(404);
            }else{
                Grid g = p.getGrid();
                List<Sensor> sensors = p.getSensors();

                if (g != null){
                    List<Person> persons = g.getPersons();
                    persons.remove(p);
                    g.setPersons(persons);
                }

                for (Sensor s: sensors){
                    List<Person> owners = s.getOwners();
                    owners.remove(p);
                    s.setOwners(owners);
                }

                try {
                    db.getTransaction().begin();
                    db.remove(p);
                    db.persist(g);
                    for (Sensor s: sensors){
                        db.persist(s);
                    }
                    db.getTransaction().commit();
                    event.fail(200); // noralement pas event.fail(200) mais event.???(200) (success ?)
                } catch (Exception e) {
                    if (db.getTransaction().isActive()) {
                        db.getTransaction().rollback();
                    }
                    event.fail(500);
                }
            }
        }

        // A tester (nottament les return 200, 404, 500)
        if (method.equals("PUT")){
            // expects a JSON formatted payload that contains grid/first_name/last_name, owned_servor is optional
            try {
                JsonObject json_new_person_data = event.body().asJsonObject();
                
                //System.out.println("##################");
                //System.out.println(json_new_person_data.toString());
                
                Person new_person = new Person();
                //System.out.println("##### NULL #####");
                if (json_new_person_data == null){
                    event.fail(400);
                }
                //System.out.println("##### FIRSTNAME #####");
                if (json_new_person_data.containsKey("first_name") == true){
                    //System.out.println(json_new_person_data.getString("first_name"));
                    new_person.setFirstName(json_new_person_data.getString("first_name"));
                }else{
                    event.fail(500);
                    return;
                }
                //System.out.println("##### LASTNAME #####");
                if (json_new_person_data.containsKey("last_name") == true){
                    new_person.setLastName(json_new_person_data.getString("last_name"));
                    //System.out.println(json_new_person_data.getString("last_name"));
                }else{
                    event.fail(500);
                    return;
                }
                //System.out.println("##### GRID #####");
                if (json_new_person_data.containsKey("grid") == true){
                    new_person.setGrid(db.find(Grid.class, json_new_person_data.getInteger("grid")));
                    //System.out.println(json_new_person_data.getString("grid"));
                }else{
                    event.fail(500);
                    return;
                }
                //System.out.println("##### OWNED_SENSORS #####");
                if (json_new_person_data.containsKey("owned_sensors") == true){
                    
                    JsonArray owned_sensors_array = json_new_person_data.getJsonArray("owned_sensors");

                    List<Integer> owned_sensors_id = new ArrayList<>();
                    for (int i = 0; i < owned_sensors_array.size(); i++) {
                        owned_sensors_id.add(owned_sensors_array.getInteger(i));
                    }
                    //System.out.println("owned_sensors_id: " + owned_sensors_id);

                    List<Sensor> owned_sensors = new ArrayList<>();
                    for (Integer id: owned_sensors_id){
                        Sensor s = (Sensor) db.find(Sensor.class, id);
                        if (s == null){
                            //System.out.println("Sensor " + id + " not found");
                            event.fail(404);
                        }
                        owned_sensors.add(s);
                    }
                    new_person.setSensors(owned_sensors);
                }

                // Chargement de la grille
                Grid g = (Grid) db.find(Grid.class, json_new_person_data.getInteger("grid"));
                if (g == null){
                    //System.out.println("Grid " + json_new_person_data.getInteger("grid") + " not found");
                    event.fail(404);
                }
                List<Person> grid_persons = g.getPersons();
                grid_persons.add(new_person);
                g.setPersons(grid_persons);

                // Chargement des sensors
                List<Sensor> owned_sensors = new_person.getSensors();
                for (Sensor s: owned_sensors){
                    List<Person> owners = s.getOwners();
                    if (!owners.contains(new_person)) {
                        owners.add(new_person);
                    }
                    s.setOwners(owners);
                    
                }
                
                db.getTransaction().begin();
                db.persist(new_person);
                db.persist(g);
                for (Sensor s: owned_sensors){
                    db.persist(s);
                }
                db.getTransaction().commit();
                event.fail(200);
                
                JsonObject json_of_id = new JsonObject();
                json_of_id.put("id", new_person.getId());
                event.json(json_of_id);

            } catch (Exception e){
                if (db.getTransaction().isActive()) {
                    db.getTransaction().rollback();
                }
                event.fail(500);
            }
        }
    }
}

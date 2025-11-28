package fr.imta.smartgrid.model;

import java.awt.image.DataBuffer;
import java.util.ArrayList;
import java.util.List;

import io.vertx.core.json.JsonObject;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "sensor")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Sensor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;

    private String description;

    @ManyToOne
    @JoinColumn(name = "grid")
    private Grid grid;

    @ManyToMany(mappedBy = "sensors")
    private List<Person> owners = new ArrayList<>();

    @OneToMany(mappedBy = "sensor")
    private List<Measurement> measurements = new ArrayList<>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Grid getGrid() {
        return grid;
    }

    public void setGrid(Grid grid) {
        this.grid = grid;
    }

    public List<Person> getOwners() {
        return owners;
    }

    public void setOwners(List<Person> owners) {
        this.owners = owners;
    }

    public List<Measurement> getMeasurements() {
        return measurements;
    }

    public void setMeasurements(List<Measurement> measurements) {
        this.measurements = measurements;
    }

    public JsonObject toJson(){
        JsonObject result = new JsonObject();
        result.put("id", id);
        result.put("name", name);
        result.put("description", description);
        result.put("kind", this.getClass().getSimpleName()); // C'est vrai ça ?
        if (this.grid != null) {
            result.put("grid", grid.getId());
        } else {
            result.put("grid", null); // ou une autre valeur par défaut
        }


        List<Integer> measurementIds = new ArrayList<>();
        for (Measurement m : measurements) {
            measurementIds.add(m.getId());
        }
        result.put("available_measurements", measurementIds);

        List<Integer> ownerIds = new ArrayList<>();
        for (Person o : owners) {
            ownerIds.add(o.getId());
        }
        result.put("owners", ownerIds);

        // Champs spécifiques selon le type de capteur
        if (this instanceof fr.imta.smartgrid.model.WindTurbine) {
            WindTurbine wt = (WindTurbine) this;
            result.put("power_source", "wind");
            result.put("height", wt.getHeight());
            result.put("blade_length", wt.getBladeLength());
        } else if (this instanceof fr.imta.smartgrid.model.EVCharger) {
            EVCharger ev = (EVCharger) this;
            result.put("max_power", ev.getMaxPower());
            result.put("type", ev.getType());
            result.put("maxAmp", ev.getMaxAmp());
            result.put("voltage", ev.getVoltage());
        } else if (this instanceof fr.imta.smartgrid.model.SolarPanel) {
            SolarPanel sp = (SolarPanel) this;
            result.put("power_source", "solar");
            result.put("efficiency", sp.getEfficiency());
        }
        // Ajoute d'autres types ici si besoin

        return result;
    }

    
}

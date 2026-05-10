import java.util.ArrayList;
import java.util.List;

interface CommandCentre {
    void requestTakeoff(Aircraft aircraft);
    void requestLanding(Aircraft aircraft);
}

class AirTrafficControl implements CommandCentre {
    private List<Runway> runways = new ArrayList<>();
    private List<Aircraft> aircrafts = new ArrayList<>();
    
    public void addRunway(Runway runway) {
        runways.add(runway);
        runway.setCommandCentre(this);
    }
    
    public void addAircraft(Aircraft aircraft) {
        aircrafts.add(aircraft);
        aircraft.setCommandCentre(this);
    }
    
    @Override
    public void requestTakeoff(Aircraft aircraft) {
        System.out.println("Диспетчер: " + aircraft.getName() + " запитує зліт");
        for (Runway runway : runways) {
            if (runway.isAvailable()) {
                runway.setAvailable(false);
                System.out.println("Диспетчер: Смуга " + runway.getId() + " призначена для зльоту");
                aircraft.takeoff();
                return;
            }
        }
        System.out.println("Диспетчер: Всі смуги зайняті. Чекайте");
    }
    
    @Override
    public void requestLanding(Aircraft aircraft) {
        System.out.println("Диспетчер: " + aircraft.getName() + " запитує посадку");
        for (Runway runway : runways) {
            if (runway.isAvailable()) {
                runway.setAvailable(false);
                System.out.println("Диспетчер: Смуга " + runway.getId() + " призначена для посадки");
                aircraft.land();
                return;
            }
        }
        System.out.println("Диспетчер: Всі смуги зайняті. Чекайте");
    }
}

class Aircraft {
    private String name;
    private CommandCentre commandCentre;
    
    public Aircraft(String name) {
        this.name = name;
    }
    
    public void setCommandCentre(CommandCentre centre) {
        this.commandCentre = centre;
    }
    
    public String getName() { return name; }
    
    public void requestTakeoff() {
        System.out.println(name + ": Запит на зліт");
        commandCentre.requestTakeoff(this);
    }
    
    public void requestLanding() {
        System.out.println(name + ": Запит на посадку");
        commandCentre.requestLanding(this);
    }
    
    public void takeoff() {
        System.out.println(name + ": ЗЛІТАЮ!");
    }
    
    public void land() {
        System.out.println(name + ": ПРИЗЕМЛИВСЯ!");
    }
}

class Runway {
    private String id;
    private boolean isAvailable;
    private CommandCentre commandCentre;
    
    public Runway(String id) {
        this.id = id;
        this.isAvailable = true;
    }
    
    public void setCommandCentre(CommandCentre centre) {
        this.commandCentre = centre;
    }
    
    public String getId() { return id; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
}

public class Task2_Mediator {
    public static void main(String[] args) {
        System.out.println("=== ЗАВДАННЯ 2: Посередник ===\n");
        
        AirTrafficControl atc = new AirTrafficControl();
        
        Runway runway1 = new Runway("01L");
        Runway runway2 = new Runway("02R");
        atc.addRunway(runway1);
        atc.addRunway(runway2);
        
        Aircraft boeing = new Aircraft("Boeing 737");
        Aircraft airbus = new Aircraft("Airbus A320");
        atc.addAircraft(boeing);
        atc.addAircraft(airbus);
        
        boeing.requestTakeoff();
        airbus.requestLanding();
        
        System.out.println("\n✅ Літаки та смуги не знають один про одного!");
    }
}
import java.util.Arrays;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicBoolean;

class TrafficController {
    private final Lane[] lanes;
    private final EmergencyVehicle.SmartControl smart;
    private final TrafficDisplay display;
    private final AtomicBoolean emergencyPreempt = new AtomicBoolean(false);
    private volatile boolean running = true;


    public TrafficController(Lane[] lanes, TrafficDisplay display) {
        this.lanes = lanes;
        this.display = display;
        this.smart = new EmergencyVehicle.SmartControl();
        attachGuiHandlers();
        for (Lane l : lanes) display.updateLaneUI(l);
    }

    private void attachGuiHandlers() {
        for (Lane lane : lanes) {
            String dir = lane.getName();
            display.getAddVehicleButton(dir).addActionListener(evt -> {
                lane.addVehicle(new Vehicle("CAR"));
                display.updateLaneUI(lane);
                display.setInfo("Added vehicle to " + dir);
            });
            display.getAddCrowdButton(dir).addActionListener(evt -> {
                lane.addCrowd(5);
                display.updateLaneUI(lane);
                display.setInfo("Added crowd(5) to " + dir);
            });
            display.getAddEmergencyButton(dir).addActionListener(evt -> {
                lane.addVehicle(new EmergencyVehicle());
                display.updateLaneUI(lane);
                display.setInfo("Emergency vehicle added to " + dir);
                emergencyPreempt.set(true);
            });
        }
        display.getResetButton().addActionListener(evt -> {
            for (Lane l : lanes) l.clearCounts();
            for (Lane l : lanes) display.updateLaneUI(l);
            display.setInfo("All lanes reset to 0. Emergency cleared.");
        });
    }

    public void start() {
        Thread t = new Thread(this::controlLoop, "TrafficControllerThread");
        t.setDaemon(true);
        t.start();
    }

    public void stop() { running = false; }

    private void controlLoop() {
        display.setInfo("Controller started. Priority-based mode.");
        while (running) {
            try {
                Lane lane = getHighestPriorityLane();
                serveLane(lane);
                Thread.sleep(200);
            } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        }
    }

    private void serveLane(Lane lane) throws InterruptedException {
        // Set all lanes to RED first
        for (Lane l : lanes) { l.getLight().set(TrafficLight.State.RED); display.updateLaneUI(l); }

        display.setInfo("Preparing to release: " + lane.getName());
        lane.getLight().set(TrafficLight.State.RED); display.updateLaneUI(lane); Thread.sleep(600);

        // Emergency or high priority goes directly to GREEN
        lane.getLight().set(TrafficLight.State.GREEN);
        display.updateLaneUI(lane);

        int greenSeconds = smart.calculateGreenTime(lane);
        long endTime = System.currentTimeMillis() + greenSeconds * 1000L;
        while (System.currentTimeMillis() < endTime) {
            display.setInfo("GREEN: " + lane.getName() + " | remaining(s): " + ((endTime - System.currentTimeMillis())/1000)
                    + " | vehicles: " + lane.getVehicleCount() + " crowd: " + lane.getCrowdCount()
                    + " | Priority: " + lane.getLoad() + (lane.hasEmergency() ? " + EMERGENCY" : ""));
            display.updateLaneUI(lane);
            if (!lane.hasEmergency() && emergencyPreempt.get()) break; // only preempt non-emergency
            Thread.sleep(1000);
        }

        lane.getLight().set(TrafficLight.State.YELLOW); display.updateLaneUI(lane); Thread.sleep(1500);
        lane.getLight().set(TrafficLight.State.RED); display.updateLaneUI(lane);

        lane.reduceCountsAfterGreen();
        synchronized(lane) { lane.clearEmergency(); }
        display.updateLaneUI(lane);
    }

    private Lane getHighestPriorityLane() {
        return Arrays.stream(lanes)
                .max(Comparator.comparingInt(l -> l.getLoad() + (l.hasEmergency() ? 50 : 0)))
                .orElse(lanes[0]);
    }


}
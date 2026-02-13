class Lane {
    private final String name;
    private int vehicleCount = 0;
    private int crowdCount = 0;
    private boolean emergencyPresent = false;
    private final TrafficLight light = new TrafficLight();


    public Lane(String name) { this.name = name; }

    public synchronized void addVehicle(Vehicle v) {
        vehicleCount++;
        if (v.isEmergency()) emergencyPresent = true;
    }

    public synchronized void addVehicles(int n) { vehicleCount += n; }
    public synchronized void addCrowd(int n) { crowdCount += n; }
    public synchronized void clearCounts() { vehicleCount = 0; crowdCount = 0; emergencyPresent = false; }
    public synchronized void clearEmergency() { emergencyPresent = false; }

    public synchronized int getVehicleCount() { return vehicleCount; }
    public synchronized int getCrowdCount() { return crowdCount; }
    public synchronized boolean hasEmergency() { return emergencyPresent; }
    public synchronized int getLoad() { return vehicleCount + crowdCount; }
    public TrafficLight getLight() { return light; }
    public String getName() { return name; }

    public synchronized void reduceCountsAfterGreen() {
        int reduceVehicles = Math.max(1, vehicleCount / 3);
        vehicleCount = Math.max(0, vehicleCount - reduceVehicles);
        int reduceCrowd = Math.min(5, crowdCount);
        crowdCount = Math.max(0, crowdCount - reduceCrowd);
    }


}


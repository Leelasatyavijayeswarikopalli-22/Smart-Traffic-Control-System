class EmergencyVehicle extends Vehicle {
        public EmergencyVehicle() { super("EMERGENCY"); }
        @Override public boolean isEmergency() { return true; }

    static class SmartControl {
        public int calculateGreenTime(Lane lane) {
            if (lane.hasEmergency()) return 8;
            int load = lane.getLoad();
            if (load >= 60) return 30;
            if (load >= 40) return 20;
            if (load >= 15) return 12;
            if (load >= 5) return 8;
            return 5;
        }
    }
}

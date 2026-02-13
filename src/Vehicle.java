class Vehicle {
    protected String type;
    public Vehicle(String type) { this.type = type; }
    public boolean isEmergency() { return false; }
    public String getType() { return type; }
}

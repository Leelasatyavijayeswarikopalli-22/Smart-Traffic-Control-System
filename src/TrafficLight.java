class TrafficLight {
    public enum State { RED, YELLOW, GREEN }
    private State state;
    public TrafficLight() { state = State.RED; }
    public synchronized void set(State s) { state = s; }
    public synchronized State get() { return state; }
}
import javax.swing.*;

public class SmartTrafficSystemGUI {
    public static void main(String[] args) {
        Lane north = new Lane("NORTH");
        Lane east = new Lane("EAST");
        Lane south = new Lane("SOUTH");
        Lane west = new Lane("WEST");
        Lane[] lanes = new Lane[]{north, east, south, west};


        north.addVehicles(8); north.addCrowd(10);
        east.addVehicles(3); east.addCrowd(4);
        south.addVehicles(6); south.addCrowd(12);
        west.addVehicles(2); west.addCrowd(1);

        SwingUtilities.invokeLater(() -> {
            TrafficDisplay display = new TrafficDisplay();
            TrafficController controller = new TrafficController(lanes, display);
            controller.start();
            for (Lane l : lanes) display.updateLaneUI(l);
        });
    }


}
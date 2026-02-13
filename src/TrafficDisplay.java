import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

class TrafficDisplay extends JFrame {
    private final LightPanel northPanel, eastPanel, southPanel, westPanel;
    private final JLabel infoLabel;
    private final Map<String, JButton> addVehicleButtons = new HashMap<>();
    private final Map<String, JButton> addCrowdButtons = new HashMap<>();
    private final Map<String, JButton> addEmergencyButtons = new HashMap<>();
    private JButton resetButton;


    public TrafficDisplay() {
        super("Smart Traffic Control System - GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLayout(new BorderLayout(8, 8));

        infoLabel = new JLabel("Status: Initializing...", SwingConstants.CENTER);
        infoLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(infoLabel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 10, 10));
        northPanel = new LightPanel("NORTH");
        eastPanel = new LightPanel("EAST");
        southPanel = new LightPanel("SOUTH");
        westPanel = new LightPanel("WEST");
        grid.add(northPanel); grid.add(eastPanel); grid.add(southPanel); grid.add(westPanel);
        add(grid, BorderLayout.CENTER);

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBorder(BorderFactory.createTitledBorder("Simulator Controls"));

        for (String dir : new String[]{"NORTH", "EAST", "SOUTH", "WEST"}) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JLabel lbl = new JLabel(dir + ": ");
            JButton vBtn = new JButton("Add Vehicle");
            JButton cBtn = new JButton("Add Crowd(5)");
            JButton eBtn = new JButton("Add Emergency");

            addVehicleButtons.put(dir, vBtn);
            addCrowdButtons.put(dir, cBtn);
            addEmergencyButtons.put(dir, eBtn);

            row.add(lbl); row.add(vBtn); row.add(cBtn); row.add(eBtn);
            controls.add(row);
        }

        controls.add(Box.createVerticalStrut(10));
        resetButton = new JButton("Reset All Counts");
        controls.add(resetButton);
        add(controls, BorderLayout.EAST);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.add(new JLabel("Legend: RED top | YELLOW middle | GREEN bottom"));
        add(bottom, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public JButton getAddVehicleButton(String dir) { return addVehicleButtons.get(dir); }
    public JButton getAddCrowdButton(String dir) { return addCrowdButtons.get(dir); }
    public JButton getAddEmergencyButton(String dir) { return addEmergencyButtons.get(dir); }
    public JButton getResetButton() { return resetButton; }
    public void setInfo(String text) { SwingUtilities.invokeLater(() -> infoLabel.setText(text)); }

    public void updateLaneUI(Lane lane) {
        SwingUtilities.invokeLater(() -> {
            LightPanel p = getPanelFor(lane.getName());
            if (p != null) {
                p.setCounts(lane.getVehicleCount(), lane.getCrowdCount(), lane.hasEmergency());
                p.setState(lane.getLight().get());
            }
        });
    }

    private LightPanel getPanelFor(String name) {
        switch (name) {
            case "NORTH": return northPanel;
            case "EAST": return eastPanel;
            case "SOUTH": return southPanel;
            default: return westPanel;
        }
    }

    class LightPanel extends JPanel {
        private final JLabel title;
        private final JPanel red, yellow, green;
        private final JLabel counts;

        LightPanel(String name) {
            setLayout(new BorderLayout(4, 4));
            title = new JLabel(name, SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 18));
            add(title, BorderLayout.NORTH);

            JPanel lights = new JPanel(new GridLayout(3, 1, 6, 6));
            red = makeLampPanel(Color.DARK_GRAY);
            yellow = makeLampPanel(Color.DARK_GRAY);
            green = makeLampPanel(Color.DARK_GRAY);
            lights.add(red); lights.add(yellow); lights.add(green);
            add(lights, BorderLayout.CENTER);

            counts = new JLabel("<html>Vehicles: 0<br/>Crowd: 0<br/>Emergency: NO</html>", SwingConstants.CENTER);
            add(counts, BorderLayout.SOUTH);
            setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        }

        private JPanel makeLampPanel(Color c) { JPanel p = new JPanel(); p.setBackground(c); return p; }

        public void setState(TrafficLight.State s) {
            red.setBackground(s == TrafficLight.State.RED ? Color.RED : Color.DARK_GRAY);
            yellow.setBackground(s == TrafficLight.State.YELLOW ? Color.YELLOW : Color.DARK_GRAY);
            green.setBackground(s == TrafficLight.State.GREEN ? Color.GREEN : Color.DARK_GRAY);
        }

        public void setCounts(int vehicles, int crowd, boolean emergency) {
            counts.setText("<html>Vehicles: " + vehicles + "<br/>Crowd: " + crowd + "<br/>Emergency: " + (emergency ? "YES" : "NO") + "</html>");
        }
    }


}


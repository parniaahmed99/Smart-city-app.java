import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

interface Alertable {
    String simulatealert();
}

interface Reportable {
    String UsageReport();
    double getMetric();
}

abstract class CityResource implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String resourceID;
    protected String location;
    protected String status;

    public CityResource(String resourceID, String location, String status) {
        if (resourceID != null) {
            this.resourceID = resourceID;
        } else {
            this.resourceID = "UNKNOWN";
        }
        if (location != null) {
            this.location = location;
        } else {
            this.location = "UNKNOWN";
        }
        if (status != null) {
            this.status = status; 
        } else {
            this.status = "UNKNOWN";
        }
    }
    public abstract double calculateMaintenanceCost();

    public String getStatus() { 
        return status; }
    public String getLocation() { 
        return location; }
    public String getResourceID() { 
        return resourceID; }

    public void setStatus(String s) { 
        status = s; }
    public void setLocation(String l) { 
        location = l; }
    public void setResourceID(String id) { 
        resourceID = id; }

    @Override
    public String toString() {
        String result;
        result = "ID: " + resourceID + ", Location: " + location + ", Status: " + status;

        return result;
    }
}

class TransportUnit extends CityResource implements Reportable {
    private static final long serialVersionUID = 1L;
    protected int passengerCount;
    protected double fuelConsumption;

    public TransportUnit(String resourceID, String location, String status, int p, double f) {
        super(resourceID, location, status);
        passengerCount = p;
        fuelConsumption = f;
    }

    @Override
    public double calculateMaintenanceCost() {
        return fuelConsumption * 10;
    }

    @Override
    public String UsageReport() {
        return "Passengers: " + passengerCount + ",Fuel: " + fuelConsumption;
    }
 @Override
    public double getMetric() 
    {
        return passengerCount;
    }

    @Override
    public String toString() {
        String result;
        result = super.toString() + ", passengers: " + passengerCount + ", fuel: " + fuelConsumption;
     return result;
    }
}

class Bus extends TransportUnit implements Alertable {
    private static final long serialVersionUID = 1L;


    public Bus(String id, String location, String status, int passengers, double fuel) 
    {
        super(id, location, status, passengers, fuel);
    }

    @Override
    public String simulatealert() {
        if ("offline".equalsIgnoreCase(status)) {

            return "Alert: Bus " + resourceID + " is offline at " + location;
        }
        if (fuelConsumption < 10) {
            return "Warning: Bus " + resourceID + " has low fuel (" + fuelConsumption + ")";
        }
        if (passengerCount > 50) {
            return "Capacity exceeded!\nPassengers: " + passengerCount;
        }
        return "";
    } }

class Train extends TransportUnit implements Alertable {
    private static final long serialVersionUID = 1L;

    public Train(String resourceID, String location, String status, int passengerCount, double fuelConsumption) {
        super(resourceID, location, status, passengerCount, fuelConsumption);
    }

    @Override
    public String simulatealert() {
        if ("offline".equalsIgnoreCase(status)) {
            return "Alert: Train " + resourceID + " is offline at " + location;
        }
        if (fuelConsumption < 20) {
            return "Warning:Train " + resourceID + " has low fuel(" + fuelConsumption + " L)";
        }
        if (passengerCount > 200) {
            return "Over capacity!!\npassengers: " + passengerCount;
        }
        return "";
    }
}

class PowerStation extends CityResource implements Alertable, Reportable {
    private static final long serialVersionUID = 1L;

    private final double energyOutput;

    public PowerStation(String id, String location, String status, double output) {
        super(id, location, status);
        energyOutput = output;
    }

    @Override
    public double calculateMaintenanceCost() {
        return energyOutput * 5;
    }

    @Override
    public String simulatealert() {
        if ("offline".equalsIgnoreCase(status)) {
            return "Alert: PowerStation " + resourceID + " down at " + location;
        }
        if (energyOutput < 50) {
            return "Energy output low: " + energyOutput;
        }
        return "";
    }

    @Override
    public String UsageReport() {
        return "Energy output: " + energyOutput + " kWh";
    }

    @Override
    public double getMetric() {
        return energyOutput;
    }

    @Override
    public String toString() {
        String s;

        s = super.toString() + ", Output: " + energyOutput + " kWh";
        return s;
    }
}

class EmergencyService extends CityResource implements Alertable {
    private static final long serialVersionUID = 1L;
    public static List<EmergencyService> registry = new ArrayList<>();

    public EmergencyService(String id, String location, String status) {
        super(id, location, status);

        registry.add(this);
    }

    @Override
    public double calculateMaintenanceCost() {
        return 500; 
    }

    @Override
    public String simulatealert() {
        if ("offline".equalsIgnoreCase(status)) {
            String alert = "Alert: Emergency Service " + resourceID + " down at " + location;
            notifyNearby(location);
            return alert;
        }
        return "";
    }
    public static void notifyNearby(String location) {

        System.out.println("Checking notifyNearby for location: " + location + ", Registry size: " + registry.size());
        for (EmergencyService e : registry) {
            System.out.println("Checking service: " + e.getResourceID() + " at " + e.getLocation() + ", Status: " + e.getStatus());
            if (e.getLocation().equalsIgnoreCase(location) && !e.getStatus().equalsIgnoreCase("offline")) {
                System.out.println("Notifying nearby emergency service: " + e.getResourceID() + " at " + e.getLocation());
            }
        }
    }
}

class Consumer implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private double energyConsumption;

    public Consumer(String n, double c) {
        if (n != null) {
            name = n;
        } else {
            name = "UNKNOWN";
        }
        if (c < 0) {
            throw new IllegalArgumentException("Energy consumption cannot be negative.");
        }
        energyConsumption = c;
    }

    public String getName() {
        return name;
    }

    public double getConsumption() {
        return energyConsumption;
    }

    @Override
    public String toString() {
        String r;
        r = name + " consumes " + energyConsumption + " kWh";
        return r;
    }
}

class SmartGrid extends CityResource implements Alertable, Reportable {
    private static final long serialVersionUID = 1L;
    private List<PowerStation> stations =new ArrayList<>();
    private List<Consumer> consumers = new ArrayList<>();
    private double totalEnergyConsumed;

    public SmartGrid(String id, String location, String status) {
        super(id, location, status);

        this.totalEnergyConsumed = 0;
    }

    public void addStation(PowerStation st) {
        if (st != null) {
             stations.add(st);
        }
    }

    public void addConsumer(Consumer c) {
        if (c != null) {
            consumers.add(c);
        totalEnergyConsumed += c.getConsumption();
        }
    }

    @Override
    public double calculateMaintenanceCost() {
        return totalEnergyConsumed * 2.5;
    }

    public void displayStats() {
        System.out.println("SmartGrid Report:");
        for (PowerStation p : stations) {
            System.out.println(p);
        }
        for (Consumer c : consumers) {
            System.out.println(c);
        }
    }

    @Override
    public String simulatealert() {
        if (totalEnergyConsumed > 1000) {
            return "Alert: High energy load on the grid";
        }
        if (consumers.size() > 100) {
            return "Alert: Too many consumers connected";
        }
        for (PowerStation p : stations) {
            if (p.getStatus().equalsIgnoreCase("offline")) {

                return "Alert: Power station " + p.getResourceID() + " is offline";
            }
        }
        if (totalEnergyConsumed == 0 && !consumers.isEmpty()) {
            return "No energy recorded.";
        }
        return "SmartGrid functioning normally.";
    }

    @Override
    public String UsageReport() {
        StringBuilder sb = new StringBuilder("SmartGrid Consumers Usage Report:\n");
        for (Consumer c : consumers) {
            sb.append(" - ").append(c.getName()).append(": ").append(c.getConsumption()).append(" units\n");
        }
        sb.append("Total Energy Consumed: ").append(totalEnergyConsumed).append(" units");
        return sb.toString();
    }

    @Override
    public double getMetric() {
        return totalEnergyConsumed;
    }

    @Override
    public String toString() {

        return "SmartGrid ID: " + resourceID + " | Location: " + location + " | Status: " + status;
    }
}

class ResourceHub implements Serializable {
    private static final long serialVersionUID = 1L;
    private String hubName;
    private List<CityResource> resources = new ArrayList<>();

    public ResourceHub(String hubName) {
        if (hubName != null) {
            this.hubName = hubName;
        } else {
            this.hubName = "UNKNOWN";
        }
    }

    public void addResource(CityResource resource) {
        if (resource != null) {
            resources.add(resource);
        }
    }

    public List<CityResource> getResources() {
        return resources;
    }

    public String getHubName() {
        return hubName;
    }

    public double calculateTotalMaintenanceCost() {
        double totalCost = 0.0;
        for (CityResource res : resources) {
            totalCost += res.calculateMaintenanceCost();
        }
        return totalCost;
    }

    @Override
    public String toString() {
        return "ResourceHub: " + hubName + ", Resources: " + resources.size() + ", Total Maintenance Cost: " + calculateTotalMaintenanceCost();
    }
}

class CityZone implements Serializable {
    private static final long serialVersionUID = 1L;
    private String zoneName;
    private List<ResourceHub> hubs = new ArrayList<>();
    private CityRepository<CityResource> zoneRepository = new CityRepository<>();

    public CityZone(String zoneName) {
        this.zoneName = zoneName != null ? zoneName : "UNKNOWN";
    }

    public void addHub(ResourceHub hub) {
        if (hub != null) {
            hubs.add(hub);
            for (CityResource resource : hub.getResources()) {
                zoneRepository.addResource(resource);            
            }
        }
    }  
    public ResourceHub findOrCreateHub(String hubName) {
        for (ResourceHub hub : hubs) {
            if (hub.getHubName().equals(hubName)) {
                return hub;
            }
        }
        ResourceHub newHub = new ResourceHub(hubName);
        addHub(newHub); 
        return newHub;
    }

    public List<ResourceHub> getHubs() {
        return new ArrayList<>(hubs);
    }

    public String getZoneName() {
        return zoneName;
    }

    public CityRepository<CityResource> getZoneRepository() {
        return zoneRepository;
    }

    @Override
    public String toString() {
        return "CityZone: " + zoneName + ", Hubs: " + hubs.size() + ", Total Resources: " + zoneRepository.getAllResources().size();
    }
}
 
class CityRepository<T extends CityResource> implements Serializable {
    private static final long serialVersionUID = 1L; 

    private List<T> resources;

    public CityRepository() {
        resources = new ArrayList<>();
    }

    public void addResource(T resource) {
        if (resource != null) {
            resources.add(resource);
        }
    }

    public List<T> getAllResources() {
        return new ArrayList<>(resources);
    }

    public void displayAll() {
        if (resources.isEmpty()) {
            System.out.println("No resources available.");
        } 
        else {
            for (T r : resources) {
                System.out.println(r);
            } }
    }

    public double calculateTotalMaintenanceCost() {
        double totalCost = 0.0;
        for (T res : resources) {
            totalCost += res.calculateMaintenanceCost();
        }
        return totalCost;
    }
}

class FileManager {
    public static <T extends Serializable> void saveResources(List<T> resources, String filePath) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) 
        {
            oos.writeObject(new ArrayList<>(resources));
            System.out.println("Resources saved to " + filePath);
        } catch (IOException e) 
        {
            System.err.println("Error saving file: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static <T extends Serializable> List<T> loadResources(String filePath) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath)))
         {
            Object obj = ois.readObject();
            if (obj instanceof List) {
                return (List<T>) obj;
            }
        } catch (IOException | ClassNotFoundException e)
         {
            System.err.println("error loading file: " + e.getMessage());
        }
        return new ArrayList<>();
    }
}

class Dashboard extends JFrame {
    private DefaultTableModel tableModel;
    private final JTable table;
    private final JTextArea reportArea;
    private final JButton alertButton;
    private final JButton  viewReportBtn;
    private final JButton  addBtn;
    private final JButton  deleteBtn;
   
    private final JButton  graphBtn;
    private final JPanel mapPanel;
    private final String userRole;
    private final List<CityZone> zones;
    private final String filePath;
    private final CityRepository<CityResource> globalRepository = new CityRepository<>();
    private final JComboBox<String> filterBox;
   private final Set<String> usedResourceIDs = new HashSet<>();

    public Dashboard(List<CityZone> zones,String role, String initialReport, String filePath) {
        this.zones = zones;

        if (role == null) {
            this.userRole = "public";
        } else {
            this.userRole = role.toLowerCase();
        }
        this.filePath = filePath;

        for (CityZone zone : zones) {
            globalRepository.getAllResources().addAll(zone.getZoneRepository().getAllResources());
        }//retrieving collection of resources from city repository and storing them flately in globl repository

        setTitle("Smart City Resource Dashboard");
        setSize(1100, 800);
        setLocationRelativeTo(null);//centres the window based onthe screen resolution
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());//dviide the window into 5 regions NEWS and CENTRE

        //SPECIFIED COLOUMN NAMES,BASICALLY ARRAY OF COLOUMN HEADERS AND INITIAL ROWS IS ZERRO
        tableModel = new DefaultTableModel(new String[]{"Zone", "Hub", "ID", "Location", "Status", "Type", "Maintenance Cost"}, 0);
        
        table = new JTable(tableModel);//NEW TABLE
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        //SETSLECTION sets the selection behaviour of the table, here it is set to single selection
        JScrollPane tableScroll =new JScrollPane(table);//wraps j table in a scroll pane
        tableScroll.setPreferredSize(new Dimension  (1100, 200));

        viewReportBtn = new JButton("View Reports");

        alertButton = new JButton("Alerts");
        addBtn = new JButton("Add Resource");
        deleteBtn = new JButton("Delete Resource");
        graphBtn = new JButton("Show Report Graph");
          //searchButton = new JButton("Search by Location");

        filterBox= new JComboBox<>(new String[]{"All", "Online", "Offline", "Green", "Red"});
        filterBox.addActionListener(e -> loadResourcesToTable());

        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.add(new JLabel("Filter by Status:"));
        controlPanel.add(filterBox);
    

        if (userRole.equals("public"))
         {
            controlPanel.add(viewReportBtn);
            controlPanel.add(alertButton);
            controlPanel.add(graphBtn);
        } else {
            controlPanel.add(addBtn);
            controlPanel.add(deleteBtn);
            controlPanel.add(viewReportBtn);
            controlPanel.add(alertButton);
            controlPanel.add(graphBtn);
           // controlPanel.add(searchButton)
        }

        viewReportBtn.addActionListener(e -> showReports());
        addBtn.addActionListener(e -> showAddForm());
        alertButton.addActionListener(e -> showAlerts());

        deleteBtn.addActionListener(e -> deleteSelectedResource());
        graphBtn.addActionListener(e -> showReportGraph());
//searchButton.addActionListener(e -> searchByLocation());
        reportArea = new JTextArea(20, 40);//jtextarea for displaying usage reports, 10 rows, 40 coloumns
     reportArea.setEditable(false);//report area is not editable directly
     //displays the inital report if any passe to the constructor  
     if (initialReport != null && !initialReport.isEmpty()) 
        {
            reportArea.setText(initialReport);//whatever the report is , set it as a text to the report area
        }
        JScrollPane reportScroll = new JScrollPane(reportArea);//wraps reportarea in scrolpane

        mapPanel = new JPanel() {
            @Override
            //overriden method to drraw map of the resources
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);//clears the panel before drawing
                int x = 20, y = 20;
                for (CityZone zone : zones) {
                    for (ResourceHub hub : zone.getHubs()) {
                        for (CityResource res : hub.getResources()) {
                            Color color = switch (res.getStatus().toLowerCase()) {
                                case "green" -> Color.GREEN;
                                case "red" -> Color.RED;
                                case "offline" -> Color.BLACK;
                                default -> Color.YELLOW;
                            };
                            g.setColor(color);
                            g.fillOval(x, y, 20, 20);
                            g.setColor(Color.BLACK);
                            g.drawString(res.getResourceID() + " (" + zone.getZoneName() + ")", x, y + 35);
                            x += 80;
                            if (x > getWidth() - 100) {
                                x = 20;
                                y += 60;
                            }  }
                    }
                }
            }
        };
        mapPanel.setPreferredSize(new Dimension(1100, 300));
        mapPanel.setBackground(Color.LIGHT_GRAY);

        add(tableScroll, BorderLayout.NORTH);//COMPONENETS ADDED TO SPEICIFC AREAS, OF THE WHOLE BORDER LOAYOUT
        add(mapPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.WEST);
        add(reportScroll, BorderLayout.SOUTH);
    loadResourcesToTable();
    setVisible(true);
    }

    private void loadResourcesToTable() {
        System.out.println("Loading table with zones size: " + zones.size());
        tableModel.setRowCount(0);
        String filter = (String) filterBox.getSelectedItem();
        //String searchLocation = searchField.getText().trim().toLowerCase();
        for (CityZone zone : zones) {

        {
            System.out.println("Processing zone: " + zone.getZoneName() + ", hubs: " + zone.getHubs().size());
            for (ResourceHub hub : zone.getHubs()) {
                System.out.println("Processing hub: " + hub.getHubName() + ", resources: " + hub.getResources().size());
                for (CityResource res : hub.getResources()) {

                    if (filter.equals("All") || res.getStatus().equalsIgnoreCase(filter)) {
                        String type = res instanceof Bus ? "Bus" : res instanceof Train ? "Train" : res instanceof PowerStation ? "PowerStation" : res instanceof EmergencyService ? "EmergencyService" : res instanceof SmartGrid ? "SmartGrid" : "Unknown";
                        tableModel.addRow(new Object[]
                        { zone.getZoneName(), hub.getHubName(), res.getResourceID(), res.getLocation(), res.getStatus(), type, String.format("%.2f", res.calculateMaintenanceCost())});
                        System.out.println("Loaded to table: " + res.getResourceID() + " in " + zone.getZoneName() + ", " + hub.getHubName());
                    }
                }
            }
        }
        mapPanel.repaint();
        System.out.println("Table row count after loading: " + tableModel.getRowCount());
    }
    }
    
 private void showReports() {
        reportArea.setText("---------------- Usage Reports ----------------\n");
        boolean hasReports = false;
        for (CityZone zone : zones) {
            boolean zoneHasResources = false;
            for (ResourceHub hub : zone.getHubs()) {
                boolean hubHasResources = false;
                for (CityResource res : hub.getResources()) {
                    if (res instanceof Reportable r) {
                        if (!hasReports) hasReports = true;
                        if (!zoneHasResources) {
                            reportArea.append("Zone: " + zone.getZoneName() + "\n");
                            zoneHasResources = true;
                        }
                        if (!hubHasResources) {
                            reportArea.append("  Hub: " + hub.getHubName() + ", Total Maintenance Cost: " + String.format("%.2f", hub.calculateTotalMaintenanceCost()) + "\n");
                            hubHasResources = true;
                        }
                        reportArea.append("    " + res.getResourceID() + ": " + r.UsageReport() + "\n");
                    }
                }
            }
        }
        if (hasReports) {
            reportArea.append("Global Total Maintenance Cost: " + String.format("%.2f", globalRepository.calculateTotalMaintenanceCost()) + "\n");
        } else {
            reportArea.setText("------------------ Usage Reports ----------------\nNo usage reports available.\n");
        }
    }
    private void showAlerts() {
        List<String> alertMessages = new ArrayList<>();
        System.out.println("Checking alerts for " + zones.size() + " zones");
        for (CityZone zone : zones) {
            for (ResourceHub hub : zone.getHubs()) {
                for (CityResource res : hub.getResources()) {
                    if (res instanceof Alertable a) {
                        String alert = a.simulatealert();
                        if (!alert.isEmpty()) {
                            alertMessages.add(zone.getZoneName() + " > " + hub.getHubName() + " > " + res.getResourceID() + ": " + alert);
                            System.out.println("Alert found for " + res.getResourceID() + " in hub " + hub.getHubName() + " of zone " + zone.getZoneName() + ": " + alert);
                            if (res instanceof EmergencyService && "offline".equalsIgnoreCase(res.getStatus())) {
                                String location = res.getLocation();
                                System.out.println("Checking nearby services for offline EmergencyService at " + location + " in zone " + zone.getZoneName());
                                for (CityResource nearby : hub.getResources()) {
                                    if (nearby instanceof EmergencyService && !nearby.getResourceID().equals(res.getResourceID()) &&
                                        nearby.getLocation().equalsIgnoreCase(location) && !nearby.getStatus().equalsIgnoreCase("offline")) {
                                        String notification = "Notifying nearby emergency service: " + nearby.getResourceID() + " at " + location;
                                        alertMessages.add("  " + notification);
                                        System.out.println(notification);
                                    }
                                }
                            }
                            JOptionPane.showMessageDialog(this, alert, "Alert: " + res.getResourceID(), JOptionPane.WARNING_MESSAGE);
                        } }
                }}
        }
        if (alertMessages.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No alerts to show.", "Alerts", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showReportGraph() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (CityZone zone : zones) {
            for (ResourceHub hub : zone.getHubs()) {
                for (CityResource res : hub.getResources()) {
                    if (res instanceof Reportable r) {
                        String type = res instanceof Bus ? "Bus" :
                                      res instanceof Train ? "Train" :
                                      res instanceof PowerStation ? "PowerStation" :
                                      res instanceof SmartGrid ? "SmartGrid" : "Unknown";
                        String metricName = res instanceof SmartGrid ? "Energy Consumed (units)" :
                                           res instanceof PowerStation ? "Energy Output (kWh)" : "Passengers";
                        dataset.addValue(r.getMetric(), type, res.getResourceID() + " (" + metricName + ") in " + hub.getHubName() + " (" + zone.getZoneName() + ")");
                    }
                    dataset.addValue(res.calculateMaintenanceCost(), "Maintenance cost", res.getResourceID() + " in " + hub.getHubName() + " (" + zone.getZoneName() + ")");
                }
            }
        }

        if (dataset.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No reportable resources available to graph.", "No Data", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFreeChart barChart = ChartFactory.createBarChart(
            "Usage and Maintenance Report",
            "Resource (Metric)",
            "Value",
            dataset,
            PlotOrientation.VERTICAL,
            true, true, false
        );

        JDialog chartDialog = new JDialog(this, "Usage Report Graph", true);
        chartDialog.setSize(800, 600);
        chartDialog.setLocationRelativeTo(this);

        ChartPanel chartPanel = new ChartPanel(barChart);
        chartPanel.setPreferredSize(new Dimension(800, 600));
        chartDialog.add(chartPanel);
        chartDialog.pack();
        chartDialog.setVisible(true);
    }

    private void showAddForm() {
        JComboBox<String> zoneBox = new JComboBox<>(new String[]{"Punjab", "Sindh", "Blch", "KPK", "Federal"});
        JTextField hubNameField = new JTextField(10);
        JTextField idField = new JTextField(10);
        JTextField locField = new JTextField(10);
        JTextField statusField = new JTextField(10);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Bus", "Train", "PowerStation", "EmergencyService", "SmartGrid"});
        JTextField extra1 = new JTextField(10); 
        JTextField extra2 = new JTextField(10); 

        JPanel panel = new JPanel(new GridLayout(8, 2));
        panel.add(new JLabel("Zone Name:"));
        panel.add(zoneBox);
        panel.add(new JLabel("Hub Name:"));
        panel.add(hubNameField);
        panel.add(new JLabel("ID:"));
        panel.add(idField);
        panel.add(new JLabel("Location:"));
        panel.add(locField);
        panel.add(new JLabel("Status:"));
        panel.add(statusField);
        panel.add(new JLabel("Type:"));
        panel.add(typeBox);
        panel.add(new JLabel("Passengers/Output:"));
        panel.add(extra1);
        panel.add(new JLabel("Fuel (if transport):"));
        panel.add(extra2);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Resource", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String zoneName = (String) zoneBox.getSelectedItem();
            String hubName = hubNameField.getText().trim();
            String id = idField.getText().trim();
            String loc = locField.getText().trim();
            String stat = statusField.getText().trim();
            String type = ((String) typeBox.getSelectedItem()).toLowerCase();

            if (id.isEmpty() || loc.isEmpty() || stat.isEmpty() || hubName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields (Hub Name, ID, Location, Status) must be filled!", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            CityZone zone = findOrCreateZone(zoneName);
            ResourceHub hub = zone.findOrCreateHub(hubName); 
            try {
                switch (type) {
                    case "bus" -> {
                        int passengers = Integer.parseInt(extra1.getText().trim());
                        double fuel = Double.parseDouble(extra2.getText().trim());
                        hub.addResource(new Bus(id, loc, stat, passengers, fuel));
                    }
                    case "train" -> {
                        int passengers = Integer.parseInt(extra1.getText().trim());
                        double fuel = Double.parseDouble(extra2.getText().trim());
                        hub.addResource(new Train(id, loc, stat, passengers, fuel));
                    }
                    case "powerstation" -> {
                        double output = Double.parseDouble(extra1.getText().trim());
                        hub.addResource(new PowerStation(id, loc, stat, output));
                    }
                    case "emergencyservice" -> {
                        hub.addResource(new EmergencyService(id, loc, stat));
                    }
                    case "smartgrid" -> {
                        hub.addResource(new SmartGrid(id, loc, stat));
                    }
                }
                FileManager.saveResources(zones, filePath);
                globalRepository.addResource(findResourceById(id));
                loadResourcesToTable();
                JOptionPane.showMessageDialog(this, "Resource added successfully to " + hubName + " in " + zoneName + ".", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number format for passengers/output or fuel!", "Input Error", JOptionPane.ERROR_MESSAGE);
            } }
    }

    private CityZone findOrCreateZone(String zoneName) {
        for (CityZone zone : zones) {
            if (zone.getZoneName().equals(zoneName)) {
                return zone;
            }
        }
        CityZone newZone = new CityZone(zoneName);
        zones.add(newZone);
        return newZone;
    }

    private ResourceHub findOrCreateHub(String hubName) {
        JOptionPane.showMessageDialog(this, "Please use the add form to specify a hub.", "Error", JOptionPane.ERROR_MESSAGE);
        return null; 
    }

    private CityResource findResourceById(String id) {
        for (CityZone zone : zones) {
            for (ResourceHub hub : zone.getHubs()) {
                for (CityResource res : hub.getResources()) {
                    if (res.getResourceID().equals(id)) {
                        return res;
                    } }
            }
        }
        return null;
    }

// method to check whether that specific resource id exist already or not



private boolean doesResourceIdExist(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        for (CityZone zone : zones) {
            for (ResourceHub hub : zone.getHubs()) {
                for (CityResource res : hub.getResources()) {
                    if (res.getResourceID().equalsIgnoreCase(id)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

private void deleteSelectedResource() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a resource to delete", "No Selection", JOptionPane.WARNING_MESSAGE);
            System.out.println("No row selected for deletion.");
            return;
        }

        String resourceId = (String) table.getValueAt(row, 2); 
        String zoneName = (String) table.getValueAt(row, 0); 

        String hubName = (String) table.getValueAt(row, 1);  
        System.out.println("Attempting to delete resource ID: " + resourceId + " from Zone: " + zoneName + ", Hub: " + hubName);

        CityResource toRemove = null;
        CityZone targetZone = null;
        ResourceHub targetHub = null;
        int zoneIndex = -1, hubIndex = -1;
        for (int i = 0; i < zones.size(); i++) 
        {
            CityZone zone = zones.get(i);
            if (zone.getZoneName().equals(zoneName)) {
                targetZone = zone;
                zoneIndex = i;

                for (int j = 0; j < zone.getHubs().size(); j++) {
                    ResourceHub hub = zone.getHubs().get(j);
                    if (hub.getHubName().equals(hubName))
                     {
                        targetHub = hub;
                        hubIndex = j;
                        for (CityResource res : hub.getResources()) {
                            if (res.getResourceID().equals(resourceId)) {
                                toRemove = res;
                                System.out.println("found resource to delete: " + toRemove);
                                break; }
                        }
                        if (toRemove != null) break;
                    }  }
                if (toRemove != null) break;
            }
        }

        if (toRemove == null) {
            JOptionPane.showMessageDialog(this, "Resource ID: " + resourceId + " not found for deletion.", "Error", JOptionPane.ERROR_MESSAGE);
            System.out.println("Resource not found");
            return;
        }

        boolean removed = targetHub.getResources().remove(toRemove);
        System.out.println("Removal from hub successful: " + removed);
        System.out.println("Resources in hub after removal: " + targetHub.getResources().size());
        System.out.println("hub resources list: " + targetHub.getResources());

        if (targetHub.getResources().isEmpty()) {
            targetZone.getHubs().remove(hubIndex);
            System.out.println("Removed empty hub at index: " + hubIndex + ", Remaining hubs: " + targetZone.getHubs().size());
        }

        if (targetZone.getHubs().isEmpty()) {
            zones.remove(zoneIndex);
            System.out.println("Removed empty zone at index: " + zoneIndex + ", Remaining zones: " + zones.size());
        }

        globalRepository.getAllResources().remove(toRemove);
        System.out.println("Removed from global repository: " + toRemove);

        System.out.println("Zones size : " + zones.size());

        try {
            FileManager.saveResources(zones, filePath);
            System.out.println("File saved successfully to " + filePath + ", Saved zones size: " + zones.size());
            List<CityZone> loadedZones = FileManager.loadResources(filePath);
            System.out.println("Loaded zones size after save: " + loadedZones.size());
            if (!loadedZones.isEmpty()) {
                System.out.println("First hub resources after save: " + loadedZones.get(0).getHubs().get(0).getResources());
            } else {
                System.out.println("No zones loaded after save");
            }
        } catch (Exception e) {
            System.err.println("Error saving file: " + e.getMessage());
        }

        tableModel.setRowCount(0);
        loadResourcesToTable();
        table.revalidate();
        table.repaint();
        mapPanel.revalidate();
        mapPanel.repaint();
        System.out.println("Table row count after refresh: " + tableModel.getRowCount());

        // Update report to reflect current state
        StringBuilder updatedReport = new StringBuilder("------------------Loaded Resources-----------------\n");
        for (CityZone zone : zones) {
            updatedReport.append("Zone: " + zone.getZoneName() + "\n");
            for (ResourceHub hub : zone.getHubs()) {
                for (CityResource res : hub.getResources()) 
                {
                    updatedReport.append("  " + res.getResourceID()).append(" | ").append(res.getLocation()).append(" | ").append(res.getStatus()).append(" (Hub: ").append(hub.getHubName()).append(")\n");
                }
            }
        }
        reportArea.setText(updatedReport.toString());

        JOptionPane.showMessageDialog(this, "Resource " + resourceId + " deleted successfully.", "Deletion", JOptionPane.INFORMATION_MESSAGE);
    }}
public class smartcityapp {
    private static final String FILE_PATH = "resources.dat";

    private static class StartupDialogResult {
        String role;
        boolean loadFromFile;
        List<CityZone> zones; 

        StartupDialogResult(String role, boolean loadFromFile, List<CityZone> zones) {
            this.role = role;
            this.loadFromFile = loadFromFile;
            this.zones = zones;
        }
    }

    private static StartupDialogResult showStartupDialog() {
        List<CityZone> zones = new ArrayList<>();
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Admin", "Public"});
        JComboBox<String> loadBox = new JComboBox<>(new String[]{"Yes", "No"});

        JPanel panel = new JPanel(new GridLayout(3, 2));
        panel.add(new JLabel("Welcome to Smart City Resource Manager"));
        panel.add(new JLabel(""));

        panel.add(new JLabel("Select Role:"));
        panel.add(roleBox);

        panel.add(new JLabel("Load from file??"));
        panel.add(loadBox);

        int result = JOptionPane.showConfirmDialog(null, panel, "Smart City Startup", JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            System.exit(0);
        }

        String role = ((String) roleBox.getSelectedItem()).toLowerCase();
        boolean loadFromFile = ((String) loadBox.getSelectedItem()).equalsIgnoreCase("Yes");

        if (loadFromFile) {
            List<CityZone> loaded = FileManager.loadResources(FILE_PATH);
            if (!loaded.isEmpty()) {
                zones.addAll(loaded);
                int resourceCount = (int) loaded.stream().flatMap(z -> z.getHubs().stream()).flatMap(h -> h.getResources().stream()).count();
                
                JOptionPane.showMessageDialog(null, "Loaded with " + resourceCount + " resources from file.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "No data loaded (file may be missing, empty, or contains no resources).", "Warning", JOptionPane.WARNING_MESSAGE);
            }
        } else if (role.equals("admin")) {
            while (true)
             {
                JTextField zoneCountField = new JTextField(5);
                JPanel zoneCountPanel = new JPanel(new GridLayout(1, 2));
                zoneCountPanel.add(new JLabel("How many zones to add?"));
                zoneCountPanel.add(zoneCountField);

                int zoneCountResult = JOptionPane.showConfirmDialog(null, zoneCountPanel, "Zone Count", JOptionPane.OK_CANCEL_OPTION);
                if (zoneCountResult != JOptionPane.OK_OPTION) {
                    break;
                }

                try {
                    int zoneCount = Integer.parseInt(zoneCountField.getText().trim());
                    for (int i = 0; i < zoneCount; i++) {
                        JComboBox<String> zoneBox = new JComboBox<>(new String[]{"Punjab", "Sindh", "Balochistan", "KPK", "Federal"});
                        JPanel zonePanel = new JPanel(new GridLayout(1, 2));
                        zonePanel.add(new JLabel("Zone Name:"));
                        zonePanel.add(zoneBox);

                        int zoneResult = JOptionPane.showConfirmDialog(null, zonePanel, "Add Zone", JOptionPane.OK_CANCEL_OPTION);
                        if (zoneResult != JOptionPane.OK_OPTION) {
                            continue;
                        }

                        String zoneName = (String) zoneBox.getSelectedItem();
                        CityZone zone = new CityZone(zoneName);

                        zones.add(zone);

                        JTextField hubCountField = new JTextField(5);
                        JPanel hubCountPanel = new JPanel(new GridLayout(1, 2));
                        hubCountPanel.add(new JLabel("How many hubs to add to " + zoneName + "?"));

                        hubCountPanel.add(hubCountField);

                        int hubCountResult = JOptionPane.showConfirmDialog(null, hubCountPanel, "Hub Count for " + zoneName, JOptionPane.OK_CANCEL_OPTION);
                        if (hubCountResult != JOptionPane.OK_OPTION) {
                            continue;
                        }

                        int hubCount = Integer.parseInt(hubCountField.getText().trim());
                        for (int j = 0; j < hubCount; j++) {
                            JTextField hubNameField = new JTextField(10);
                            JTextField resourceCountField = new JTextField(5);
                            JPanel hubPanel = new JPanel(new GridLayout(2, 2));

                            hubPanel.add(new JLabel("Hub Name:"));
                            hubPanel.add(hubNameField);
                            hubPanel.add(new JLabel("number of Resources:"));
                            hubPanel.add(resourceCountField);

                            int hubResult = JOptionPane.showConfirmDialog(null, hubPanel, "Add Hub to " + zoneName, JOptionPane.OK_CANCEL_OPTION);
                            if (hubResult != JOptionPane.OK_OPTION) {
                                continue;
                            }

                            String hubName = hubNameField.getText().trim();
                            int resourceCount = Integer.parseInt(resourceCountField.getText().trim());
                            ResourceHub hub = new ResourceHub(hubName);
                            

                            for (int k = 0; k < resourceCount; k++) {
                               
                                JTextField idField = new JTextField(10);
                                while (true) {
                                    // int idResult = JOptionPane.showConfirmDialog(null, new JPanel(new GridLayout(1, 2)) {{
                                    //     add(new JLabel("ID:"));
                                    //     add(idField);
                                    // }}, "Enter Resource ID", JOptionPane.OK_CANCEL_OPTION);
                                    // if (idResult != JOptionPane.OK_OPTION) {
                                    //     break;
                                    // }
                                    String id = idField.getText().trim();
                                    boolean exists = false;
                                    for (CityZone z : zones) {
                                        for (ResourceHub h : z.getHubs()) {
                                            for (CityResource r : h.getResources()) {
                                                if (r.getResourceID().equalsIgnoreCase(id)) {
                                                    exists = true;
                                                    break;
                                                }
                                            }
                                            if (exists) break;
                                        }
                                        if (exists) break;
                                    }
                                    if (exists) {
                                        JOptionPane.showMessageDialog(null, "Resource ID already exists! Please enter a unique ID.", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                                        idField.setText("");
                                    } else {
                                        break;
                                    }
                                }
                            
                                JTextField locField = new JTextField(10);
                                JTextField statusField = new JTextField(10);
                                JComboBox<String> typeBox = new JComboBox<>(new String[]{"Bus", "Train", "PowerStation", "EmergencyService", "SmartGrid"});
                                JTextField extra1 = new JTextField(10);
                                JTextField extra2 = new JTextField(10);

                                JPanel resourcePanel = new JPanel(new GridLayout(6, 2));
                                resourcePanel.add(new JLabel("Resource: " + (k + 1) + " in " + hubName));
                                resourcePanel.add(new JLabel(""));
                                resourcePanel.add(new JLabel("Type:"));
                                resourcePanel.add(typeBox);

                                resourcePanel.add(new JLabel("ID:"));

                                resourcePanel.add(idField);
                                resourcePanel.add(new JLabel("Location:"));
                                resourcePanel.add(locField);
                                resourcePanel.add(new JLabel("Status:"));
                                resourcePanel.add(statusField);
                                resourcePanel.add(new JLabel("Passengers/Output:"));
                                resourcePanel.add(extra1);
                                resourcePanel.add(new JLabel("Fuel (if transport):"));
                                resourcePanel.add(extra2);

                                int resourceResult = JOptionPane.showConfirmDialog(null, resourcePanel, "Add Resource to " + hubName, JOptionPane.OK_CANCEL_OPTION);
                                if (resourceResult != JOptionPane.OK_OPTION) {
                                    continue;
                                }

                                String type = ((String) typeBox.getSelectedItem()).toLowerCase();
                                String id = idField.getText().trim();

                                String loc = locField.getText().trim();
                                String stat = statusField.getText().trim();

                                if (id.isEmpty() || loc.isEmpty() || stat.isEmpty()) {
                                    JOptionPane.showMessageDialog(null, "All fields (ID, Location, Status) must be filled!", "Input error", JOptionPane.ERROR_MESSAGE);
                                    continue;
                                }

                                try {
                                    switch (type) {
                                        case "bus", "train" -> {
                                            int pc = Integer.parseInt(extra1.getText().trim());
                                            double fuel = Double.parseDouble(extra2.getText().trim());
                                            hub.addResource(type.equals("bus") ? new Bus(id, loc, stat, pc, fuel) : new Train(id, loc, stat, pc, fuel));
                                        }
                                        case "powerstation" -> {
                                            double out = Double.parseDouble(extra1.getText().trim());
                                            hub.addResource(new PowerStation(id, loc, stat, out));
                                        }
                                        case "emergencyservice" -> {
                                            hub.addResource(new EmergencyService(id, loc, stat));
                                        }
                                        case "smartgrid" -> {
                                            hub.addResource(new SmartGrid(id, loc, stat));
                                        }
                                        default -> JOptionPane.showMessageDialog(null, "Invalid type. Resource not added.", "Error", JOptionPane.ERROR_MESSAGE);
                                    }
                                } catch (NumberFormatException e) {
                                    JOptionPane.showMessageDialog(null, "Invalid number format for passengers/output or fuel!", "Input Error", JOptionPane.ERROR_MESSAGE);
                                }
                            }
                            zone.addHub(hub);
                }
                    }
                    FileManager.saveResources(zones, FILE_PATH);
                    break;
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Invalid number format for zone or hub count!", "Input Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, "Public mode: no resource creation allowed.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
        return new StartupDialogResult(role, loadFromFile, zones);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StartupDialogResult result = showStartupDialog();

            StringBuilder initialReport = new StringBuilder("----------------------------Loaded Resources--------------------------\n");
            for (CityZone zone : result.zones) {
                initialReport.append("Zone: " + zone.getZoneName() + "\n");
                for (ResourceHub hub : zone.getHubs())
                 {
                    for (CityResource res : hub.getResources()) 
                    {
                        initialReport.append("  " + res.getResourceID()).append(" | ").append(res.getLocation()).append(" | ").append(res.getStatus()).append(" (Hub: ").append(hub.getHubName()).append(")\n");
                    } }
            }

            new Dashboard(result.zones, result.role, initialReport.toString(), FILE_PATH);
        });
    }
}
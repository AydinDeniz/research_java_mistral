import java.util.ArrayList;
import java.util.List;

class Device {
    String id;
    double energyConsumption;

    public Device(String id, double energyConsumption) {
        this.id = id;
        this.energyConsumption = energyConsumption;
    }
}

class EnergyMonitor {
    private List<Device> devices;

    public EnergyMonitor() {
        this.devices = new ArrayList<>();
    }

    public void addDevice(Device device) {
        devices.add(device);
    }

    public double totalEnergyConsumption() {
        double total = 0;
        for (Device device : devices) {
            total += device.energyConsumption;
        }
        return total;
    }

    public void optimizeEnergyUsage() {
        // Apply predictive analytics to reduce energy usage
        // This is a placeholder for the actual optimization logic
        for (Device device : devices) {
            device.energyConsumption *= 0.9; // Example: reduce energy consumption by 10%
        }
    }
}

public class SmartBuildingEnergyMonitor {
    public static void main(String[] args) {
        EnergyMonitor monitor = new EnergyMonitor();

        Device device1 = new Device("Device1", 100.0);
        Device device2 = new Device("Device2", 150.0);
        Device device3 = new Device("Device3", 200.0);

        monitor.addDevice(device1);
        monitor.addDevice(device2);
        monitor.addDevice(device3);

        System.out.println("Total Energy Consumption before optimization: " + monitor.totalEnergyConsumption());

        monitor.optimizeEnergyUsage();

        System.out.println("Total Energy Consumption after optimization: " + monitor.totalEnergyConsumption());
    }
}
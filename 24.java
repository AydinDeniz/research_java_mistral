public class Drone {
    private double x;
    private double y;
    private double z;

    public Drone(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public void setPosition(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
}
import java.util.ArrayList;
import java.util.List;

public class PathPlanner {
    public List<Waypoint> planPath(Drone drone, Waypoint destination) {
        List<Waypoint> path = new ArrayList<>();
        // Simple straight-line path planning
        path.add(new Waypoint(drone.getX(), drone.getY(), drone.getZ()));
        path.add(destination);
        return path;
    }
}
public class Waypoint {
    private double x;
    private double y;
    private double z;

    public Waypoint(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }
}
import java.util.List;

public class ObstacleDetector {
    public boolean detectObstacle(Drone drone, List<Obstacle> obstacles) {
        for (Obstacle obstacle : obstacles) {
            if (obstacle.isInRange(drone)) {
                return true;
            }
        }
        return false;
    }

    public Waypoint avoidObstacle(Drone drone, Waypoint destination, List<Obstacle> obstacles) {
        // Simple obstacle avoidance: move around the obstacle
        for (Obstacle obstacle : obstacles) {
            if (obstacle.isInRange(drone)) {
                double newX = drone.getX() + (obstacle.getX() - drone.getX()) * 2;
                double newY = drone.getY() + (obstacle.getY() - drone.getY()) * 2;
                return new Waypoint(newX, newY, drone.getZ());
            }
        }
        return destination;
    }
}
public class Obstacle {
    private double x;
    private double y;
    private double z;
    private double range;

    public Obstacle(double x, double y, double z, double range) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.range = range;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public boolean isInRange(Drone drone) {
        double distance = Math.sqrt(Math.pow(x - drone.getX(), 2) + Math.pow(y - drone.getY(), 2) + Math.pow(z - drone.getZ(), 2));
        return distance <= range;
    }
}
import java.util.Random;

public class GPSSensor {
    private Random random = new Random();

    public Waypoint getCurrentPosition(Drone drone) {
        // Simulate GPS data with some noise
        double noiseX = random.nextDouble() * 0.1 - 0.05;
        double noiseY = random.nextDouble() * 0.1 - 0.05;
        double noiseZ = random.nextDouble() * 0.1 - 0.05;
        return new Waypoint(drone.getX() + noiseX, drone.getY() + noiseY, drone.getZ() + noiseZ);
    }
}
import java.util.List;

public class DroneControlSystem {
    private Drone drone;
    private PathPlanner pathPlanner;
    private ObstacleDetector obstacleDetector;
    private GPSSensor gpsSensor;

    public DroneControlSystem(Drone drone) {
        this.drone = drone;
        this.pathPlanner = new PathPlanner();
        this.obstacleDetector = new ObstacleDetector();
        this.gpsSensor = new GPSSensor();
    }

    public void navigateTo(Waypoint destination, List<Obstacle> obstacles) {
        List<Waypoint> path = pathPlanner.planPath(drone, destination);
        for (Waypoint waypoint : path) {
            if (obstacleDetector.detectObstacle(drone, obstacles)) {
                waypoint = obstacleDetector.avoidObstacle(drone, waypoint, obstacles);
            }
            drone.setPosition(waypoint.getX(), waypoint.getY(), waypoint.getZ());
            Waypoint currentPosition = gpsSensor.getCurrentPosition(drone);
            System.out.println("Drone Position: (" + currentPosition.getX() + ", " + currentPosition.getY() + ", " + currentPosition.getZ() + ")");
        }
    }

    public static void main(String[] args) {
        Drone drone = new Drone(0, 0, 0);
        DroneControlSystem controlSystem = new DroneControlSystem(drone);
        Waypoint destination = new Waypoint(10, 10, 10);
        List<Obstacle> obstacles = List.of(new Obstacle(5, 5, 5, 2));
        controlSystem.navigateTo(destination, obstacles);
    }
}
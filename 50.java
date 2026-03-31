import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

public class MQTTClientService {
    private static final String BROKER_URL = "tcp://your_mqtt_broker_url:1883";
    private static final String TOPIC = "vehicle/sensor/data";
    private MqttClient mqttClient;

    public MQTTClientService() throws MqttException {
        mqttClient = new MqttClient(BROKER_URL, MqttClient.generateClientId());
        MqttConnectOptions connOpts = new MqttConnectOptions();
        connOpts.setCleanSession(true);
        mqttClient.connect(connOpts);
        mqttClient.subscribe(TOPIC, new IMqttMessageListener() {
            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                String payload = new String(message.getPayload());
                handleSensorData(payload);
            }
        });
    }

    private void handleSensorData(String data) {
        // Process and store sensor data
        System.out.println("Received sensor data: " + data);
        // Store data in time-series database
        TimeSeriesDatabaseService.storeData(data);
    }
}
import org.influxdb.InfluxDB;
import org.influxdb.InfluxDBFactory;
import org.influxdb.dto.Point;

public class TimeSeriesDatabaseService {
    private static final String DB_URL = "http://your_influxdb_url:8086";
    private static final String DB_NAME = "vehicle_telemetry";
    private static final String USERNAME = "your_username";
    private static final String PASSWORD = "your_password";
    private static InfluxDB influxDB;

    static {
        influxDB = InfluxDBFactory.connect(DB_URL, USERNAME, PASSWORD);
        influxDB.createDatabase(DB_NAME);
        influxDB.setDatabase(DB_NAME);
    }

    public static void storeData(String data) {
        // Parse data and create a Point
        Point point = Point.measurement("sensor_data")
                .time(System.currentTimeMillis(), java.util.concurrent.TimeUnit.MILLISECONDS)
                .addField("value", Double.parseDouble(data))
                .build();
        influxDB.write(point);
    }
}
import weka.classifiers.Classifier;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.converters.ConverterUtils.DataSource;

public class MachineLearningService {
    private Classifier classifier;
    private Instances data;

    public MachineLearningService(String modelPath, String dataPath) throws Exception {
        // Load the machine learning model
        classifier = (Classifier) weka.core.SerializationHelper.read(modelPath);
        // Load the dataset
        DataSource source = new DataSource(dataPath);
        data = source.getDataSet();
        data.setClassIndex(data.numAttributes() - 1);
    }

    public double predictFailure(Instance instance) throws Exception {
        double[] distribution = classifier.distributionForInstance(instance);
        return distribution[1]; // Assuming the second class is failure
    }
}
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DashboardController {
    private final TimeSeriesDatabaseService timeSeriesService;
    private final MachineLearningService mlService;

    public DashboardController(TimeSeriesDatabaseService timeSeriesService, MachineLearningService mlService) {
        this.timeSeriesService = timeSeriesService;
        this.mlService = mlService;
    }

    @GetMapping("/live-data")
    public List<String> getLiveData() {
        // Fetch live data from the time-series database
        return timeSeriesService.getLiveData();
    }

    @GetMapping("/anomaly-alerts")
    public List<String> getAnomalyAlerts() {
        // Fetch anomaly alerts based on machine learning predictions
        return mlService.getAnomalyAlerts();
    }

    @GetMapping("/maintenance-schedule")
    public List<String> getMaintenanceSchedule() {
        // Fetch maintenance schedule based on predictions
        return mlService.getMaintenanceSchedule();
    }
}
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VehicleTelemetryApplication {
    public static void main(String[] args) {
        SpringApplication.run(VehicleTelemetryApplication.class, args);
    }
}
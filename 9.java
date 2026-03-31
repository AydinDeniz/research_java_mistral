// Device.java
public abstract class Device {
    protected String name;
    protected boolean state;

    public Device(String name) {
        this.name = name;
        this.state = false;
    }

    public String getName() {
        return name;
    }

    public boolean isOn() {
        return state;
    }

    public void turnOn() {
        state = true;
    }

    public void turnOff() {
        state = false;
    }

    public abstract String getStatus();
}

// Light.java
public class Light extends Device {
    public Light(String name) {
        super(name);
    }

    @Override
    public String getStatus() {
        return name + " is " + (state ? "on" : "off");
    }
}

// Thermostat.java
public class Thermostat extends Device {
    private double temperature;

    public Thermostat(String name) {
        super(name);
        this.temperature = 20.0;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    @Override
    public String getStatus() {
        return name + " is set to " + temperature + "°C";
    }
}
// SmartHomeApp.java
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SmartHomeApp extends Application {
    private Light light = new Light("Living Room Light");
    private Thermostat thermostat = new Thermostat("Living Room Thermostat");

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox();

        Label lightLabel = new Label(light.getStatus());
        Button lightToggleButton = new Button("Toggle Light");
        lightToggleButton.setOnAction(e -> {
            light.state = !light.state;
            lightLabel.setText(light.getStatus());
        });

        Label thermostatLabel = new Label(thermostat.getStatus());
        Button thermostatUpButton = new Button("Increase Temperature");
        thermostatUpButton.setOnAction(e -> {
            thermostat.setTemperature(thermostat.getTemperature() + 1);
            thermostatLabel.setText(thermostat.getStatus());
        });

        Button thermostatDownButton = new Button("Decrease Temperature");
        thermostatDownButton.setOnAction(e -> {
            thermostat.setTemperature(thermostat.getTemperature() - 1);
            thermostatLabel.setText(thermostat.getStatus());
        });

        root.getChildren().addAll(lightLabel, lightToggleButton, thermostatLabel, thermostatUpButton, thermostatDownButton);

        Scene scene = new Scene(root, 300, 200);
        primaryStage.setTitle("Smart Home");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
// AutomationEngine.java
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

public class AutomationEngine {
    private ScriptEngine engine;

    public AutomationEngine() {
        ScriptEngineManager manager = new ScriptEngineManager();
        engine = manager.getEngineByName("nashorn");
    }

    public void executeScript(String script) {
        try {
            engine.eval(script);
        } catch (ScriptException e) {
            e.printStackTrace();
        }
    }
}
// SmartHomeApp.java (updated)
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SmartHomeApp extends Application {
    private Light light = new Light("Living Room Light");
    private Thermostat thermostat = new Thermostat("Living Room Thermostat");
    private AutomationEngine automationEngine = new AutomationEngine();

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox();

        Label lightLabel = new Label(light.getStatus());
        Button lightToggleButton = new Button("Toggle Light");
        lightToggleButton.setOnAction(e -> {
            light.state = !light.state;
            lightLabel.setText(light.getStatus());
        });

        Label thermostatLabel = new Label(thermostat.getStatus());
        Button thermostatUpButton = new Button("Increase Temperature");
        thermostatUpButton.setOnAction(e -> {
            thermostat.setTemperature(thermostat.getTemperature() + 1);
            thermostatLabel.setText(thermostat.getStatus());
        });

        Button thermostatDownButton = new Button("Decrease Temperature");
        thermostatDownButton.setOnAction(e -> {
            thermostat.setTemperature(thermostat.getTemperature() - 1);
            thermostatLabel.setText(thermostat.getStatus());
        });

        TextArea scriptArea = new TextArea();
        scriptArea.setPrefHeight(100);
        Button executeScriptButton = new Button("Execute Script");
        executeScriptButton.setOnAction(e -> {
            String script = scriptArea.getText();
            automationEngine.executeScript(script);
        });

        root.getChildren().addAll(lightLabel, lightToggleButton, thermostatLabel, thermostatUpButton, thermostatDownButton, scriptArea, executeScriptButton);

        Scene scene = new Scene(root, 400, 300);
        primaryStage.setTitle("Smart Home");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
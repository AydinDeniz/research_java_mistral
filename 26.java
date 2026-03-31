package com.example.trafficmanagement.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class TrafficLight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String location;
    private String status; // "green", "yellow", "red"

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
package com.example.trafficmanagement.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String licensePlate;
    private String currentLocation;

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }
}
package com.example.trafficmanagement.repository;

import com.example.trafficmanagement.model.TrafficLight;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrafficLightRepository extends JpaRepository<TrafficLight, Long> {
}
package com.example.trafficmanagement.repository;

import com.example.trafficmanagement.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
}
package com.example.trafficmanagement.service;

import com.example.trafficmanagement.model.TrafficLight;
import com.example.trafficmanagement.repository.TrafficLightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrafficLightService {
    @Autowired
    private TrafficLightRepository trafficLightRepository;

    public List<TrafficLight> getAllTrafficLights() {
        return trafficLightRepository.findAll();
    }

    public TrafficLight getTrafficLightById(Long id) {
        return trafficLightRepository.findById(id).orElse(null);
    }

    public TrafficLight updateTrafficLightStatus(Long id, String status) {
        TrafficLight trafficLight = trafficLightRepository.findById(id).orElse(null);
        if (trafficLight != null) {
            trafficLight.setStatus(status);
            return trafficLightRepository.save(trafficLight);
        }
        return null;
    }
}
package com.example.trafficmanagement.service;

import com.example.trafficmanagement.model.Vehicle;
import com.example.trafficmanagement.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleService {
    @Autowired
    private VehicleRepository vehicleRepository;

    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    public Vehicle getVehicleById(Long id) {
        return vehicleRepository.findById(id).orElse(null);
    }

    public Vehicle updateVehicleLocation(Long id, String location) {
        Vehicle vehicle = vehicleRepository.findById(id).orElse(null);
        if (vehicle != null) {
            vehicle.setCurrentLocation(location);
            return vehicleRepository.save(vehicle);
        }
        return null;
    }
}
package com.example.trafficmanagement.controller;

import com.example.trafficmanagement.model.TrafficLight;
import com.example.trafficmanagement.service.TrafficLightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/traffic-lights")
public class TrafficLightController {
    @Autowired
    private TrafficLightService trafficLightService;

    @GetMapping
    public List<TrafficLight> getAllTrafficLights() {
        return trafficLightService.getAllTrafficLights();
    }

    @GetMapping("/{id}")
    public TrafficLight getTrafficLightById(@PathVariable Long id) {
        return trafficLightService.getTrafficLightById(id);
    }

    @PutMapping("/{id}")
    public TrafficLight updateTrafficLightStatus(@PathVariable Long id, @RequestParam String status) {
        return trafficLightService.updateTrafficLightStatus(id, status);
    }
}
package com.example.trafficmanagement.controller;

import com.example.trafficmanagement.model.Vehicle;
import com.example.trafficmanagement.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {
    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    public List<Vehicle> getAllVehicles() {
        return vehicleService.getAllVehicles();
    }

    @GetMapping("/{id}")
    public Vehicle getVehicleById(@PathVariable Long id) {
        return vehicleService.getVehicleById(id);
    }

    @PutMapping("/{id}")
    public Vehicle updateVehicleLocation(@PathVariable Long id, @RequestParam String location) {
        return vehicleService.updateVehicleLocation(id, location);
    }
}
package com.example.trafficmanagement.service;

import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;

import java.io.File;
import java.io.IOException;

public class TrafficPredictionService {
    private MultiLayerNetwork model;

    public TrafficPredictionService() throws IOException {
        model = ModelSerializer.restoreMultiLayerNetwork(new File("path/to/model.zip"));
    }

    public double[] predictTraffic(double[] input) {
        INDArray inputArray = Nd4j.create(input);
        INDArray outputArray = model.output(inputArray);
        return outputArray.toDoubleVector();
    }
}
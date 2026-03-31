public class Address {
    private String street;
    private String city;
    private String zipCode;

    // Getters and setters
    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }
}

public class User {
    private String name;
    private int age;
    private Address address;

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }
}
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UserController {

    @PostMapping("/users")
    public ResponseEntity<String> processUser(@RequestBody User user) {
        // Perform business logic calculations
        String response = performBusinessLogic(user);

        return ResponseEntity.ok(response);
    }

    private String performBusinessLogic(User user) {
        // Example business logic: concatenate user details
        String userDetails = "Name: " + user.getName() + ", Age: " + user.getAge() + ", Address: " +
                user.getAddress().getStreet() + ", " + user.getAddress().getCity() + ", " + user.getAddress().getZipCode();

        // Perform additional business logic as needed
        // For example, you could calculate a score or validate the data

        return userDetails;
    }
}
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RestApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(RestApiApplication.class, args);
    }
}
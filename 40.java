import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

public class BlockchainNetwork {
    private Web3j web3;

    public BlockchainNetwork(String url) {
        web3 = Web3j.build(new HttpService(url));
    }

    public Web3j getWeb3() {
        return web3;
    }
}
pragma solidity ^0.8.0;

contract SupplyChain {
    struct Product {
        string id;
        string name;
        string manufacturer;
        string[] history;
    }

    mapping(string => Product) public products;

    event ProductCreated(string id, string name, string manufacturer);
    event ProductUpdated(string id, string history);

    function createProduct(string memory id, string memory name, string memory manufacturer) public {
        products[id] = Product(id, name, manufacturer, new string[](0));
        emit ProductCreated(id, name, manufacturer);
    }

    function updateProductHistory(string memory id, string memory history) public {
        products[id].history.push(history);
        emit ProductUpdated(id, history);
    }

    function getProductHistory(string memory id) public view returns (string[] memory) {
        return products[id].history;
    }
}
import org.web3j.tx.Contract;
import org.web3j.tx.gas.DefaultGasProvider;

public class SupplyChainContract {
    private Contract contract;

    public SupplyChainContract(Web3j web3, String contractAddress) {
        contract = SupplyChain.load(contractAddress, web3, getCredentials(), new DefaultGasProvider());
    }

    public void createProduct(String id, String name, String manufacturer) throws Exception {
        contract.createProduct(id, name, manufacturer).send();
    }

    public void updateProductHistory(String id, String history) throws Exception {
        contract.updateProductHistory(id, history).send();
    }

    public List<String> getProductHistory(String id) throws Exception {
        return contract.getProductHistory(id).send();
    }

    private Credentials getCredentials() {
        // Implement credential retrieval logic
        return null;
    }
}
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SupplyChainApp extends Application {
    private SupplyChainContract contract;

    @Override
    public void start(Stage primaryStage) {
        BlockchainNetwork network = new BlockchainNetwork("http://localhost:8545");
        contract = new SupplyChainContract(network.getWeb3(), "0xContractAddress");

        TextField productIdField = new TextField();
        TextField productNameField = new TextField();
        TextField manufacturerField = new TextField();
        TextField historyField = new TextField();
        TextArea historyArea = new TextArea();

        Button registerButton = new Button("Register Product");
        registerButton.setOnAction(e -> {
            try {
                contract.createProduct(productIdField.getText(), productNameField.getText(), manufacturerField.getText());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        Button updateButton = new Button("Update History");
        updateButton.setOnAction(e -> {
            try {
                contract.updateProductHistory(productIdField.getText(), historyField.getText());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        Button viewButton = new Button("View History");
        viewButton.setOnAction(e -> {
            try {
                List<String> history = contract.getProductHistory(productIdField.getText());
                historyArea.setText(String.join("\n", history));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox layout = new VBox(10);
        layout.getChildren().addAll(productIdField, productNameField, manufacturerField, historyField, historyArea, registerButton, updateButton, viewButton);

        Scene scene = new Scene(layout, 400, 400);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Supply Chain Tracking");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
98.
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.xml.sax.SAXException;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@SpringBootApplication
public class InvoiceProcessingApplication {
    public static void main(String[] args) {
        SpringApplication.run(InvoiceProcessingApplication.class, args);
    }
}

@RestController
@RequestMapping("/invoices")
class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @PostMapping("/upload")
    public String uploadInvoice(@RequestParam("file") MultipartFile file) {
        try {
            invoiceService.processInvoice(file);
            return "Invoice processed successfully";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error processing invoice";
        }
    }
}

@Service
class InvoiceService {

    public void processInvoice(MultipartFile file) throws Exception {
        String xmlContent = new String(file.getBytes());

        // Validate XML against schema
        validateXMLSchema(xmlContent);

        // Parse XML to Invoice object
        Invoice invoice = parseXML(xmlContent);

        // Calculate totals with tax rules
        BigDecimal total = calculateTotal(invoice);

        // Store invoice data and computed summaries in PostgreSQL
        storeInvoice(invoice, total);
    }

    private void validateXMLSchema(String xmlContent) throws IOException, SAXException {
        SchemaFactory factory = SchemaFactory.newInstance("http://www.w3.org/2001/XMLSchema");
        Schema schema = factory.newSchema(new StreamSource(new StringReader(xmlSchema)));
        Validator validator = schema.newValidator();
        validator.validate(new StreamSource(new StringReader(xmlContent)));
    }

    private Invoice parseXML(String xmlContent) throws Exception {
        JAXBContext context = JAXBContext.newInstance(Invoice.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        return (Invoice) unmarshaller.unmarshal(new StringReader(xmlContent));
    }

    private BigDecimal calculateTotal(Invoice invoice) {
        BigDecimal subtotal = invoice.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(invoice.getTaxRate()));
        return subtotal.add(tax);
    }

    private void storeInvoice(Invoice invoice, BigDecimal total) throws SQLException {
        String url = "jdbc:postgresql://localhost:5432/invoices";
        String user = "username";
        String password = "password";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "INSERT INTO invoices (id, total) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, invoice.getId());
                stmt.setBigDecimal(2, total);
                stmt.executeUpdate();
            }
        }
    }
}

class Invoice {
    private String id;
    private List<Item> items;
    private double taxRate;

    // Getters and setters
}

class Item {
    private String name;
    private int quantity;
    private BigDecimal price;

    // Getters and setters
}

String xmlSchema = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
        "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">" +
        "<xs:element name=\"Invoice\">" +
        "<xs:complexType>" +
        "<xs:sequence>" +
        "<xs:element name=\"id\" type=\"xs:string\"/>" +
        "<xs:element name=\"items\" maxOccurs=\"unbounded\">" +
        "<xs:complexType>" +
        "<xs:sequence>" +
        "<xs:element name=\"name\" type=\"xs:string\"/>" +
        "<xs:element name=\"quantity\" type=\"xs:int\"/>" +
        "<xs:element name=\"price\" type=\"xs:decimal\"/>" +
        "</xs:sequence>" +
        "</xs:complexType>" +
        "</xs:element>" +
        "<xs:element name=\"taxRate\" type=\"xs:double\"/>" +
        "</xs:sequence>" +
        "</xs:complexType>" +
        "</xs:element>" +
        "</xs:schema>";
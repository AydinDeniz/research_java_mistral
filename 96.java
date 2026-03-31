import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class KafkaMessageTransformer {

    public static void main(String[] args) {
        String inputTopic = "input-topic";
        String outputTopic = "output-topic";
        String bootstrapServers = "localhost:9092";
        String groupId = "message-transformer-group";

        Properties consumerProps = new Properties();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        Properties producerProps = new Properties();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProps);
        consumer.subscribe(Collections.singletonList(inputTopic));

        KafkaProducer<String, String> producer = new KafkaProducer<>(producerProps);

        List<Map<String, Object>> rules = loadRules("config.yaml");

        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(100));
            for (ConsumerRecord<String, String> record : records) {
                String transformedValue = transformMessage(record.value(), rules);
                producer.send(new ProducerRecord<>(outputTopic, record.key(), transformedValue));
            }
        }
    }

    private static List<Map<String, Object>> loadRules(String filePath) {
        Yaml yaml = new Yaml();
        try (InputStream inputStream = KafkaMessageTransformer.class.getClassLoader().getResourceAsStream(filePath)) {
            if (inputStream == null) {
                throw new RuntimeException("Unable to find " + filePath);
            }
            return yaml.load(inputStream);
        } catch (Exception e) {
            throw new RuntimeException("Error loading rules from " + filePath, e);
        }
    }

    private static String transformMessage(String message, List<Map<String, Object>> rules) {
        for (Map<String, Object> rule : rules) {
            String type = (String) rule.get("type");
            switch (type) {
                case "uppercase":
                    message = message.toUpperCase();
                    break;
                case "prefix":
                    String value = (String) rule.get("value");
                    message = value + message;
                    break;
                // Add more transformation rules as needed
                default:
                    throw new RuntimeException("Unknown rule type: " + type);
            }
        }
        return message;
    }
}
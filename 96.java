import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

public class KafkaTransformer {

    public static void main(String[] args) throws Exception {
        // Load configuration from YAML file
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        Config config = mapper.readValue(new FileInputStream(new File("config.yaml")), Config.class);

        // Create Kafka consumer
        Properties consumerProps = new Properties();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, config.getBootstrapServers());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, config.getGroupId());
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProps);

        // Subscribe to source topic
        consumer.subscribe(List.of(config.getSourceTopic()));

        // Create Kafka producer
        Properties producerProps = new Properties();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, config.getBootstrapServers());
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        KafkaProducer<String, String> producer = new KafkaProducer<>(producerProps);

        // Create executor service to handle message processing
        ExecutorService executor = Executors.newFixedThreadPool(config.getThreads());

        // Process messages
        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(100);
            for (ConsumerRecord<String, String> record : records) {
                executor.submit(() -> processMessage(record, producer, config.getRules()));
            }
        }
    }

    private static void processMessage(ConsumerRecord<String, String> record, KafkaProducer<String, String> producer, List<Rule> rules) {
        String message = record.value();
        for (Rule rule : rules) {
            message = applyRule(message, rule);
        }
        producer.send(new ProducerRecord<>(rule.getDestinationTopic(), message));
    }

    private static String applyRule(String message, Rule rule) {
        // Apply transformation based on rule type
        switch (rule.getType()) {
            case "replace":
                return message.replace(rule.getPattern(), rule.getReplacement());
            case "append":
                return message + rule.getSuffix();
            default:
                return message;
        }
    }

    public static class Config {
        private String bootstrapServers;
        private String groupId;
        private String sourceTopic;
        private String destinationTopic;
        private List<Rule> rules;
        private int threads;

        public String getBootstrapServers() {
            return bootstrapServers;
        }

        public void setBootstrapServers(String bootstrapServers) {
            this.bootstrapServers = bootstrapServers;
        }

        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }

        public String getSourceTopic() {
            return sourceTopic;
        }

        public void setSourceTopic(String sourceTopic) {
            this.sourceTopic = sourceTopic;
        }

        public String getDestinationTopic() {
            return destinationTopic;
        }

        public void setDestinationTopic(String destinationTopic) {
            this.destinationTopic = destinationTopic;
        }

        public List<Rule> getRules() {
            return rules;
        }

        public void setRules(List<Rule> rules) {
            this.rules = rules;
        }

        public int getThreads() {
            return threads;
        }

        public void setThreads(int threads) {
            this.threads = threads;
        }
    }

    public static class Rule {
        private String type;
        private String pattern;
        private String replacement;
        private String suffix;
        private String destinationTopic;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getPattern() {
            return pattern;
        }

        public void setPattern(String pattern) {
            this.pattern = pattern;
        }

        public String getReplacement() {
            return replacement;
        }

        public void setReplacement(String replacement) {
            this.replacement = replacement;
        }

        public String getSuffix() {
            return suffix;
        }

        public void setSuffix(String suffix) {
            this.suffix = suffix;
        }

        public String getDestinationTopic() {
            return destinationTopic;
        }

        public void setDestinationTopic(String destinationTopic) {
            this.destinationTopic = destinationTopic;
        }
    }
}
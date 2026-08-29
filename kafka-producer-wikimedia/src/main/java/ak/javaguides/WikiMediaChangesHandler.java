package ak.javaguides;


import com.launchdarkly.eventsource.EventHandler;
import com.launchdarkly.eventsource.MessageEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;


public class WikiMediaChangesHandler implements EventHandler {

    private static final Logger LOGGER= LoggerFactory.getLogger(WikiMediaChangesProducer.class);
    private KafkaTemplate<String, String> kafkaTemplate;
    private String topic;

    public WikiMediaChangesHandler(KafkaTemplate<String, String> kafkaTemplate, String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void onOpen() throws Exception {
        LOGGER.info("Wikimedia EventSource connection opened!");
    }

    @Override
    public void onClosed() throws Exception {
        LOGGER.info("Wikimedia EventSource connection closed!");
    }

    @Override
    public void onMessage(String s, MessageEvent messageEvent) throws Exception {
        LOGGER.info("Event data -> {}", messageEvent.getData());

        kafkaTemplate.send(topic, messageEvent.getData());
    }

    @Override
    public void onComment(String s) throws Exception {
        LOGGER.info("Comment -> {}", s);
    }

    @Override
    public void onError(Throwable throwable) {
        LOGGER.error("Wikimedia EventSource error!", throwable);
    }
}

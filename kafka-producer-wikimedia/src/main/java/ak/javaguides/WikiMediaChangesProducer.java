package ak.javaguides;

import com.launchdarkly.eventsource.EventHandler;
import com.launchdarkly.eventsource.EventSource;
import okhttp3.Headers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.concurrent.TimeUnit;

@Service
public class WikiMediaChangesProducer {
    private static final Logger LOGGER = LoggerFactory.getLogger(WikiMediaChangesProducer.class);

    KafkaTemplate<String, String > kafkaTemplate;

    public WikiMediaChangesProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage() throws InterruptedException {
        LOGGER.info("Entered inside sendMessage");
        String topic = "wikimedia_recentchange";

        //To read real time stream data from wikimedia we use event source

        EventHandler eventHandler = new WikiMediaChangesHandler(kafkaTemplate, topic);
        String restUrl = "https://stream.wikimedia.org/v2/stream/recentchange";
        Headers headers = new Headers.Builder()
                .add("User-Agent", "springboot-kafka-tutorial/1.0 (learning project)")
                .build();

        EventSource.Builder builder =
                new EventSource.Builder(eventHandler, URI.create(restUrl))
                        .headers(headers);
        //EventSource.Builder builder = new EventSource.Builder(eventHandler, URI.create(restUrl));
        EventSource eventSource = builder.build();
        eventSource.start();
        TimeUnit.MINUTES.sleep(10);

    }

}

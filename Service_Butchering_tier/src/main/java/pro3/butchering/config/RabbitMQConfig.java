package pro3.butchering.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
  // We listen to this queue
  public static final String EXCHANGE_NAME = "slaughterhouse.exchange";

  // 1. Listen for "Animal Ready" event (From Reception)
  public static final String QUEUE_READY = "q.animal-butchering";
  public static final String KEY_READY = "animal.butchering.ready";

  // 2. Listen for "Commands" (From Client)
  public static final String QUEUE_COMMANDS = "q.butchering-commands";
  public static final String KEY_CMD_PART = "butchering.part.register";
  public static final String KEY_CMD_PACK = "butchering.product.pack";

  @Bean
  public TopicExchange exchange() { return new TopicExchange(EXCHANGE_NAME); }

  // --- Animal Ready Queue ---
  @Bean
  public Queue queueReady() { return new Queue(QUEUE_READY, true); }
  @Bean
  public Binding bindingReady(Queue queueReady, TopicExchange exchange) {
    return BindingBuilder.bind(queueReady).to(exchange).with(KEY_READY);
  }

  // --- Command Queue ---
  @Bean
  public Queue commandQueue() { return new Queue(QUEUE_COMMANDS, true); }

  @Bean
  public Binding bindingPart(Queue commandQueue, TopicExchange exchange) {
    return BindingBuilder.bind(commandQueue).to(exchange).with(KEY_CMD_PART);
  }
  @Bean
  public Binding bindingPack(Queue commandQueue, TopicExchange exchange) {
    return BindingBuilder.bind(commandQueue).to(exchange).with(KEY_CMD_PACK);
  }

  // --- THE CONVERTER ---
  @Bean
  @SuppressWarnings("deprecation") // This silences the warning!
  public MessageConverter jsonMessageConverter() {
    ObjectMapper objectMapper = new ObjectMapper();

    // 1. Fix the Date Error
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // 2. Return the standard converter using our fixed ObjectMapper
    return new Jackson2JsonMessageConverter(objectMapper);
  }
}
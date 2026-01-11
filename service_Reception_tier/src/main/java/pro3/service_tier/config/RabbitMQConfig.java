package pro3.service_tier.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter; // It's okay!
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class RabbitMQConfig {

  public static final String EXCHANGE_NAME = "slaughterhouse.exchange";
  public static final String QUEUE_NAME = "q.animal-registration";
  public static final String REGISTRATION_ROUTING_KEY = "animal.registration.key";

  @Bean
  public TopicExchange exchange() {
    return new TopicExchange(EXCHANGE_NAME);
  }

  @Bean
  public Queue queue() {
    return new Queue(QUEUE_NAME, true);
  }

  @Bean
  public Binding binding(Queue queue, TopicExchange exchange) {
    return BindingBuilder.bind(queue).to(exchange).with(REGISTRATION_ROUTING_KEY);
  }

  // --- THE FIXED CONVERTER ---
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
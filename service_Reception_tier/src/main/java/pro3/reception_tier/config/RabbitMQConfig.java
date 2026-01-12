package pro3.reception_tier.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class RabbitMQConfig {

  public static final String EXCHANGE_NAME = "slaughterhouse.exchange";
  public static final String QUEUE_NAME = "q.animal-registration";
  public static final String REGISTRATION_ROUTING_KEY = "animal.registration.key";

  @Bean
  public TopicExchange exchange() { return new TopicExchange(EXCHANGE_NAME); }

  @Bean
  public Queue queue() { return new Queue(QUEUE_NAME, true); }

  @Bean
  public Binding binding(Queue queue, TopicExchange exchange) {
    return BindingBuilder.bind(queue).to(exchange).with(REGISTRATION_ROUTING_KEY);
  }

  @Bean
  public MessageConverter jsonMessageConverter() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    return new Jackson2JsonMessageConverter(objectMapper);
  }
}
package pro3.client.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClientRabbitConfig {

  // The exchange we are sending to
  public static final String EXCHANGE_NAME = "slaughterhouse.exchange";

  // Routing keys to target specific actions
  public static final String KEY_REGISTER_ANIMAL = "animal.registration.key"; // Targets Reception
  public static final String KEY_REGISTER_PART = "butchering.part.register"; // Targets Butchering
  public static final String KEY_PACK_PRODUCT = "butchering.product.pack"; // Targets Butchering

  @Bean
  public Jackson2JsonMessageConverter producerJackson2MessageConverter() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    return new Jackson2JsonMessageConverter(objectMapper);
  }
}
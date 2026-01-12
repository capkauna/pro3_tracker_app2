package pro3.reception_tier.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature; // Import this
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule; // Import this
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.AbstractMessageConverter;
import org.springframework.amqp.support.converter.MessageConversionException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class CustomJsonMessageConverter extends AbstractMessageConverter {

  private final ObjectMapper objectMapper;

  public CustomJsonMessageConverter() {
    this.objectMapper = new ObjectMapper();

    // 1. Register the module that handles LocalDate
    this.objectMapper.registerModule(new JavaTimeModule());

    // 2. Tell Jackson to write dates as Strings ("2026-01-01") not arrays ([2026, 1, 1])
    this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
  }

  // ... (Keep the createMessage and fromMessage methods exactly as they were) ...
  @Override
  protected Message createMessage(Object object, MessageProperties messageProperties) {
    try {
      byte[] bytes = objectMapper.writeValueAsBytes(object);
      messageProperties.setContentType("application/json");
      messageProperties.setContentEncoding(StandardCharsets.UTF_8.name());
      messageProperties.setContentLength(bytes.length);
      return new Message(bytes, messageProperties);
    } catch (IOException e) {
      throw new MessageConversionException("Failed to convert object to JSON", e);
    }
  }

  @Override
  public Object fromMessage(Message message) throws MessageConversionException {
    try {
      return objectMapper.readValue(message.getBody(), Object.class);
    } catch (IOException e) {
      throw new MessageConversionException("Failed to convert JSON to object", e);
    }
  }
}
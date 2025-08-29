package ch.teko.onlineshopbackend.config.properties;


import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@Data
@ConfigurationProperties(prefix = "app.mail")
public class EmailProperties {
    private String from;
    private String to;

}

package DrivingSchool.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "upload")
public class AppConfig {

	private String dir;

	private String url;


}

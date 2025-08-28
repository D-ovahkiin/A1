package DrivingSchool.controller.vo;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "upload")
public class Uploadimage {
	private String dir;

	private String url;
}

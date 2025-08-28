package DrivingSchool;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication(scanBasePackages = "DrivingSchool")
@MapperScan("DrivingSchool.mapper")
@EnableCaching
@EnableAspectJAutoProxy(proxyTargetClass = true) // 关键注解
public class Application {

	public static void main(String[] args) {
		//SpringApplication.run(Application.class, args);
		SpringApplication springApplication = new SpringApplication(Application.class);
		ConfigurableApplicationContext configurableApplicationContext = springApplication.run(args);
		// 解决WebSocket不能注入的问题
		// WebSocketServer.setApplicationContext(configurableApplicationContext);
	}

}

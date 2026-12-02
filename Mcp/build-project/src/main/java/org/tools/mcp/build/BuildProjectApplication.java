package org.tools.mcp.build;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BuildProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(BuildProjectApplication.class, args);
    }

}

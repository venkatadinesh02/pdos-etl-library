package com.swacorp.pdos.etl.library.config;


import lombok.extern.log4j.Log4j2;
import org.apache.camel.spring.javaconfig.CamelConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableMBeanExport;
import org.springframework.context.annotation.PropertySource;
import org.springframework.retry.annotation.EnableRetry;

import static org.springframework.jmx.support.RegistrationPolicy.IGNORE_EXISTING;

/**
 * Created by amishmenon on 2019-08-23
 */

@Configuration
@Log4j2
@PropertySource("classpath:app.properties")
@ComponentScan("com.swacorp.pdos")
@EnableMBeanExport(registration = IGNORE_EXISTING)
@EnableRetry
public class AppConfig extends CamelConfiguration {

}

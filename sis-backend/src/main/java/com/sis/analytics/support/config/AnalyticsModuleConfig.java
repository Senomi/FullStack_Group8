package com.sis.analytics.support.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/** Registers the analytics module's configuration properties. Lives inside the module, touches nothing shared. */
@Configuration
@EnableConfigurationProperties(AnalyticsProperties.class)
public class AnalyticsModuleConfig {
}

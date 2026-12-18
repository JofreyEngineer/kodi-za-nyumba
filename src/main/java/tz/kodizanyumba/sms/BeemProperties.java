
package tz.kodizanyumba.sms;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "beem")
public record BeemProperties(
        String baseUrl,
        String apiKey,
        String secretKey,
        String senderName,
        boolean enabled
) {}

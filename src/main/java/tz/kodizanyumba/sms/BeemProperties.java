package tz.kodizanyumba.sms;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "beem")
public record BeemProperties(
    String baseUrl,
    String apiKey,
    String secretKey,
    String senderName,
    boolean enabled
) {
    public BeemProperties {
        baseUrl = "https://apisms.beem.africa";
        apiKey = "6417544b4ce9c762";
        secretKey = "YTE1MGFmMDZmMTRjYzI3NzFmNjFhMGQ3NWZiOTAxMzIyMTI1Mjg0NTM5NTU4MzUwMjVjN2Y1NGIxMWQ1OGUxYw==";
        senderName = "ONESMO";
        enabled = true;
    }
}

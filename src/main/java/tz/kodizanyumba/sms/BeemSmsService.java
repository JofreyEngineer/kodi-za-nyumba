package tz.kodizanyumba.sms;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Service
public class BeemSmsService {
    private final BeemProperties config;
    private final RestClient client;
    public BeemSmsService(BeemProperties config, RestClient.Builder builder){this.config=config;this.client=builder.build();}

    public void send(String phone, String message){
        if(!config.enabled()) return;
        if(config.apiKey()==null || config.apiKey().isBlank() || config.secretKey()==null || config.secretKey().isBlank()
                || config.senderName()==null || config.senderName().isBlank())
            throw new IllegalStateException("Configure BEEM_API_KEY, BEEM_SECRET_KEY and BEEM_SENDER_NAME");
        String auth=Base64.getEncoder().encodeToString((config.apiKey()+":"+config.secretKey()).getBytes(StandardCharsets.UTF_8));
        client.post().uri(config.baseUrl()).contentType(MediaType.APPLICATION_JSON)
          .header(HttpHeaders.AUTHORIZATION,"Basic "+auth)
          .body(Map.of("source_addr",config.senderName(),"encoding",0,"schedule_time","","message",message,
                       "recipients",new Object[]{Map.of("recipient_id","1","dest_addr",phone)}))
          .retrieve().toBodilessEntity();
    }
}

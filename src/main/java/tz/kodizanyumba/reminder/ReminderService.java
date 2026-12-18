package tz.kodizanyumba.reminder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tz.kodizanyumba.sms.BeemSmsService;
import tz.kodizanyumba.tenant.Tenant;
import tz.kodizanyumba.tenant.TenantRepository;
import java.time.*;
import java.text.NumberFormat;
import java.util.Locale;

@Service
public class ReminderService {
    private static final Logger log=LoggerFactory.getLogger(ReminderService.class);
    private final TenantRepository tenants; private final BeemSmsService sms; private final ZoneId zone;
    public ReminderService(TenantRepository tenants,BeemSmsService sms,
       @org.springframework.beans.factory.annotation.Value("${app.reminders.zone:Africa/Dar_es_Salaam}") String zone){
        this.tenants=tenants; this.sms=sms; this.zone=ZoneId.of(zone);
    }
    @Scheduled(cron="${app.reminders.cron:0 30 16 * * *}", zone="${app.reminders.zone:Africa/Dar_es_Salaam}")
    public void sendDueReminders(){
        for(Tenant tenant:tenants.findByNextPaymentDate(LocalDate.now(zone).plusDays(2))){
            String message=String.format("Habari %s, kodi ya %s (chumba %d) ya TZS %s inalipwa tarehe %s. Tafadhali jiandae kufanya malipo. - Kodi za Nyumba",
                tenant.getName(),tenant.getHouseName(),tenant.getRoom(),NumberFormat.getNumberInstance(Locale.US).format(tenant.getRent()),tenant.getNextPaymentDate());
            try {
                sms.send(tenant.getPhone(),message);
                sms.send(tenant.getLandlordPhone(),"TAARIFA: Kodi ya %s, chumba %d, TZS %s inalipwa tarehe %s. Mpangaji: %s (%s).".formatted(
                    tenant.getHouseName(),tenant.getRoom(),NumberFormat.getNumberInstance(Locale.US).format(tenant.getRent()),tenant.getNextPaymentDate(),tenant.getName(),tenant.getPhone()));
            } catch(Exception ex){ log.error("Failed payment reminder for tenant {}",tenant.getId(),ex); }
        }
    }
}

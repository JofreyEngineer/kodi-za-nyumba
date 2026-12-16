package tz.kodizanyumba.tenant;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.YearMonth;

@RestController
@RequestMapping("/api/tenants")
@CrossOrigin(origins = "*")
public class TenantController {
    private final TenantRepository tenants;
    public TenantController(TenantRepository tenants){this.tenants=tenants;}

    public record TenantRequest(@NotBlank String name, @NotBlank String phone,
      @NotBlank String landlordName, @NotBlank String landlordPhone, @NotBlank String houseName,
      @Min(1) int room, @Positive long rent, @Min(1) @Max(12) int paymentPeriodMonths, @NotNull LocalDate nextPaymentDate) {}

    @GetMapping public java.util.List<Tenant> list(){return tenants.findAll();}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Tenant create(@Valid @RequestBody TenantRequest r){
        return tenants.save(new Tenant(r.name(),r.phone(),r.landlordName(),r.landlordPhone(),r.houseName(),r.room(),r.rent(),r.paymentPeriodMonths(),r.nextPaymentDate()));
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){tenants.deleteById(id);}
    @PutMapping("/{id}/payment-date")
    public Tenant updatePaymentDate(@PathVariable Long id,@RequestBody PaymentDateRequest r){
        Tenant t=tenants.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        t.setNextPaymentDate(r.nextPaymentDate()); return tenants.save(t);
    }
    @PostMapping("/{id}/payment-received")
    public Tenant paymentReceived(@PathVariable Long id){
        Tenant t=tenants.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        LocalDate next=t.getNextPaymentDate().plusMonths(t.getPaymentPeriodMonths());
        int day=t.getNextPaymentDate().getDayOfMonth();
        YearMonth month=YearMonth.from(next);
        t.setNextPaymentDate(month.atDay(Math.min(day,month.lengthOfMonth())));
        return tenants.save(t);
    }
    public record PaymentDateRequest(@NotNull LocalDate nextPaymentDate) {}
}

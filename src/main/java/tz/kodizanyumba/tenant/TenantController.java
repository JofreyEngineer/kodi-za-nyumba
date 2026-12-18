package tz.kodizanyumba.tenant;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tz.kodizanyumba.house.House;
import tz.kodizanyumba.house.HouseRepository;
import tz.kodizanyumba.payment.Payment;
import tz.kodizanyumba.payment.PaymentRepository;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tenants")
@CrossOrigin(origins = "*")
public class TenantController {
    private final TenantRepository tenants;
    private final HouseRepository houses;
    private final PaymentRepository payments;

    public TenantController(TenantRepository tenants, HouseRepository houses, PaymentRepository payments) {
        this.tenants = tenants;
        this.houses = houses;
        this.payments = payments;
    }

    public record TenantRequest(@NotBlank String name, @NotBlank String phone,
      @NotBlank String landlordName, @NotBlank String landlordPhone, Long houseId, String houseName,
      @Min(1) int room, @Positive long rent, @Min(1) @Max(12) int paymentPeriodMonths,
      @NotNull LocalDate nextPaymentDate) {}
    public record TenantUpdate(@NotBlank String name, @NotBlank String phone,
      @NotBlank String landlordName, @NotBlank String landlordPhone, @NotNull Long houseId,
      @Min(1) int room, @Positive long rent, @Min(1) @Max(12) int paymentPeriodMonths) {}
    public record HouseLinkRequest(@NotNull Long houseId) {}
    public record PaymentRequest(@NotNull @PastOrPresent LocalDate paidOn, @NotNull LocalDate expectedDueDate) {}
    public record PaymentDateRequest(@NotNull LocalDate nextPaymentDate) {}

    @GetMapping public List<Tenant> list() { return tenants.findAll(); }

    @GetMapping("/{id}")
    public Tenant detail(@PathVariable Long id) {
        return tenants.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    @Transactional
    public Tenant update(@PathVariable Long id, @Valid @RequestBody TenantUpdate request) {
        House house = lockHouse(request.houseId(), null);
        Tenant tenant = tenants.findForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        checkRoom(house, request.room(), id);
        tenant.updateDetails(request.name().trim(), request.phone().trim(), request.landlordName().trim(),
            request.landlordPhone().trim(), house.getId(), house.getName(), request.room(),
            request.rent(), request.paymentPeriodMonths());
        return tenants.save(tenant);
    }

    private House lockHouse(Long id, String name) {
        Long houseId = id != null ? id : houses.findByName(name == null ? "" : name)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "House not found")).getId();
        return houses.findForUpdate(houseId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "House not found"));
    }

    private void checkRoom(House house, int room, Long exceptTenant) {
        if (room < 1 || room > house.getRooms() ||
            tenants.findByHouseId(house.getId()).stream()
                .anyMatch(t -> t.getRoom() == room && !t.getId().equals(exceptTenant)) ||
            tenants.findByHouseNameAndHouseIdIsNull(house.getName()).stream()
                .anyMatch(t -> t.getRoom() == room && !t.getId().equals(exceptTenant))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room unavailable");
        }
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Tenant create(@Valid @RequestBody TenantRequest request) {
        House house = lockHouse(request.houseId(), request.houseName());
        checkRoom(house, request.room(), null);
        Tenant tenant = new Tenant(request.name(), request.phone(), request.landlordName(), request.landlordPhone(),
            house.getName(), request.room(), request.rent(), request.paymentPeriodMonths(), request.nextPaymentDate());
        tenant.setHouseId(house.getId());
        return tenants.save(tenant);
    }

    @PutMapping("/{id}/house")
    @Transactional
    public Tenant linkHouse(@PathVariable Long id, @Valid @RequestBody HouseLinkRequest request) {
        House house = lockHouse(request.houseId(), null);
        Tenant tenant = tenants.findForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (tenant.getHouseId() != null && !tenant.getHouseId().equals(house.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tenant already linked");
        }
        checkRoom(house, tenant.getRoom(), id);
        tenant.setHouseId(house.getId());
        tenant.setHouseName(house.getName());
        return tenants.save(tenant);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Long id) {
        Tenant tenant = tenants.findForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        tenants.delete(tenant);
    }

    @PutMapping("/{id}/payment-date")
    @Transactional
    public Tenant updatePaymentDate(@PathVariable Long id, @Valid @RequestBody PaymentDateRequest request) {
        Tenant tenant = tenants.findForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        tenant.setNextPaymentDate(request.nextPaymentDate());
        return tenants.save(tenant);
    }

    @PostMapping("/{id}/payment-received")
    @Transactional
    public Tenant paymentReceived(@PathVariable Long id, @Valid @RequestBody PaymentRequest request) {
        Tenant tenant = tenants.findForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (tenant.getHouseId() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Link house first");
        }
        LocalDate dueDate = tenant.getNextPaymentDate();
        if (!dueDate.equals(request.expectedDueDate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment date already changed");
        }
        LocalDate nextDueDate = dueDate.plusMonths(tenant.getPaymentPeriodMonths());
        payments.save(new Payment(tenant.getId(), tenant.getHouseId(), tenant.getName(), tenant.getHouseName(),
            tenant.getRoom(), tenant.getRent(), request.paidOn(), dueDate, nextDueDate));
        tenant.setNextPaymentDate(nextDueDate);
        return tenants.save(tenant);
    }
}

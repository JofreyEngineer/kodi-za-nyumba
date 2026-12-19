package tz.kodizanyumba.house;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tz.kodizanyumba.tenant.Tenant;
import tz.kodizanyumba.tenant.TenantRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/houses")
public class HouseController {
    private final HouseRepository houses;
    private final TenantRepository tenants;

    public HouseController(HouseRepository houses, TenantRepository tenants) {
        this.houses = houses;
        this.tenants = tenants;
    }

    public record HouseRequest(@NotBlank String name, @NotBlank String location, @Min(1) int rooms) {}

    @GetMapping
    public List<House> list() { return houses.findAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public House create(@Valid @RequestBody HouseRequest request) {
        String name = request.name().trim();
        if (houses.findByName(name).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "House name already exists");
        }
        List<Tenant> legacy = tenants.findByHouseNameAndHouseIdIsNull(name);
        Set<Integer> rooms = new HashSet<>();
        for (Tenant tenant : legacy) {
            if (tenant.getRoom() < 1 || tenant.getRoom() > request.rooms() || !rooms.add(tenant.getRoom())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Existing tenant rooms need review");
            }
        }
        House house = houses.save(new House(name, request.location().trim(), request.rooms()));
        for (Tenant tenant : legacy) tenant.setHouseId(house.getId());
        tenants.saveAll(legacy);
        return house;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Long id) {
        House house = houses.findForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!tenants.findByHouseId(id).isEmpty() || !tenants.findByHouseNameAndHouseIdIsNull(house.getName()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "House has tenants");
        }
        houses.delete(house);
    }
}

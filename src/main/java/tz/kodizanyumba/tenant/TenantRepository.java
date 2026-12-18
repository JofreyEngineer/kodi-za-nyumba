package tz.kodizanyumba.tenant;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TenantRepository extends JpaRepository<Tenant, Long> {
    List<Tenant> findByHouseId(Long houseId);
    List<Tenant> findByHouseNameAndHouseIdIsNull(String houseName);
    boolean existsByHouseIdAndRoom(Long houseId, int room);
    List<Tenant> findByNextPaymentDate(LocalDate date);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Tenant t where t.id = :id")
    Optional<Tenant> findForUpdate(@Param("id") Long id);
}

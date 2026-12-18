package tz.kodizanyumba.payment;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findAllByOrderByPaidOnDescIdDesc();
    List<Payment> findByTenantIdOrderByPaidOnDescIdDesc(Long tenantId);

    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.paidOn >= :start and p.paidOn < :end")
    long sumPaidBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}

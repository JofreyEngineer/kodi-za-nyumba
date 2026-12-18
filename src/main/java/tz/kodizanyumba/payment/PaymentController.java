package tz.kodizanyumba.payment;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRepository payments;
    public PaymentController(PaymentRepository payments) { this.payments = payments; }
    @GetMapping("/tenant/{id}")
    public List<Payment> forTenant(@PathVariable Long id) {
        return payments.findByTenantIdOrderByPaidOnDescIdDesc(id);
    }
    @GetMapping public List<Payment> list() { return payments.findAllByOrderByPaidOnDescIdDesc(); }
}

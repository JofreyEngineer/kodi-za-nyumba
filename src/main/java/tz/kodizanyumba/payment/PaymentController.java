package tz.kodizanyumba.payment;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRepository payments;
    public PaymentController(PaymentRepository payments) { this.payments = payments; }
    @GetMapping public List<Payment> list() { return payments.findAllByOrderByPaidOnDescIdDesc(); }
}

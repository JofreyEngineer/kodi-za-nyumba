package tz.kodizanyumba.payment;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "rent_payment")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Long tenantId;
    @Column(nullable = false) private Long houseId;
    @Column(nullable = false) private String tenantName;
    @Column(nullable = false) private String houseName;
    @Column(nullable = false) private int room;
    @Column(nullable = false) private long amount;
    @Column(nullable = false) private LocalDate paidOn;
    @Column(nullable = false) private LocalDate dueDate;
    @Column(nullable = false) private LocalDate nextDueDate;

    protected Payment() {}
    public Payment(Long tenantId, Long houseId, String tenantName, String houseName, int room,
                   long amount, LocalDate paidOn, LocalDate dueDate, LocalDate nextDueDate) {
        this.tenantId = tenantId;
        this.houseId = houseId;
        this.tenantName = tenantName;
        this.houseName = houseName;
        this.room = room;
        this.amount = amount;
        this.paidOn = paidOn;
        this.dueDate = dueDate;
        this.nextDueDate = nextDueDate;
    }
    public Long getId() { return id; }
    public Long getTenantId() { return tenantId; }
    public Long getHouseId() { return houseId; }
    public String getTenantName() { return tenantName; }
    public String getHouseName() { return houseName; }
    public int getRoom() { return room; }
    public long getAmount() { return amount; }
    public LocalDate getPaidOn() { return paidOn; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getNextDueDate() { return nextDueDate; }
}

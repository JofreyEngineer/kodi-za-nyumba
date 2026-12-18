package tz.kodizanyumba.tenant;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Tenant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private String phone;
    @Column(nullable = false) private String landlordName;
    @Column(nullable = false) private String landlordPhone;
    @Column(nullable = false) private String houseName;
    @Column private Long houseId;
    @Column(nullable = false) private int room;
    @Column(nullable = false) private long rent;
    @Column(nullable = false) private int paymentPeriodMonths;
    @Column(nullable = false) private LocalDate nextPaymentDate;

    protected Tenant() {}
    public Tenant(String name, String phone, String landlordName, String landlordPhone, String houseName,
                  int room, long rent, int paymentPeriodMonths, LocalDate nextPaymentDate) {
        this.name=name; this.phone=phone; this.landlordName=landlordName; this.landlordPhone=landlordPhone;
        this.houseName=houseName; this.room=room; this.rent=rent; this.paymentPeriodMonths=paymentPeriodMonths; this.nextPaymentDate=nextPaymentDate;
    }
    public void updateDetails(String name, String phone, String landlordName, String landlordPhone,
                              Long houseId, String houseName, int room, long rent, int paymentPeriodMonths) {
        this.name=name; this.phone=phone; this.landlordName=landlordName; this.landlordPhone=landlordPhone;
        this.houseId=houseId; this.houseName=houseName; this.room=room; this.rent=rent;
        this.paymentPeriodMonths=paymentPeriodMonths;
    }
    public void setHouseName(String name){this.houseName=name;}
    public Long getHouseId(){return houseId;}
    public void setHouseId(Long houseId){this.houseId=houseId;}
    public Long getId(){return id;} public String getName(){return name;} public String getPhone(){return phone;}
    public String getLandlordName(){return landlordName;} public String getLandlordPhone(){return landlordPhone;}
    public String getHouseName(){return houseName;} public int getRoom(){return room;} public long getRent(){return rent;}
    public int getPaymentPeriodMonths(){return paymentPeriodMonths;}
    public LocalDate getNextPaymentDate(){return nextPaymentDate;}
    public void setNextPaymentDate(LocalDate date){this.nextPaymentDate=date;}
}

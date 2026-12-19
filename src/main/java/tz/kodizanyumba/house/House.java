package tz.kodizanyumba.house;

import jakarta.persistence.*;

@Entity
@Table(name = "rental_house")
public class House {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true) private String name;
    @Column(nullable = false) private String location;
    @Column(nullable = false) private int rooms;

    protected House() {}
    public House(String name, String location, int rooms) {
        this.name = name;
        this.location = location;
        this.rooms = rooms;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public int getRooms() { return rooms; }
}

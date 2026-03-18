package org.nttdata.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.cglib.core.Local;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@Entity
@Table(name = "bookings")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long bookingId;

    @ManyToMany( )
    @JoinTable(
            name = "rooms_bookings",
            joinColumns = @JoinColumn(name="bookingId"),
            inverseJoinColumns = @JoinColumn(name="roomId")
    )
    private List<Room> rooms= new ArrayList<>();

    @ManyToOne
    @NonNull
    @JoinColumn(name = "user_id")
    private User user;

    @NotNull
    @Column(nullable = false, name = "check_in_date")
    private LocalDate checkInDate;

    @NotNull
    @Column(nullable = false, name = "check_out_date")
    private LocalDate checkOutDate;

    public BigDecimal getBookingPrice(){
        long nights= ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        BigDecimal total=new BigDecimal(0);
        for (Room room : this.rooms){
            total=total.add(room.getPrice().multiply(new BigDecimal(nights)));
        }
        return total;
    }

}

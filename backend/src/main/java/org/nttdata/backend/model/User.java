package org.nttdata.backend.model;
import jakarta.persistence.*;
import lombok.*;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@Entity
@Table(name = "Users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    @NonNull
    @Column(unique = true)
    private String username;
    @NonNull
    @Size(min = 6, max = 256)
    private String password;
    @Enumerated(EnumType.STRING)
    private Role role;
    private String phoneNumber;

    @OneToMany(mappedBy = "user")
    private List<Booking> bookings = new ArrayList<>();
}

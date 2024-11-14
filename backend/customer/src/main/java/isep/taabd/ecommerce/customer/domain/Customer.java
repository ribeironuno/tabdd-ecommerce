package isep.taabd.ecommerce.customer.domain;

import isep.taabd.ecommerce.customer.config.auth.JwtService;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "customers")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Customer implements UserDetails {

    @Id
    private long id;

    private UUID accountId;

    private String vatNumber;

    private String name;

    private String code;

    private String email;

    private String password;

    private LocalDate acceptanceDate;

    private int loyaltyPoints;

    @Embedded
    private Address address;

    public Customer(String vatNumber, String name, String email, String password, Address address) {
        this.accountId = UUID.randomUUID();
        this.vatNumber = vatNumber;
        this.name = name;
        this.code = "CUST-" + vatNumber + "-" + this.accountId.toString().substring(0, 5);
        this.email = email;
        this.password = password;
        this.acceptanceDate = LocalDate.now();
        this.loyaltyPoints = 0;
        this.address = address;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(JwtService.Role.ROLE_CUSTOMER.toString()));
    }

    @Override
    public String getUsername() {
        return "";
    }
}

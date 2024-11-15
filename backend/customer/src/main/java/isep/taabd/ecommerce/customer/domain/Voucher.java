package isep.taabd.ecommerce.customer.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "vouchers")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Voucher {
    @Id
    private long id;

    private long customerId;

    private UUID publicId;

    private LocalDate expiresAt;

    private float value;

    private int used;

    public Voucher(long customerId, float value) {
        this.customerId = customerId;
        this.publicId = UUID.randomUUID();
        this.value = value;
        this.expiresAt = LocalDate.now().plusDays(15);
        this.used = 0;
    }
}

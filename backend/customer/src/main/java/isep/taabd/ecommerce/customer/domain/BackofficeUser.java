package isep.taabd.ecommerce.customer.domain;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class BackofficeUser {

    @Id
    @GeneratedValue
    private long id;

    @NotNull
    @Column(unique=true)
    private UUID accountId;

    @NotNull
    @Column(unique=true)
    private String email;

    @NotNull
    private String password;
}

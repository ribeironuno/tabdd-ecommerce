package isep.taabd.ecommerce.customer.repositories;

import isep.taabd.ecommerce.customer.domain.Customer;
import isep.taabd.ecommerce.customer.domain.Voucher;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Modifying
    @Transactional
    @Query(value = """
            BEGIN
                INSERT INTO customers (
                    id,
                    account_id,
                    vat_number,
                    name,
                    code,
                    email,
                    password,
                    acceptance_date,
                    loyalty_points,
                    country,
                    city,
                    street,
                    postal_code
                )
                VALUES (
                    customers_seq.NEXTVAL,
                    :#{#customer.accountId},
                    :#{#customer.vatNumber},
                    :#{#customer.name},
                    :#{#customer.code},
                    :#{#customer.email},
                    :#{#customer.password},
                    :#{#customer.acceptanceDate},
                    :#{#customer.loyaltyPoints},
                    :#{#customer.address.country},
                    :#{#customer.address.city},
                    :#{#customer.address.street},
                    :#{#customer.address.postalCode}
                );
                COMMIT;
            END;
            """, nativeQuery = true)
    void create(Customer customer);

    @Query(value = """
            SELECT new isep.taabd.ecommerce.customer.domain.Customer(
                c.id, c.accountId, c.vatNumber, c.name, c.code, c.email, c.password, c.acceptanceDate, c.loyaltyPoints, c.address
            )
            FROM Customer c
            WHERE c.accountId = :accountId
            """)
    Optional<Customer> getByAccountId(UUID accountId);

    @Query(value = """
            SELECT new isep.taabd.ecommerce.customer.domain.Customer(
                c.id, c.accountId, c.vatNumber, c.name, c.code, c.email, c.password, c.acceptanceDate, c.loyaltyPoints, c.address
            )
            FROM Customer c
            WHERE c.email = :email
            """)
    Optional<Customer> getByEmail(String email);

    @Modifying
    @Transactional
    @Query(value = """
            BEGIN
                INSERT INTO vouchers (
                    id,
                    public_id,
                    customer_id,
                    expires_at,
                    value,
                    used
                )
                VALUES (
                    vouchers_seq.NEXTVAL,
                    :#{#voucher.publicId},
                    :#{#voucher.customerId},
                    :#{#voucher.expiresAt},
                    :#{#voucher.value},
                    :#{#voucher.used}
                );
            END;
            """, nativeQuery = true)
    void createVoucher(Voucher voucher);

//    @Query(value = """
//            SELECT new isep.taabd.ecommerce.customer.domain.Voucher(v.id, v.customerId, v.publicId, v.expiresAt, v.value, v.used)
//            FROM Voucher v
//            WHERE v.publicId = :voucherPublicId AND v.customerId = :customerId
//            """)
//    Optional<Voucher> findVoucherByPublicId(String voucherPublicId, long costumerId);
}

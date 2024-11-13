package isep.taabd.ecommerce.customer.services;

import isep.taabd.ecommerce.customer.config.auth.JwtService;
import isep.taabd.ecommerce.customer.domain.Address;
import isep.taabd.ecommerce.customer.domain.Customer;
import isep.taabd.ecommerce.customer.dtos.LoginDto;
import isep.taabd.ecommerce.customer.dtos.RegisterCustomerDto;
import isep.taabd.ecommerce.customer.exceptions.AuthException;
import isep.taabd.ecommerce.customer.repositories.CustomerRepository;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final CustomerRepository customerRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    public AuthService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public void registerCustomer(RegisterCustomerDto customerDto) {
        Address address = new Address(
                customerDto.getAddress().getCountry(),
                customerDto.getAddress().getCity(),
                customerDto.getAddress().getStreet(),
                customerDto.getAddress().getPostalCode()
        );

        Customer customer = new Customer(
                customerDto.getVatNumber(),
                customerDto.getName(),
                customerDto.getEmail(),
                passwordEncoder.encode(customerDto.getPassword()),
                address
        );
        System.out.println(customer.getAccountId());
        this.customerRepository.create(customer);
    }

    public String authenticate(LoginDto authDto) {
        String password;
        UUID accountId;

        if (!authDto.isPrivileged()) {
            Customer c = this.customerRepository.getByEmail(authDto.getEmail())
                    .orElseThrow(() -> new AuthException("Email not found"));

            password = c.getPassword();
            accountId = c.getAccountId();
        } else {
            // todo: finish this!!
            throw new NotImplementedException();
        }

        if (!passwordEncoder.matches(authDto.getPassword(), password)) {
            throw new AuthException("Bad credentials");
        }
        return this.jwtService.generateAccessToken(accountId, JwtService.Role.ROLE_CUSTOMER);
    }
}

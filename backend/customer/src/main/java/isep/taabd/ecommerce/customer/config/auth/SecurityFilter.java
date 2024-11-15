package isep.taabd.ecommerce.customer.config.auth;

import isep.taabd.ecommerce.customer.domain.Customer;
import isep.taabd.ecommerce.customer.repositories.CustomerRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    JwtService jwtService;

    CustomerRepository customerRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        var token = this.recoverToken(request);

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        var claims = jwtService.validateToken(token);
        String accountId = claims.get("accountId").asString();
        String role = claims.get("role").asString();

        if(role.equals("ROLE_CUSTOMER")) {
            Optional<Customer> customer = this.customerRepository.getByAccountId(UUID.fromString(accountId));
            if(!customer.isPresent()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("customer not found");
                return;
            }

            var authentication = new UsernamePasswordAuthenticationToken(customer, null, customer.get().getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } else {
            //todo
            filterChain.doFilter(request, response);
        }
    }

    private String recoverToken(HttpServletRequest request) {
        var authHeader = request.getHeader("Authorization");
        if (authHeader == null)
            return null;
        return authHeader.replace("Bearer ", "");
    }
}


package isep.taabd.ecommerce.customer.domain;

import java.util.Date;

public class OrderLog {
    private OrderLogAuthor author;

    private Date date;

    private OrderStatus status;

    private Address location;

    private String notes;
}

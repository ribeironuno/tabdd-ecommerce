package isep.tabdd.ecommerce.item.dtos;

import lombok.Data;

/**
 * A class designed to wrap the response handling both successful and error responses.
 *
 * @param <S> the type of the success payload
 * @param <E> the type of the error payload
 */
@Data
public class Wrapper<S, E> {

    private int statusCode;

    private boolean error;

    private S successPayload;

    private E errorPayload;

}

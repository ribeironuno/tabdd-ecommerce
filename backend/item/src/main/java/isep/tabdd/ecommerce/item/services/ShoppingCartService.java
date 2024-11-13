package isep.tabdd.ecommerce.item.services;

import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import isep.tabdd.ecommerce.item.domain.item.WarehouseStockDomain;
import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartDomain;
import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartItemDomain;
import isep.tabdd.ecommerce.item.exceptions.BillingLimitExceededException;
import isep.tabdd.ecommerce.item.exceptions.InsufficientStockException;
import isep.tabdd.ecommerce.item.exceptions.ResourceNotFoundException;
import isep.tabdd.ecommerce.item.repositories.items.ProductRepository;
import isep.tabdd.ecommerce.item.repositories.shoppingCarts.ShoppingCartRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ShoppingCartService {

    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductRepository productRepository;
    private static final double MAX_BILLING_LIMIT = 2000.0;


    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductRepository productRepository) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productRepository = productRepository;
    }

    public List<ShoppingCartDomain> getAll() {
        return shoppingCartRepository.getAll();
    }

    public ShoppingCartDomain getByCustomerId(String customerId) {
        return shoppingCartRepository.findCartByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Shopping cart not found for customer id: "
                        + customerId));
    }

    public ShoppingCartDomain addItemToCart(String customerId, ShoppingCartItemDomain newItem) {

        // If the customer does not have a cart, it creates one
        Optional<ShoppingCartDomain> cartOpt = shoppingCartRepository.findCartByCustomerId(customerId);
        ShoppingCartDomain cart = cartOpt.orElseGet(() -> createNewCartForCustomer(customerId));

        // Check if the item exists in the cart
        Optional<ShoppingCartItemDomain> existingItemOpt = cart.getShoppingCartItems().stream()
                .filter(item -> item.getId().equals(newItem.getId()))
                .findFirst();

        // If it exists
        if (existingItemOpt.isPresent()) {
            ShoppingCartItemDomain existingItem = existingItemOpt.get();

            if ("product".equalsIgnoreCase(newItem.getType())) {
                checkProductStockAvailability(newItem);
                int newQuantity = existingItem.getQuantity() + newItem.getQuantity();
                existingItem.setQuantity(newQuantity);
            } else if ("service".equalsIgnoreCase(newItem.getType())) {
                throw new IllegalArgumentException("Service '" + newItem.getName() + "' is already in the cart.");
            }
        } else {
            if ("product".equalsIgnoreCase(newItem.getType())) {
                checkProductStockAvailability(newItem);
            }

            cart.getShoppingCartItems().add(newItem);
        }

        // Update the quantity
        double newTotal = cart.getShoppingCartItems().stream()
                .mapToDouble(item -> item.getPurchasePrice() * item.getQuantity())
                .sum();

        if (newTotal > MAX_BILLING_LIMIT) {
            throw new BillingLimitExceededException("Cart total exceeds the maximum limit of 2000€");
        }

        cart.setTotal(newTotal);

        return shoppingCartRepository.save(cart);
    }

    public ShoppingCartDomain removeItemFromCart(String customerId, String itemId) {

        // Get the customer's cart
        ShoppingCartDomain cart = shoppingCartRepository.findCartByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Shopping cart not found for customer id: " + customerId));

        // Find the item to remove
        boolean removed = cart.getShoppingCartItems().removeIf(item -> item.getId().equals(itemId));

        if (!removed) {
            throw new ResourceNotFoundException("Item not found in the cart with id: " + itemId);
        }

        // Recalculate the total after item removal
        double newTotal = cart.getShoppingCartItems().stream()
                .mapToDouble(item -> item.getPurchasePrice() * item.getQuantity())
                .sum();

        cart.setTotal(newTotal);

        // Save and return the updated cart
        return shoppingCartRepository.save(cart);
    }

    //------------------------------------------------------------------------------------------------------------------
    // HELPERS
    //------------------------------------------------------------------------------------------------------------------

    private void checkProductStockAvailability(ShoppingCartItemDomain newItem) {
        ProductDomain product = productRepository.getProductById(newItem.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + newItem.getId()));

        int totalAvailableStock = product.getWarehouseStocks().stream()
                .mapToInt(WarehouseStockDomain::getLiveStock)
                .sum();

        if (newItem.getQuantity() > totalAvailableStock) {
            throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
        }
    }

    private ShoppingCartDomain createNewCartForCustomer(String customerId) {
        ShoppingCartDomain newCart = new ShoppingCartDomain();
        newCart.setCustomerId(customerId);
        newCart.setShoppingCartItems(new ArrayList<>());
        newCart.setTotal(0.0);
        newCart.setShippingCost(0.0);
        newCart.setDiscount(0.0);
        return newCart;
    }
}

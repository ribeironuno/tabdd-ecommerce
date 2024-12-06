package isep.tabdd.ecommerce.item.services;

import isep.tabdd.ecommerce.item.clients.OrderServiceClient;
import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import isep.tabdd.ecommerce.item.domain.item.WarehouseProductStock;
import isep.tabdd.ecommerce.item.domain.shoppingCart.CheckoutInfoDomain;
import isep.tabdd.ecommerce.item.domain.shoppingCart.DeliveryAddressDomain;
import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartDomain;
import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartItemDomain;
import isep.tabdd.ecommerce.item.dtos.Wrapper;
import isep.tabdd.ecommerce.item.dtos.order.CreateOrderDto;
import isep.tabdd.ecommerce.item.dtos.order.ValidateVoucherDto;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.MerchantOrderData;
import isep.tabdd.ecommerce.item.dtos.revolut.enums.RevolutWebhookEvent;
import isep.tabdd.ecommerce.item.dtos.revolut.requests.CreateOrderRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.CancelOrderRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.ErrorRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.OrderInfoRevolut;
import isep.tabdd.ecommerce.item.exceptions.BillingLimitExceededException;
import isep.tabdd.ecommerce.item.exceptions.InsufficientStockException;
import isep.tabdd.ecommerce.item.exceptions.ResourceNotFoundException;
import isep.tabdd.ecommerce.item.repositories.items.ProductRepository;
import isep.tabdd.ecommerce.item.repositories.items.WarehouseProductStockRepository;
import isep.tabdd.ecommerce.item.repositories.shoppingCarts.ShoppingCartRepository;
import isep.tabdd.ecommerce.item.utils.NumericConversionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ShoppingCartService {

    private final ShoppingCartRepository shoppingCartRepository;
    private final RevolutService revolutService;
    private final ProductRepository productRepository;
    private final OrderServiceClient orderServiceClient;
    private final WarehouseProductStockRepository whProductStockRepository;
    private static final double MAX_BILLING_LIMIT = 2000.0;

    public ShoppingCartService(
            ShoppingCartRepository shoppingCartRepository,
            RevolutService revolutService,
            ProductRepository productRepository,
            OrderServiceClient orderServiceClient,
            WarehouseProductStockRepository warehouseProductStockRepository
    ) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.revolutService = revolutService;
        this.productRepository = productRepository;
        this.orderServiceClient = orderServiceClient;
        this.whProductStockRepository = warehouseProductStockRepository;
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

        if (cart.getCheckout() != null) {
            throw new IllegalArgumentException("The shopping cart already has a checkout in course.");
        }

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

        // Update the total
        BigDecimal newTotal = cart.getShoppingCartItems().stream()
                .map(item -> item.getPurchasePrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (newTotal.compareTo(BigDecimal.valueOf(MAX_BILLING_LIMIT)) > 0) {
            throw new BillingLimitExceededException("Cart total exceeds the maximum limit of 2000€");
        }

        DeliveryAddressDomain deliveryAddressDomain = new DeliveryAddressDomain();
        deliveryAddressDomain.setCountry("USA");
        deliveryAddressDomain.setCity("City");
        deliveryAddressDomain.setStreet("Street");
        deliveryAddressDomain.setPostalCode("4800");

        cart.setDeliveryAddress(deliveryAddressDomain);

        cart.setTotal(newTotal);

        return shoppingCartRepository.save(cart);
    }

    public ShoppingCartDomain addVoucher(String customerId, Integer voucher) {
        ShoppingCartDomain cart = shoppingCartRepository.findCartByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Shopping cart not found for customer id: "
                                                                 + customerId));

        if (cart.getVoucherId() != null) {
            throw new IllegalArgumentException("There is already an voucher associated");
        }

        ValidateVoucherDto validateVoucherDto = new ValidateVoucherDto();
        validateVoucherDto.setVoucherId(voucher);
        validateVoucherDto.setAccountId(customerId);
        Integer voucherValueInfo = orderServiceClient.validateVoucher(validateVoucherDto);

        if (voucherValueInfo == -1) {
            throw new IllegalArgumentException("Voucher is not valid");
        }

        BigDecimal voucherValue = BigDecimal.valueOf(voucherValueInfo.floatValue());

        cart.setVoucherId(voucher);
        cart.setDiscount(voucherValue);

        return shoppingCartRepository.save(cart);
    }

    public ShoppingCartDomain deleteVoucher(String customerId) {
        ShoppingCartDomain cart = shoppingCartRepository.findCartByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Shopping cart not found for customer id: "
                                                                 + customerId));

        if (cart.getCheckout() != null) {
            throw new IllegalArgumentException("The shopping cart already has a checkout in course.");
        }

        if (cart.getVoucherId() == null) {
            throw new IllegalArgumentException("There is no voucher associated");
        }

        cart.setVoucherId(null);
        cart.setDiscount(BigDecimal.ZERO);

        return shoppingCartRepository.save(cart);
    }

    public ShoppingCartDomain removeItemFromCart(String customerId, String itemId) {

        // Get the customer's cart
        ShoppingCartDomain cart = shoppingCartRepository.findCartByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Shopping cart not found for customer id: " + customerId));

        if (cart.getCheckout() != null) {
            throw new IllegalArgumentException("The shopping cart already has a checkout in course.");
        }

        // Find the item to remove
        boolean removed = cart.getShoppingCartItems().removeIf(item -> item.getId().equals(itemId));

        if (!removed) {
            throw new ResourceNotFoundException("Item not found in the cart with id: " + itemId);
        }

        // Recalculate the total after item removal
        BigDecimal newTotal = cart.getShoppingCartItems().stream()
                .map(item -> item.getPurchasePrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        cart.setTotal(newTotal);

        // Save and return the updated cart
        return shoppingCartRepository.save(cart);
    }

    public CheckoutInfoDomain createCheckout(String customerId) {
        ShoppingCartDomain shoppingCartDomain = shoppingCartRepository.findCartByCustomerId(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Shopping cart not found for customer id: " + customerId)
                );

        if (shoppingCartDomain.getCheckout() != null) {
            throw new IllegalArgumentException("The shopping cart already has a checkout in course.");
        }

        if (shoppingCartDomain.getShoppingCartItems().isEmpty()) {
            throw new IllegalArgumentException("The shopping cart is empty.");
        }

        // Put on a map for quickly access the relation of product with quantity, filtering out the services
        Map<String, Integer> productQuantitydMap = shoppingCartDomain.getShoppingCartItems().stream()
                .filter(p -> p.getType() == null || !p.getType().equalsIgnoreCase("service"))
                .collect(Collectors.toMap(
                        ShoppingCartItemDomain::getId,
                        ShoppingCartItemDomain::getQuantity,
                        (existingValue, newValue) -> newValue
                ));

        // Obtains all the relations of the products with the warehouses
        Set<WarehouseProductStock> productStocks = new HashSet<>(
                whProductStockRepository.getStockByProductId(productQuantitydMap.keySet())
        );

        // ProductId -> <WarehouseId, Quantity>
        Map<String, Map<String, Integer>> productLinkWarehouseMap = new HashMap<>();
        List<WarehouseProductStock> updatedStocks = new ArrayList<>();

        int targetQuantity;
        int removed;
        for (WarehouseProductStock productStock : productStocks) {
            targetQuantity = productQuantitydMap.get(productStock.getProductId());
            // For each warehouse tries to decrease the live stock until it reaches 0
            if (productStock.getLiveStock() > 0 && targetQuantity != 0) {
                removed = Math.min(targetQuantity, productStock.getLiveStock());
                productStock.setLiveStock(productStock.getLiveStock() - removed);
                // Adds it to the map
                if (productLinkWarehouseMap.containsKey(productStock.getProductId())) {
                    productLinkWarehouseMap.get(productStock.getProductId())
                            .put(productStock.getWarehouseCode(), removed);
                } else {
                    var map = new HashMap<String, Integer>();
                    map.put(productStock.getWarehouseCode(), removed);
                    productLinkWarehouseMap.put(productStock.getProductId(), map);
                }
                targetQuantity -= removed;
                productQuantitydMap.put(productStock.getProductId(), targetQuantity);
                updatedStocks.add(productStock);
            }
        }

        if (productQuantitydMap.values().stream().anyMatch(v -> v > 0)) {
            throw new IllegalArgumentException("There is no stock sufficient for some product!");
        }

        // Creates the checkout model
        OrderInfoRevolut response = createCheckout(shoppingCartDomain);
        CheckoutInfoDomain checkoutInfoDomain = new CheckoutInfoDomain(response);
        shoppingCartDomain.setCheckout(checkoutInfoDomain);

        // For each product saves what is the pre-order warehouse or each product
        for (var item : shoppingCartDomain.getShoppingCartItems()) {
            item.setWarehouseMap(productLinkWarehouseMap.get(item.getId()));
        }

        // Save the product and warehouse stock relation table
        for (var updateStock : updatedStocks) {
            whProductStockRepository.updateWarehouseStock(updateStock);
        }
        // Update the shopping cart with the map relating the item to the warehouses
        shoppingCartRepository.save(shoppingCartDomain);

        return checkoutInfoDomain;
    }

    private void cancelCheckout(String shoppingCartId) {
        Optional<ShoppingCartDomain> shoppingCartDomainOpt = shoppingCartRepository.findCartById(shoppingCartId);
        if (shoppingCartDomainOpt.isEmpty()) {
            log.error("Received a cancelled webhook for an not existing shopping cart. Shopping cart: {}", shoppingCartId);
            return;
        }
        ShoppingCartDomain shoppingCartDomain = shoppingCartDomainOpt.get();

        if (shoppingCartDomain.getCheckout() == null) {
            log.error("Received a cancelled webhook for a shopping cart without checkout session. Shopping cart: {}", shoppingCartId);
            return;
        }

        // For each product restore the reserved stock on each warehouse
        List<ShoppingCartItemDomain> products = shoppingCartDomain.getShoppingCartItems().stream()
                .filter(p -> p.getType() == null || !p.getType().equalsIgnoreCase("service"))
                .toList();

        for (var product : products) {
            for (var stockMap : product.getWarehouseMap().entrySet()) {
                whProductStockRepository.addLiveStock(product.getId(), stockMap.getKey(), stockMap.getValue());
            }
        }

        // Cancel and removes the checkout session
        CheckoutInfoDomain checkout = shoppingCartDomain.getCheckout();
        Wrapper<CancelOrderRevolut, ErrorRevolut> response = revolutService.cancelOrder(checkout.getExternalOrderId());
        if (response.isError()) {
            log.warn("Error trying to cancel the session on the provider of shopping cart {}", shoppingCartId);
        }
        shoppingCartDomain.setCheckout(null);

        // Update the shopping cart with the map relating the item to the warehouses
        shoppingCartRepository.save(shoppingCartDomain);
    }

    private void confirmCheckout(String shoppingCartId) {
        Optional<ShoppingCartDomain> shoppingCartDomainOpt = shoppingCartRepository.findCartById(shoppingCartId);
        if (shoppingCartDomainOpt.isEmpty()) {
            log.error("Received a confirm webhook for an not existing shopping cart. Shopping cart: {}", shoppingCartId);
            return;
        }
        ShoppingCartDomain shoppingCartDomain = shoppingCartDomainOpt.get();

        if (shoppingCartDomain.getCheckout() == null) {
            log.error("Received a confirm webhook for a shopping cart without checkout session. Shopping cart: {}", shoppingCartId);
            return;
        }

        // For each product update the real stock
        List<ShoppingCartItemDomain> products = shoppingCartDomain.getShoppingCartItems().stream()
                .filter(p -> p.getType() == null || !p.getType().equalsIgnoreCase("service"))
                .toList();

        for (var product : products) {
            for (var stockMap : product.getWarehouseMap().entrySet()) {
                whProductStockRepository.removeRealStock(product.getId(), stockMap.getKey(), stockMap.getValue());
            }
        }

        // Notifies the order service of the new checkout
        try {
            CreateOrderDto createOrderDto = new CreateOrderDto(shoppingCartDomain);
            orderServiceClient.createOrder(createOrderDto);
        } catch (Exception e) {
            log.error("Failed communicating with order service. Shopping cart: {}. Error: {}", shoppingCartId, e.getMessage());
        }

        // Clears the shopping cart
        shoppingCartDomain.clear();

        // Update the shopping cart with the map relating the item to the warehouses
        shoppingCartRepository.save(shoppingCartDomain);
    }

    public void handleWebhook(String shoppingCart, RevolutWebhookEvent eventType) {
        if (eventType == RevolutWebhookEvent.ORDER_CANCELLED) {
            cancelCheckout(shoppingCart);
        } else if (eventType == RevolutWebhookEvent.ORDER_COMPLETED) {
            confirmCheckout(shoppingCart);
        } else {
            log.warn("Webhook type not supported : {}", eventType.getValue());
        }
    }

//------------------------------------------------------------------------------------------------------------------
// HELPERS
//------------------------------------------------------------------------------------------------------------------

    private void checkProductStockAvailability(ShoppingCartItemDomain newItem) {
        ProductDomain product = productRepository.getProductById(newItem.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + newItem.getId()));

        List<WarehouseProductStock> productStocks = whProductStockRepository.getStockByProductId(List.of(product.getId()));

        int totalAvailableStock = productStocks.stream()
                .mapToInt(WarehouseProductStock::getLiveStock)
                .sum();

        if (newItem.getQuantity() > totalAvailableStock) {
            throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
        }
    }

    private ShoppingCartDomain createNewCartForCustomer(String customerId) {
        ShoppingCartDomain newCart = new ShoppingCartDomain();
        newCart.setCustomerId(customerId);
        newCart.setShoppingCartItems(new ArrayList<>());
        newCart.setTotal(BigDecimal.ZERO);
        newCart.setShippingCost(BigDecimal.ZERO);
        newCart.setDiscount(BigDecimal.ZERO);

        DeliveryAddressDomain deliveryAddressDomain = new DeliveryAddressDomain();
        deliveryAddressDomain.setCountry("USA");
        deliveryAddressDomain.setCity("City");
        deliveryAddressDomain.setStreet("Street");
        deliveryAddressDomain.setPostalCode("4800");

        newCart.setDeliveryAddress(deliveryAddressDomain);

        return newCart;
    }

    private OrderInfoRevolut createCheckout(ShoppingCartDomain shoppingCartDomain) {
        // Create the request and sends it to the Provider
        CreateOrderRevolut createOrderRequest = new CreateOrderRevolut();

        createOrderRequest.setAmount(
                NumericConversionUtils.bigDecimalToInt(
                        shoppingCartDomain.getTotal()
                                .subtract(shoppingCartDomain.getDiscount())
                                .max(BigDecimal.ZERO)
                                .add(shoppingCartDomain.getShippingCost()),
                        2
                )
        );
        createOrderRequest.setCurrency("EUR");
        createOrderRequest.setDescription("Amazonify");
        createOrderRequest.setMerchantOrderData(new MerchantOrderData(shoppingCartDomain.getId()));
        createOrderRequest.setRedirectUrl("https://www.amazon.com");
        createOrderRequest.setLineItems(
                shoppingCartDomain.getShoppingCartItems().stream()
                        .map(ShoppingCartItemDomain::toRevolutItemLine)
                        .toList()
        );

        Wrapper<OrderInfoRevolut, ErrorRevolut> wrapperResponse = revolutService.createOrder(createOrderRequest);
        if (wrapperResponse.isError()) {
            log.error("Error creating order for shopping card {}, with revolut error: {}",
                    shoppingCartDomain.getId(),
                    wrapperResponse.getErrorPayload().getCode() != null ? wrapperResponse.getErrorPayload().getCode() : "N/A"
            );
            throw new IllegalStateException("Some error occurred processing your request. Try again, please!");
        }
        return wrapperResponse.getSuccessPayload();
    }

}

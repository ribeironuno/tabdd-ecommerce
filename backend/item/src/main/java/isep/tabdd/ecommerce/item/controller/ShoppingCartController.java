package isep.tabdd.ecommerce.item.controller;

import isep.tabdd.ecommerce.item.domain.shoppingCart.CheckoutInfoDomain;
import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartDomain;
import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartItemDomain;
import isep.tabdd.ecommerce.item.services.ShoppingCartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shoppingCarts")
public class ShoppingCartController {

    private final ShoppingCartService shoppingCartService;

    public ShoppingCartController(ShoppingCartService shoppingCartService) {
        this.shoppingCartService = shoppingCartService;
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<ShoppingCartDomain>> getAll() {
        List<ShoppingCartDomain> shoppingCarts = shoppingCartService.getAll();
        return new ResponseEntity<>(shoppingCarts, HttpStatus.OK);
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<ShoppingCartDomain> getByCustomerId(@PathVariable String customerId) {
        ShoppingCartDomain shoppingCart = shoppingCartService.getByCustomerId(customerId);
        return new ResponseEntity<>(shoppingCart, HttpStatus.OK);
    }

    @PostMapping("/addVoucher")
    public ResponseEntity<ShoppingCartDomain> addVoucher(
            @RequestParam String customerId,
            @RequestParam Integer voucherId
    ) {
        ShoppingCartDomain updatedCart = shoppingCartService.addVoucher(customerId, voucherId);
        return new ResponseEntity<>(updatedCart, HttpStatus.OK);
    }

    @PostMapping("/deleteVoucher")
    public ResponseEntity<ShoppingCartDomain> deleteVoucher(@RequestParam String customerId) {
        ShoppingCartDomain updatedCart = shoppingCartService.deleteVoucher(customerId);
        return new ResponseEntity<>(updatedCart, HttpStatus.OK);
    }

    @PostMapping("/addItem")
    public ResponseEntity<ShoppingCartDomain> addItemToCart(
            @RequestParam String customerId,
            @RequestBody ShoppingCartItemDomain newItem
    ) {
        ShoppingCartDomain updatedCart = shoppingCartService.addItemToCart(customerId, newItem);
        return new ResponseEntity<>(updatedCart, HttpStatus.OK);
    }

    @PostMapping("/removeItem")
    public ResponseEntity<ShoppingCartDomain> removeItemFromCart(
            @RequestParam String customerId,
            @RequestParam String itemId) {
        ShoppingCartDomain updatedCart = shoppingCartService.removeItemFromCart(customerId, itemId);
        return new ResponseEntity<>(updatedCart, HttpStatus.OK);
    }

    @PostMapping("/{customerId}/submit")
    public ResponseEntity<CheckoutInfoDomain> submitShoppingCart(@PathVariable String customerId) {
        CheckoutInfoDomain updatedCart = shoppingCartService.createCheckout(customerId);
        return new ResponseEntity<>(updatedCart, HttpStatus.OK);
    }

}

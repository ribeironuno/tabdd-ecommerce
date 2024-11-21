package isep.tabdd.ecommerce.item.controller;

import isep.tabdd.ecommerce.item.domain.item.ItemDomain;
import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import isep.tabdd.ecommerce.item.domain.item.ServiceDomain;
import isep.tabdd.ecommerce.item.dtos.BestSellingItem;
import isep.tabdd.ecommerce.item.dtos.MinStockProductDto;
import isep.tabdd.ecommerce.item.dtos.MostVotedItem;
import isep.tabdd.ecommerce.item.services.ItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // Items

    @GetMapping("/getAll")
    public ResponseEntity<List<ItemDomain>> getAll() {
        List<ItemDomain> items = itemService.getAll();
        return new ResponseEntity<>(items, HttpStatus.OK);
    }

    @GetMapping("/getBestSelling")
    public ResponseEntity<List<BestSellingItem>> getBestSelling() {
        List<BestSellingItem> bestSellingItems = itemService.getBestSellingItems();
        return new ResponseEntity<>(bestSellingItems, HttpStatus.OK);
    }

    @GetMapping("/getMostVoted")
    public ResponseEntity<List<MostVotedItem>> getMostVoted() {
        List<MostVotedItem> mostVotedItems = itemService.getMostVotedItems();
        return new ResponseEntity<>(mostVotedItems, HttpStatus.OK);
    }

    // Products

    @GetMapping("/products/getAll")
    public ResponseEntity<List<ProductDomain>> getAllProducts() {
        List<ProductDomain> products = itemService.getAllProducts();
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/products/minStock")
    public ResponseEntity<List<MinStockProductDto>> getProductsByMinStock() {
        List<MinStockProductDto> productsByMinStock = itemService.getProductsByMinStock();
        return new ResponseEntity<>(productsByMinStock, HttpStatus.OK);
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<ProductDomain> getProductById(@PathVariable String productId) {
        ProductDomain product = itemService.getProductById(productId);
        return new ResponseEntity<>(product, HttpStatus.OK);
    }

    @GetMapping("/products/getAll/{category}")
    public ResponseEntity<List<ProductDomain>> getProductsByCategory(@PathVariable String category) {
        List<ProductDomain> products = itemService.getProductsByCategory(category);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    // Services

    @GetMapping("/services/getAll")
    public ResponseEntity<List<ServiceDomain>> getAllServices() {
        List<ServiceDomain> services = itemService.getAllServices();
        return new ResponseEntity<>(services, HttpStatus.OK);
    }

    @GetMapping("/services/{serviceId}")
    public ResponseEntity<ServiceDomain> getServiceById(@PathVariable String serviceId) {
        ServiceDomain service = itemService.getServiceById(serviceId);
        return new ResponseEntity<>(service, HttpStatus.OK);
    }
}

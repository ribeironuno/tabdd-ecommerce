package isep.tabdd.ecommerce.item.controller;

import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import isep.tabdd.ecommerce.item.domain.item.ServiceDomain;
import isep.tabdd.ecommerce.item.domain.item.WarehouseProductStock;
import isep.tabdd.ecommerce.item.dtos.BestSellingItem;
import isep.tabdd.ecommerce.item.dtos.MinStockProductDto;
import isep.tabdd.ecommerce.item.dtos.MostVotedItem;
import isep.tabdd.ecommerce.item.services.ItemService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // Items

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
    public ResponseEntity<List<ProductDomain>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<ProductDomain> products = itemService.getPaginatedProducts(pageable);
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
    public ResponseEntity<List<ProductDomain>> getProductsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<ProductDomain> products = itemService.getProductsByCategory(category, pageable);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/products/stocks")
    public ResponseEntity<List<WarehouseProductStock>> getProductsStocks() {
        List<WarehouseProductStock> products = itemService.getProductsStocks();
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    // Services

    @GetMapping("/services/getAll")
    public ResponseEntity<List<ServiceDomain>> getAllServices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<ServiceDomain> services = itemService.getPaginatedServices(pageable);
        return new ResponseEntity<>(services, HttpStatus.OK);
    }

    @GetMapping("/services/{serviceId}")
    public ResponseEntity<ServiceDomain> getServiceById(@PathVariable String serviceId) {
        ServiceDomain service = itemService.getServiceById(serviceId);
        return new ResponseEntity<>(service, HttpStatus.OK);
    }
}

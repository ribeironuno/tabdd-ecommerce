package isep.tabdd.ecommerce.item.services;

import isep.tabdd.ecommerce.item.domain.item.ItemDomain;
import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import isep.tabdd.ecommerce.item.domain.item.ServiceDomain;
import isep.tabdd.ecommerce.item.domain.item.WarehouseProductStock;
import isep.tabdd.ecommerce.item.dtos.BestSellingItem;
import isep.tabdd.ecommerce.item.dtos.MinStockProductDto;
import isep.tabdd.ecommerce.item.dtos.MostVotedItem;
import isep.tabdd.ecommerce.item.exceptions.ResourceNotFoundException;
import isep.tabdd.ecommerce.item.repositories.items.ProductRepository;
import isep.tabdd.ecommerce.item.repositories.items.ServiceRepository;
import isep.tabdd.ecommerce.item.repositories.items.WarehouseProductStockRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ItemService {

    private final ProductRepository productRepository;
    private final ServiceRepository serviceRepository;
    private final WarehouseProductStockRepository warehouseProductStockRepository;

    public final int NUM_OF_BEST_SELLING_ITEMS = 5;
    public final int NUM_OF_MOST_VOTED_ITEMS = 5;

    public ItemService(
            ProductRepository productRepository,
            ServiceRepository serviceRepository,
            WarehouseProductStockRepository warehouseProductStockRepository
    ) {
        this.productRepository = productRepository;
        this.serviceRepository = serviceRepository;
        this.warehouseProductStockRepository = warehouseProductStockRepository;
    }

    public List<BestSellingItem> getBestSellingItems() {
        List<ProductDomain> products = productRepository.getBestSellingProducts();
        List<ServiceDomain> services = serviceRepository.getBestSellingServices();

        List<ItemDomain> itemDomains = new ArrayList<>();
        itemDomains.addAll(products);
        itemDomains.addAll(services);

        return convertToBestSellingItemList(itemDomains);
    }

    public List<MostVotedItem> getMostVotedItems() {
        List<ProductDomain> products = productRepository.getMostVotedProducts();
        List<ServiceDomain> services = serviceRepository.getMostVotedServices();

        List<ItemDomain> itemDomains = new ArrayList<>();
        itemDomains.addAll(products);
        itemDomains.addAll(services);

        return convertToMostVotedItemList(itemDomains);
    }

    // Products

    public List<ProductDomain> getPaginatedProducts(Pageable pageable) {
        return productRepository.getPaginatedProducts(pageable);
    }

    public ProductDomain getProductById(String productId) {
        return productRepository.getProductById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
    }

    public List<ProductDomain> getProductsByCategory(String category, Pageable pageable) {
        String formattedCategory = category.toLowerCase();
        return productRepository.getProductsByCategory(formattedCategory, pageable);
    }

    public List<WarehouseProductStock> getProductsStocks() {

        return warehouseProductStockRepository.getProductsStock().stream().map(wps -> {
            WarehouseProductStock stock = new WarehouseProductStock();
            stock.setProductId(formatUuid(wps.getProductId()));
            stock.setWarehouseCode(wps.getWarehouseCode());
            stock.setStock(wps.getStock());
            stock.setLiveStock(wps.getLiveStock());
            stock.setMinStock(wps.getMinStock());
            return stock;
        }).toList();
    }

    private String formatUuid(String uuidWithoutDashes) {
        uuidWithoutDashes = uuidWithoutDashes.toLowerCase();

        return uuidWithoutDashes.substring(0, 8) + "-" +
                uuidWithoutDashes.substring(8, 12) + "-" +
                uuidWithoutDashes.substring(12, 16) + "-" +
                uuidWithoutDashes.substring(16, 20) + "-" +
                uuidWithoutDashes.substring(20);
    }

    public List<MinStockProductDto> getProductsByMinStock() {
        List<WarehouseProductStock> warehouseProductStocks = warehouseProductStockRepository.getProductsByMinStock();
        List<String> productsId = warehouseProductStocks.stream().map(WarehouseProductStock::getProductId).toList();

        return productRepository.getProductByIdList(productsId).stream()
                .map(sr -> {
                    MinStockProductDto minStockProductDto = new MinStockProductDto();
                    minStockProductDto.setProductId(sr.getId());
                    minStockProductDto.setProductName(sr.getName());
                    minStockProductDto.setSuppliers(sr.getSuppliers());
                    var stocks = warehouseProductStocks.stream()
                            .filter(wps -> wps.getProductId().equals(sr.getId()))
                            .map(warehouseProductStock -> {
                                MinStockProductDto.MinStockProductInfo minStockProductInfo = new MinStockProductDto.MinStockProductInfo();
                                minStockProductInfo.setWarehouseCode(warehouseProductStock.getWarehouseCode());
                                minStockProductInfo.setLiveStock(warehouseProductStock.getLiveStock());
                                minStockProductInfo.setStock(warehouseProductStock.getStock());
                                minStockProductInfo.setMinStock(warehouseProductStock.getMinStock());
                                return minStockProductInfo;
                            })
                            .toList();
                    minStockProductDto.setWarehouseLimits(stocks);
                    return minStockProductDto;
                })
                .toList();
    }

    // Services

    public List<ServiceDomain> getPaginatedServices(Pageable pageable) {
        return serviceRepository.getPaginatedServices(pageable);
    }

    public ServiceDomain getServiceById(String serviceId) {
        return serviceRepository.getServiceById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + serviceId));
    }

    //------------------------------------------------------------------------------------------------------------------
    // HELPERS
    //------------------------------------------------------------------------------------------------------------------

    private List<BestSellingItem> convertToBestSellingItemList(List<ItemDomain> itemDomains) {
        return itemDomains.stream()
                .sorted(Comparator.comparingInt(ItemDomain::getPurchaseCounter).reversed())
                .limit(NUM_OF_BEST_SELLING_ITEMS)
                .map(item -> {
                    BestSellingItem bestSellingItem = new BestSellingItem();
                    bestSellingItem.setId(item.getId());
                    bestSellingItem.setName(item.getName());
                    bestSellingItem.setPurchaseCounter(item.getPurchaseCounter());
                    bestSellingItem.setSuppliers(item.getSuppliers());
                    return bestSellingItem;
                })
                .collect(Collectors.toList());
    }

    private List<MostVotedItem> convertToMostVotedItemList(List<ItemDomain> itemDomains) {
        return itemDomains.stream()
                .sorted(Comparator.comparingInt(ItemDomain::getNumReviews).reversed())
                .limit(NUM_OF_MOST_VOTED_ITEMS)
                .map(item -> {
                    MostVotedItem mostVotedItem = new MostVotedItem();
                    mostVotedItem.setId(item.getId());
                    mostVotedItem.setName(item.getName());
                    mostVotedItem.setNumReviews(item.getNumReviews());
                    mostVotedItem.setSuppliers(item.getSuppliers());
                    return mostVotedItem;
                })
                .collect(Collectors.toList());
    }
}

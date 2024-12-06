package isep.tabdd.ecommerce.item.repositories.items;

import isep.tabdd.ecommerce.item.domain.item.WarehouseProductStock;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseProductStockRepository extends JpaRepository<WarehouseProductStock, String> {

    @Modifying
    @Transactional
    @Query(value = """
            BEGIN
                INSERT INTO warehouse_product_stock (
                    product_id,
                    warehouse_code,
                    live_stock,
                    stock,
                    min_stock
                )
                VALUES (
                    :#{#warehouseProductStock.productId},
                    :#{#warehouseProductStock.warehouseCode},
                    :#{#warehouseProductStock.liveStock},
                    :#{#warehouseProductStock.stock},
                    :#{#warehouseProductStock.minStock}
                );
                COMMIT;
            END;
            """, nativeQuery = true)
    void create(WarehouseProductStock warehouseProductStock);

    @Query(value = """
            SELECT new WarehouseProductStock(
                wps.productId, wps.warehouseCode, wps.liveStock, wps.stock, wps.minStock
            )
            FROM WarehouseProductStock wps
            WHERE wps.productId IN :ids
            """)
    List<WarehouseProductStock> getStockByProductId(Collection<String> ids);

    @Query(value = """
            SELECT new WarehouseProductStock(
                wps.productId, wps.warehouseCode, wps.liveStock, wps.stock, wps.minStock
            )
            FROM WarehouseProductStock wps
            WHERE wps.liveStock < wps.minStock
            """)
    List<WarehouseProductStock> getProductsByMinStock();

    @Query(value = """
            SELECT new WarehouseProductStock(
                wps.productId, wps.warehouseCode, wps.liveStock, wps.stock, wps.minStock
            )
            FROM WarehouseProductStock wps
            """)
    List<WarehouseProductStock> getProductsStock();

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE WarehouseProductStock ws
            SET ws.liveStock = :#{#updated.liveStock},
                ws.minStock = :#{#updated.minStock},
                ws.stock = :#{#updated.stock}
            WHERE ws.productId = :#{#updated.productId} and ws.warehouseCode = :#{#updated.warehouseCode}
            """)
    void updateWarehouseStock(WarehouseProductStock updated);


    @Modifying
    @Transactional
    @Query(value = """
            UPDATE WarehouseProductStock ws
            SET ws.liveStock = ws.liveStock + :upQuantity
            WHERE ws.productId = :productId and ws.warehouseCode = :warehouseId
            """)
    void addLiveStock(String productId, String warehouseId, int upQuantity);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE WarehouseProductStock ws
            SET ws.stock = ws.stock - :downQuantity
            WHERE ws.productId = :productId and ws.warehouseCode = :warehouseId
            """)
    void removeRealStock(String productId, String warehouseId, int downQuantity);

}


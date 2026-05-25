package com.gamehub.inventory.repository;
import com.gamehub.inventory.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProductIdAndBodega(Long productId, String bodega);
    List<Inventory> findByProductId(Long productId);
    @Query("SELECT i FROM Inventory i WHERE i.stockActual <= i.stockMinimo")
    List<Inventory> findAllBajoStock();
}

CREATE TABLE IF NOT EXISTS inventory (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id   BIGINT       NOT NULL,
  bodega       VARCHAR(100) NOT NULL,
  stock_actual INT          NOT NULL DEFAULT 0,
  stock_minimo INT          NOT NULL DEFAULT 5,
  updated_at   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uq_product_bodega (product_id, bodega)
);

CREATE TABLE IF NOT EXISTS inventory_movement (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  inventory_id BIGINT       NOT NULL,
  tipo         VARCHAR(20)  NOT NULL,
  cantidad     INT          NOT NULL,
  motivo       VARCHAR(255),
  fecha        DATETIME     DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_inv_mov FOREIGN KEY (inventory_id) REFERENCES inventory(id) ON DELETE CASCADE
);

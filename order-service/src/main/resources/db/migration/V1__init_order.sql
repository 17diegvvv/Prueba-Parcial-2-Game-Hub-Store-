CREATE TABLE IF NOT EXISTS orders (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    BIGINT          NOT NULL,
  status     VARCHAR(20)     NOT NULL DEFAULT 'PENDIENTE',
  total      DECIMAL(12,2)   NOT NULL DEFAULT 0.00,
  created_at DATETIME        DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_detail (
  id               BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id         BIGINT         NOT NULL,
  product_id       BIGINT         NOT NULL,
  cantidad         INT            NOT NULL,
  precio_unitario  DECIMAL(12,2)  NOT NULL,
  subtotal         DECIMAL(12,2)  NOT NULL,
  CONSTRAINT fk_order_detail FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

CREATE TABLE warehouses (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_warehouses_name UNIQUE (name)
);

CREATE TABLE stocks (
    id UUID PRIMARY KEY,
    warehouse_id UUID NOT NULL,
    product_id UUID NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_stocks_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT uk_stock_warehouse_product UNIQUE (warehouse_id, product_id),
    CONSTRAINT ck_stocks_quantity_nonnegative CHECK (quantity >= 0)
);

CREATE INDEX idx_stocks_product ON stocks(product_id);

CREATE TABLE inventory_movements (
    id UUID PRIMARY KEY,
    warehouse_id UUID NOT NULL,
    product_id UUID NOT NULL,
    movement_type VARCHAR(20) NOT NULL,
    quantity INTEGER NOT NULL,
    description VARCHAR(500),
    transfer_reference UUID,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_movements_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(id),
    CONSTRAINT ck_movements_quantity_positive CHECK (quantity > 0),
    CONSTRAINT ck_movements_type CHECK (movement_type IN ('ENTRY', 'EXIT', 'TRANSFER_IN', 'TRANSFER_OUT'))
);

CREATE INDEX idx_movement_warehouse_created ON inventory_movements(warehouse_id, created_at DESC);
CREATE INDEX idx_movement_product_created ON inventory_movements(product_id, created_at DESC);
CREATE INDEX idx_movement_transfer_reference ON inventory_movements(transfer_reference);

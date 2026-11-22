CREATE TABLE order_item (
                            id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

                            order_id BIGINT NOT NULL,

                            product_id BIGINT NOT NULL,

                            product_name VARCHAR(255) NOT NULL,

                            price NUMERIC(12, 2) NOT NULL,

                            quantity INTEGER NOT NULL,

                            subtotal NUMERIC(12, 2) NOT NULL,

                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT fk_order_item_purchase_order
                                FOREIGN KEY (order_id)
                                    REFERENCES purchase_order(id)
                                    ON DELETE CASCADE,

                            CONSTRAINT chk_order_item_price
                                CHECK (price >= 0),

                            CONSTRAINT chk_order_item_quantity
                                CHECK (quantity > 0),

                            CONSTRAINT chk_order_item_subtotal
                                CHECK (subtotal >= 0)
);
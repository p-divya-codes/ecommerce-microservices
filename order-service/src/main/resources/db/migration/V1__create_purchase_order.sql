CREATE TABLE purchase_order (
                                id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

                                user_id BIGINT NOT NULL,

                                total_amount NUMERIC(12, 2) NOT NULL,

                                status VARCHAR(30) NOT NULL,

                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                CONSTRAINT chk_purchase_order_total_amount
                                    CHECK (total_amount >= 0),

                                CONSTRAINT chk_purchase_order_status
                                    CHECK (status IN (
                                                      'PENDING',
                                                      'CONFIRMED',
                                                      'SHIPPED',
                                                      'DELIVERED',
                                                      'CANCELLED'
                                        ))
);
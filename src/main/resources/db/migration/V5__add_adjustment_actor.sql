ALTER TABLE inventory_adjustments
    ADD actor_id BIGINT;

UPDATE inventory_adjustments
SET actor_id = 2;

ALTER TABLE inventory_adjustments
    ALTER COLUMN actor_id SET NOT NULL;

ALTER TABLE inventory_adjustments
    ADD CONSTRAINT FK_INVENTORY_ADJUSTMENTS_ON_ACTOR FOREIGN KEY (actor_id) REFERENCES users (id);
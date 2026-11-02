-- Проверка не удаляет и не изменяет существующие данные.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM book_creature WHERE city_id IS NULL OR ring_id IS NULL) THEN
        RAISE EXCEPTION 'Есть существа без города или кольца: сначала необходимо согласовать судьбу существующих записей';
    END IF;
END;
$$;

ALTER TABLE book_creature ALTER COLUMN city_id SET NOT NULL;
ALTER TABLE book_creature ALTER COLUMN ring_id SET NOT NULL;

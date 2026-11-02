CREATE OR REPLACE FUNCTION count_attack_level_greater(p_level integer)
RETURNS bigint LANGUAGE sql STABLE AS $$
    SELECT count(*)
    FROM book_creature
    WHERE attack_level > p_level;
$$;

CREATE OR REPLACE FUNCTION creatures_with_attack_greater(p_level integer)
RETURNS SETOF book_creature LANGUAGE sql STABLE AS $$
    SELECT *
    FROM book_creature
    WHERE attack_level > p_level
    ORDER BY id;
$$;

CREATE OR REPLACE FUNCTION creatures_with_ring_weight_less(p_weight integer)
RETURNS SETOF book_creature LANGUAGE sql STABLE AS $$
    SELECT b.*
    FROM book_creature b
    JOIN ring r ON r.id = b.ring_id
    WHERE r.weight < p_weight
    ORDER BY b.id;
$$;

CREATE OR REPLACE FUNCTION minimum_creature_type()
RETURNS SETOF book_creature LANGUAGE sql STABLE AS $$
    SELECT *
    FROM book_creature
    ORDER BY CASE creature_type
        WHEN 'HOBBIT' THEN 0
        WHEN 'ELF' THEN 1
        WHEN 'HUMAN' THEN 2
        ELSE 3
    END, id
    LIMIT 1;
$$;

DROP FUNCTION IF EXISTS remove_hobbit_rings();
DROP FUNCTION IF EXISTS remove_elf_rings();

CREATE FUNCTION remove_hobbit_rings()
RETURNS integer LANGUAGE plpgsql AS $$
DECLARE
    affected integer;
BEGIN
    LOCK TABLE magic_city, ring, coordinates, book_creature IN SHARE ROW EXCLUSIVE MODE;
    DELETE FROM book_creature WHERE creature_type = 'HOBBIT';
    GET DIAGNOSTICS affected = ROW_COUNT;
    RETURN affected;
END;
$$;

CREATE OR REPLACE FUNCTION destroy_elf_cities()
RETURNS integer LANGUAGE plpgsql AS $$
DECLARE
    affected integer;
BEGIN
    LOCK TABLE magic_city, ring, coordinates, book_creature IN SHARE ROW EXCLUSIVE MODE;
    DELETE FROM magic_city WHERE governor = 'ELF';
    GET DIAGNOSTICS affected = ROW_COUNT;
    RETURN affected;
END;
$$;

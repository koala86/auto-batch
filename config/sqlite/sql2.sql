-- name: simulate_index_rebuild
UPDATE test_index_fragments
SET
    avg_fragmentation_in_percent = CASE
        WHEN avg_fragmentation_in_percent >= 30 THEN 3.5
        WHEN avg_fragmentation_in_percent > 10 THEN 8.0
        ELSE avg_fragmentation_in_percent
    END,
    fragment_count = CASE
        WHEN avg_fragmentation_in_percent > 10 THEN 1
        ELSE fragment_count
    END
WHERE customer_code = (SELECT code FROM current_customer)
  AND avg_fragmentation_in_percent > 10;

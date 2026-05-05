-- name: fragmentation_report
SELECT
    schema_name,
    table_name,
    index_name,
    index_level,
    avg_fragmentation_in_percent,
    fragment_count,
    page_count
FROM test_index_fragments
WHERE customer_code = (SELECT code FROM current_customer)
  AND table_name LIKE 'T%'
  AND avg_fragmentation_in_percent > 10
ORDER BY avg_fragmentation_in_percent DESC;

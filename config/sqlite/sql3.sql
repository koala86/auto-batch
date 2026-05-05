-- name: clear_customer_history
DELETE FROM TX35_RIREKI_KOKYAKUSANSHOUHRIREKI
WHERE customer_code = (SELECT code FROM current_customer);

-- //@

-- name: clear_work_kikaku_shouhin
DELETE FROM TW15_KIKAKUSHOUHIN
WHERE customer_code = (SELECT code FROM current_customer);

-- //@

-- name: clear_work_kikaku_premium
DELETE FROM TW151_KIKAKUSHOUHINPREMIUM
WHERE customer_code = (SELECT code FROM current_customer);

-- //@

-- name: clear_work_kikaku_teiki_kakaku
DELETE FROM TW152_KIKAKUTEIKIHASSOUKAKAKU
WHERE customer_code = (SELECT code FROM current_customer);

-- //@

-- name: clear_work_kikaku_teiki_kaisuu_premium
DELETE FROM TW153_KIKAKUTEIKIHASSOUKAISUUPREMIUM
WHERE customer_code = (SELECT code FROM current_customer);

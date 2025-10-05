-- ТЕСТОВЫЕ SQL-ЗАПРОСЫ ДЛЯ БАЗЫ ДАННЫХ ИНТЕРНЕТ-МАГАЗИНА

-- =============================================
-- ЗАПРОСЫ НА ЧТЕНИЕ (SELECT)
-- =============================================

-- 1. Список всех заказов за последние 30 дней с именем покупателя и описанием товара
SELECT
    o.id as order_id,
    c.first_name || ' ' || c.last_name as customer_name,
    p.description as product_name,
    o.quantity,
    o.date_order,
    os.name as status
FROM orders o
JOIN customer c ON o.customer_id = c.id
JOIN product p ON o.product_id = p.id
JOIN order_status os ON o.status_id = os.id
WHERE o.date_order >= CURRENT_DATE - INTERVAL '30 days'
ORDER BY o.date_order DESC;

-- 2. Топ-5 самых популярных товаров (по количеству заказов)
SELECT
    p.description as product_name,
    p.category,
    COUNT(o.id) as order_count,
    SUM(o.quantity) as total_quantity_sold
FROM product p
JOIN orders o ON p.id = o.product_id
GROUP BY p.id, p.description, p.category
ORDER BY total_quantity_sold DESC
LIMIT 5;

-- 3. Клиенты с наибольшей суммарной стоимостью заказов
SELECT
    c.id,
    c.first_name || ' ' || c.last_name as customer_name,
    c.email,
    COUNT(o.id) as total_orders,
    SUM(o.quantity * p.price) as total_spent
FROM customer c
JOIN orders o ON c.id = o.customer_id
JOIN product p ON o.product_id = p.id
WHERE o.status_id != 6 -- исключаем отмененные заказы
GROUP BY c.id, c.first_name, c.last_name, c.email
ORDER BY total_spent DESC
LIMIT 10;

-- 4. Ежемесячная статистика продаж по категориям
SELECT
    TO_CHAR(o.date_order, 'YYYY-MM') as month,
    p.category,
    COUNT(o.id) as order_count,
    SUM(o.quantity) as items_sold,
    SUM(o.quantity * p.price) as revenue
FROM orders o
JOIN product p ON o.product_id = p.id
WHERE o.date_order >= CURRENT_DATE - INTERVAL '6 months'
GROUP BY TO_CHAR(o.date_order, 'YYYY-MM'), p.category
ORDER BY month DESC, revenue DESC;

-- 5. Товары с низким остатком на складе и их активные заказы
SELECT
    p.description as product_name,
    p.quantity as stock_quantity,
    p.category,
    COUNT(o.id) as active_orders,
    SUM(o.quantity) as ordered_quantity
FROM product p
LEFT JOIN orders o ON p.id = o.product_id AND o.status_id IN (1,2,3) -- новые, подтвержденные, в обработке
WHERE p.quantity < 10
GROUP BY p.id, p.description, p.quantity, p.category
HAVING COUNT(o.id) > 0
ORDER BY p.quantity ASC;

-- =============================================
-- ЗАПРОСЫ НА ИЗМЕНЕНИЕ (UPDATE)
-- =============================================

-- 6. Обновление количества на складе при отгрузке заказа
-- Уменьшаем количество товара на складе при изменении статуса заказа на "отправлен"
UPDATE product
SET quantity = quantity - ordered_quantity
FROM (
    SELECT
        o.product_id,
        SUM(o.quantity) as ordered_quantity
    FROM orders o
    WHERE o.status_id = 4 -- статус "отправлен"
    AND o.product_id IN (
        SELECT product_id FROM orders
        WHERE status_id = 4
        AND date_order >= CURRENT_DATE - INTERVAL '1 day'
    )
    GROUP BY o.product_id
) as recent_orders
WHERE product.id = recent_orders.product_id;

-- 7. Повышение цен на товары категории "Электроника" на 10%
UPDATE product
SET price = price * 1.10
WHERE category = 'Электроника'
AND price > 0;

-- 8. Обновление статуса заказов, которые были доставлены более 7 дней назад
-- на статус "доставлен" (если они еще не были отмечены как доставленные)
UPDATE orders
SET status_id = 5 -- статус "доставлен"
WHERE status_id = 4 -- статус "отправлен"
AND date_order <= CURRENT_DATE - INTERVAL '7 days'
AND id IN (
    SELECT o.id
    FROM orders o
    WHERE o.status_id = 4
    AND o.date_order <= CURRENT_DATE - INTERVAL '7 days'
    LIMIT 10
);

-- =============================================
-- ЗАПРОСЫ НА УДАЛЕНИЕ (DELETE)
-- =============================================

-- 9. Удаление тестовых заказов, созданных для несуществующих товаров
-- (защита от ошибочных данных)
DELETE FROM orders
WHERE product_id NOT IN (SELECT id FROM product)
OR customer_id NOT IN (SELECT id FROM customer);

-- 10. Удаление клиентов, у которых нет заказов и которые зарегистрировались более 6 месяцев назад
DELETE FROM customer
WHERE id NOT IN (SELECT DISTINCT customer_id FROM orders)
AND id IN (
    SELECT c.id
    FROM customer c
    WHERE NOT EXISTS (
        SELECT 1 FROM orders o WHERE o.customer_id = c.id
    )
    AND c.id > 10 -- защита от удаления основных тестовых клиентов
    LIMIT 5 -- ограничение для безопасности
);

-- =============================================
-- ДОПОЛНИТЕЛЬНЫЕ СЛОЖНЫЕ ЗАПРОСЫ (БОНУС)
-- =============================================

-- 11. Средний чек по месяцам и динамика изменения
WITH monthly_stats AS (
    SELECT
        TO_CHAR(o.date_order, 'YYYY-MM') as month,
        COUNT(o.id) as order_count,
        SUM(o.quantity * p.price) as total_revenue,
        SUM(o.quantity * p.price) / COUNT(o.id) as avg_order_value
    FROM orders o
    JOIN product p ON o.product_id = p.id
    WHERE o.status_id != 6 -- исключаем отмененные
    GROUP BY TO_CHAR(o.date_order, 'YYYY-MM')
)
SELECT
    month,
    order_count,
    total_revenue,
    avg_order_value,
    LAG(avg_order_value) OVER (ORDER BY month) as prev_month_avg,
    ROUND(
        ((avg_order_value - LAG(avg_order_value) OVER (ORDER BY month)) /
        LAG(avg_order_value) OVER (ORDER BY month)) * 100, 2
    ) as growth_percent
FROM monthly_stats
ORDER BY month DESC;

-- 12. Клиенты, которые покупали товары из разных категорий
SELECT
    c.id,
    c.first_name || ' ' || c.last_name as customer_name,
    COUNT(DISTINCT p.category) as unique_categories,
    STRING_AGG(DISTINCT p.category, ', ') as categories_list
FROM customer c
JOIN orders o ON c.id = o.customer_id
JOIN product p ON o.product_id = p.id
GROUP BY c.id, c.first_name, c.last_name
HAVING COUNT(DISTINCT p.category) >= 3
ORDER BY unique_categories DESC;

-- 13. Товары, которые никогда не заказывались
SELECT
    p.id,
    p.description,
    p.price,
    p.quantity,
    p.category
FROM product p
LEFT JOIN orders o ON p.id = o.product_id
WHERE o.id IS NULL
ORDER BY p.category, p.description;

-- 14. Еженедельная активность клиентов (новые клиенты и их первые заказы)
SELECT
    DATE_TRUNC('week', c_created.min_date) as week_start,
    COUNT(DISTINCT c.id) as new_customers,
    COUNT(DISTINCT o.id) as first_orders,
    SUM(o.quantity * p.price) as first_orders_revenue
FROM customer c
JOIN (
    SELECT
        customer_id,
        MIN(date_order) as min_date
    FROM orders
    GROUP BY customer_id
) c_created ON c.id = c_created.customer_id
JOIN orders o ON c.id = o.customer_id AND o.date_order = c_created.min_date
JOIN product p ON o.product_id = p.id
GROUP BY DATE_TRUNC('week', c_created.min_date)
ORDER BY week_start DESC;
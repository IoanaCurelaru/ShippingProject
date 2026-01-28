-- ============================================================================
-- SHIPPING ERP - DATABASE VIEWS
-- =========================================

-- ============================================================================
-- DASHBOARD VIEWS
-- ============================================================================

-- Dashboard summary view
CREATE OR REPLACE VIEW VW_DASHBOARD_SUMMARY AS
SELECT
    (SELECT COUNT(*) FROM CUSTOMERS WHERE STATUS = 'active') AS active_customers,
    (SELECT COUNT(*) FROM SHIPMENTS WHERE CURRENT_STATUS NOT IN ('delivered', 'cancelled')) AS active_shipments,
    (SELECT COUNT(*) FROM SHIPMENTS WHERE CURRENT_STATUS = 'in_transit') AS in_transit_shipments,
    (SELECT COUNT(*) FROM INVOICES WHERE STATUS = 'overdue') AS overdue_invoices,
    (SELECT NVL(SUM(BALANCE_DUE), 0) FROM INVOICES WHERE STATUS NOT IN ('paid', 'cancelled')) AS total_receivables,
    (SELECT NVL(SUM(TOTAL_AMOUNT), 0) FROM INVOICES WHERE STATUS = 'paid' AND EXTRACT(YEAR FROM INVOICE_DATE) = EXTRACT(YEAR FROM SYSDATE)) AS ytd_revenue
FROM DUAL;

-- Monthly revenue view
CREATE OR REPLACE VIEW VW_MONTHLY_REVENUE AS
SELECT
    EXTRACT(YEAR FROM INVOICE_DATE) AS invoice_year,
    EXTRACT(MONTH FROM INVOICE_DATE) AS invoice_month,
    TO_CHAR(INVOICE_DATE, 'YYYY-MM') AS period,
    COUNT(*) AS invoice_count,
    SUM(SUBTOTAL) AS total_subtotal,
    SUM(DISCOUNT_AMOUNT) AS total_discounts,
    SUM(TAX_AMOUNT) AS total_tax,
    SUM(TOTAL_AMOUNT) AS total_revenue,
    SUM(PAID_AMOUNT) AS total_collected
FROM INVOICES
WHERE STATUS NOT IN ('draft', 'cancelled')
GROUP BY EXTRACT(YEAR FROM INVOICE_DATE), EXTRACT(MONTH FROM INVOICE_DATE), TO_CHAR(INVOICE_DATE, 'YYYY-MM')
ORDER BY invoice_year DESC, invoice_month DESC;

-- Shipment tracking history
CREATE OR REPLACE VIEW VW_SHIPMENT_TRACKING AS
SELECT
    t.TRACKING_ID,
    s.SHIPMENT_NUMBER,
    s.BL_NUMBER,
    t.EVENT_DATE,
    t.EVENT_TYPE,
    t.LOCATION,
    t.DESCRIPTION,
    s.ORIGIN_PORT,
    s.DESTINATION_PORT,
    s.CURRENT_STATUS
FROM TRACKING t
JOIN SHIPMENTS s ON t.SHIPMENT_ID = s.SHIPMENT_ID
ORDER BY s.SHIPMENT_ID, t.EVENT_DATE DESC;

-- ============================================================================
-- CUSTOMER VIEWS
-- ============================================================================

-- Customer summary view
CREATE OR REPLACE VIEW VW_CUSTOMER_SUMMARY AS
SELECT
    c.CUSTOMER_ID,
    c.COMPANY_NAME,
    c.CONTACT_PERSON,
    c.EMAIL,
    c.COUNTRY,
    c.CREDIT_LIMIT,
    c.PAYMENT_TERMS,
    c.DISCOUNT_PERCENT,
    c.STATUS,
    COUNT(DISTINCT s.SHIPMENT_ID) AS total_shipments,
    COUNT(DISTINCT CASE WHEN s.CURRENT_STATUS NOT IN ('delivered', 'cancelled') THEN s.SHIPMENT_ID END) AS active_shipments,
    NVL(SUM(i.TOTAL_AMOUNT), 0) AS total_invoiced,
    NVL(SUM(i.PAID_AMOUNT), 0) AS total_paid,
    NVL(SUM(i.BALANCE_DUE), 0) AS total_outstanding,
    CASE
        WHEN NVL(SUM(i.BALANCE_DUE), 0) = 0 THEN 'EXCELLENT'
        WHEN NVL(SUM(i.BALANCE_DUE), 0) < c.CREDIT_LIMIT * 0.5 THEN 'GOOD'
        WHEN NVL(SUM(i.BALANCE_DUE), 0) < c.CREDIT_LIMIT * 0.8 THEN 'WARNING'
        WHEN NVL(SUM(i.BALANCE_DUE), 0) < c.CREDIT_LIMIT THEN 'CRITICAL'
        ELSE 'OVER_LIMIT'
    END AS credit_status
FROM CUSTOMERS c
LEFT JOIN SHIPMENTS s ON c.CUSTOMER_ID = s.CUSTOMER_ID
LEFT JOIN INVOICES i ON c.CUSTOMER_ID = i.CUSTOMER_ID AND i.STATUS NOT IN ('draft', 'cancelled')
GROUP BY c.CUSTOMER_ID, c.COMPANY_NAME, c.CONTACT_PERSON, c.EMAIL, c.COUNTRY,
         c.CREDIT_LIMIT, c.PAYMENT_TERMS, c.DISCOUNT_PERCENT, c.STATUS;

-- Top customers by revenue
CREATE OR REPLACE VIEW VW_TOP_CUSTOMERS AS
SELECT
    c.CUSTOMER_ID,
    c.COMPANY_NAME,
    c.COUNTRY,
    COUNT(DISTINCT i.INVOICE_ID) AS invoice_count,
    SUM(i.TOTAL_AMOUNT) AS total_revenue,
    SUM(i.PAID_AMOUNT) AS total_paid,
    ROUND(SUM(i.PAID_AMOUNT) / NULLIF(SUM(i.TOTAL_AMOUNT), 0) * 100, 2) AS payment_rate_pct
FROM CUSTOMERS c
JOIN INVOICES i ON c.CUSTOMER_ID = i.CUSTOMER_ID
WHERE i.STATUS NOT IN ('draft', 'cancelled')
GROUP BY c.CUSTOMER_ID, c.COMPANY_NAME, c.COUNTRY
ORDER BY total_revenue DESC;

-- ============================================================================
-- INVOICE VIEWS
-- ============================================================================

-- Invoice details view
CREATE OR REPLACE VIEW VW_INVOICE_DETAILS AS
SELECT
    i.INVOICE_ID,
    i.INVOICE_NUMBER,
    i.INVOICE_SERIES,
    c.COMPANY_NAME AS customer_name,
    c.EMAIL AS customer_email,
    c.TAX_CODE AS customer_tax_code,
    s.SHIPMENT_NUMBER,
    s.BL_NUMBER,
    i.INVOICE_DATE,
    i.DUE_DATE,
    i.SUBTOTAL,
    i.DISCOUNT_PERCENT,
    i.DISCOUNT_AMOUNT,
    i.TAXABLE_AMOUNT,
    i.TAX_RATE,
    i.TAX_AMOUNT,
    i.TOTAL_AMOUNT,
    i.CURRENCY,
    i.STATUS,
    i.PAID_AMOUNT,
    i.BALANCE_DUE,
    CASE
        WHEN i.STATUS = 'paid' THEN 0
        WHEN i.DUE_DATE < SYSDATE THEN TRUNC(SYSDATE - i.DUE_DATE)
        ELSE 0
    END AS days_overdue,
    i.CREATED_AT
FROM INVOICES i
JOIN CUSTOMERS c ON i.CUSTOMER_ID = c.CUSTOMER_ID
JOIN SHIPMENTS s ON i.SHIPMENT_ID = s.SHIPMENT_ID;

-- Overdue invoices view
CREATE OR REPLACE VIEW VW_OVERDUE_INVOICES AS
SELECT *
FROM VW_INVOICE_DETAILS
WHERE STATUS NOT IN ('paid', 'cancelled')
AND DUE_DATE < SYSDATE
ORDER BY days_overdue DESC;

-- Aging report view
CREATE OR REPLACE VIEW VW_INVOICE_AGING AS
SELECT
    c.CUSTOMER_ID,
    c.COMPANY_NAME,
    SUM(CASE WHEN i.DUE_DATE >= SYSDATE THEN i.BALANCE_DUE ELSE 0 END) AS current_amount,
    SUM(CASE WHEN i.DUE_DATE < SYSDATE AND i.DUE_DATE >= SYSDATE - 30 THEN i.BALANCE_DUE ELSE 0 END) AS days_1_30,
    SUM(CASE WHEN i.DUE_DATE < SYSDATE - 30 AND i.DUE_DATE >= SYSDATE - 60 THEN i.BALANCE_DUE ELSE 0 END) AS days_31_60,
    SUM(CASE WHEN i.DUE_DATE < SYSDATE - 60 AND i.DUE_DATE >= SYSDATE - 90 THEN i.BALANCE_DUE ELSE 0 END) AS days_61_90,
    SUM(CASE WHEN i.DUE_DATE < SYSDATE - 90 THEN i.BALANCE_DUE ELSE 0 END) AS over_90_days,
    SUM(i.BALANCE_DUE) AS total_outstanding
FROM CUSTOMERS c
JOIN INVOICES i ON c.CUSTOMER_ID = i.CUSTOMER_ID
WHERE i.STATUS NOT IN ('paid', 'cancelled')
AND i.BALANCE_DUE > 0
GROUP BY c.CUSTOMER_ID, c.COMPANY_NAME
ORDER BY total_outstanding DESC;

-- ============================================================================
-- FINANCIAL VIEWS
-- ============================================================================

-- Payment summary view
CREATE OR REPLACE VIEW VW_PAYMENT_SUMMARY AS
SELECT
    EXTRACT(YEAR FROM PAYMENT_DATE) AS payment_year,
    EXTRACT(MONTH FROM PAYMENT_DATE) AS payment_month,
    PAYMENT_METHOD,
    COUNT(*) AS payment_count,
    SUM(PAYMENT_AMOUNT) AS total_amount,
    AVG(PAYMENT_AMOUNT) AS avg_amount
FROM PAYMENTS
GROUP BY EXTRACT(YEAR FROM PAYMENT_DATE), EXTRACT(MONTH FROM PAYMENT_DATE), PAYMENT_METHOD
ORDER BY payment_year DESC, payment_month DESC, total_amount DESC;


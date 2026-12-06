INSERT INTO bonds (id, name, face_value, coupon_rate, issue_date, maturity_date, frequency, currency, day_count, business_day_convention)
VALUES ('11111111-1111-1111-1111-111111111111', 'BondX Sample 5Y', 1000.00000000, 0.0500000000,
        DATE '2025-01-01', DATE '2030-01-01', 'SEMI_ANNUAL', 'INR', 'ACT_365_FIXED', 'MODIFIED_FOLLOWING');

INSERT INTO market_snapshots (id, valuation_date, captured_at, curve_json, description)
VALUES ('22222222-2222-2222-2222-222222222222', DATE '2026-01-01', CURRENT_TIMESTAMP,
        '[{"year":0,"zeroRate":0.04},{"year":1,"zeroRate":0.042},{"year":5,"zeroRate":0.045}]',
        'Deterministic sample curve for local evaluation');

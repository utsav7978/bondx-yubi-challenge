CREATE TABLE bonds (
 id UUID PRIMARY KEY, name VARCHAR(160) NOT NULL, face_value NUMERIC(24,8) NOT NULL CHECK(face_value > 0),
 coupon_rate NUMERIC(18,10) NOT NULL CHECK(coupon_rate >= 0), issue_date DATE NOT NULL, maturity_date DATE NOT NULL, first_coupon_date DATE, last_coupon_date DATE,
 frequency VARCHAR(20) NOT NULL, currency VARCHAR(3) NOT NULL, day_count VARCHAR(20) NOT NULL,
 business_day_convention VARCHAR(24) NOT NULL, CHECK(maturity_date > issue_date)
);
CREATE TABLE market_snapshots (
 id UUID PRIMARY KEY, valuation_date DATE NOT NULL, captured_at TIMESTAMPTZ NOT NULL,
 curve_json TEXT NOT NULL, description VARCHAR(255)
);
CREATE TABLE valuations (
 id UUID PRIMARY KEY, bond_id UUID NOT NULL REFERENCES bonds(id), market_snapshot_id UUID NOT NULL REFERENCES market_snapshots(id),
 valuation_date DATE NOT NULL, dirty_price NUMERIC(24,10) NOT NULL, accrued_interest NUMERIC(24,10) NOT NULL,
 clean_price NUMERIC(24,10) NOT NULL, yield_to_maturity NUMERIC(20,12), created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_valuations_bond_date ON valuations(bond_id, valuation_date DESC);
CREATE INDEX idx_market_valuation_date ON market_snapshots(valuation_date DESC);

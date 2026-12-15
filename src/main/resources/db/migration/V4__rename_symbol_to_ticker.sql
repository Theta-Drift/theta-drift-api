ALTER TABLE quotes RENAME COLUMN symbol TO ticker;
ALTER TABLE ratios RENAME COLUMN symbol TO ticker;
ALTER TABLE ohlcv RENAME COLUMN symbol TO ticker;

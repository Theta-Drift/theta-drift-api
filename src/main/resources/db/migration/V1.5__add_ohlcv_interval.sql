ALTER TABLE ohlcv
    ADD COLUMN candle_interval text NOT NULL,
    DROP CONSTRAINT ohlcv_ticker_candle_timestamp_key,
    ADD UNIQUE (ticker, candle_interval, candle_timestamp);

-- yfinance can't list futures, so /data-prep/seed doesn't cover these
-- USX is US cents
INSERT INTO instruments (ticker, asset_class, name, aliases, exchange, currency)
VALUES
    ('GC=F', 'COMMODITY', 'Gold', '{Gold Futures}', 'CMX', 'USD'),
    ('SI=F', 'COMMODITY', 'Silver', '{Silver Futures}', 'CMX', 'USD'),
    ('HG=F', 'COMMODITY', 'Copper', '{Copper Futures}', 'CMX', 'USD'),
    ('PL=F', 'COMMODITY', 'Platinum', '{Platinum Futures}', 'NYM', 'USD'),
    ('PA=F', 'COMMODITY', 'Palladium', '{Palladium Futures}', 'NYM', 'USD'),
    ('CL=F', 'COMMODITY', 'WTI Crude Oil', '{Crude Oil,West Texas Intermediate}', 'NYM', 'USD'),
    ('BZ=F', 'COMMODITY', 'Brent Crude Oil', '{Brent}', 'NYM', 'USD'),
    ('NG=F', 'COMMODITY', 'Natural Gas', '{Henry Hub Natural Gas}', 'NYM', 'USD'),
    ('HO=F', 'COMMODITY', 'Heating Oil', '{ULSD}', 'NYM', 'USD'),
    ('RB=F', 'COMMODITY', 'Gasoline', '{RBOB Gasoline}', 'NYM', 'USD'),
    ('ZC=F', 'COMMODITY', 'Corn', '{Corn Futures}', 'CBT', 'USX'),
    ('ZW=F', 'COMMODITY', 'Wheat', '{Chicago Wheat}', 'CBT', 'USX'),
    ('ZS=F', 'COMMODITY', 'Soybeans', '{Soybean Futures}', 'CBT', 'USX'),
    ('KC=F', 'COMMODITY', 'Coffee', '{Arabica Coffee}', 'NYB', 'USX'),
    ('SB=F', 'COMMODITY', 'Sugar', '{Sugar No. 11}', 'NYB', 'USX'),
    ('CC=F', 'COMMODITY', 'Cocoa', '{Cocoa Futures}', 'NYB', 'USD'),
    ('CT=F', 'COMMODITY', 'Cotton', '{Cotton No. 2}', 'NYB', 'USX'),
    ('LE=F', 'COMMODITY', 'Live Cattle', '{Live Cattle Futures}', 'CME', 'USX'),
    ('HE=F', 'COMMODITY', 'Lean Hogs', '{Lean Hog Futures}', 'CME', 'USX')
ON CONFLICT (ticker) DO UPDATE SET
    name = EXCLUDED.name,
    aliases = EXCLUDED.aliases,
    exchange = EXCLUDED.exchange,
    currency = EXCLUDED.currency;

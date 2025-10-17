CREATE TABLE IF NOT EXISTS shortUrl (
	short_url VARCHAR(256) PRIMARY KEY,
	long_url BLOB,
	create_time DATETIME,
	life INT,
	count INT
);
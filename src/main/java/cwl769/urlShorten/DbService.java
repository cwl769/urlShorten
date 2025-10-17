package cwl769.urlShorten;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DbService {
	@Autowired
	JdbcTemplate jdbcTemplate;
	public Record getRecordByShortUrl(String short_url) {
		return jdbcTemplate.execute((Connection conn) -> {
			try (var ps = conn.prepareStatement("SELECT * FROM shortUrl WHERE short_url=?")) {
				ps.setObject(1, short_url);
				try (var rs = ps.executeQuery()) {
					if(rs.next()) {
						Record record = new Record(
								rs.getString("short_url"),
								rs.getString("long_url"),
								rs.getString("create_time"),
								rs.getInt("life"),
								rs.getInt("count")
								);
						DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
						LocalDateTime time = LocalDateTime.parse(record.create_time, dtf);
//						System.out.println(time);
						long duration = ChronoUnit.SECONDS.between(time, LocalDateTime.now());
//						System.out.println(duration);
						if(record.life > 0 && duration > record.life) {
							if(1!=jdbcTemplate.update("DELETE from shortUrl WHERE short_url=?", record.short_url)) {
								throw new RuntimeException("delete dead record failed");
							}
							return null;
						}
						return record;
					} else {
						return null;
					}
				}
			}
		});
	}
	
	public void insertRecord(Record rec) {
		if(1 != jdbcTemplate.update("INSERT INTO shortUrl (short_url, long_url, create_time, life, count) VALUES (?, ?, NOW(), ?, 0)", rec.short_url, rec.long_url, rec.life)) {
			throw new RuntimeException("insert record failed!");
		}
	}
	
	public void addCount(String short_url) {
		if(1 != jdbcTemplate.update("UPDATE shortUrl SET count=count+1 WHERE short_url=?", short_url)) {
			throw new RuntimeException("update count failed");
		}
	}
}

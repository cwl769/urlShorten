package cwl769.urlShorten;

public class Record {
	public String short_url;
	public String long_url;
	public String create_time;
	public int life;
	public int count;
	Record(String _short_url, String _long_url, String _create_time, int _life, int _count) {
		short_url = _short_url;
		long_url = _long_url;
		create_time = _create_time;
		life = _life;
		count = _count;
	}
}
package cwl769.urlShorten;

import java.io.IOException;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonMappingException;

import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
class ApiController {
	@Autowired
	private DbService dbService;
	
	@PostMapping("/api/shorten")
	public ModelAndView shorten(HttpServletRequest req, HttpServletResponse res) {
		try {
			ServletInputStream is;
			is = req.getInputStream();
			ObjectMapper mapper = new ObjectMapper();
			mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			ShortenRequest sreq = mapper.readValue(is, ShortenRequest.class);
//			System.out.println("url   : " + sreq.url);
//			System.out.println("custom: " + sreq.custom);
//			System.out.println("life  : " + sreq.life);
			String url = sreq.url;
			String custom = sreq.custom;
			int life = sreq.life;
			custom = custom.replaceAll(" ", "");
			if(!URLValidator.isValid(url)) {
				res.setStatus(400);
				res.getOutputStream().write("url is not valid".getBytes());
				res.getOutputStream().flush();
				return null;
			}
			if(url==null || url == "") {
				res.setStatus(400);
				res.getOutputStream().write("url cannot be empty".getBytes());
				res.getOutputStream().flush();
				return null;
			}
			if(custom == "") {
				MessageDigest md = MessageDigest.getInstance("SHA-1");
				md.update(url.getBytes());
				byte[] result = md.digest();
//				for(var x:result) {
//					System.out.print(String.format("%02x", x));
//				}
//				System.out.println();
//				for(int i=0;i<16;++i) {
//					System.out.println(String.format("%02x", result[i]));
//				}
//				System.out.println();
				for(int i=0;i<4;++i) {
					custom += String.format("%02x",	result[i]);
				}
			}
			if(dbService.getRecordByShortUrl(custom) != null) {
				res.setStatus(400);
				res.getOutputStream().write(String.format("short_url %s has been occupied", custom).getBytes());
				res.getOutputStream().flush();
				return null;
			}
			dbService.insertRecord(new Record(custom, url, "", life, 0));
			res.getOutputStream().write(String.format("{\"short_url\": \"%s\"}", custom).getBytes());
		} catch (JsonMappingException e) {
			res.setStatus(400);
			e.printStackTrace();
		} catch (Exception e) {
			res.setStatus(500);
			e.printStackTrace();
		}
		
		return null;
	}
	
	@GetMapping("/api/stats/{short_url}")
	public ModelAndView queryCount(HttpServletRequest req, HttpServletResponse res, @PathVariable String short_url) {
		try {
			Record record = dbService.getRecordByShortUrl(short_url);
			if(record == null) {
				res.setStatus(404);
				return null;
			}
			res.getOutputStream().write(String.format("%d", record.count).getBytes());
			return null;
		} catch (Exception e) {
			res.setStatus(500);
			e.printStackTrace();
		}
		return null;
	}
	
	@GetMapping("/{short_url}")
	@ResponseBody
	public ModelAndView query(HttpServletRequest req, HttpServletResponse res, @PathVariable String short_url) {
		try {
			Record record = dbService.getRecordByShortUrl(short_url);
			if(record == null) {
				res.setStatus(404);
				return null;
			}
			dbService.addCount(short_url);
			res.setStatus(302);
			res.sendRedirect(record.long_url);
			return null;
		} catch (Exception e) {
			res.setStatus(500);
			e.printStackTrace();
		}
		return null;
	}
}
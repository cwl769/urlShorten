package cwl769.urlShorten;

import java.net.MalformedURLException;
import java.net.URL;

public class URLValidator {
    public static boolean isValid(String url) {
        try {
            new URL(url);
            return true;
        } catch (MalformedURLException e) {
            return false;
        }
    }
}
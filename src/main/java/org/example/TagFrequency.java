package org.example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Частота тегів на сторінці за URL. */
public class TagFrequency {
    private static final Logger log = LogManager.getLogger(TagFrequency.class);
    private static final Pattern OPEN_TAG = Pattern.compile("<([a-zA-Z][a-zA-Z0-9-]*)");

    public TreeMap<String, Integer> count(String url) throws IOException, InterruptedException {
        log.debug("HTTP GET {}", url);
        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        log.debug("Відповідь {}: {} символів", response.statusCode(), response.body().length());
        if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode());
        }
        TreeMap<String, Integer> result = countInHtml(response.body());
        log.info("{}: знайдено {} різних тегів", url, result.size());
        return result;
    }

    public TreeMap<String, Integer> countInHtml(String html) {
        TreeMap<String, Integer> result = new TreeMap<>();
        Matcher m = OPEN_TAG.matcher(html);
        while (m.find()) {
            result.merge(m.group(1).toLowerCase(), 1, Integer::sum);
        }
        return result;
    }

    public List<Map.Entry<String, Integer>> sortedByName(Map<String, Integer> map) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(map.entrySet());
        list.sort(Map.Entry.comparingByKey());
        return list;
    }

    public List<Map.Entry<String, Integer>> sortedByFrequency(Map<String, Integer> map) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(map.entrySet());
        list.sort(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey()));
        return list;
    }
}

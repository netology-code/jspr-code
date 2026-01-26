package ru.netology;

import org.apache.hc.core5.net.URLEncodedUtils;
import org.apache.hc.core5.http.NameValuePair;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Request {
    private final String method;
    private final String path;
    private final Map<String, List<String>> queryParams = new HashMap<>();

    public Request(String requestLine) {
        String[] parts = requestLine.split(" ");
        this.method = parts[0];
        URI uri = URI.create(parts[1]);
        this.path = uri.getPath();
        List<NameValuePair> params = URLEncodedUtils.parse(uri, StandardCharsets.UTF_8);
        for (NameValuePair param : params){
            queryParams
                    .computeIfAbsent(param.getName(), k -> new ArrayList<>())
                    .add(param.getValue());
        }
    }

    public String getPath(){
        return path;
    }

    public Optional<String> getQueryParam(String name) {
        if (!queryParams.containsKey(name)) return Optional.empty();
        return Optional.of(queryParams.get(name).get(0));
    }

    public Map<String, List<String>> getQueryParams(){
        return queryParams;
    }
}

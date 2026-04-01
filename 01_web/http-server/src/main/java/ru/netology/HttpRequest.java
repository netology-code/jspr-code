package ru.netology;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.message.BasicNameValuePair;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HttpRequest {
    private final String method;
    private final String path;
    private final Map<String, String> queryParams = new HashMap<>();
    private final List<NameValuePair> rawQueryParams = new ArrayList<>();

    public HttpRequest(String method, String fullPath) {
        this.method = method;
        this.path = parsePath(fullPath);
        parseQueryParams(fullPath);
    }

    private String parsePath(String fullPath) {
        int queryIndex = fullPath.indexOf('?');
        if (queryIndex == -1) {
            return fullPath;
        }
        return fullPath.substring(0, queryIndex);
    }

    private void parseQueryParams(String fullPath) {
        int queryIndex = fullPath.indexOf('?');
        if (queryIndex == -1 || queryIndex == fullPath.length() - 1) {
            return;
        }

        String queryString = fullPath.substring(queryIndex + 1);
        List<NameValuePair> params = URLEncodedUtils.parse(queryString, StandardCharsets.UTF_8);
        rawQueryParams.addAll(params);

        for (NameValuePair param : params) {
            queryParams.put(param.getName(), param.getValue());
        }
    }

    /**
     * Возвращает значение параметра по имени или null, если параметр не найден
     */
    public String getQueryParam(String name) {
        return queryParams.get(name);
    }

    /**
     * Возвращает все параметры запроса в виде Map
     */
    public Map<String, String> getQueryParams() {
        return new HashMap<>(queryParams);
    }

    /**
     * Возвращает все параметры в виде списка NameValuePair (может содержать дубликаты)
     */
    public List<NameValuePair> getRawQueryParams() {
        return new ArrayList<>(rawQueryParams);
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }
}

package ru.netology;

import org.apache.http.NameValuePair;

import java.util.List;

public class Request {
    private final String method;
    private final String path;
    private final List<NameValuePair> queryParams;

    public Request(String method, String path, List<NameValuePair> queryParams) {
        this.method = method;
        this.path = path;
        this.queryParams = queryParams;
    }

    public String getPath() { return path; }

    public String getQueryParam(String name) {
        for (NameValuePair p : queryParams) {
            if (p.getName().equals(name)) return p.getValue();
        }
        return null;
    }

    public List<NameValuePair> getQueryParams() {
        return queryParams;
    }

    public String getMethod() {
        return method;
    }
}

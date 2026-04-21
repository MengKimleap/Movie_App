package org.example.movie.http;

import java.io.IOException;
import java.util.Map;

public interface SimpleHttpClient {
    HttpResponseData get(String url, Map<String, String> headers) throws IOException;
}


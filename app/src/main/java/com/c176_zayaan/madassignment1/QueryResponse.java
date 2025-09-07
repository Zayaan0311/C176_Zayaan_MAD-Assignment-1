package com.c176_zayaan.madassignment1;

public class QueryResponse {
    private final String query;
    private final String response;

    public QueryResponse(String query, String response) {
        this.query = query;
        this.response = response;
    }

    public String getQuery() {
        return query;
    }

    public String getResponse() {
        return response;
    }
}

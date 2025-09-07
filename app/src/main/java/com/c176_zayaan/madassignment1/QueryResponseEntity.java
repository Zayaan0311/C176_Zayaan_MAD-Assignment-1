package com.c176_zayaan.madassignment1.room;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "query_response_table")
public class QueryResponseEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String query;
    private String response;

    public QueryResponseEntity(String query, String response) {
        this.query = query;
        this.response = response;
    }

    public void setId(int id) { this.id = id; }
    public int getId() { return id; }

    public String getQuery() { return query; }
    public String getResponse() { return response; }

    public void setResponse(String response) { this.response = response; }
}

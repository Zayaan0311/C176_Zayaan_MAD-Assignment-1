package com.c176_zayaan.madassignment1.room;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface QueryResponseDao {

    @Insert
    long insert(QueryResponseEntity queryResponse);

    @Update
    void update(QueryResponseEntity queryResponse);

    @Query("SELECT * FROM query_response_table ORDER BY id DESC")
    LiveData<List<QueryResponseEntity>> getAllResponses();

    @Query("DELETE FROM query_response_table")
    void deleteAll();
}

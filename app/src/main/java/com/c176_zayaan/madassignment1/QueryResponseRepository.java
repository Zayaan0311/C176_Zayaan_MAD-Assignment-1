package com.c176_zayaan.madassignment1.room;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QueryResponseRepository {

    private final QueryResponseDao queryResponseDao;
    private final LiveData<List<QueryResponseEntity>> allResponses;
    private final ExecutorService executorService;

    public QueryResponseRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        queryResponseDao = db.queryResponseDao();
        allResponses = queryResponseDao.getAllResponses();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<QueryResponseEntity>> getAllResponses() {
        return allResponses;
    }

    public long insert(QueryResponseEntity queryResponse) {
        final long[] id = new long[1];
        Runnable insertRunnable = () -> id[0] = queryResponseDao.insert(queryResponse);
        executorService.execute(insertRunnable);
        try {
            Thread.sleep(100);  // Wait briefly to ensure insertion completes for id retrieval
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return id[0];
    }

    public void update(QueryResponseEntity queryResponse) {
        executorService.execute(() -> queryResponseDao.update(queryResponse));
    }

    public void clearAll() {
        executorService.execute(() -> queryResponseDao.deleteAll());
    }
}

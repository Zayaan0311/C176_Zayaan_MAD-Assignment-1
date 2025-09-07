package com.c176_zayaan.madassignment1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class QueryResponseAdapter extends RecyclerView.Adapter<QueryResponseAdapter.ViewHolder> {

    final List<QueryResponse> dataList = new ArrayList<>();

    @NonNull
    @Override
    public QueryResponseAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_query_response, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QueryResponseAdapter.ViewHolder holder, int position) {
        QueryResponse item = dataList.get(position);
        holder.queryTextView.setText(item.getQuery());
        holder.responseTextView.setText(item.getResponse());
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public void addItem(QueryResponse item) {
        dataList.add(item);
        notifyItemInserted(dataList.size() - 1);
    }

    public void replaceItem(int index, QueryResponse newItem) {
        if (index >= 0 && index < dataList.size()) {
            dataList.set(index, newItem);
            notifyItemChanged(index);
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView queryTextView;
        final TextView responseTextView;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            queryTextView = itemView.findViewById(R.id.queryTextView);
            responseTextView = itemView.findViewById(R.id.responseTextView);
        }
    }
}

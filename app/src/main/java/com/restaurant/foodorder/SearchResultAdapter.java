package com.restaurant.foodorder;

import android.content.Context;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SearchResultAdapter
        extends RecyclerView.Adapter<SearchResultAdapter.VH> {

    public interface OnItemClickListener {
        void onClick(FoodItem item);
    }

    private Context context;
    private List<FoodItem> data;
    private OnItemClickListener listener;

    public SearchResultAdapter(Context context,
                               List<FoodItem> data,
                               OnItemClickListener listener) {
        this.context = context;
        this.data = data;
        this.listener = listener;
    }

    public void updateData(List<FoodItem> newData) {
        this.data.clear();
        this.data.addAll(newData);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TextView tv = new TextView(context);
        tv.setPadding(30, 30, 30, 30);
        tv.setTextSize(16f);
        return new VH(tv);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        FoodItem item = data.get(position);
        holder.textView.setText(item.getName());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return data != null ? data.size() : 0;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView textView;
        VH(View v) {
            super(v);
            textView = (TextView) v;
        }
    }
}
package com.restaurant.foodorder;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class AdminWorkerAdapter
        extends RecyclerView.Adapter<AdminWorkerAdapter.WorkerVH> {

    public interface OnDeleteWorker {
        void onDelete(String workerId, String name);
    }

    private final List<Worker>   list;
    private final FirebaseFirestore db;
    private final OnDeleteWorker deleteCb;

    public AdminWorkerAdapter(List<Worker> list,
                              FirebaseFirestore db,
                              OnDeleteWorker deleteCb) {
        this.list     = list;
        this.db       = db;
        this.deleteCb = deleteCb;
    }

    @NonNull @Override
    public WorkerVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_worker, parent, false);
        return new WorkerVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkerVH h, int position) {
        Worker w = list.get(position);

        h.tvName.setText("👤 " + w.getName());
        h.tvRole.setText(w.getRole());
        h.tvShift.setText("🕐 " + w.getShift()
                + " | " + w.getStartTime()
                + " - " + w.getEndTime());
        h.tvPhone.setText("📞 " + w.getPhone());

        h.switchActive.setOnCheckedChangeListener(null);
        h.switchActive.setChecked(w.isActive());
        h.switchActive.setOnCheckedChangeListener((btn, checked) ->
                db.collection("workerSchedule")
                        .document(w.getWorkerId())
                        .update("active", checked));

        h.btnDelete.setOnClickListener(v ->
                deleteCb.onDelete(w.getWorkerId(), w.getName()));
    }

    @Override public int getItemCount() { return list.size(); }

    static class WorkerVH extends RecyclerView.ViewHolder {
        TextView tvName, tvRole, tvShift, tvPhone, btnDelete;
        Switch switchActive;

        WorkerVH(View v) {
            super(v);
            tvName       = v.findViewById(R.id.tvWorkerName);
            tvRole       = v.findViewById(R.id.tvWorkerRole);
            tvShift      = v.findViewById(R.id.tvWorkerShift);
            tvPhone      = v.findViewById(R.id.tvWorkerPhone);
            btnDelete    = v.findViewById(R.id.btnDeleteWorker);
            switchActive = v.findViewById(R.id.switchWorkerActive);
        }
    }
}
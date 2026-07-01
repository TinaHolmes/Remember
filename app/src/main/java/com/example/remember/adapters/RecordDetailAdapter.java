package com.example.remember.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.remember.R;
import com.example.remember.models.Record;
import java.util.List;

public class RecordDetailAdapter extends RecyclerView.Adapter<RecordDetailAdapter.ViewHolder> {

    private Context context;
    private List<Record> recordList;
    private OnRecordActionListener listener;

    public interface OnRecordActionListener {
        void onEditClick(Record record);
        void onDeleteClick(Record record);
    }

    public RecordDetailAdapter(Context context, List<Record> recordList, OnRecordActionListener listener) {
        this.context = context;
        this.recordList = recordList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_record_detail, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Record record = recordList.get(position);
        holder.tvCategory.setText(record.getCategory());
        // 用你Record类里实际的时间字段，比如 getDate()
        holder.tvTime.setText(record.getDate());

        // 金额显示：收入绿色+，支出红色-
        if ("收入".equals(record.getType())) {
            holder.tvAmount.setText("+¥" + String.format("%.2f", record.getAmount()));
            holder.tvAmount.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
        } else {
            holder.tvAmount.setText("-¥" + String.format("%.2f", record.getAmount()));
            holder.tvAmount.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
        }

        // 编辑按钮
        holder.tvEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(record);
            }
        });

        // 删除按钮
        holder.tvDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(record);
            }
        });
    }

    @Override
    public int getItemCount() {
        return recordList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvTime, tvAmount, tvEdit, tvDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            tvEdit = itemView.findViewById(R.id.tv_edit);
            tvDelete = itemView.findViewById(R.id.tv_delete);
        }
    }
}
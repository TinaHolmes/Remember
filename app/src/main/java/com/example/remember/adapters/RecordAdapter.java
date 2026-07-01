package com.example.remember.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.remember.R;
import com.example.remember.models.Record;
import java.util.List;

public class RecordAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_DATE_HEADER = 0;
    private static final int TYPE_RECORD_ITEM = 1;

    private Context context;
    private List<Object> mixedList;  // 分组用（日期+记录）
    private List<Record> recordList; // 普通列表用（HomeFragment）
    private OnItemClickListener editListener;
    private OnItemClickListener deleteListener;

    public interface OnItemClickListener {
        void onClick(Record record);
    }

    // ====================== 两个构造方法，自动兼容 ======================
    // 1. 给 HomeFragment 使用（普通列表）
    public RecordAdapter(Context context, List<Record> recordList, OnItemClickListener editListener) {
        this.context = context;
        this.recordList = recordList;
        this.editListener = editListener;
        this.deleteListener = null;
    }

    // 2. 给 RecordListFragment 使用（分组列表）
    public RecordAdapter(Context context, List<Object> mixedList,
                         OnItemClickListener editListener,
                         OnItemClickListener deleteListener) {
        this.context = context;
        this.mixedList = mixedList;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    public void updateData(List<Record> newRecordList) {
        this.recordList = newRecordList;
        notifyDataSetChanged(); // 通知RecyclerView数据已更新
    }

    @Override
    public int getItemViewType(int position) {
        if (mixedList != null) {
            Object item = mixedList.get(position);
            if (item instanceof String) {
                return TYPE_DATE_HEADER;
            }
        }
        return TYPE_RECORD_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == TYPE_DATE_HEADER) {
            View header = inflater.inflate(R.layout.item_date_header_simple, parent, false);
            return new DateHeaderViewHolder(header);
        } else {
            View item = inflater.inflate(R.layout.item_record, parent, false);
            return new RecordItemViewHolder(item);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (mixedList != null) {
            // 分组列表逻辑（详细记录页）
            Object obj = mixedList.get(position);
            if (obj instanceof String && holder instanceof DateHeaderViewHolder) {
                ((DateHeaderViewHolder) holder).tvDateHeader.setText((String) obj);
            } else if (obj instanceof Record && holder instanceof RecordItemViewHolder) {
                bindItem((RecordItemViewHolder) holder, (Record) obj);
            }
        } else if (recordList != null) {
            // 普通列表逻辑（首页 HomeFragment）
            Record record = recordList.get(position);
            bindItem((RecordItemViewHolder) holder, record);
        }
    }

    // ====================== 绑定条目 ======================
    private void bindItem(RecordItemViewHolder holder, Record record) {
        holder.tvCategory.setText(record.getCategory());

        // 时间只显示 时分
        String date = record.getDate();
        if (date != null && date.contains(" ")) {
            holder.tvTime.setText(date.split(" ")[1].substring(0, 5));
        } else {
            holder.tvTime.setText("");
        }

        holder.tvNote.setText(record.getNote() == null ? "" : record.getNote());

        // 金额颜色
        if ("income".equals(record.getType())) {
            holder.tvAmount.setText("+¥" + record.getAmount());
            holder.tvAmount.setTextColor(0xFF4CAF50);
        } else {
            holder.tvAmount.setText("-¥" + record.getAmount());
            holder.tvAmount.setTextColor(0xFFF44336);
        }

        // 编辑
        holder.btnEdit.setOnClickListener(v -> {
            if (editListener != null) editListener.onClick(record);
        });

        // 删除（只有详细页显示）
        if (deleteListener != null) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> deleteListener.onClick(record));
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        if (mixedList != null) return mixedList.size();
        if (recordList != null) return recordList.size();
        return 0;
    }

    // ====================== ViewHolder ======================
    static class DateHeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvDateHeader;
        public DateHeaderViewHolder(View itemView) {
            super(itemView);
            tvDateHeader = itemView.findViewById(R.id.tv_date_header);
        }
    }

    static class RecordItemViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvTime, tvNote, tvAmount, btnEdit, btnDelete;
        public RecordItemViewHolder(View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvNote = itemView.findViewById(R.id.tv_note);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }


}
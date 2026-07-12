package com.example.wpqkf;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MyAdapter2_to_jaso_see extends RecyclerView.Adapter<MyAdapter2_to_jaso_see.MyViewHolder> {
    private List<String> dataList;
    private List<String> keyList;
    private OnUpdateDataListener mListener;

    public interface OnUpdateDataListener {
        void updateFirebaseData(String key, String newData);
    }

    public MyAdapter2_to_jaso_see(List<String> dataList, List<String> keyList, OnUpdateDataListener listener) {
        this.dataList = dataList;
        this.keyList = keyList;
        this.mListener = listener;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView textView;
        public EditText editText;
        public Button editButton, saveButton;

        public MyViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.textView);
            editText = view.findViewById(R.id.editText);
            editButton = view.findViewById(R.id.editButton);
            saveButton = view.findViewById(R.id.saveButton);
        }
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_layout, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        String data = dataList.get(position);
        holder.textView.setText(data);

        holder.editButton.setOnClickListener(v -> {
            holder.editText.setVisibility(View.VISIBLE);
            holder.textView.setVisibility(View.GONE);
            holder.saveButton.setVisibility(View.VISIBLE);
            holder.editText.setText(data);
        });

        holder.saveButton.setOnClickListener(v -> {
            String updatedText = holder.editText.getText().toString();
            dataList.set(position, updatedText);
            notifyItemChanged(position);
            mListener.updateFirebaseData(keyList.get(position), updatedText);

            holder.textView.setText(updatedText);
            holder.editText.setVisibility(View.GONE);
            holder.textView.setVisibility(View.VISIBLE);
            holder.saveButton.setVisibility(View.GONE);
        });
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }
}

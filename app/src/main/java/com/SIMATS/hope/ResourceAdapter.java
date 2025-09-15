//package com.SIMATS.hope;
//
//import android.content.Context;
//import android.content.Intent;
//import android.net.Uri;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.ImageView;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import java.util.List;
//
//public class ResourceAdapter extends RecyclerView.Adapter<ResourceAdapter.ResourceViewHolder> {
//
//    private final List<Resource> resources;
//    private final Context context;
//
//    public ResourceAdapter(List<Resource> resources, Context context) {
//        this.resources = resources;
//        this.context = context;
//    }
//
//    @NonNull
//    @Override
//    public ResourceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(context).inflate(R.layout.item_resource_card, parent, false);
//        return new ResourceViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull ResourceViewHolder holder, int position) {
//        Resource resource = resources.get(position);
//        holder.textTitle.setText(resource.getName());
//        holder.textSize.setText(resource.getFilePath().substring(resource.getFilePath().lastIndexOf("/") + 1));
//
//        holder.buttonDownload.setOnClickListener(v -> {
//            Intent intent = new Intent(Intent.ACTION_VIEW);
//            intent.setData(Uri.parse(resource.getFilePath()));
//            context.startActivity(intent);
//        });
//    }
//
//    @Override
//    public int getItemCount() {
//        return resources.size();
//    }
//
//    static class ResourceViewHolder extends RecyclerView.ViewHolder {
//        TextView textTitle, textSize;
//        ImageView buttonDownload;
//
//        public ResourceViewHolder(@NonNull View itemView) {
//            super(itemView);
//            textTitle = itemView.findViewById(R.id.textResourceTitle);
//            textSize = itemView.findViewById(R.id.textResourceSize);
//            buttonDownload = itemView.findViewById(R.id.buttonDownloadResource);
//        }
//    }
//}

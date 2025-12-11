package vn.iostar.bt08.Adapter;

import android.media.MediaPlayer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

import vn.iostar.bt08.Model.VideoModel;
import vn.iostar.bt08.R;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {
    private List<VideoModel> videoList;

    public VideoAdapter(List<VideoModel> videoList) {
        this.videoList = videoList;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video_container, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        holder.setData(videoList.get(position));
    }

    @Override
    public int getItemCount() { return videoList.size(); }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        VideoView videoView;
        TextView tvUploaderName, tvDesc, tvLikeCount;
        ImageView imgUploaderAvatar;
        ProgressBar progressBar;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            videoView = itemView.findViewById(R.id.videoView);
            tvUploaderName = itemView.findViewById(R.id.tvUploaderName);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvLikeCount = itemView.findViewById(R.id.tvLikeCount);
            imgUploaderAvatar = itemView.findViewById(R.id.imgUploaderAvatar);
            progressBar = itemView.findViewById(R.id.progressBar);
        }

        void setData(VideoModel video) {
            tvUploaderName.setText(video.getUploaderEmail());
            tvDesc.setText(video.getDescription());
            tvLikeCount.setText(String.valueOf(video.getLikeCount()));

            videoView.setVideoPath(video.getVideoUrl());
            videoView.setOnPreparedListener(mp -> {
                progressBar.setVisibility(View.GONE);
                mp.start();
            });
            videoView.setOnCompletionListener(MediaPlayer::start);

            // Load Avatar người đăng bằng Glide
            Glide.with(itemView.getContext())
                    .load(video.getUploaderAvatar())
                    .placeholder(R.drawable.ic_launcher_foreground) // Hình mặc định nếu lỗi
                    .into(imgUploaderAvatar);
        }
    }
}
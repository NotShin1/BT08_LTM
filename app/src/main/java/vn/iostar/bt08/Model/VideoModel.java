package vn.iostar.bt08.Model;

public class VideoModel {
    private String videoUrl;
    private String description;
    private String uploaderEmail;   // Email người đăng
    private String uploaderAvatar;  // Avatar người đăng
    private int likeCount;          // Số lượt thích

    public VideoModel() {} // Bắt buộc có

    public VideoModel(String videoUrl, String description, String uploaderEmail, String uploaderAvatar) {
        this.videoUrl = videoUrl;
        this.description = description;
        this.uploaderEmail = uploaderEmail;
        this.uploaderAvatar = uploaderAvatar;
        this.likeCount = 0; // Mặc định 0 like
    }

    // Getter & Setter
    public String getVideoUrl() { return videoUrl; }
    public String getDescription() { return description; }
    public String getUploaderEmail() { return uploaderEmail; }
    public String getUploaderAvatar() { return uploaderAvatar; }
    public int getLikeCount() { return likeCount; }
}
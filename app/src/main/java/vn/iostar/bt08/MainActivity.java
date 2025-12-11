package vn.iostar.bt08;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import vn.iostar.bt08.Adapter.VideoAdapter;

import vn.iostar.bt08.Model.VideoModel;

public class MainActivity extends AppCompatActivity {
    private List<VideoModel> videoList;
    private VideoAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();

        // 1. Setup ViewPager Video
        ViewPager2 viewPager = findViewById(R.id.viewPagerVideo);
        videoList = new ArrayList<>();
        adapter = new VideoAdapter(videoList);
        viewPager.setAdapter(adapter);
        loadVideos(); // Hàm tải video bên dưới

        // 2. Xử lý nút Profile (Góc phải trên) -> Mở WebView Profile
        findViewById(R.id.imgMyProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });

        // 3. Xử lý Upload Video
        findViewById(R.id.btnUpload).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("video/*");
            startActivityForResult(intent, 100);
        });
    }

    // Load danh sách video từ Firestore
    private void loadVideos() {
        db.collection("Videos").get().addOnSuccessListener(snapshots -> {
            for (QueryDocumentSnapshot doc : snapshots) {
                videoList.add(doc.toObject(VideoModel.class));
            }
            adapter.notifyDataSetChanged();
        });
    }

    // Xử lý kết quả chọn video để upload
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            uploadToCloudinary(data.getData());
        }
    }

    private void uploadToCloudinary(Uri uri) {
        Toast.makeText(this, "Đang upload...", Toast.LENGTH_SHORT).show();
        MediaManager.get().upload(uri).unsigned("android_upload").option("resource_type", "video")
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {}
                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {}
                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        String url = (String) resultData.get("secure_url");
                        saveVideoToFirestore(url);
                    }
                    @Override
                    public void onError(String requestId, ErrorInfo error) {}
                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {}
                }).dispatch();
    }

    private void saveVideoToFirestore(String url) {
        // 1. Lấy user hiện tại từ Auth (Cái này luôn có, không sợ null)
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập!", Toast.LENGTH_SHORT).show();
            return;
        }

        String myEmail = currentUser.getEmail(); // Lấy email chuẩn từ Auth
        String uid = currentUser.getUid();

        // 2. Lấy Avatar từ Firestore (Nếu không có thì dùng ảnh mặc định)
        db.collection("Users").document(uid).get().addOnCompleteListener(task -> {
            String myAvatar = "https://ui-avatars.com/api/?name=" + myEmail; // Ảnh mặc định tạo theo tên

            if (task.isSuccessful() && task.getResult() != null) {
                // Nếu trong DB có lưu avatar thì lấy, không thì thôi giữ nguyên ảnh mặc định
                String dbAvatar = task.getResult().getString("avatar");
                if (dbAvatar != null && !dbAvatar.isEmpty()) {
                    myAvatar = dbAvatar;
                }
            }

            // 3. Tạo Model Video với đầy đủ thông tin
            // Đảm bảo các trường này TRÙNG KHỚP với VideoModel
            VideoModel video = new VideoModel(url, "Video của " + myEmail, myEmail, myAvatar);

            // 4. Lưu vào Firestore
            db.collection("Videos").add(video)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(MainActivity.this, "Upload thành công!", Toast.LENGTH_SHORT).show();

                        // Thêm video mới vào list và reload ngay lập tức để hiện lên màn hình
                        videoList.add(video);
                        adapter.notifyDataSetChanged();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(MainActivity.this, "Lỗi lưu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }
}
package vn.iostar.bt08;

import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // 1. Thống kê số lượng video (Yêu cầu thầy)
        TextView tvCount = findViewById(R.id.tvVideoCount); // Nhớ tạo TextView này trong XML
        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        FirebaseFirestore.getInstance().collection("Videos")
                .whereEqualTo("uploaderEmail", email) // <--- Chỗ này phải CHÍNH XÁC tên biến trong Model
                .get()
                .addOnSuccessListener(snaps -> {
                    tvCount.setText("Số lượng video: " + snaps.size());
                });

        // 2. WebView load trang web (Yêu cầu thầy)
        WebView webView = findViewById(R.id.webViewProfile); // Nhớ tạo WebView trong XML
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("https://github.com/"); // Link mẫu


        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            // Quay về màn hình đăng nhập
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Xóa lịch sử activity cũ
            startActivity(intent);
        });
    }
}
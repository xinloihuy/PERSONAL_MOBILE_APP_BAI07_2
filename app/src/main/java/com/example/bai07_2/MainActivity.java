package com.example.bai07_2;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    // --- THÔNG TIN SERVER ---
    // !!! QUAN TRỌNG: Thay đổi địa chỉ IP này thành địa chỉ của máy tính chạy Server.
    // Địa chỉ 10.0.2.2 là địa chỉ đặc biệt để máy ảo Android kết nối đến localhost của máy tính.
    // Nếu bạn chạy trên điện thoại thật, hãy dùng địa chỉ IP trong mạng LAN (ví dụ: 192.168.1.x).
    private static final String SERVER_IP = "10.10.10.10";
    private static final int SERVER_PORT = 12345;

    private Button btnOn, btnOff;
    private TextView tvStatus;

    // ExecutorService để chạy tác vụ mạng trên luồng nền
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    // Handler để cập nhật UI từ luồng nền
    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Ánh xạ các view từ layout
        btnOn = findViewById(R.id.btnOn);
        btnOff = findViewById(R.id.btnOff);
        tvStatus = findViewById(R.id.tvStatus);

        // Thiết lập listener cho nút Bật
        btnOn.setOnClickListener(v -> sendCommand("ON"));

        // Thiết lập listener cho nút Tắt
        btnOff.setOnClickListener(v -> sendCommand("OFF"));

        // Xử lý padding cho System Bars (mã gốc)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * Gửi lệnh đến server trên một luồng nền.
     * @param command Lệnh cần gửi ("ON" hoặc "OFF").
     */
    private void sendCommand(final String command) {
        // Vô hiệu hóa các nút để tránh người dùng nhấn liên tục
        setButtonsEnabled(false);

        executorService.execute(() -> {
            String serverResponse = "";
            try (
                    // 1. Tạo kết nối Socket đến Server
                    Socket socket = new Socket(SERVER_IP, SERVER_PORT);

                    // 2. Tạo luồng để gửi dữ liệu đi (PrintWriter)
                    PrintWriter output = new PrintWriter(socket.getOutputStream(), true);

                    // 3. Tạo luồng để nhận dữ liệu về (BufferedReader)
                    BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()))
            ) {
                // Gửi lệnh đi
                output.println(command);

                // Đọc phản hồi từ server
                serverResponse = input.readLine();

            } catch (IOException e) {
                // Xử lý lỗi (ví dụ: không kết nối được server, timeout,...)
                e.printStackTrace();
                serverResponse = "Lỗi: " + e.getMessage();
            }

            // Sau khi có kết quả, cập nhật giao diện trên luồng UI
            String finalServerResponse = serverResponse;
            uiHandler.post(() -> {
                tvStatus.setText(finalServerResponse);
                setButtonsEnabled(true); // Kích hoạt lại các nút
                Toast.makeText(MainActivity.this, "Phản hồi: " + finalServerResponse, Toast.LENGTH_SHORT).show();
            });
        });
    }

    /**
     * Helper method để bật/tắt các nút bấm trên UI.
     * @param enabled true để bật, false để tắt.
     */
    private void setButtonsEnabled(boolean enabled) {
        btnOn.setEnabled(enabled);
        btnOff.setEnabled(enabled);
    }
}

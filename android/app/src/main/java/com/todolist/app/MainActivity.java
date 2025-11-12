package com.todolist.app;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.Plugin;
import java.util.ArrayList;

public class MainActivity extends BridgeActivity {
    private static final String TAG = "TodoListApp";
    
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // 记录设备信息用于调试
        Log.d(TAG, "Device Info: " + CompatibilityManager.getDeviceInfo());
        
        // 设置全屏显示，兼容不同Android版本
        CompatibilityManager.setFullScreen(this);
        
        // 检查是否为刘海屏设备
        if (CompatibilityManager.isNotchDevice(this)) {
            Log.d(TAG, "Notch device detected");
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // 恢复全屏状态
        CompatibilityManager.setFullScreen(this);
    }
    
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            // 窗口获得焦点时保持全屏
            CompatibilityManager.setFullScreen(this);
        }
    }
    
    @Override
    protected void init(Bundle savedInstanceState) {
        super.init(savedInstanceState);
        
        // 设置自定义WebViewClient
        setupCustomWebView();
        
        // 注册必要的插件
        registerPlugins();
    }
    
    private void setupCustomWebView() {
        try {
            // 获取WebView实例
            WebView webView = bridge.getWebView();
            if (webView != null) {
                // 应用优化的WebView设置
                CompatibilityManager.optimizeWebViewSettings(webView.getSettings());
                
                // 设置自定义WebViewClient
                webView.setWebViewClient(new CustomWebViewClient(this));
                
                // 添加JavaScript接口
                webView.addJavascriptInterface(
                    new CustomWebViewClient(this).new WebAppInterface(), 
                    "AndroidBridge"
                );
                
                // 启用硬件加速
                webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
                
                Log.d(TAG, "WebView configured successfully");
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to configure WebView", e);
        }
    }
    
    private void registerPlugins() {
        // 注册Capacitor插件
        ArrayList<Class<? extends Plugin>> additionalPlugins = new ArrayList<>();
        // 可以在这里添加自定义插件
        // additionalPlugins.add(YourCustomPlugin.class);
        
        // 注册插件列表
        bridge.addPlugins(additionalPlugins);
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // 处理权限请求结果
    }
}
package com.todolist.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

/**
 * 自定义WebViewClient，处理网页加载和导航
 */
public class CustomWebViewClient extends WebViewClient {
    private static final String TAG = "TodoListWebClient";
    private final Activity activity;
    
    public CustomWebViewClient(Activity activity) {
        this.activity = activity;
    }
    
    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        String url = request.getUrl().toString();
        Log.d(TAG, "URL loading: " + url);
        
        // 处理外部链接，使用系统浏览器打开
        if (url.startsWith("http://") || url.startsWith("https://")) {
            // 检查是否是我们自己的应用URL
            if (url.contains("localhost") || url.contains("127.0.0.1") || url.contains("file://")) {
                // 内部URL，继续在WebView中加载
                return false;
            } else {
                // 外部URL，使用系统浏览器打开
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    activity.startActivity(intent);
                    return true;
                } catch (Exception e) {
                    Log.e(TAG, "Failed to open external URL", e);
                    Toast.makeText(activity, "无法打开链接", Toast.LENGTH_SHORT).show();
                    return true;
                }
            }
        }
        
        // 其他协议处理（如tel:, mailto:等）
        if (url.startsWith("tel:") || url.startsWith("mailto:") || 
            url.startsWith("sms:") || url.startsWith("geo:")) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                activity.startActivity(intent);
                return true;
            } catch (Exception e) {
                Log.e(TAG, "Failed to handle special protocol", e);
                return true;
            }
        }
        
        return false;
    }
    
    @Override
    public void onPageFinished(WebView view, String url) {
        super.onPageFinished(view, url);
        Log.d(TAG, "Page finished loading: " + url);
        
        // 页面加载完成后的处理
        // 可以在这里注入JavaScript或执行其他操作
    }
    
    @Override
    public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
        super.onReceivedError(view, request, error);
        
        int errorCode = 0;
        String description = "未知错误";
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            errorCode = error.getErrorCode();
            description = error.getDescription().toString();
        }
        
        Log.e(TAG, "WebView error: " + errorCode + ", " + description);
        
        // 显示错误信息
        String errorHtml = "<html><body style='background-color:#f5f5f5; font-family:sans-serif; text-align:center; padding:20px;'>" +
                          "<h2>加载失败</h2>" +
                          "<p>错误代码: " + errorCode + "</p>" +
                          "<p>" + description + "</p>" +
                          "<button onclick='window.location.reload()'>重试</button>" +
                          "</body></html>";
        
        view.loadData(errorHtml, "text/html", "UTF-8");
    }
    
    @Override
    public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
        super.onReceivedHttpError(view, request, errorResponse);
        
        int statusCode = errorResponse.getStatusCode();
        Log.e(TAG, "HTTP error: " + statusCode + " for URL: " + request.getUrl());
        
        // 处理常见的HTTP错误
        if (statusCode == 404) {
            String errorHtml = "<html><body style='background-color:#f5f5f5; font-family:sans-serif; text-align:center; padding:20px;'>" +
                              "<h2>页面未找到</h2>" +
                              "<p>您请求的页面不存在</p>" +
                              "<button onclick='window.location.href="/"'>返回首页</button>" +
                              "</body></html>";
            view.loadData(errorHtml, "text/html", "UTF-8");
        }
    }
    
    /**
     * JavaScript接口，允许网页调用原生功能
     */
    public class WebAppInterface {
        @JavascriptInterface
        public void showToast(String message) {
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
        }
        
        @JavascriptInterface
        public void log(String message) {
            Log.d("JS-LOG", message);
        }
    }
}
package com.todolist.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

/**
 * 兼容性管理类，处理不同Android版本之间的API差异
 */
public class CompatibilityManager {

    /**
     * 全屏显示应用，隐藏状态栏和导航栏
     * 适配不同Android版本的API变化
     */
    @SuppressLint("ObsoleteSdkInt")
    public static void setFullScreen(Activity activity) {
        if (activity == null) return;
        
        // Android 11及以上版本使用WindowInsetsController
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = activity.getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } 
        // Android 10及以下版本使用传统方法
        else {
            activity.getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
            );
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            View decorView = activity.getWindow().getDecorView();
            int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN;
            decorView.setSystemUiVisibility(uiOptions);
        }
    }

    /**
     * 检查并请求必要的权限
     * 适配Android 6.0及以上的运行时权限
     */
    @SuppressLint("ObsoleteSdkInt")
    public static boolean checkPermission(Context context, String permission) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
        }
        // Android 6.0以下版本，权限在安装时授予
        return true;
    }

    /**
     * 获取设备名称，用于调试和日志记录
     */
    public static String getDeviceInfo() {
        return String.format("%s %s (API %d)",
            Build.MANUFACTURER,
            Build.MODEL,
            Build.VERSION.SDK_INT
        );
    }

    /**
     * 判断是否为刘海屏设备
     */
    @SuppressLint("ObsoleteSdkInt")
    public static boolean isNotchDevice(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // Android 9.0及以上版本有官方API检测
            try {
                return context.getPackageManager().hasSystemFeature("android.hardware.display.cutout");
            } catch (Exception e) {
                return false;
            }
        }
        // 对于较早版本，我们假设不是刘海屏
        return false;
    }

    /**
     * 为WebView设置优化的参数
     * 提升性能和兼容性
     */
    public static android.webkit.WebSettings optimizeWebViewSettings(android.webkit.WebSettings settings) {
        if (settings == null) return null;
        
        // 启用JavaScript
        settings.setJavaScriptEnabled(true);
        
        // 启用DOM存储API以支持localStorage
        settings.setDomStorageEnabled(true);
        
        // 启用数据库存储
        settings.setDatabaseEnabled(true);
        
        // 启用地理定位
        settings.setGeolocationEnabled(true);
        
        // 提升渲染性能
        settings.setRenderPriority(android.webkit.WebSettings.RenderPriority.HIGH);
        
        // 启用缓存
        settings.setAppCacheEnabled(true);
        
        // 适配不同屏幕密度
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        
        // 启用硬件加速相关设置
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings.setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
        
        return settings;
    }
}
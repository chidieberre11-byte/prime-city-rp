package ro.alynsampmobile.launcher;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.StrictMode;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.applovin.sdk.AppLovinSdk;
import com.google.android.material.textview.MaterialTextView;
import com.joom.paranoid.Obfuscate;

import java.util.List;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import pub.devrel.easypermissions.EasyPermissions;
import ro.alynsampmobile.launcher.utils.Logcat;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class SplashActivity extends AppCompatActivity implements GLSurfaceView.Renderer, EasyPermissions.PermissionCallbacks {
    private static final int PERMISSION_REQUEST_CODE = 1337;
    private static String[] permissions = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.RECORD_AUDIO
    };

    public IncomingHandler mInHandler;
    public Messenger mMessenger;
    public Messenger mService;
    GLSurfaceView glSurfaceView;

    Logcat logcat;
    private boolean startedMain = false;

    private final ServiceConnection mConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(@NonNull ComponentName componentName, @NonNull IBinder service) {
            mService = new Messenger(service);
            checkUpdate();
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            mService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        getExternalFilesDir(null);
        getObbDir();
        getExternalMediaDirs();

        logcat = new Logcat(this);
        logcat.start();

        try {
            if (!Utils.isTester(this)) {
                AppLovinSdk.getInstance(this).setMediationProvider("max");
                AppLovinSdk.initializeSdk(this, configuration -> Log.i("AppLovinSdk", "initialized!"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        ((MaterialTextView) findViewById(R.id.ahahaha)).setText(Utils.copyright);

        mInHandler = new IncomingHandler();
        mMessenger = new Messenger(mInHandler);

        glSurfaceView = findViewById(R.id.surface);
        glSurfaceView.setRenderer(this);

        Toast.makeText(this, "PRIME CITY RP", Toast.LENGTH_SHORT).show();

        if (EasyPermissions.hasPermissions(this, permissions)) {
            startApp();
        } else {
            EasyPermissions.requestPermissions(this, "Allow app permisions", PERMISSION_REQUEST_CODE, permissions);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mService != null) {
            try {
                unbindService(mConnection);
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
    }

    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> list) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            startApp();
        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, @NonNull List<String> list) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            startApp();
        }
    }

    private void startApp() {
        if (!Utils.isOnline(this)) {
            new AlertDialog.Builder(this)
                    .setTitle("No internet connection!")
                    .setMessage("Please connect to the internet and try again.")
                    .setPositiveButton("Retry", (dialog, which) -> {
                        dialog.dismiss();
                        startApp();
                    }).setNegativeButton("Enter Menu", (dialog, which) -> {
                        startMain();
                    }).setCancelable(false).show();
            return;
        }

        getSharedPreferences("samp_settings", Context.MODE_PRIVATE).edit().putString("files_type", "standard").apply();
        new Handler().postDelayed(() -> {
            try {
                bindService(new Intent(this, UpdateService.class), mConnection, Context.BIND_AUTO_CREATE);
            } catch (Exception e) {
                startMain();
            }
        }, 1000);

        // Safety: if update check is slow, enter menu anyway after 5 seconds
        new Handler().postDelayed(this::startMain, 5000);
    }

    private void startMain() {
        if (startedMain || isFinishing()) {
            return;
        }
        startedMain = true;
        try {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            intent.putExtra("extra_check", "alynsampmobile1337");
            startActivity(intent);
            finish();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onSurfaceCreated(GL10 gl10, EGLConfig eglConfig) {
        String renderer = gl10.glGetString(gl10.GL_RENDERER);
        Log.i("SplashActivity", "Renderer: " + renderer);

        String extensions = gl10.glGetString(gl10.GL_EXTENSIONS);
        Log.i("SplashActivity", "Extensions: " + extensions);

        Utils.GPUType type;

        if (extensions.contains("GL_IMG_texture_compression_pvrtc")) {
            type = Utils.GPUType.PVR;
        } else if (extensions.contains("GL_EXT_texture_compression_dxt1") || extensions.contains("GL_EXT_texture_compression_s3tc") || extensions.contains("GL_AMD_compressed_ATC_texture")) {
            type = Utils.GPUType.DXT;
        } else {
            type = Utils.GPUType.ETC;
        }

        Utils.GPU_TYPE = type;
        Log.i("SplashActivity", "GPU_TYPE: " + Utils.GPU_TYPE.name());

        int error = gl10.glGetError();
        if (error != gl10.GL_NO_ERROR) {
            Log.e("SplashActivity", "OpenGL error: " + error);
        }

        runOnUiThread(() -> glSurfaceView.setVisibility(View.GONE));
    }

    @Override
    public void onSurfaceChanged(GL10 gl10, int i, int i1) {

    }

    @Override
    public void onDrawFrame(GL10 gl10) {

    }

    public void checkUpdate() {
        Message obtain = Message.obtain(null, 0);
        obtain.replyTo = mMessenger;

        try {
            mService.send(obtain);
        } catch (RemoteException e) {
            e.printStackTrace();
            startMain();
        }
    }

    private class IncomingHandler extends Handler {
        @Override
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 4) {
                UpdateActivity.UpdateStatus updateStatus = UpdateActivity.UpdateStatus.valueOf(message.getData().getString("status", ""));
                if (updateStatus == UpdateActivity.UpdateStatus.Undefined) {
                    Message obtain = Message.obtain(null, 5);
                    obtain.replyTo = mMessenger;
                    try {
                        mService.send(obtain);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        startMain();
                    }
                } else if (updateStatus == UpdateActivity.UpdateStatus.CheckUpdate) {
                    Message obtain2 = Message.obtain(null, 4);
                    obtain2.replyTo = mMessenger;
                    try {
                        mService.send(obtain2);
                    } catch (RemoteException e2) {
                        e2.printStackTrace();
                        startMain();
                    }
                }
            } else if (i == 5) {
                // Skip download popup, enter main menu directly
                startMain();
            }
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        quitApp();
    }

    private long quit_time = 0;

    public void quitApp() {
        if ((System.currentTimeMillis() - quit_time) > 2000) {
            Toast.makeText(this, "Press again to quit.", Toast.LENGTH_LONG).show();
            quit_time = System.currentTimeMillis();
        } else {
            finish();
        }
    }
}

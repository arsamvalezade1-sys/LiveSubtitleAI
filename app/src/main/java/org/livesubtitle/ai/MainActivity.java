package org.livesubtitle.ai;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.projection.MediaProjectionManager;
import android.widget.*;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b) {
 super.onCreate(b);
 LinearLayout layout=new LinearLayout(this); layout.setOrientation(1); layout.setPadding(32,48,32,32);
 TextView title=new TextView(this); title.setText("LiveSubtitleAI — آزمایش دریافت صدا"); title.setTextSize(24); layout.addView(title);
 TextView info=new TextView(this); info.setText("این نسخه فقط دریافت صدای داخلی را آزمایش می‌کند. هنوز ترجمه فعال نیست. صدا ذخیره یا ارسال نمی‌شود."); layout.addView(info);
 Button start=new Button(this); start.setText("شروع آزمایش"); layout.addView(start);
 start.setOnClickListener(v->{if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},10); else consent();});
 Button stop=new Button(this); stop.setText("توقف"); layout.addView(stop); stop.setOnClickListener(v->stopService(new Intent(this,CaptureService.class)));
 setContentView(layout);
 }
 private void consent(){startActivityForResult(getSystemService(MediaProjectionManager.class).createScreenCaptureIntent(),11);}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==10&&g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)consent();}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==11&&c==RESULT_OK&&d!=null){stopService(new Intent(this,CaptureService.class));startForegroundService(new Intent(this,CaptureService.class).putExtra("result",c).putExtra("data",d));}}
}
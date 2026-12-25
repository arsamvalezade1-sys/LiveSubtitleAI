package org.livesubtitle.ai;
import android.app.*;
import android.content.*;
import android.media.*;
import android.media.projection.*;
import android.os.*;
public class CaptureService extends Service {
 private volatile boolean running; private MediaProjection projection; private AudioRecord record; private Thread worker;
 private NotificationManager nm;
 private Notification notice(String text){return new Notification.Builder(this,"capture").setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentTitle("LiveSubtitleAI").setContentText(text).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"Stop",PendingIntent.getService(this,1,new Intent(this,CaptureService.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE)).build()).build();}
 @Override public int onStartCommand(Intent i,int flags,int id){
 if(i==null||"STOP".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
 if(running)return START_NOT_STICKY;
 nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("capture","Audio capture",NotificationManager.IMPORTANCE_LOW));startForeground(1,notice("Starting"));
 try{
 Intent data=i.getParcelableExtra("data");projection=getSystemService(MediaProjectionManager.class).getMediaProjection(i.getIntExtra("result",0),data);
 projection.registerCallback(new MediaProjection.Callback(){@Override public void onStop(){stopSelf();}},new Handler(Looper.getMainLooper()));
 AudioPlaybackCaptureConfiguration config=new AudioPlaybackCaptureConfiguration.Builder(projection).addMatchingUsage(AudioAttributes.USAGE_MEDIA).addMatchingUsage(AudioAttributes.USAGE_GAME).build();
 int size=AudioRecord.getMinBufferSize(48000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);if(size<=0)throw new IllegalStateException("Unsupported format");
 record=new AudioRecord.Builder().setAudioPlaybackCaptureConfig(config).setAudioFormat(new AudioFormat.Builder().setSampleRate(48000).setChannelMask(AudioFormat.CHANNEL_IN_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build()).setBufferSizeInBytes(Math.max(size*2,9600)).build();
 record.startRecording();running=true;worker=new Thread(()->{short[] buf=new short[4800];long last=0;while(running){int n=record.read(buf,0,buf.length);if(n<0){stopSelf();break;}if(n==0)continue;double sum=0;for(int j=0;j<n;j++)sum+=(double)buf[j]*buf[j];long now=SystemClock.elapsedRealtime();if(now-last>1000&&running){last=now;nm.notify(1,notice("Audio RMS: "+Math.round(Math.sqrt(sum/n))));}}},"capture");worker.start();
 }catch(Exception e){android.util.Log.e("LiveSubtitleAI","Capture failed",e);stopSelf();}
 return START_NOT_STICKY;}
 @Override public void onDestroy(){running=false;if(record!=null){try{record.stop();}catch(Exception ignored){} }if(worker!=null){try{worker.join(1000);}catch(InterruptedException e){Thread.currentThread().interrupt();}}if(record!=null)record.release();if(projection!=null)projection.stop();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
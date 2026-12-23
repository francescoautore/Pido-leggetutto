package it.frenk.leggivoce;
import android.app.*;
import android.content.*;
import android.os.*;
import android.media.*;
import android.media.session.*;
public class Audio extends Service {
 static Audio live;MediaSession session; PowerManager.WakeLock lock;
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();live=this;
 lock=getSystemService(PowerManager.class).newWakeLock(1,"Pido Leggetutto:audio");lock.setReferenceCounted(false);
 getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("audio","Lettura",2));
 session=new MediaSession(this,"Pido Leggetutto");
 session.setCallback(new MediaSession.Callback(){
 public void onPlay(){action("play");} public void onPause(){action("pause");}
 public void onStop(){action("stop");} public void onCustomAction(String a,Bundle b){action(a);}
 });session.setActive(true);}
 void action(String a){Reader r=Reader.me;if(r==null||!r.running)return;
 if(a.equals("stop"))r.stop("");else if(a.equals("speed"))r.speed();else if(r.paused==a.equals("play"))r.pause();}
 Notification.Action button(String label,String name,int icon){
 return new Notification.Action.Builder(icon,label,PendingIntent.getService(this,0,new Intent(this,Audio.class).setAction(name),PendingIntent.FLAG_IMMUTABLE)).build();}
 void update(){Reader r=Reader.me;if(r==null||!r.running)return;
 if(r.paused){if(lock.isHeld())lock.release();}else lock.acquire(3600000);
 String title="Pido Leggetutto";
 String speed=r.names[r.index];
 session.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,title+"   "+speed).putString(MediaMetadata.METADATA_KEY_ARTIST,"Lettura vocale").build());
 session.setPlaybackState(new PlaybackState.Builder().setState(r.paused?2:3,-1,r.paused?0:r.rates[r.index]).setActions(PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_STOP)
 .addCustomAction("stop","Stop",R.drawable.stop).addCustomAction("speed",speed,R.drawable.speed).build());
 startForeground(11,new Notification.Builder(this,"audio").setContentIntent(PendingIntent.getActivity(this,1,new Intent(this,Home.class),PendingIntent.FLAG_IMMUTABLE)).setSmallIcon(R.drawable.play).setContentTitle(title).setContentText(speed).setOnlyAlertOnce(true).setOngoing(true).setVisibility(1)
 .addAction(r.paused?button("Play","play",R.drawable.play):button("Pausa","pause",android.R.drawable.ic_media_pause))
 .addAction(button("Stop","stop",R.drawable.stop)).addAction(button(speed,"speed",R.drawable.speed))
 .setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1,2)).build(),android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);}
 private Snapshot shot;
 public int onStartCommand(Intent i,int flags,int start){
 if(i!=null&&"page".equals(i.getAction())){if(shot!=null)shot.close();shot=new Snapshot(this);shot.start(i);return START_NOT_STICKY;}
 Reader r=Reader.me;if(r==null||!r.running){stopSelf();return START_NOT_STICKY;}
 update();if(i!=null&&i.getAction()!=null)action(i.getAction());return START_NOT_STICKY;}
 public void onDestroy(){if(shot!=null)shot.close();live=null;if(Reader.me!=null&&Reader.me.running)Reader.me.stop("");if(lock.isHeld())lock.release();session.release();super.onDestroy();}
}

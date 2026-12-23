package it.frenk.leggivoce;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.hardware.display.*;
import android.media.*;
import android.media.projection.*;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.widget.Toast;
class Snapshot {
 final Audio a;Handler h=new Handler(Looper.getMainLooper());
 MediaProjection mp;ImageReader images;VirtualDisplay display;boolean closed,done;
 Snapshot(Audio service){a=service;}
 void start(Intent intent){
 try{
 a.startForeground(11,new Notification.Builder(a,"audio").setContentTitle("Pido · Una schermata").setSmallIcon(R.drawable.play).build(),android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
 Intent grant=intent.getParcelableExtra("grant");
 mp=a.getSystemService(MediaProjectionManager.class).getMediaProjection(Activity.RESULT_OK,grant);
 mp.registerCallback(new MediaProjection.Callback(){public void onStop(){if(!done&&!closed)fail();}},h);
 h.postDelayed(()->{if(closed)return;try{
 DisplayMetrics m=new DisplayMetrics();a.getSystemService(WindowManager.class).getDefaultDisplay().getRealMetrics(m);
 int w=m.widthPixels,t=m.heightPixels;
 images=ImageReader.newInstance(w,t,PixelFormat.RGBA_8888,2);
 images.setOnImageAvailableListener(src->{if(done||closed)return;
 try(Image image=src.acquireLatestImage()){if(image==null)return;
 Image.Plane p=image.getPlanes()[0];Bitmap full=Bitmap.createBitmap(p.getRowStride()/p.getPixelStride(),t,Bitmap.Config.ARGB_8888);
 full.copyPixelsFromBuffer(p.getBuffer());Bitmap page=Bitmap.createBitmap(full,0,t/24,w,t-t/12);full.recycle();
 done=true;h.post(()->process(page));}catch(Exception e){fail();}},h);
 display=mp.createVirtualDisplay("Pido",w,t,m.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,images.getSurface(),null,h);
 }catch(Exception e){fail();}},1200);
 h.postDelayed(()->{if(!done&&!closed)fail();},6500);
 }catch(Exception e){fail();}}
 void release(){if(display!=null)display.release();if(images!=null)images.close();if(mp!=null)mp.stop();display=null;images=null;mp=null;}
 void process(Bitmap page){if(closed)return;release();
 new Thread(()->{try{String s=Books.recognize(a,page);h.post(()->{if(closed)return;
 if(s.length()<3||!Reader.me.ready){fail();return;}closed=true;
 if(Home.active!=null)Home.active.input.setText(s);Reader.me.start(s);});}catch(Exception|LinkageError e){h.post(this::fail);}}).start();}
 void fail(){if(closed)return;close();Toast.makeText(a,"Lettura non riuscita. Controlla la voce italiana o condividi il testo.",1).show();a.stopSelf();}
 void close(){closed=true;h.removeCallbacksAndMessages(null);release();}
}

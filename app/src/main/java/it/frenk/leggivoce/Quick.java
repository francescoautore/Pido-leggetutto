package it.frenk.leggivoce;
import android.service.quicksettings.*;
import android.content.*;
import android.app.*;
public class Quick extends TileService {
 public void onStartListening(){Tile t=getQsTile();if(t!=null){t.setState(Reader.me!=null&&Reader.me.bar!=null?2:1);t.updateTile();}}
 public void onClick(){
 if(isLocked())return;
 if(Reader.me!=null){Reader.me.toggle();onStartListening();}
 else {Intent i=new Intent(this,Home.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
 if(android.os.Build.VERSION.SDK_INT>=34)startActivityAndCollapse(PendingIntent.getActivity(this,0,i,PendingIntent.FLAG_IMMUTABLE));else startActivityAndCollapse(i);}
 }
}

package it.frenk.leggivoce;
import android.app.*;
import android.content.*;
import android.os.*;
import android.media.projection.*;
public class Page extends Activity {
 public void onCreate(Bundle b){super.onCreate(b);if(b!=null)return;
 new AlertDialog.Builder(this).setTitle("Pido Leggetutto").setMessage("Acquisisci una sola schermata del libro aperto. Il testo verrà letto ad alta voce. Non inquadrare dati privati. Attendi senza cambiare app.").setPositiveButton("Leggi pagina",(d,w)->{
 if(Reader.me==null)new Reader(this);else if(Reader.me.running)Reader.me.stop("");
 startActivityForResult(getSystemService(MediaProjectionManager.class).createScreenCaptureIntent(),1);
 }).setNeutralButton("Apri Pido",(d,w)->{startActivity(new Intent(this,Home.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));finish();}).setNegativeButton("Annulla",(d,w)->finish()).setOnCancelListener(d->finish()).show();}
 protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);
 if(result==RESULT_OK&&data!=null)startForegroundService(new Intent(this,Audio.class).setAction("page").putExtra("grant",data));
 finish();}
}

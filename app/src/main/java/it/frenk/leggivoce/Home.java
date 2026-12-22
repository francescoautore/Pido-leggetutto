package it.frenk.leggivoce;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import java.io.InputStream;
public class Home extends Activity{
 static Home current;
 LinearLayout box;TextView status,body;ScrollView scroll;
 PDDocument doc; int page,total; boolean loading;
 TextView label(String s,int size){
 TextView v=new TextView(this);v.setTextColor(0xff143e43);v.setTextSize(size);v.setText(s);v.setPadding(8,18,8,18);box.addView(v);return v;}
 void button(String s,View.OnClickListener l){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextColor(-1);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff006e68));b.setOnClickListener(l);box.addView(b);}
 public void onCreate(Bundle b){super.onCreate(b);current=this;scroll=new ScrollView(this);scroll.setFitsSystemWindows(true);box=new LinearLayout(this);box.setOrientation(1);box.setPadding(42,80,42,130);scroll.addView(box);scroll.setBackgroundColor(0xffedf6f3);setContentView(scroll);menu();if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7);}
 void menu(){box.removeAllViews();label("Pido Leggetutto",15);label("Ascolta il testo",31);
 status=label("",17);refresh();
 button("1   Attiva in Accessibilità",v->startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 button("2   Aggiungi ai comandi rapidi",v->{if(Build.VERSION.SDK_INT>=33)getSystemService(StatusBarManager.class).requestAddTileService(new ComponentName(this,Quick.class),"Pido Leggetutto",android.graphics.drawable.Icon.createWithResource(this,R.drawable.play),getMainExecutor(),r->refresh());else status.setText("Modifica la tendina e trascina Pido Leggetutto tra i comandi.");});
 label("Apri un articolo, tocca Pido Leggetutto nella tendina e premi ▶. Tocca la velocità per cambiarla. Usa ■ per fermarti e × per chiudere.",17);
 label("Ascolto a schermo spento",21);
 label("PDF • Apri il file qui e premi ▶. Per le altre app tocca ☾ al posto di Play. Lascia scorrere il testo fino al messaggio di conferma. Tocca di nuovo ☾ per ascoltare subito la parte raccolta. Limite di 200 schermate o circa 500.000 caratteri. Usa Ⅱ per riprendere dalla frase in corso dopo una pausa.",16);
 button("Mostra o nascondi il lettore",v->{if(Reader.me!=null)Reader.me.toggle();else refresh();});
 button("Apri PDF dal telefono",v->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/pdf").addCategory(Intent.CATEGORY_OPENABLE),8));
 button("Impostazioni voce",v->{try{startActivity(new Intent("com.android.settings.TTS_SETTINGS"));}catch(Exception e){status.setText("Cerca Sintesi vocale nelle impostazioni.");}});
 label("Privacy",20);label("Accessibilità consente di vedere il contenuto delle app e scorrerlo. Pido Leggetutto lo esamina durante la lettura. Usa un motore vocale affidabile con voce italiana offline. Evita schermate riservate.",16);}
 void refresh(){if(status!=null)status.setText(Reader.me==null?"Da attivare in App installate → Pido Leggetutto":Reader.me.voice);}
 public void onResume(){super.onResume();refresh();}
 protected void onActivityResult(int r,int c,Intent i){super.onActivityResult(r,c,i);if(c!=RESULT_OK||i==null||loading)return;
 if(Reader.me!=null)Reader.me.stop("");loading=true;status.setText("Apertura PDF…");
 new Thread(()->{try(InputStream in=getContentResolver().openInputStream(i.getData())){
 PDFBoxResourceLoader.init(getApplicationContext());PDDocument d=PDDocument.load(in,com.tom_roush.pdfbox.io.MemoryUsageSetting.setupMixed(16000000).setTempDir(getCacheDir()));
 runOnUiThread(()->{loading=false;doc=d;if(isDestroyed()){close();return;}total=d.getNumberOfPages();box.removeAllViews();button("‹  Chiudi PDF",v->close());status=null;button("Pagina precedente",v->jump(page-1));button("Pagina successiva",v->jump(page+1));body=label("",19);if(Reader.me!=null&&Reader.me.bar==null)Reader.me.toggle();show(1,false);});
 }catch(Exception e){runOnUiThread(()->{loading=false;status.setText("PDF non leggibile o protetto.");});}}).start();}
 String content="";
 void jump(int n){if(loading||n<1||n>total)return;if(Reader.me!=null)Reader.me.stop("");show(n,false);}
 void show(int n,boolean auto){page=n;loading=true;content="";body.setText("Pagina "+n+" / "+total);scroll.scrollTo(0,0);
 Reader a=Reader.me;int token=a==null?-1:a.seq;
 new Thread(()->{String s;try{PDFTextStripper p=new PDFTextStripper();p.setStartPage(n);p.setEndPage(n);s=p.getText(doc).trim();}catch(Exception e){s="";}String t=s;
 runOnUiThread(()->{loading=false;if(isDestroyed()){close();return;}content=t;body.append("\n\n"+(t.isEmpty()?"Testo assente o non estraibile":t));if(auto&&a!=null&&token==a.seq)a.read();});}).start();}
 void close(){if(loading)return;if(!isDestroyed()&&Reader.me!=null)Reader.me.stop("");try{if(doc!=null)doc.close();}catch(Exception e){}doc=null;content="";if(!isDestroyed()){menu();refresh();}}
 public void onBackPressed(){if(doc!=null)close();else super.onBackPressed();}
 public void onDestroy(){super.onDestroy();if(current==this)current=null;if(Reader.me!=null&&Reader.me.book==this)Reader.me.stop("");if(doc!=null&&!loading)close();}
}

package it.frenk.leggivoce;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.regex.*;
import java.io.*;
import java.net.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
public class Home extends Activity {
 static Home active;Reader r;TextView status;EditText input;Button play,speed;boolean busy;
 int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 Button btn(LinearLayout row,String s,View.OnClickListener action){
 Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextColor(-1);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(4,0,4,0);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff00685f));b.setOnClickListener(action);
 row.addView(b,new LinearLayout.LayoutParams(0,dp(52),1));return b;}
 LinearLayout row(LinearLayout root){LinearLayout l=new LinearLayout(this);root.addView(l,new LinearLayout.LayoutParams(-1,-2));return l;}
 public void onCreate(Bundle b){super.onCreate(b);active=this;r=Reader.me==null?new Reader(this):Reader.me;
 LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(20),dp(16),dp(12));root.setBackgroundColor(0xffeef7f4);setContentView(root);
 TextView name=new TextView(this);name.setText("Pido Leggetutto");name.setTextSize(28);name.setTextColor(0xff123c42);root.addView(name);
 status=new TextView(this);status.setPadding(0,14,0,14);status.setTextColor(0xff00685f);root.addView(status);
 LinearLayout books=row(root);btn(books,"Leggere JW Library",v->new AlertDialog.Builder(this).setTitle("Lettura di una pagina").setMessage("Aggiungi il comando rapido qui sotto. Apri un libro in JW Library, nascondi i menu e tocca Pido nella tendina. Autorizza una schermata e mantieni ferma la pagina. Per leggere tutto il libro apri un EPUB o PDF, oppure condividi il testo selezionato.").setPositiveButton("OK",null).show());
 LinearLayout files=row(root);btn(files,"PDF / EPUB",v->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/pdf","application/epub+zip","image/*"}).addCategory(Intent.CATEGORY_OPENABLE),2));
 btn(files,"Carica articolo",v->link());
 input=new EditText(this);input.setGravity(Gravity.TOP);input.setTextSize(17);input.setHint("Incolla qui un testo o un link HTTPS. Puoi anche usare Condividi → Pido Leggetutto da un’altra app.");input.setText(r.data);input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(1500000)});root.addView(input,new LinearLayout.LayoutParams(-1,0,1));
 LinearLayout controls=row(root);play=btn(controls,"Play",v->r.start(input.getText().toString()));btn(controls,"Stop",v->r.stop("Fermo"));speed=btn(controls,"",v->r.speed());
 LinearLayout options=row(root);
 btn(options,"Comando rapido",v->{if(Build.VERSION.SDK_INT>=33)getSystemService(StatusBarManager.class).requestAddTileService(new ComponentName(this,Quick.class),"Pido Leggetutto",android.graphics.drawable.Icon.createWithResource(this,R.drawable.play),getMainExecutor(),x->{});else status.setText("Modifica la tendina e aggiungi Pido Leggetutto");});
 btn(options,"Cancella testo",v->{if(!busy){r.stop("");input.setText("");}});
 refresh();if(b==null)receive(getIntent());
 if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&Intent.ACTION_MAIN.equals(getIntent().getAction()))requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7);}
 void refresh(){play.setEnabled(r.ready&&!busy);play.setText(!r.running?"▶ Play":r.paused?"Riprendi":"Pausa");speed.setText(r.names[r.index]);input.setEnabled(!r.running&&!busy);if(!busy)status.setText(r.message);}
 protected void onDestroy(){if(active==this)active=null;super.onDestroy();}
 public void onNewIntent(Intent i){super.onNewIntent(i);receive(i);}
 void receive(Intent i){if(busy)return;if(Intent.ACTION_VIEW.equals(i.getAction()))pdf(i.getData());
 if(Intent.ACTION_SEND.equals(i.getAction())){if(!"text/plain".equals(i.getType())){Parcelable p=i.getParcelableExtra(Intent.EXTRA_STREAM);if(p instanceof Uri)pdf((Uri)p);}
 else {CharSequence s=i.getCharSequenceExtra(Intent.EXTRA_TEXT);if(s!=null){r.stop("Premi Play o carica l’articolo");input.setText(s.toString());}}}}
 protected void onActivityResult(int a,int c,Intent i){super.onActivityResult(a,c,i);if(c==RESULT_OK&&i!=null)pdf(i.getData());}
 interface Job{String get()throws Exception;}
 void load(Job job){if(busy)return;r.stop("");busy=true;refresh();status.setText("Preparazione testo…");
 new Thread(()->{String value;try{value=job.get().trim();}catch(Exception e){value="";}String s=value;runOnUiThread(()->{if(isDestroyed())return;busy=false;
 if(s.isEmpty())r.message="Testo non disponibile. Prova a condividere il testo selezionato.";else{input.setText(s);r.message=s.length()>1500000?"Testo limitato a 1.500.000 caratteri":"Testo pronto · Premi Play";}refresh();});}).start();}
 void pdf(Uri u){if(u==null||!"content".equals(u.getScheme()))return;String type=getContentResolver().getType(u);
 if(type!=null&&type.startsWith("image/")){load(()->Books.picture(this,u));return;}
 if("application/epub+zip".equals(type)){load(()->Books.epub(this,u));return;}
 load(()->{
 PDFBoxResourceLoader.init(getApplicationContext());
 try(InputStream in=getContentResolver().openInputStream(u);PDDocument doc=PDDocument.load(in,com.tom_roush.pdfbox.io.MemoryUsageSetting.setupMixed(16000000).setTempDir(getCacheDir()))){
 PDFTextStripper p=new PDFTextStripper();StringBuilder b=new StringBuilder();for(int n=1;n<=doc.getNumberOfPages()&&b.length()<=1500000;n+=30){p.setStartPage(n);p.setEndPage(Math.min(n+29,doc.getNumberOfPages()));b.append(p.getText(doc)).append("\n");}return b.toString();}});}
 boolean jw(URL u){return u.getProtocol().equals("https")&&(u.getHost().equals("jw.org")||u.getHost().endsWith(".jw.org"))&&u.getUserInfo()==null;}
 void link(){if(busy)return;Matcher m=Pattern.compile("https://[^\\s<>]+",2).matcher(input.getText());if(!m.find()){status.setText("Inserisci un link HTTPS");return;}
 try{URL url=new URL(m.group());if(url.getUserInfo()!=null||url.getHost().isEmpty())throw new IOException();
 new AlertDialog.Builder(this).setTitle("Scaricare l’articolo?").setMessage("Pido contatterà "+url.getHost()+" per leggere questa pagina. I link JW possono seguire rimandi HTTPS su jw.org.").setNegativeButton("Annulla",null).setPositiveButton("Carica",(d,w)->load(()->article(url))).show();}catch(Exception e){status.setText("Link non valido");}}
 String article(URL url)throws Exception{return article(url,0);} String article(URL url,int hops)throws Exception{
 HttpURLConnection c=(HttpURLConnection)url.openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(15000);
 try{int code=c.getResponseCode();if(code>=300&&code<400&&hops<5&&jw(url)){URL next=new URL(url,c.getHeaderField("Location"));if(jw(next))return article(next,hops+1);}if(code!=200)throw new IOException();
 try(InputStream in=c.getInputStream()){ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] part=new byte[8192];int n;while((n=in.read(part))!=-1){if(bytes.size()+n>4000000)throw new IOException();bytes.write(part,0,n);}byte[] raw=bytes.toByteArray();Document d=Jsoup.parse(new ByteArrayInputStream(raw),null,url.toString());
 d.select("script,style,nav,footer,aside,form,button,noscript,[hidden],[role=navigation]").remove();Element main=d.selectFirst("#article,#articleBody,.bodyTxt");if(main==null)main=d.selectFirst("article,main,[role=main]");if(main==null)main=d.body();
 StringBuilder b=new StringBuilder();for(Element e:main.select("h1,h2,h3,p,blockquote:not(:has(p)),li:not(:has(p))"))b.append(e.text()).append("\n\n");return b.toString();}}finally{c.disconnect();}}
}

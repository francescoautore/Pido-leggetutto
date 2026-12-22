package it.frenk.leggivoce;
import android.accessibilityservice.*;
import android.view.accessibility.*;
import android.view.*;import android.content.Intent;
import android.widget.*;
import android.os.*;
import android.graphics.*;
import android.speech.tts.*;
import java.util.*;
public class Reader extends AccessibilityService{
 static Reader me;LinearLayout bar;Button rate,play;WindowManager wm;WindowManager.LayoutParams lp;
 Handler h=new Handler(Looper.getMainLooper());TextToSpeech t;boolean ready,running;String voice="Preparazione voce…";
 int seq,index,pos,end,tries,window;String target="",previous="",speech="",id="";int serial;
 float[] rates={1,1.3f,1.5f,1.75f,2};String[] names={"×1","×1,3","×1,50","×1,75","×2"};
 public void onServiceConnected(){me=this;wm=getSystemService(WindowManager.class);index=getSharedPreferences("audio",0).getInt("speed",0);
 t=new TextToSpeech(this,result->{voice="Installa una voce italiana offline";if(result==0){
 t.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(1).setContentType(1).build());t.setLanguage(Locale.ITALIAN);Voice best=null;Set<Voice> voices=t.getVoices();
 if(voices!=null)for(Voice v:voices)if(v.getLocale().getLanguage().equals("it")&&!v.isNetworkConnectionRequired()&&(v.getFeatures()==null||!v.getFeatures().contains("notInstalled"))&&(best==null||v.getQuality()>best.getQuality()))best=v;
 if(best!=null&&t.setVoice(best)==0){ready=true;voice="Voce locale · "+best.getName();}
 }if(Home.current!=null)Home.current.refresh();});
 t.setOnUtteranceProgressListener(new UtteranceProgressListener(){
 public void onStart(String s){}public void onError(String s){h.post(()->{if(id.equals(s))stop("Errore voce");});}
 public void onDone(String s){h.post(()->{if(running&&id.equals(s)){id="";pos=end;say();}});}});
 }
 Button key(String s,View.OnClickListener l){Button b=new Button(this);b.setText(s);b.setTextSize(17);b.setTextColor(-1);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(20,0,20,0);b.setBackgroundColor(0);b.setOnClickListener(l);bar.addView(b,new LinearLayout.LayoutParams(-2,dp(50)));return b;}
 int dp(int x){return Math.round(getResources().getDisplayMetrics().density*x);}
 void toggle(){if(Build.VERSION.SDK_INT>=31)performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE);
 if(bar!=null){stop("");wm.removeView(bar);bar=null;return;}
 bar=new LinearLayout(this);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xee123e43);bg.setCornerRadius(dp(25));bar.setBackground(bg);
 lp=new WindowManager.LayoutParams(-2,-2,2032,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;lp.y=dp(90);
 key("⠿",null).setOnTouchListener(new View.OnTouchListener(){float y;public boolean onTouch(View v,MotionEvent e){if(e.getAction()==0)y=e.getRawY()-lp.y;if(e.getAction()==2){lp.y=Math.max(0,Math.min(getResources().getDisplayMetrics().heightPixels-dp(110),(int)(e.getRawY()-y)));wm.updateViewLayout(bar,lp);}return true;}});
 play=key("▶",v->start());play.setTextColor(0xff79ffe0);play.setContentDescription("Leggi");
 key("■",v->stop("")).setContentDescription("Ferma");
 rate=key(names[index],v->speed());
 key("☾",v->{if(capturing)finishCapture();else if(!running){start();capturing=running;if(capturing)play.setText("…");}}).setContentDescription("Prepara ascolto a schermo spento");
 key("×",v->toggle()).setContentDescription("Chiudi");wm.addView(bar,lp);}
 boolean paused,capturing,offline;Home book;
 StringBuilder buffer;int screens;
 void notifyPlayer(){if(Audio.live!=null)Audio.live.update();}
 void speed(){index=(index+1)%5;rate.setText(names[index]);getSharedPreferences("audio",0).edit().putInt("speed",index).apply();if(running&&!paused&&!id.isEmpty()){id="";t.stop();say();}notifyPlayer();}
 void pause(){if(capturing)return;paused=!paused;play.setText(paused?"▶":"Ⅱ");id="";t.stop();notifyPlayer();if(!paused&&pos<speech.length())say();}
 void finishCapture(){if(!capturing||buffer==null)return;h.removeCallbacksAndMessages(null);if(buffer.length()==0){stop("Nessun testo raccolto");return;}
 offline=true;capturing=false;target="";previous="";panels.clear();text=null;
 speech=buffer.toString();buffer=null;pos=0;allowLock();say();}
 void allowLock(){lp.flags&=~128;wm.updateViewLayout(bar,lp);play.setText(paused?"▶":"Ⅱ");notifyPlayer();Toast.makeText(this,"Puoi spegnere lo schermo",1).show();}
 void stop(String msg){if(offline||capturing)stopService(new Intent(this,Audio.class));offline=capturing=paused=false;book=null;buffer=null;seq++;running=false;panels.clear();text=null;if(lp!=null)lp.flags&=~128;id="";speech="";previous="";target="";h.removeCallbacksAndMessages(null);if(t!=null)t.stop();if(bar!=null){play.setText("▶");wm.updateViewLayout(bar,lp);}if(!msg.isEmpty())Toast.makeText(this,msg,0).show();}
 void start(){if(running){pause();return;}if(!ready){stop(voice);return;}stop("");running=true;lp.flags|=128;wm.updateViewLayout(bar,lp);tries=0;play.setText("Ⅱ");h.postDelayed(this::read,350);}
 AccessibilityNodeInfo root(){AccessibilityNodeInfo n=getRootInActiveWindow();if(n==null||n.getPackageName()==null)return null;String p=n.getPackageName().toString();
 if(target.isEmpty()){target=p;window=n.getWindowId();}
 if(!target.equals(p)||window!=n.getWindowId()||p.equals("com.android.systemui")||getSystemService(android.app.KeyguardManager.class).isKeyguardLocked())return null;return n;}
 Home pdf(){return target.equals(getPackageName())?Home.current:null;}
 ArrayList<AccessibilityNodeInfo> panels=new ArrayList<>();StringBuilder text;int count;
 void scan(AccessibilityNodeInfo n,int depth){
 if(n==null||depth>65||++count>4500||n.isPassword()||n.isEditable())return;
 String c=String.valueOf(n.getClassName()).toLowerCase(Locale.ROOT),r=String.valueOf(n.getViewIdResourceName()).toLowerCase(Locale.ROOT);
 if(c.matches(".*(toolbar|button|menuitem|checkbox|spinner|switch|seekbar|tablayout|navigationview|edittext).*")||r.matches(".*(toolbar|action_bar|bottom_nav|menu_item|tab_bar|navigation_bar).*"))return;
 if(n.isVisibleToUser()&&(n.isScrollable()||(n.getActions()&4096)!=0||c.contains("pager")))panels.add(n);
 int len=text.length();for(int i=0;i<n.getChildCount()&&count<4500;i++)scan(n.getChild(i),depth+1);
 if(text.length()!=len||!n.isVisibleToUser()||n.getText()==null)return;
 String s=n.getText().toString().trim().replaceAll("\\s+"," ");
 if(s.length()<2||n.isClickable()&&s.length()<45||s.matches("(?iu)(home|menu|menù|cerca|condividi|indietro|avanti|impostazioni|chiudi|altro|preferiti|accedi|scarica|pagina \\d+|\\d+(/\\d+)?)"))return;
 text.append(s).append(' ');}
 long area(AccessibilityNodeInfo n){Rect b=new Rect();n.getBoundsInScreen(b);return (long)b.width()*b.height();}
 void collect(AccessibilityNodeInfo n){count=0;panels.clear();text=new StringBuilder();scan(n,0);panels.sort((a,b)->Long.compare(area(b),area(a)));}
 void read(){if(!running)return;AccessibilityNodeInfo n=offline?null:root();if(!offline&&n==null){stop("Schermata cambiata");return;}
 Home a=offline?book:pdf();String s;
 if(!offline&&(capturing||a!=null)&&buffer==null){
 if(a!=null&&(a.doc==null||a.loading)){stop("Apri prima il PDF");return;}
 buffer=new StringBuilder();screens=0;
 if(a!=null){offline=true;book=a;capturing=false;target="";}
 try{startForegroundService(new Intent(this,Audio.class));}catch(Exception e){stop("Avvio audio non consentito");return;}
 if(offline)allowLock();}
 if(a!=null){if(a.doc==null||a.loading){stop("Apri un documento prima di premere Play");return;}s=a.content;if(s.isEmpty()){advance();return;}}
 else{collect(n);s=text.toString().trim();if(s.isEmpty()){if(capturing&&buffer.length()>0){finishCapture();return;}stop("Nessun testo accessibile. Per i PDF usa Apri PDF.");return;}
 if(s.equals(previous)){if(++tries<3)h.postDelayed(this::read,550);else if(capturing)finishCapture();else stop("Fine o pagina invariata");return;}
 String old=previous;previous=s;for(int i=Math.min(old.length(),s.length());i>=6;i--){if((i==old.length()||old.charAt(old.length()-i-1)==' ')&&old.regionMatches(old.length()-i,s,0,i)){s=s.substring(i).trim();break;}}}
 tries=0;if(capturing){buffer.append(s).append(' ');if(++screens>=200||buffer.length()>500000){Toast.makeText(this,"Limite raccolta raggiunto",1).show();finishCapture();}else advance();return;}
 speech=s;pos=0;if(!paused)say();}
 void say(){if(!running||paused)return;if(offline&&pos==0)notifyPlayer();if(!offline&&root()==null){stop("");return;}if(pos>=speech.length()){advance();return;}
 end=Math.min(pos+320,speech.length());
 java.util.regex.Matcher sentence=java.util.regex.Pattern.compile("[.!?…]+(?:\\s+|$)").matcher(speech.substring(pos,end));
 if(sentence.find())end=pos+sentence.end();else if(end<speech.length()){int cut=speech.lastIndexOf(' ',end-1);if(cut>pos)end=cut+1;}
 if(speech.substring(pos,end).trim().isEmpty()){pos=end;h.post(this::say);return;}
 t.setSpeechRate(rates[index]);id="s"+(++serial);if(t.speak(speech.substring(pos,end),0,null,id)<0)stop("Errore di lettura");}
 void advance(){id="";if(offline&&book==null){stop("Fine lettura");return;}AccessibilityNodeInfo n=offline?null:root();if(!offline&&n==null){stop("");return;}Home a=offline?book:pdf();if(a!=null){if(a.page<a.total)a.show(a.page+1,true);else stop("Fine PDF");return;}
 collect(n);for(AccessibilityNodeInfo p:panels){if(area(p)<dp(110)*dp(110))continue;
 if(p.performAction(4096)||p.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_PAGE_RIGHT.getId())||p.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_RIGHT.getId())){h.postDelayed(this::read,850);return;}}
 if(capturing)finishCapture();else stop("Fine o scorrimento non disponibile");}
 public void onAccessibilityEvent(AccessibilityEvent e){if(running&&!offline&&!target.isEmpty()&&root()==null)stop("");}
 public void onInterrupt(){stop("");}
 public void onDestroy(){if(bar!=null)toggle();if(t!=null)t.shutdown();me=null;super.onDestroy();}
}

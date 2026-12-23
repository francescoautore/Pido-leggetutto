package it.frenk.leggivoce;
import android.content.*;
import android.os.*;
import android.speech.tts.*;
import java.util.*;
import java.text.BreakIterator;
class Reader {
 static Reader me;
 Context ctx; Handler h=new Handler(Looper.getMainLooper());
 TextToSpeech t; boolean running,paused,ready;
 String message="Preparazione voce…",data="",id="";int pos,end,index,serial;
 final String[] names={"×1","×1,3","×1,50","×1,75","×2"};
 final float[] rates={1,1.3f,1.5f,1.75f,2};
 BreakIterator split=BreakIterator.getSentenceInstance(Locale.ITALIAN);
 Reader(Context c){me=this;ctx=c.getApplicationContext();index=ctx.getSharedPreferences("audio",0).getInt("speed",0);
 t=new TextToSpeech(ctx,status->h.post(()->{
 Voice best=null;
 if(status==0){t.setLanguage(Locale.ITALIAN);Set<Voice> list=t.getVoices();
 if(list!=null)for(Voice v:list)if(v.getLocale().getLanguage().equals("it")&&!v.isNetworkConnectionRequired()&&(v.getFeatures()==null||!v.getFeatures().contains("notInstalled"))&&(best==null||v.getQuality()>best.getQuality()))best=v;}
 ready=best!=null&&t.setVoice(best)==0;
 message=ready?"Voce italiana offline pronta":"Installa una voce italiana offline e riapri Pido";refresh();
 }));
 t.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(1).setContentType(1).build());
 t.setOnUtteranceProgressListener(new UtteranceProgressListener(){
 public void onStart(String s){}
 public void onError(String s){h.post(()->{if(id.equals(s))stop("Errore voce");});}
 public void onDone(String s){h.post(()->{if(id.equals(s)&&running&&!paused){pos=end;say();}});}
 });}
 void refresh(){if(Home.active!=null)Home.active.refresh();if(Audio.live!=null&&running)Audio.live.update();}
 void start(String text){if(running){pause();return;}if(!ready||text.trim().isEmpty())return;
 data=text;split.setText(data);pos=0;running=true;paused=false;
 try{ctx.startForegroundService(new Intent(ctx,Audio.class));say();}catch(Exception e){stop("Avvio audio non consentito");}}
 void say(){if(pos>=data.length()){stop("Lettura completata");return;}
 end=split.following(pos);if(end<0)end=data.length();if(end-pos>600){int space=data.lastIndexOf(' ',pos+600);end=space>pos?space+1:pos+600;}
 message="In ascolto";t.setSpeechRate(rates[index]);id="p"+(++serial);
 if(t.speak(data.substring(pos,end),0,null,id)<0)stop("Errore voce");else refresh();}
 void pause(){paused=!paused;id="";t.stop();if(paused){message="In pausa";refresh();}else say();}
 void speed(){index=(index+1)%5;ctx.getSharedPreferences("audio",0).edit().putInt("speed",index).apply();if(running&&!paused){id="";t.stop();say();}else refresh();}
 void stop(String msg){running=paused=false;id="";t.stop();ctx.stopService(new Intent(ctx,Audio.class));data="";split.setText("");message=msg;refresh();}
}

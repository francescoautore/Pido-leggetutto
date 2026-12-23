package it.frenk.leggivoce;
import android.content.Context;
import android.net.Uri;
import android.graphics.*;
import java.util.zip.*;
import java.io.*;
import java.util.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import org.jsoup.parser.Parser;
import com.googlecode.tesseract.android.TessBaseAPI;
class Books {
 static String picture(Context c,Uri u)throws Exception{
 ImageDecoder.Source src=ImageDecoder.createSource(c.getContentResolver(),u);
 Bitmap b=ImageDecoder.decodeBitmap(src,(d,info,s)->{d.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);d.setTargetSampleSize(Math.max(1,Math.max(info.getSize().getWidth(),info.getSize().getHeight())/1900));});
 return recognize(c,b);}
 static synchronized String recognize(Context c,Bitmap b)throws Exception{
 File root=c.getFilesDir(),folder=new File(root,"tessdata");folder.mkdirs();File data=new File(folder,"ita.traineddata");
 if(data.length()!=14210569){try(InputStream in=c.getAssets().open("ita.traineddata");OutputStream out=new FileOutputStream(data)){copy(in,out,15000000);}}
 Bitmap gray=Bitmap.createBitmap(b.getWidth(),b.getHeight(),Bitmap.Config.ARGB_8888);
 int dark=0;for(int y=0;y<10;y++)for(int x=0;x<10;x++)if(Color.green(b.getPixel(x*b.getWidth()/10,y*b.getHeight()/10))<115)dark++;
 ColorMatrix mat=new ColorMatrix();mat.setSaturation(0);if(dark>55)mat.postConcat(new ColorMatrix(new float[]{-1,0,0,0,255,0,-1,0,0,255,0,0,-1,0,255,0,0,0,1,0}));
 Paint paint=new Paint();paint.setColorFilter(new ColorMatrixColorFilter(mat));new Canvas(gray).drawBitmap(b,0,0,paint);b.recycle();
 TessBaseAPI api=new TessBaseAPI();try{if(!api.init(root.getAbsolutePath(),"ita"))throw new IOException();api.setPageSegMode(6);api.setImage(gray);
 return api.getUTF8Text().replaceAll("-\\s*\\n(?=\\p{Ll})","").replaceAll("(?m)^\\s*\\d{1,4}\\s*$","").trim();
 }finally{api.end();gray.recycle();}}
 static void copy(InputStream in,OutputStream out,int limit)throws IOException{byte[] buf=new byte[16384];int n;while((n=in.read(buf))!=-1){if((limit-=n)<0)throw new IOException();out.write(buf,0,n);}}
 static Document xml(ZipFile zip,String name)throws Exception{
 ZipEntry entry=zip.getEntry(name);if(entry==null)throw new IOException();
 try(InputStream in=zip.getInputStream(entry)){ByteArrayOutputStream out=new ByteArrayOutputStream();copy(in,out,5000000);return Jsoup.parse(out.toString("UTF-8"),"",Parser.xmlParser());}}
 static String epub(Context c,Uri u)throws Exception{
 File file=File.createTempFile("book",".epub",c.getCacheDir());
 try{try(InputStream in=c.getContentResolver().openInputStream(u);OutputStream out=new FileOutputStream(file)){copy(in,out,250000000);}
 try(ZipFile zip=new ZipFile(file)){
 String path=xml(zip,"META-INF/container.xml").selectFirst("rootfile").attr("full-path");
 Document opf=xml(zip,path);Map<String,String> pages=new HashMap<>();
 for(Element item:opf.select("manifest item"))pages.put(item.id(),item.attr("href"));
 StringBuilder b=new StringBuilder();int count=0;
 for(Element ref:opf.select("spine itemref")){if("no".equals(ref.attr("linear")))continue;
 String href=pages.get(ref.attr("idref"));if(href==null||++count>1500)continue;
 String fileName=new java.net.URI(null,null,"/"+path,null).resolve(href.replace(" ","%20")).normalize().getPath().substring(1);
 if(zip.getEntry(fileName)==null)continue;Document chapter=xml(zip,fileName);
 chapter.select("nav,script,style,footer,aside").remove();
 for(Element line:chapter.select("body h1,body h2,body h3,body p,body li:not(:has(p))")){b.append(line.text()).append("\n\n");if(b.length()>1500000)return b.toString();}}
 return b.toString();}}finally{file.delete();}}
}

package org.lili.educativa;
import android.app.*;import android.app.admin.*;import android.content.*;import android.os.*;import android.speech.tts.TextToSpeech;import android.view.*;import android.widget.*;import android.graphics.Color;import java.util.*;import java.security.*;
public class MainActivity extends Activity {
 android.content.SharedPreferences p; TextToSpeech voice; boolean ready=false; LinearLayout layout; int index=0; String answer=""; boolean[] used; String[][] words={{"🐱","GATO","TO","GA"},{"🐸","SAPO","PO","SA"},{"🦆","PATO","TO","PA"},{"🍅","TOMATE","TE","TO","MA"},{"🍌","BANANA","NA","BA","NA"}}; boolean game=false;
 public void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("lili",0);voice=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS){voice.setLanguage(new Locale("es","AR"));voice.setSpeechRate(.92f);voice.setPitch(1.0f);ready=true;say("¡Hola! Soy Lili. ¡Qué lindo verte! ¿Jugamos?");}});if(!p.contains("pin"))setup();else home();}
 String cleanDisplay(String s){return s.replaceAll("[*_\u0060#~]+","");}
 String cleanSpeech(String s){
   StringBuilder b=new StringBuilder();
   cleanDisplay(s).codePoints().forEach(cp->{int type=Character.getType(cp);if(type==Character.OTHER_SYMBOL||type==Character.FORMAT||cp==0xfe0f||cp==0xfe0e||cp==0x20e3||cp>=0x1f000&&cp<=0x1faff)b.append(' ');else b.appendCodePoint(cp);});
   return b.toString().replace("+"," más ").replace("="," es ").replaceAll("\\s+"," ").trim();
 }
 void say(String s){String spoken=cleanSpeech(s);if(ready&&!spoken.isEmpty())voice.speak(spoken,TextToSpeech.QUEUE_FLUSH,null,"lili");}
 void screen(String title){adultOpen=false;closeAiTest();endEducation();educationScreen=false;layout=new LinearLayout(this);layout.setOrientation(1);layout.setPadding(30,30,30,30);layout.setBackgroundColor(Color.rgb(245,240,255));ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(Color.rgb(245,240,255));sc.addView(layout);setContentView(sc);label(title,32);}
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.rgb(83,58,125));t.setGravity(17);t.setPadding(0,16,0,16);layout.addView(t);return t;}
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 android.graphics.drawable.GradientDrawable rounded(int color){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(22));return d;}
 void tile(LinearLayout target,String text,int color,int height,Runnable action){TextView t=new TextView(this);t.setText(text);t.setTextSize(22);t.setTextColor(Color.rgb(79,59,110));t.setGravity(17);t.setTypeface(null,1);t.setPadding(dp(12),dp(8),dp(12),dp(8));t.setBackground(rounded(color));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(height));lp.setMargins(dp(5),dp(5),dp(5),dp(5));target.addView(t,lp);t.setClickable(true);t.setFocusable(true);t.setOnClickListener(v->action.run());}
 void button(String s,Runnable r){tile(layout,s,0xffe5d5fa,62,r);}
 String hash(String s){try{byte[] d=MessageDigest.getInstance("SHA-256").digest((p.getString("salt","")+s).getBytes("UTF-8"));return android.util.Base64.encodeToString(d,2);}catch(Exception e){throw new IllegalStateException(e);}}
 void setup(){screen("Configuración de adultos");label("Elegí un código de seis dígitos.",18);EditText e=new EditText(this);e.setInputType(18);layout.addView(e);button("Guardar código",()->{String s=e.getText().toString();if(!s.matches("[0-9]{6}")){e.setError("Seis dígitos");return;}p.edit().putString("salt",UUID.randomUUID().toString()).apply();p.edit().putString("pin",hash(s)).apply();home();});}
 void home(){game=false;screen("Lili ✨");label("¡Qué lindo verte! ¿Qué hacemos hoy?",22);LinearLayout root=new LinearLayout(this);boolean wide=getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE;root.setOrientation(wide?0:1);layout.addView(root,new LinearLayout.LayoutParams(-1,-2));LinearLayout left=new LinearLayout(this);left.setOrientation(1);left.setGravity(17);left.setPadding(dp(12),dp(12),dp(12),dp(12));left.setBackground(rounded(0xffddf2cf));LinearLayout.LayoutParams a=wide?new LinearLayout.LayoutParams(0,-1,1):new LinearLayout.LayoutParams(-1,-2);a.setMargins(dp(5),dp(5),dp(5),dp(5));root.addView(left,a);Frog frog=new Frog();left.addView(frog,new LinearLayout.LayoutParams(-1,dp(wide?165:180)));frog.setContentDescription("Ranita Lili");frog.setOnClickListener(v->talk());tile(left,"🎙  Hablar con Lili",0xffbfe4a7,64,()->talk());LinearLayout right=new LinearLayout(this);right.setOrientation(1);root.addView(right,wide?new LinearLayout.LayoutParams(0,-2,1.35f):new LinearLayout.LayoutParams(-1,-2));tile(right,"🧩   Fábrica de palabras",0xffdce5ff,72,()->{index=0;newWord();});tile(right,"🔤   Escuchar sílabas",0xffffebc0,72,()->syllables());tile(right,"📺   Mis videos",0xffffddd8,72,()->video());tile(right,"🔒   Adultos",0xffe8d8fc,56,()->parent());}
  
 // Adult-only fixed scenario tests; no microphone or child input. Credentials are encrypted locally.
 boolean aiTestOpen=false, aiBusy=false, adultOpen=false;
 int aiGeneration=0;
 EditText aiToken;
 void closeAiTest(){
   if(aiTestOpen){aiGeneration++;aiBusy=false;aiTestOpen=false;if(aiToken!=null)aiToken.setText("");aiToken=null;}
 }
 static final String KEY_ALIAS="lili.connection.v1";
 boolean validAiUrl(String url){
   try{java.net.URI uri=new java.net.URI(url);String host=uri.getHost();return "https".equals(uri.getScheme())&&host!=null&&host.endsWith(".workers.dev")&&uri.getPort()==-1&&uri.getUserInfo()==null&&uri.getQuery()==null&&uri.getFragment()==null&&(uri.getPath().isEmpty()||uri.getPath().equals("/"));}catch(Exception e){return false;}
 }
 javax.crypto.SecretKey connectionKey(boolean create)throws Exception{
   KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
   java.security.Key key=ks.getKey(KEY_ALIAS,null);
   if(key instanceof javax.crypto.SecretKey)return (javax.crypto.SecretKey)key;
   if(!create)throw new java.security.KeyStoreException("Missing key");
   javax.crypto.KeyGenerator kg=javax.crypto.KeyGenerator.getInstance("AES","AndroidKeyStore");
   kg.init(new android.security.keystore.KeyGenParameterSpec.Builder(KEY_ALIAS,android.security.keystore.KeyProperties.PURPOSE_ENCRYPT|android.security.keystore.KeyProperties.PURPOSE_DECRYPT).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256).build());
   return kg.generateKey();
 }
 void saveConnection(EditText endpoint){
   if(!aiTestOpen||aiToken==null)return;
   String url=endpoint.getText().toString().trim(),token=aiToken.getText().toString();
   if(!validAiUrl(url)){endpoint.setError("Ingresá la dirección HTTPS de tu Worker");return;}
   if(token.length()<32){aiToken.setError("Ingresá tu token privado de acceso");return;}
   try{javax.crypto.Cipher c=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");c.init(javax.crypto.Cipher.ENCRYPT_MODE,connectionKey(true));c.updateAAD(url.getBytes(java.nio.charset.StandardCharsets.UTF_8));
     byte[] encrypted=c.doFinal(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));
     if(!p.edit().putString("aiSavedUrl",url).putString("aiSavedIv",android.util.Base64.encodeToString(c.getIV(),2)).putString("aiSavedToken",android.util.Base64.encodeToString(encrypted,2)).putString("aiTestUrl",url).commit())throw new java.io.IOException();
     endpoint.setText(url);endpoint.setEnabled(false);aiToken.setEnabled(false);
     Toast.makeText(this,"Conexión guardada en este dispositivo",Toast.LENGTH_SHORT).show();
   }catch(Exception e){Toast.makeText(this,"No se pudo guardar de forma segura",Toast.LENGTH_LONG).show();}
 }
 void forgetConnection(EditText endpoint){
   p.edit().remove("aiSavedUrl").remove("aiSavedIv").remove("aiSavedToken").remove("aiTestUrl").commit();
   try{KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);ks.deleteEntry(KEY_ALIAS);}catch(Exception ignored){}
   endpoint.setEnabled(true);endpoint.setText("");if(aiToken!=null){aiToken.setEnabled(true);aiToken.setText("");}
 }
 void restoreConnection(EditText endpoint){
   String url=p.getString("aiSavedUrl","");
   if(url.isEmpty())return;
   try{if(!validAiUrl(url))throw new Exception();javax.crypto.Cipher c=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");
     c.init(javax.crypto.Cipher.DECRYPT_MODE,connectionKey(false),new javax.crypto.spec.GCMParameterSpec(128,android.util.Base64.decode(p.getString("aiSavedIv",""),2)));
     c.updateAAD(url.getBytes(java.nio.charset.StandardCharsets.UTF_8));
     String token=new String(c.doFinal(android.util.Base64.decode(p.getString("aiSavedToken",""),2)),java.nio.charset.StandardCharsets.UTF_8);
     endpoint.setText(url);aiToken.setText(token);endpoint.setEnabled(false);aiToken.setEnabled(false);
   }catch(Exception e){forgetConnection(endpoint);Toast.makeText(this,"Volvé a configurar la conexión",Toast.LENGTH_LONG).show();}
 }
 void aiTest(){
   game=true;screen("Prueba de IA · Adultos");
   aiTestOpen=true;
   label("Usá únicamente los ejemplos ficticios. No ingreses datos de menores.",17);
   EditText endpoint=new EditText(this);
   endpoint.setHint("https://…workers.dev");
   endpoint.setSingleLine(true);endpoint.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);
   endpoint.setText(p.getString("aiTestUrl",""));layout.addView(endpoint);
   aiToken=new EditText(this);aiToken.setSingleLine(true);aiToken.setHint("LILI_ACCESS_TOKEN");aiToken.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);aiToken.setSaveEnabled(false);aiToken.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);layout.addView(aiToken);
   restoreConnection(endpoint);
   button("Guardar conexión",()->saveConnection(endpoint));
   button("Olvidar conexión",()->forgetConnection(endpoint));
   Frog frog=new Frog();layout.addView(frog,new LinearLayout.LayoutParams(-1,dp(125)));
   TextView result=label("Elegí una prueba.",22);
   button("🐸 Saludo",()->requestAi(endpoint,result,"saludo"));
   button("📚 Cuento",()->requestAi(endpoint,result,"cuento"));
   button("🧩 Juego de palabras",()->requestAi(endpoint,result,"palabras"));
   button("🔊 Repetir respuesta",()->{if(result.getTag() instanceof String)say((String)result.getTag());});
   button("Volver",()->home());
 }
 void requestAi(EditText endpoint,TextView result,String scenario){
   if(!aiTestOpen||aiBusy||aiToken==null)return;
   String url=endpoint.getText().toString().trim();
   String token=aiToken.getText().toString();
   try{
     java.net.URI uri=new java.net.URI(url);
     String host=uri.getHost();
     if(!"https".equals(uri.getScheme())||host==null||!host.endsWith(".workers.dev")||uri.getPort()!=-1||uri.getUserInfo()!=null||uri.getQuery()!=null||uri.getFragment()!=null||!(uri.getPath().isEmpty()||uri.getPath().equals("/")))throw new Exception();
   }catch(Exception e){endpoint.setError("Ingresá la dirección HTTPS de tu Worker");return;}
   if(token.length()<32){aiToken.setError("Ingresá tu token privado de acceso");return;}
   p.edit().putString("aiTestUrl",url).apply();
   aiBusy=true;int generation=aiGeneration;result.setTag(null);result.setText("Lili está pensando…");
   new Thread(()->{
     String reply;boolean ok=false;javax.net.ssl.HttpsURLConnection connection=null;
     try{
       connection=(javax.net.ssl.HttpsURLConnection)new java.net.URL(url).openConnection();
       connection.setInstanceFollowRedirects(false);connection.setConnectTimeout(15000);connection.setReadTimeout(45000);connection.setRequestMethod("POST");connection.setDoOutput(true);
       connection.setRequestProperty("Content-Type","application/x-www-form-urlencoded; charset=UTF-8");
       byte[] body=("token="+java.net.URLEncoder.encode(token,"UTF-8")+"&test="+java.net.URLEncoder.encode(scenario,"UTF-8")).getBytes("UTF-8");
       connection.setFixedLengthStreamingMode(body.length);
       try(java.io.OutputStream out=connection.getOutputStream()){out.write(body);}
       int status=connection.getResponseCode();
       if(status!=200){reply="No se pudo conectar. Código "+status+".";}
       else{
         try(java.io.InputStream in=connection.getInputStream();java.io.ByteArrayOutputStream buf=new java.io.ByteArrayOutputStream()){
           byte[] chunk=new byte[1024];int n;while((n=in.read(chunk))!=-1){if(buf.size()+n>16000)throw new java.io.IOException();buf.write(chunk,0,n);}reply=new String(buf.toByteArray(),java.nio.charset.StandardCharsets.UTF_8).trim();
         }
         ok=!reply.isEmpty()&&!reply.startsWith("Error de OpenAI:")&&!reply.contains("<html");
         if(!ok&&reply.isEmpty())reply="La respuesta está vacía.";
       }
     }catch(Exception e){reply="No se pudo conectar. Revisá internet y la configuración del servidor.";}
     finally{if(connection!=null)connection.disconnect();}
     final String message=reply;final boolean success=ok;
     runOnUiThread(()->{if(!aiTestOpen||generation!=aiGeneration||isFinishing()||isDestroyed())return;aiBusy=false;result.setText(cleanDisplay(message));if(success){result.setTag(message);say(message);}});
   }).start();
 }

 void recordWord(String word){Set<String> known=new HashSet<>(p.getStringSet("learnedWords",Collections.emptySet()));known.add(word);p.edit().putStringSet("learnedWords",known).putString("lastWord",word).apply();}
 String localGreeting(){String last=p.getString("lastWord","");return last.isEmpty()?"¡Hola! Qué lindo verte. ¿Jugamos con las palabras?":"¡Hola! Qué lindo verte. La última palabra que armamos fue "+last+". ¿Jugamos otra vez?";}
 void talk(){game=true;screen("🐸 Hablar con Lili");layout.addView(new Frog(),new LinearLayout.LayoutParams(-1,dp(165)));label(localGreeting(),24);button("🔊 Escuchar a Lili",()->say(localGreeting()));button("🧩 Jugar con palabras",()->{index=0;newWord();});button("Volver",()->home());say(localGreeting());}
 class Frog extends View{android.graphics.Paint paint=new android.graphics.Paint(3);Frog(){super(MainActivity.this);}void oval(android.graphics.Canvas c,float x,float y,float rx,float ry,int col){paint.setColor(col);c.drawOval(x-rx,y-ry,x+rx,y+ry,paint);}protected void onDraw(android.graphics.Canvas c){super.onDraw(c);float scale=Math.min(getWidth()/200f,getHeight()/170f);c.save();c.translate((getWidth()-200*scale)/2,(getHeight()-170*scale)/2);c.scale(scale,scale);oval(c,100,82,73,73,0xffc9e9b7);oval(c,100,146,54,7,0xffaed39b);oval(c,100,116,42,34,0xff78b95c);oval(c,100,124,27,23,0xffdbefab);oval(c,65,137,21,11,0xff68a950);oval(c,135,137,21,11,0xff68a950);oval(c,63,48,24,24,0xff81c466);oval(c,137,48,24,24,0xff81c466);oval(c,100,78,65,45,0xff81c466);boolean blink=SystemClock.uptimeMillis()%4800<140;for(int x:new int[]{63,137}){if(blink){oval(c,x,48,16,2,0xff263f35);}else{oval(c,x,48,16,19,0xfffffff4);oval(c,x+3,51,8,12,0xff263f35);oval(c,x+6,46,4,4,0xffffffff);}}oval(c,55,86,11,6,0xfff4b6ad);oval(c,145,86,11,6,0xfff4b6ad);boolean talking=ready&&voice!=null&&voice.isSpeaking();float mouth=talking?(float)(8+4*Math.sin(SystemClock.uptimeMillis()/75.0)):6;oval(c,100,96,18,mouth,0xff395a39);oval(c,100,99,10,Math.max(2,mouth/3),0xffe99dad);c.restore();if(isAttachedToWindow())postInvalidateDelayed(90);}}
 void syllables(){game=true;screen("Escuchá las sílabas");if(!startEducation())return;for(String s:new String[]{"MA","ME","MI","MO","MU","PA","PE","PI","PO","PU","SA","SE","SI","SO","SU"})button(s,()->say(s));button("Volver",()->home());say("¡Vamos! Tocá una sílaba y escuchá cómo suena.");}
 void newWord(){answer="";used=new boolean[words[index].length-2];word();if(educationScreen)say("Vamos a armar la palabra "+words[index][1]);}
 void word(){game=true;String[] w=words[index];screen("Fábrica de palabras");if(!startEducation())return;label(w[0],72);label(answer.isEmpty()?"__":answer,40);button("🔊 Escuchar palabra",()->say(w[1]));for(int i=2;i<w.length;i++){final int j=i-2;if(!used[j])button(w[i],()->{used[j]=true;answer+=w[j+2];if(answer.equals(w[1]))recordWord(w[1]);word();if(educationScreen)say(answer.equals(w[1])?"¡Lo lograste! "+w[1]:answer.length()>=w[1].length()?"Vamos a probar otra vez, despacito":w[j+2]);});}if(answer.equals(w[1]))button("Siguiente palabra",()->{index=(index+1)%words.length;newWord();});button("Intentar otra vez",()->newWord());button("Volver",()->home());}
 android.os.Handler timer=new android.os.Handler(); Runnable tick; boolean watching=false; long deadline=0; static final String YT="com.google.android.apps.youtube.kids";
 String day(){return new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
 void resetDay(){if(!day().equals(p.getString("videoDay",""))){p.edit().putString("videoDay",day()).putInt("turns",0).putLong("remaining",1800000).apply();}}
 String clock(long ms){long sec=(Math.max(0,ms)+999)/1000;return String.format(Locale.US,"%02d:%02d",sec/60,sec%60);}
 void finishTurn(){watching=false;deadline=0;p.edit().putLong("deadline",0).putInt("turns",p.getInt("turns",0)+1).putLong("remaining",1800000).putLong("cooldown",System.currentTimeMillis()+7200000).commit();DevicePolicyManager dm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);if(dm.isDeviceOwnerApp(getPackageName())){dm.setLockTaskPackages(new ComponentName(this,Admin.class),new String[]{getPackageName()});try{dm.setPackagesSuspended(new ComponentName(this,Admin.class),new String[]{YT},true);}catch(Exception ignored){}}say("¡Qué lindo mirar videos! Ahora es hora de descansar un poquito. Después podemos volver a mirar.");}
 void video(){resetDay();int turns=p.getInt("turns",0);long wait=p.getLong("cooldown",0)-System.currentTimeMillis();if(turns>=4){say("Por hoy terminamos con los videos. Mañana podemos mirar más.");return;}if(wait>0){say("Ahora es momento de descansar de los videos. Podemos jugar a otra cosa.");return;}DevicePolicyManager dm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);boolean managed=dm.isDeviceOwnerApp(getPackageName());ComponentName admin=new ComponentName(this,Admin.class);try{if(managed){dm.setPackagesSuspended(admin,new String[]{YT},false);dm.setLockTaskPackages(admin,new String[]{getPackageName(),YT});}Intent launch=getPackageManager().getLaunchIntentForPackage(YT);if(launch==null){say("Pedile a un adulto que instale YouTube Kids.");return;}deadline=System.currentTimeMillis()+p.getLong("remaining",1800000);p.edit().putLong("deadline",deadline).commit();watching=true;startActivity(launch);scheduleVideo();}catch(Exception ex){watching=false;p.edit().putLong("deadline",0).commit();say("Pedile ayuda a un adulto para abrir los videos.");}}
 void scheduleVideo(){timer.postDelayed(new Runnable(){int warning=0;public void run(){if(!watching)return;long left=deadline-System.currentTimeMillis();if(left<=0){finishTurn();return;}if(left<=60000&&warning<3){warning=3;say("Vamos terminando los videos.");}else if(left<=120000&&warning<2){warning=2;say("Ya casi es hora de hacer otra cosa.");}else if(left<=300000&&warning<1){warning=1;say("En un ratito vamos a despedirnos de los videos.");}timer.postDelayed(this,1000);}},1000);}
 @Override protected void onResume(){super.onResume();if(p==null)return;if(educationScreen&&!educationActive){if(!startEducation())return;}long d=p.getLong("deadline",0);if(d>0){watching=false;long left=d-System.currentTimeMillis();if(left<=0)finishTurn();else p.edit().putLong("remaining",left).putLong("deadline",0).commit();if(p.contains("pin"))home();}}
 android.os.Handler eduHandler=new android.os.Handler(); Runnable eduTick; boolean educationActive=false,educationScreen=false; long eduStart=0; TextView eduClock;
 void eduReset(){String today=day();if(!today.equals(p.getString("eduDay",""))){p.edit().putString("eduDay",today).putLong("eduUsed",0).commit();}}
 long eduRemaining(){eduReset();return Math.max(0,p.getInt("educationMinutes",240)*60000L-p.getLong("eduUsed",0)-(educationActive?android.os.SystemClock.elapsedRealtime()-eduStart:0));}
 void endEducation(){if(eduTick!=null)eduHandler.removeCallbacks(eduTick);if(educationActive){long elapsed=Math.max(0,android.os.SystemClock.elapsedRealtime()-eduStart);educationActive=false;p.edit().putLong("eduUsed",p.getLong("eduUsed",0)+elapsed).commit();}}
 boolean startEducation(){educationScreen=true;if(eduRemaining()<=0){educationScreen=false;screen("Hora de descansar");label("Terminaste tu tiempo de juegos por hoy. ¡Mañana seguimos!",22);button("Volver",()->home());say("¡Muy bien por todo lo que aprendiste! Ahora es hora de descansar. Mañana seguimos.");return false;}educationActive=true;eduStart=android.os.SystemClock.elapsedRealtime();eduClock=null;eduTick=new Runnable(){public void run(){if(!educationActive)return;long left=eduRemaining();if(left<=0){endEducation();startEducation();return;}eduHandler.postDelayed(this,1000);}};eduHandler.postDelayed(eduTick,1000);return true;}
 void editEducationLimit(){EditText e=new EditText(this);e.setInputType(2);e.setText(String.valueOf(p.getInt("educationMinutes",240)));AlertDialog d=new AlertDialog.Builder(this).setTitle("Minutos educativos diarios").setView(e).setNegativeButton("Cancelar",null).setPositiveButton("Guardar",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(x->{try{int m=Integer.parseInt(e.getText().toString());if(m<0||m>720)throw new Exception();p.edit().putInt("educationMinutes",m).commit();d.dismiss();adult();}catch(Exception ex){e.setError("Ingresá entre 0 y 720 minutos");}}));d.show();}
 void parent(){if(!p.contains("pin"))return;EditText e=new EditText(this);e.setInputType(18);AlertDialog d=new AlertDialog.Builder(this).setTitle("Código de adultos").setView(e).setNegativeButton("Cancelar",null).setPositiveButton("Entrar",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(x->{if(!hash(e.getText().toString()).equals(p.getString("pin",""))){e.setError("Código incorrecto");return;}d.dismiss();adult();}));d.show();}
 void adult(){screen("Panel parental");adultOpen=true;label("Palabras armadas: "+p.getStringSet("learnedWords",Collections.emptySet()).size(),18);button("Borrar progreso local",()->new AlertDialog.Builder(this).setTitle("¿Borrar las palabras recordadas?").setNegativeButton("Cancelar",null).setPositiveButton("Borrar",(d,x)->{p.edit().remove("learnedWords").remove("lastWord").apply();adult();}).show());button("🐸 Probar IA (solo adultos)",()->aiTest());resetDay();label("YouTube: "+Math.max(0,4-p.getInt("turns",0))+" turnos disponibles. Restante: "+clock(p.getLong("remaining",1800000))+" | Descanso: "+clock(p.getLong("cooldown",0)-System.currentTimeMillis()),18);label("Límite educativo diario: "+p.getInt("educationMinutes",240)+" minutos",20);button("Cambiar límite educativo",()->editEducationLimit());DevicePolicyManager dm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);boolean owner=dm.isDeviceOwnerApp(getPackageName());label(owner?"Dispositivo administrado":"Modo de prueba: Android todavía permite salir",18);if(owner)button("Activar modo protegido",()->{dm.setLockTaskPackages(new ComponentName(this,Admin.class),new String[]{getPackageName()});startLockTask();home();});button("Salir del modo protegido",()->{try{stopLockTask();}catch(Exception ignored){}startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));});button("Volver",()->home());}
 @Override public void onBackPressed(){if(game)home();else parent();}
 @Override protected void onPause(){if(aiTestOpen||adultOpen){closeAiTest();home();if(voice!=null)voice.stop();}endEducation();super.onPause();}
 @Override protected void onDestroy(){closeAiTest();endEducation();if(voice!=null){voice.stop();voice.shutdown();}super.onDestroy();}
}

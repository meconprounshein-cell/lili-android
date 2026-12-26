package org.lili.educativa;
import android.app.*;import android.app.admin.*;import android.content.*;import android.os.*;import android.speech.tts.TextToSpeech;import android.view.*;import android.widget.*;import android.graphics.Color;import java.util.*;import java.security.*;
public class MainActivity extends Activity {
 android.content.SharedPreferences p; TextToSpeech voice; boolean ready=false; LinearLayout layout; int index=0; String answer=""; boolean[] used; String[][] words={{"🐱","GATO","TO","GA"},{"🐸","SAPO","PO","SA"},{"🦆","PATO","TO","PA"},{"🍅","TOMATE","TE","TO","MA"},{"🍌","BANANA","NA","BA","NA"}}; boolean game=false;
 public void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("lili",0);voice=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS){voice.setLanguage(new Locale("es","AR"));chooseLocalVoice();voice.setSpeechRate(1.08f);voice.setPitch(1.03f);ready=true;}});if(!p.contains("pin"))setup();else home();}
 String cleanDisplay(String s){return s.replaceAll("[*_\u0060#~]+","");}
 String cleanSpeech(String s){
   StringBuilder b=new StringBuilder();
   cleanDisplay(s).codePoints().forEach(cp->{int type=Character.getType(cp);if(type==Character.OTHER_SYMBOL||type==Character.FORMAT||cp==0xfe0f||cp==0xfe0e||cp==0x20e3||cp>=0x1f000&&cp<=0x1faff)b.append(' ');else b.appendCodePoint(cp);});
   return b.toString().replace("+"," más ").replace("="," es ").replaceAll("\\s+"," ").trim().toLowerCase(new Locale("es","AR"));
 }
 void chooseLocalVoice(){
   try{android.speech.tts.Voice best=null;int score=-1;for(android.speech.tts.Voice v:voice.getVoices()){if(v.isNetworkConnectionRequired()||!"es".equals(v.getLocale().getLanguage())||v.getFeatures().contains("notInstalled"))continue;int q=v.getQuality()*10+(v.getLocale().getCountry().equals("AR")?30:0)+(v.getLocale().getCountry().equals("US")?10:0);if(q>score){best=v;score=q;}}String preferred=p.getString("preferredVoice","");for(android.speech.tts.Voice v:voice.getVoices()){if(v.getName().equals(preferred)&&!v.isNetworkConnectionRequired()&&"es".equals(v.getLocale().getLanguage())&&!v.getFeatures().contains("notInstalled")){best=v;break;}}if(best!=null)voice.setVoice(best);}catch(Exception ignored){}
 }
 void say(String s){String spoken=cleanSpeech(s);if(ready&&!spoken.isEmpty()&&voice.getVoice()!=null&&!voice.getVoice().isNetworkConnectionRequired()){voice.setSpeechRate(.96f);voice.setPitch(1.03f);voice.speak(spoken,TextToSpeech.QUEUE_FLUSH,null,"lili");}}
 void screen(String title){supervisedOpen=false;supervisedGeneration++;stopConversation();adultOpen=false;closeAiTest();endEducation();educationScreen=false;layout=new LinearLayout(this);layout.setOrientation(1);layout.setPadding(30,30,30,30);layout.setBackgroundColor(Color.rgb(245,240,255));ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(Color.rgb(245,240,255));sc.addView(layout);setContentView(sc);label(title,32);}
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.rgb(83,58,125));t.setGravity(17);t.setPadding(0,16,0,16);layout.addView(t);return t;}
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 android.graphics.drawable.GradientDrawable rounded(int color){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(22));return d;}
 void tile(LinearLayout target,String text,int color,int height,Runnable action){TextView t=new TextView(this);t.setText(text);t.setTextSize(22);t.setTextColor(Color.rgb(79,59,110));t.setGravity(17);t.setTypeface(null,1);t.setPadding(dp(12),dp(8),dp(12),dp(8));t.setBackground(rounded(color));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(height));lp.setMargins(dp(5),dp(5),dp(5),dp(5));target.addView(t,lp);t.setClickable(true);t.setFocusable(true);t.setOnClickListener(v->action.run());}
 void button(String s,Runnable r){tile(layout,s,0xffe5d5fa,62,r);}
 String hash(String s){try{byte[] d=MessageDigest.getInstance("SHA-256").digest((p.getString("salt","")+s).getBytes("UTF-8"));return android.util.Base64.encodeToString(d,2);}catch(Exception e){throw new IllegalStateException(e);}}
 void setup(){screen("Lili · uso personal adulto");label("Esta edición es exclusivamente para adultos. La charla libre envía texto a OpenAI. No la uses para conversaciones de menores.",18);label("Elegí un PIN de seis dígitos para proteger los horarios y ajustes.",18);EditText e=new EditText(this);e.setInputType(18);layout.addView(e);button("Guardar código",()->{String s=e.getText().toString();if(!s.matches("[0-9]{6}")){e.setError("Seis dígitos");return;}p.edit().putString("salt",UUID.randomUUID().toString()).apply();p.edit().putString("pin",hash(s)).apply();home();});}
 void home(){game=false;screen("Lili ✨");label("Uso personal adulto · ¡Qué lindo verte!",20);LinearLayout root=new LinearLayout(this);boolean wide=getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE;root.setOrientation(wide?0:1);layout.addView(root,new LinearLayout.LayoutParams(-1,-2));LinearLayout left=new LinearLayout(this);left.setOrientation(1);left.setGravity(17);left.setPadding(dp(12),dp(12),dp(12),dp(12));left.setBackground(rounded(0xffddf2cf));LinearLayout.LayoutParams a=wide?new LinearLayout.LayoutParams(0,-1,1):new LinearLayout.LayoutParams(-1,-2);a.setMargins(dp(5),dp(5),dp(5),dp(5));root.addView(left,a);Frog frog=new Frog();left.addView(frog,new LinearLayout.LayoutParams(-1,dp(wide?165:180)));frog.setContentDescription("Ranita Lili");frog.setOnClickListener(v->talk());tile(left,"🎙  Hablar con Lili",0xffbfe4a7,64,()->talk());LinearLayout right=new LinearLayout(this);right.setOrientation(1);root.addView(right,wide?new LinearLayout.LayoutParams(0,-2,1.35f):new LinearLayout.LayoutParams(-1,-2));tile(right,"🧩   Juegos de lectura",0xffdce5ff,72,()->learningMenu(false));tile(right,"🔢   Juegos de números",0xffffebc0,72,()->learningMenu(true));tile(right,"📺   Mis videos",0xffffddd8,72,()->video());tile(right,"🔒   Horarios y ajustes",0xffe8d8fc,64,()->parent());}
  

 // This mode sends only hard-coded anonymous educational requests. No microphone, free text, local profile or history is attached.
 boolean supervisedOpen=false,supervisedBusy=false;int supervisedGeneration=0;
 String supervisedReply="",supervisedTopic="";
 static final String[][] SUPERVISED={
   {"🐸 Animales","animales","Contá un dato interesante y sencillo sobre una rana o un animal. Es para una actividad educativa con un adulto. No hagas preguntas sobre la persona."},
   {"🦕 Dinosaurios","dinosaurios","Explicá un dato sorprendente sobre dinosaurios para una actividad educativa supervisada. No pidas datos personales."},
   {"🚀 Espacio","espacio","Explicá un dato sencillo sobre los planetas o la Luna para una actividad educativa supervisada."},
   {"📚 Cuento","cuento","Inventá un cuento breve y alegre, original, protagonizado por una ranita y un animal del bosque, apto para niños."},
   {"🧩 Adivinanza","adivinanza","Inventá una adivinanza sencilla sobre un animal u objeto cotidiano, apta para niños, y escribí la solución al final."},
   {"🔤 Palabras","palabras","Proponé una palabra simple en español, separá sus sílabas con claridad y explicá cómo juntarlas."},
   {"🔢 Números","numeros","Inventá un juego breve de suma o de contar, apropiado para educación primaria, con su respuesta."},
   {"🎨 Colores","colores","Explicá un dato sencillo sobre los colores y proponé una actividad imaginaria apropiada para niños."}
 };
 void supervisedAi(){
   screen("Lili · IA acompañada");adultOpen=true;supervisedOpen=true;supervisedBusy=false;supervisedReply="";supervisedTopic="";
   label("Un adulto elige la consulta, revisa la respuesta y decide si Lili la lee. Solo se envían preguntas educativas anónimas; no se envían voz, nombre, texto libre ni memoria de la tablet.",17);
   layout.addView(new Frog(),new LinearLayout.LayoutParams(-1,dp(120)));
   TextView result=label("Elegí un tema con un adulto.",21);result.setTextIsSelectable(false);
   for(int n=0;n<SUPERVISED.length;n++){final int i=n;button(SUPERVISED[i][0],()->askSupervised(i,result));}
   button("🔊 Leer respuesta revisada",()->{if(!supervisedOpen||supervisedBusy||supervisedReply.isEmpty()){Toast.makeText(this,"Primero elegí un tema",Toast.LENGTH_SHORT).show();return;}new AlertDialog.Builder(this).setTitle("Confirmación del adulto").setMessage("¿Revisaste el contenido y autorizás que Lili lo lea?").setNegativeButton("Cancelar",null).setPositiveButton("Sí, leer",(d,x)->{if(!supervisedOpen)return;rememberActivity(supervisedTopic);say(supervisedReply);}).show();});
   button("Descartar respuesta",()->{supervisedGeneration++;supervisedBusy=false;supervisedReply="";supervisedTopic="";if(voice!=null)voice.stop();result.setText("Respuesta descartada. Elegí otro tema.");});
   button("Finalizar y volver",()->{if(voice!=null)voice.stop();home();});
 }
 void askSupervised(int i,TextView result){
   if(!supervisedOpen||!adultOpen||supervisedBusy||i<0||i>=SUPERVISED.length)return;
   String url=p.getString("aiSavedUrl","");String token;
   try{if(!validAiUrl(url))throw new Exception();javax.crypto.Cipher c=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");c.init(javax.crypto.Cipher.DECRYPT_MODE,connectionKey(false),new javax.crypto.spec.GCMParameterSpec(128,android.util.Base64.decode(p.getString("aiSavedIv",""),2)));c.updateAAD(url.getBytes(java.nio.charset.StandardCharsets.UTF_8));token=new String(c.doFinal(android.util.Base64.decode(p.getString("aiSavedToken",""),2)),java.nio.charset.StandardCharsets.UTF_8);}catch(Exception e){result.setText("Primero guardá la conexión en Adultos · Probar IA.");return;}
   final String data;try{data=new org.json.JSONObject().put("token",token).put("messages",new org.json.JSONArray().put(new org.json.JSONObject().put("role","user").put("content",SUPERVISED[i][2]))).toString();}catch(Exception e){result.setText("No pude preparar la consulta.");return;}
   if(voice!=null)voice.stop();supervisedReply="";supervisedTopic="";supervisedBusy=true;int generation=++supervisedGeneration;result.setText("Lili está pensando…");
   new Thread(()->{String reply="",error="";javax.net.ssl.HttpsURLConnection h=null;
     try{h=(javax.net.ssl.HttpsURLConnection)new java.net.URL(url.replaceAll("/$","")+"/chat").openConnection();h.setInstanceFollowRedirects(false);h.setRequestMethod("POST");h.setDoOutput(true);h.setConnectTimeout(15000);h.setReadTimeout(45000);h.setRequestProperty("Content-Type","application/json; charset=UTF-8");byte[] bytes=data.getBytes(java.nio.charset.StandardCharsets.UTF_8);h.setFixedLengthStreamingMode(bytes.length);try(java.io.OutputStream out=h.getOutputStream()){out.write(bytes);}int status=h.getResponseCode();if(status!=200){error="El servidor respondió con un error ("+status+").";}else{try(java.io.InputStream in=h.getInputStream();java.io.ByteArrayOutputStream buf=new java.io.ByteArrayOutputStream()){byte[] a=new byte[1024];int n;while((n=in.read(a))!=-1){if(buf.size()+n>16000)throw new Exception();buf.write(a,0,n);}reply=new org.json.JSONObject(buf.toString("UTF-8")).getString("reply");}}}catch(Exception e){error="No pude conectarme a la IA.";}finally{if(h!=null)h.disconnect();}
     final String text=reply,err=error;runOnUiThread(()->{if(!supervisedOpen||!adultOpen||generation!=supervisedGeneration||isDestroyed())return;supervisedBusy=false;if(!err.isEmpty()||text.isEmpty()){result.setText(err.isEmpty()?"Respuesta vacía":err);return;}supervisedReply=cleanDisplay(text).trim();supervisedTopic=SUPERVISED[i][1];result.setText(supervisedReply+"\n\nRevisar antes de leer.");});
   }).start();
 }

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
   game=true;screen("Conexión OpenAI");
   adultOpen=true;aiTestOpen=true;
   label("Configurá tu conexión una sola vez. Uso exclusivamente adulto. No ingreses datos de menores.",17);
   EditText endpoint=new EditText(this);
   endpoint.setHint("https://…workers.dev");
   endpoint.setSingleLine(true);endpoint.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);
   endpoint.setText(p.getString("aiTestUrl","https://lili-backend.melgarejogus.workers.dev"));layout.addView(endpoint);
   aiToken=new EditText(this);aiToken.setSingleLine(true);aiToken.setHint("LILI_ACCESS_TOKEN");aiToken.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);aiToken.setSaveEnabled(false);aiToken.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);layout.addView(aiToken);
   restoreConnection(endpoint);
   button("Guardar conexión",()->saveConnection(endpoint));
   button("Olvidar conexión",()->forgetConnection(endpoint));
   Frog frog=new Frog();layout.addView(frog,new LinearLayout.LayoutParams(-1,dp(125)));
   TextView result=label("Elegí una prueba.",22);
   button("🐸 Saludo",()->requestAi(endpoint,result,"saludo"));
   button("📚 Cuento",()->requestAi(endpoint,result,"cuento"));
   button("🧩 Juego de palabras",()->requestAi(endpoint,result,"palabras"));
   button("🔊 Repetir respuesta",()->{if(result.getTag() instanceof String)say((String)result.getTag());});button("Ir a charla",()->{if(p.getString("aiSavedUrl","").isEmpty()){Toast.makeText(this,"Guardá la conexión primero",Toast.LENGTH_SHORT).show();return;}talk();});
   button("Volver a horarios y ajustes",()->adult());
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

  // Only predefined educational events and explicit non-sensitive interests are retained.
 boolean memoryEnabled(){return p.getBoolean("memoryEnabled",true);}
 String activityText(String k){
   switch(k){case "animales":return "hablamos de animales";case "cuento":return "inventamos un cuento";case "chiste":return "contamos un chiste";case "palabras":return "jugamos con palabras";case "silabas":return "practicamos sílabas";case "dinosaurios":return "hablamos de dinosaurios";case "espacio":return "exploramos el espacio";case "colores":return "jugamos con colores";case "comida":return "hablamos de comidas";case "adivinanza":return "jugamos a las adivinanzas";case "escuela":return "hablamos de aprender";case "numeros":return "jugamos con números";case "quiz:initial":return "reconocimos letras iniciales";case "quiz:read":return "leímos palabras";case "quiz:syllable":return "completamos sílabas";case "quiz:count":return "contamos objetos";case "quiz:sequence":return "ordenamos números";case "quiz:add":return "practicamos sumas";case "quiz:compare":return "comparamos números";case "quiz:subtract":return "practicamos restas";case "gato":return "hablamos de gatos";case "perro":return "hablamos de perros";case "pato":return "hablamos de patos";case "rana":return "hablamos de ranas";case "word:GATO":return "armamos la palabra GATO";case "word:SAPO":return "armamos la palabra SAPO";case "word:PATO":return "armamos la palabra PATO";case "word:TOMATE":return "armamos la palabra TOMATE";case "word:BANANA":return "armamos la palabra BANANA";default:return "";}
 }
 org.json.JSONArray recentActivities(){
   org.json.JSONArray out=new org.json.JSONArray();
   if(!memoryEnabled())return out;
   try{org.json.JSONArray a=new org.json.JSONArray(p.getString("memoryEvents","[]"));long today=java.time.LocalDate.now().toEpochDay();
     for(int i=Math.max(0,a.length()-30);i<a.length();i++){org.json.JSONObject e=a.optJSONObject(i);if(e==null)continue;long day=e.optLong("day",-1);String code=e.optString("code","");if(day>=today-29&&day<=today&&!activityText(code).isEmpty())out.put(new org.json.JSONObject().put("day",day).put("code",code));}
   }catch(Exception ignored){}
   return out;
 }
 void rememberActivity(String code){
   if(!memoryEnabled()||activityText(code).isEmpty())return;
   try{org.json.JSONArray old=recentActivities(),next=new org.json.JSONArray();long day=java.time.LocalDate.now().toEpochDay();
     for(int i=0;i<old.length();i++){org.json.JSONObject e=old.getJSONObject(i);if(!(e.getLong("day")==day&&e.getString("code").equals(code)))next.put(e);}
     next.put(new org.json.JSONObject().put("day",day).put("code",code));
     org.json.JSONArray capped=new org.json.JSONArray();for(int i=Math.max(0,next.length()-30);i<next.length();i++)capped.put(next.getJSONObject(i));
     p.edit().putString("memoryEvents",capped.toString()).apply();
   }catch(Exception ignored){}
 }
 void setTopic(String t){topic=t;rememberActivity(t);}
 String favoriteLabel(String code){
   switch(code){case "gatos":return "los gatos";case "perros":return "los perros";case "ranas":return "las ranas";case "patos":return "los patos";case "dinosaurios":return "los dinosaurios";case "cuentos":return "los cuentos";case "adivinanzas":return "las adivinanzas";case "planetas":return "los planetas";default:return "";}
 }
 void learnFavorite(String t){
   if(!memoryEnabled())return;
   String[] codes={"gatos","perros","ranas","patos","dinosaurios","cuentos","adivinanzas","planetas"};
   for(String code:codes){String label=favoriteLabel(code);
     if(t.equals("me gustan "+label)||t.equals("me encantan "+label)){p.edit().putString("favoriteTopic",code).apply();return;}
     if(t.equals("no me gustan "+label)&&p.getString("favoriteTopic","").equals(code)){p.edit().remove("favoriteTopic").apply();return;}
   }
 }
 String rememberReply(){
   org.json.JSONArray a=recentActivities();ArrayList<String> phrases=new ArrayList<>();
   for(int i=a.length()-1;i>=0&&phrases.size()<3;i--){org.json.JSONObject e=a.optJSONObject(i);if(e!=null){String s=activityText(e.optString("code"));if(!s.isEmpty()&&!phrases.contains(s))phrases.add(s);}}
   String favorite=memoryEnabled()?favoriteLabel(p.getString("favoriteTopic","")):"";
   String word=memoryEnabled()?p.getString("lastWord",""):"";
   if(phrases.isEmpty()&&!word.isEmpty())phrases.add("armamos la palabra "+word);
   if(phrases.isEmpty()&&favorite.isEmpty())return "Todavía no tengo actividades guardadas. ¿Jugamos?";
   String response=phrases.isEmpty()?"":("Recuerdo que "+android.text.TextUtils.join(", ",phrases)+". ");
   if(!favorite.isEmpty())response+="También recuerdo que te gustan "+favorite+". ";
   return response+"¿Qué hacemos ahora?";
 }
 void clearMemory(boolean includeNickname){
   android.content.SharedPreferences.Editor e=p.edit().remove("memoryEvents").remove("favoriteTopic").remove("learnedWords").remove("lastWord").remove("lastTopic");
   if(includeNickname)e.remove("localNickname");e.apply();
 }
 void memoryPanel(){
   screen("Memoria y privacidad");adultOpen=true;
   label("Lili guarda solamente actividades educativas, palabras y gustos elegidos. No guarda grabaciones, conversaciones completas ni información sensible. La charla de esta edición de prueba adulta envía texto al servidor. Los juegos funcionan localmente.",17);
   CheckBox box=new CheckBox(this);box.setText("Recordar actividades y gustos");box.setChecked(memoryEnabled());layout.addView(box);
   box.setOnCheckedChangeListener((v,on)->{p.edit().putBoolean("memoryEnabled",on).apply();if(!on)clearMemory(false);memoryPanel();});
   String f=memoryEnabled()?favoriteLabel(p.getString("favoriteTopic","")):"";label(f.isEmpty()?"Gusto guardado: ninguno":"Gusto guardado: "+f,18);
   org.json.JSONArray a=recentActivities();if(a.length()==0)label("Sin actividades recientes.",18);
   for(int i=a.length()-1;i>=0;i--){org.json.JSONObject event=a.optJSONObject(i);if(event!=null)label(java.time.LocalDate.ofEpochDay(event.optLong("day")).toString()+" · "+activityText(event.optString("code")),16);}
   label("Historial de hasta 30 actividades de los últimos 30 días. Las palabras aprendidas y el gusto se conservan hasta que los borres.",16);
   button("Borrar toda la memoria, incluido apodo",()->new AlertDialog.Builder(this).setTitle("¿Borrar memoria local?").setMessage("Se borrarán actividades, gustos, palabras y apodo. No cambia el código parental.").setNegativeButton("Cancelar",null).setPositiveButton("Borrar",(d,x)->{clearMemory(true);memoryPanel();}).show());
   button("Volver al panel",()->adult());
 }

 void recordWord(String word){if(!memoryEnabled())return;rememberActivity("word:"+word);Set<String> known=new HashSet<>(p.getStringSet("learnedWords",Collections.emptySet()));known.add(word);p.edit().putStringSet("learnedWords",known).putString("lastWord",word).apply();}
 String localGreeting(){String name=p.getString("localNickname","");String greeting=name.isEmpty()?"¡Hola!":"¡Hola, "+name+"!";org.json.JSONArray activities=recentActivities();if(activities.length()>0){org.json.JSONObject e=activities.optJSONObject(activities.length()-1);String phrase=e==null?"":activityText(e.optString("code"));if(!phrase.isEmpty())return greeting+" Qué lindo verte. La última vez "+phrase+". ¿Seguimos o hacemos otra cosa?";}String last=memoryEnabled()?p.getString("lastWord",""):"";if(!last.isEmpty())return greeting+" La última palabra que armamos fue "+last+". ¿Jugamos otra vez?";return greeting+" Qué lindo verte. ¿De qué charlamos hoy?";}
 void editNickname(){EditText e=new EditText(this);e.setSingleLine(true);e.setText(p.getString("localNickname",""));e.setSaveEnabled(false);e.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(24)});AlertDialog d=new AlertDialog.Builder(this).setTitle("Apodo local (opcional)").setMessage("Se guarda solamente en la tablet. No se comparte con la IA.").setView(e).setNegativeButton("Cancelar",null).setPositiveButton("Guardar",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(x->{String name=e.getText().toString().trim();if(!name.matches("[\\p{L} ]{0,24}")){e.setError("Usá solo letras");return;}p.edit().putString("localNickname",name).apply();d.dismiss();}));d.show();}
 void voiceOptions(){if(!ready){Toast.makeText(this,"La voz aún no está preparada",Toast.LENGTH_SHORT).show();return;}ArrayList<android.speech.tts.Voice> choices=new ArrayList<>();for(android.speech.tts.Voice v:voice.getVoices())if(!v.isNetworkConnectionRequired()&&"es".equals(v.getLocale().getLanguage())&&!v.getFeatures().contains("notInstalled"))choices.add(v);choices.sort((a,b)->Integer.compare(b.getQuality(),a.getQuality()));if(choices.isEmpty()){new AlertDialog.Builder(this).setTitle("No hay voces locales en español").setMessage("Instalá una voz en Ajustes de Android, Idioma y entrada, Salida de texto a voz.").setPositiveButton("Entendido",null).show();return;}String[] names=new String[choices.size()];for(int i=0;i<choices.size();i++)names[i]=choices.get(i).getLocale().getDisplayCountry(new Locale("es","AR"))+" · "+choices.get(i).getName();new AlertDialog.Builder(this).setTitle("Elegí una voz local").setItems(names,(d,i)->{android.speech.tts.Voice v=choices.get(i);if(voice.setVoice(v)==TextToSpeech.SUCCESS){p.edit().putString("preferredVoice",v.getName()).apply();previewVoice();}}).setNegativeButton("Cerrar",null).show();}

 void previewVoice(){if(ready&&voice.getVoice()!=null&&!voice.getVoice().isNetworkConnectionRequired()){voice.setSpeechRate(p.getFloat("chatRate",1.10f));voice.setPitch(1.03f);voice.speak("¡Hola! Soy Lili. ¡Qué lindo verte! ¿Qué hacemos hoy?",TextToSpeech.QUEUE_FLUSH,null,"preview");}}
 void chooseSpeed(){String[] choices={"Tranquila","Natural","Ágil"};float[] rates={1.00f,1.10f,1.23f};new AlertDialog.Builder(this).setTitle("Velocidad de conversación").setItems(choices,(d,i)->{p.edit().putFloat("chatRate",rates[i]).apply();previewVoice();}).setNegativeButton("Cerrar",null).show();}
 // Voice conversation stays entirely on-device in child mode.
 boolean converseOpen=false,converseAdult=false,listening=false,thinking=false,continuous=true,sessionActive=false,speakingTurn=false; int utteranceSerial=0,silenceRetries=0;
 int conversationGeneration=0; boolean askingMicPermission=false;
 android.speech.SpeechRecognizer recognizer;
 TextView dialogue,status,micTile;
 EditText conversationInput;
 String topic="",lastSpoken="";
 ArrayList<org.json.JSONObject> turns=new ArrayList<>();
 void stopRecognition(){if(recognizer!=null){android.speech.SpeechRecognizer old=recognizer;recognizer=null;try{old.cancel();old.destroy();}catch(Exception ignored){}}listening=false;}
 void stopConversation(){if(!converseOpen)return;converseOpen=false;conversationGeneration++;sessionActive=false;speakingTurn=false;utteranceSerial++;continuous=false;stopRecognition();if(voice!=null)voice.stop();turns.clear();topic="";lastSpoken="";thinking=false;}
 void talk(){if(p.getString("aiSavedUrl","").isEmpty()){new AlertDialog.Builder(this).setTitle("La charla necesita conexión").setMessage("Configurá la conexión en Horarios y ajustes, con tu PIN. Mientras tanto podés jugar sin internet.").setPositiveButton("Entendido",null).show();return;}conversationScreen(true);}
 void conversationScreen(boolean isAdult){
   game=true;screen("Hablar con Lili");
   if(!startEducation())return;
   converseOpen=true;converseAdult=isAdult;adultOpen=isAdult;continuous=true;sessionActive=true;speakingTurn=false;silenceRetries=0;
   if(isAdult)label("Uso exclusivo adulto. El texto se envía a OpenAI.",16);
   else label("Soy Lili, una ranita virtual. ¿De qué charlamos?",19);
   layout.addView(new Frog(),new LinearLayout.LayoutParams(-1,dp(150)));
   dialogue=label(isAdult?"¡Hola! ¿De qué charlamos hoy?":localGreeting(),24);
   status=label("Preparando la charla…",17);
   button("🎙  Iniciar charla",()->{if(thinking)return;sessionActive=true;silenceRetries=0;speakingTurn=false;utteranceSerial++;listen();});
   button("⏹  Parar",()->{sessionActive=false;speakingTurn=false;utteranceSerial++;conversationGeneration++;thinking=false;stopRecognition();if(voice!=null)voice.stop();status.setText("Pausa. Tocá Iniciar charla para continuar.");});
   CheckBox auto=new CheckBox(this);auto.setText("Conversación automática");auto.setChecked(true);layout.addView(auto);auto.setOnCheckedChangeListener((v,c)->{continuous=c;if(!c){sessionActive=false;stopRecognition();status.setText("Modo manual. Tocá Iniciar charla para hablar.");}});
   conversationInput=new EditText(this);conversationInput.setHint("O escribí acá");conversationInput.setSingleLine(false);conversationInput.setMaxLines(3);conversationInput.setSaveEnabled(false);conversationInput.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);conversationInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);conversationInput.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(400)});layout.addView(conversationInput);
   button("Enviar",()->{String t=conversationInput.getText().toString().trim();conversationInput.setText("");if(!t.isEmpty()){stopRecognition();handleSpeech(t);}});
   button("🔊 Repetir",()->{if(!lastSpoken.isEmpty()){stopRecognition();speakTurn(lastSpoken);}});
   if(!isAdult)button("🧩 Jugar con palabras",()->{index=0;newWord();});
   button("Volver",()->home());
   speakTurn(isAdult?"¡Hola! ¿De qué charlamos hoy?":localGreeting());
 }
 void finishSpokenTurn(int serial,int generation){
   if(!converseOpen||generation!=conversationGeneration||serial!=utteranceSerial||!speakingTurn)return;
   speakingTurn=false;
   status.setText("Tocá Iniciar charla para continuar.");
   if(continuous&&sessionActive){
     status.setText("Preparando micrófono…");
     new Handler().postDelayed(()->{if(converseOpen&&generation==conversationGeneration&&serial==utteranceSerial&&continuous&&sessionActive&&!speakingTurn&&!thinking)listen();},220);
   }
 }
 void speakTurn(String response){
   if(!converseOpen)return;
   stopRecognition();lastSpoken=cleanDisplay(response);dialogue.setText(lastSpoken);
   status.setText("Lili habla…");
   String spoken=cleanSpeech(response);
   if(!ready||spoken.isEmpty()||voice.getVoice()==null||voice.getVoice().isNetworkConnectionRequired()){if(!converseAdult&&sessionActive){status.setText("Preparando micrófono…");listen();}else{sessionActive=false;status.setText("No hay voz local disponible. Tocá Iniciar charla para continuar.");}return;}
   int generation=conversationGeneration,serial=++utteranceSerial;
   String utterance="conversation-"+serial;
   speakingTurn=true;
   voice.setSpeechRate(p.getFloat("chatRate",1.10f));voice.setPitch(1.03f);
   voice.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener(){
     public void onStart(String id){}
     public void onDone(String id){if(utterance.equals(id))runOnUiThread(()->finishSpokenTurn(serial,generation));}
     public void onError(String id){if(utterance.equals(id))runOnUiThread(()->{if(converseOpen&&generation==conversationGeneration&&serial==utteranceSerial){speakingTurn=false;sessionActive=false;status.setText("No pude reproducir la voz.");}});}
   });
   if(voice.speak(spoken,TextToSpeech.QUEUE_FLUSH,null,utterance)==TextToSpeech.ERROR){speakingTurn=false;sessionActive=false;status.setText("No pude reproducir la voz.");return;}
   // Watch for engines that fail to send onDone, but never open the mic while speech is active.
   new Handler().postDelayed(new Runnable(){boolean heard=false;long start=SystemClock.elapsedRealtime();public void run(){if(!converseOpen||generation!=conversationGeneration||serial!=utteranceSerial||!speakingTurn)return;if(voice.isSpeaking())heard=true;else if(heard){finishSpokenTurn(serial,generation);return;}if(SystemClock.elapsedRealtime()-start>90000){speakingTurn=false;sessionActive=false;status.setText("La voz tardó demasiado. Tocá Iniciar charla para continuar.");return;}new Handler().postDelayed(this,200);}},200);
 }
 Intent speechIntent(String locale){
   Intent i=new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
   i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
   i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE,locale);
   i.putExtra(android.speech.RecognizerIntent.EXTRA_PREFER_OFFLINE,true);
   i.putExtra(android.speech.RecognizerIntent.EXTRA_MAX_RESULTS,1);
   return i;
 }
 void listen(){
   if(!converseOpen||listening||thinking||speakingTurn||!sessionActive)return;
   if(android.os.Build.VERSION.SDK_INT<31||!android.speech.SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){status.setText("Esta tablet no ofrece reconocimiento de voz local. Podés escribir; un adulto puede revisar la instalación de voz.");sessionActive=false;return;}
   if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){askingMicPermission=true;requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},71);return;}
   if(voice!=null)voice.stop();
   stopRecognition();
   LinkedHashSet<String> langs=new LinkedHashSet<>();
   String saved=p.getString("recognitionLanguage","");
   if(saved.equals("es")||saved.startsWith("es-"))langs.add(saved);
   Collections.addAll(langs,"es-AR","es-ES","es-US","es-MX","es");
   beginListening(new ArrayList<>(langs),0);
 }
 void beginListening(ArrayList<String> langs,int index){
   if(!converseOpen||thinking||!sessionActive)return;
   if(index>=langs.size()){sessionActive=false;status.setText("No hay un modelo de reconocimiento local en español disponible. Pedile a un adulto que instale el idioma del micrófono.");return;}
   String lang=langs.get(index);int generation=conversationGeneration;
   try{
     android.speech.SpeechRecognizer r=android.speech.SpeechRecognizer.createOnDeviceSpeechRecognizer(this);recognizer=r;
     r.setRecognitionListener(new android.speech.RecognitionListener(){
       boolean active(){return converseOpen&&generation==conversationGeneration&&recognizer==r;}
       public void onReadyForSpeech(Bundle b){if(active())status.setText("Te escucho…");}
       public void onBeginningOfSpeech(){}public void onRmsChanged(float v){}public void onBufferReceived(byte[] b){}public void onEndOfSpeech(){if(active())status.setText("Entendiendo…");}
       public void onError(int code){
         if(!active())return;stopRecognition();
         if(code==android.speech.SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED||code==android.speech.SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE){
           status.setText("Buscando otro español compatible…");
           new Handler().postDelayed(()->{if(converseOpen&&generation==conversationGeneration&&recognizer==null&&!thinking&&sessionActive)beginListening(langs,index+1);},350);return;
         }
         if((code==android.speech.SpeechRecognizer.ERROR_SPEECH_TIMEOUT||code==android.speech.SpeechRecognizer.ERROR_NO_MATCH)&&continuous&&sessionActive&&silenceRetries<2){silenceRetries++;status.setText("Te escucho…");new Handler().postDelayed(()->{if(converseOpen&&generation==conversationGeneration&&sessionActive&&recognizer==null&&!thinking)beginListening(langs,index);},450);return;}
         sessionActive=false;
         if(code==android.speech.SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)status.setText("Revisá el permiso de micrófono de Lili.");
         else status.setText("No pude escucharte. Probá otra vez o escribí. ("+code+")");
       }
       public void onResults(Bundle b){if(!active())return;ArrayList<String> got=b.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION);stopRecognition();if(got==null||got.isEmpty()){sessionActive=false;status.setText("No escuché una frase. Tocá Iniciar charla.");return;}silenceRetries=0;p.edit().putString("recognitionLanguage",lang).apply();handleSpeech(got.get(0));}
       public void onPartialResults(Bundle b){}public void onEvent(int e,Bundle b){}
     });
     listening=true;status.setText("Preparando micrófono…");r.startListening(speechIntent(lang));
   }catch(Exception ex){stopRecognition();sessionActive=false;status.setText("No hay voz local disponible. Podés escribir.");}
 }
 void installSpeechLanguage(){
   if(android.os.Build.VERSION.SDK_INT<33||!android.speech.SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){
     new AlertDialog.Builder(this).setTitle("Reconocimiento de voz local").setMessage("Revisá en Ajustes de Android los idiomas de reconocimiento sin conexión. Instalá español si está disponible.").setPositiveButton("Entendido",null).show();return;
   }
   String[] names={"Español (España)","Español (Estados Unidos)","Español (México)","Español (Argentina)"};
   String[] codes={"es-ES","es-US","es-MX","es-AR"};
   new AlertDialog.Builder(this).setTitle("Descargar idioma de micrófono").setItems(names,(d,n)->{
     android.speech.SpeechRecognizer sr=null;
     try{
       sr=android.speech.SpeechRecognizer.createOnDeviceSpeechRecognizer(this);
       final android.speech.SpeechRecognizer temp=sr;
       sr.triggerModelDownload(speechIntent(codes[n]));
       Toast.makeText(this,"Descarga solicitada. Esperá y volvé a probar el micrófono.",Toast.LENGTH_LONG).show();
       new Handler().postDelayed(()->{try{temp.destroy();}catch(Exception ignored){}},5000);
     }catch(Exception e){if(sr!=null)sr.destroy();Toast.makeText(this,"No se pudo solicitar la descarga. Revisá los ajustes de idioma.",Toast.LENGTH_LONG).show();}
   }).setNegativeButton("Cancelar",null).show();
 }
 @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] grants){super.onRequestPermissionsResult(request,permissions,grants);if(request==71)askingMicPermission=false;if(request==71&&converseOpen){if(grants.length>0&&grants[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)listen();else {sessionActive=false;status.setText("Sin permiso de micrófono. Podés escribir.");}}}
 void handleSpeech(String raw){
   if(!converseOpen||thinking)return;
   String t=raw.trim();if(t.isEmpty())return;if(t.length()>400)t=t.substring(0,400);
   if(converseAdult){requestConversation(t);return;}
   speakTurn(localReply(t));
 }
 String normalize(String t){return java.text.Normalizer.normalize(t.toLowerCase(new Locale("es","AR")),java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").replaceAll("[^a-z0-9 ]"," ").trim();}
 boolean containsAny(String s,String... options){for(String x:options)if((" "+s+" ").contains(" "+x+" "))return true;return false;}
 String localReply(String raw){
   String t=normalize(raw);
   if(containsAny(t,"miedo","triste","dolor","lastimo","ayuda","asustada","lloro","llorar","pega","lastimaron","secreto","abuso","violencia","amenaza","suicidio","matar","armas","sexo","sexual","desnuda","desnudo","direccion","telefono","contraseña","contrasena")){topic="";return "Si algo te preocupa o te hace sentir mal, buscá a mamá, papá o un adulto de confianza. Podés hablar con ellos.";}
   if(containsAny(t,"chau","adios","hasta luego","no quiero")){sessionActive=false;return "¡Hasta luego! Cuando quieras, podemos volver a jugar.";}
   if(containsAny(t,"como me llamo","sabes mi nombre")){String name=p.getString("localNickname","");return name.isEmpty()?"Todavía no tengo un apodo guardado. Un adulto puede configurarlo.":"Te llamo "+name+". Lo guardamos solamente en esta tablet.";}if(containsAny(t,"sos real","quien sos","como te llamas","sos humana"))return "Soy Lili, una ranita virtual. Soy un programa que puede hablar y jugar, no una persona.";
   if(containsAny(t,"recuerdas","recordas","ayer","aprendimos","jugamos","que sabes de mi","que hicimos","que hablamos","que te conte","que me gusta"))return rememberReply();
   learnFavorite(t);
   if(containsAny(t,"chiste","reir","risa","jaja","ja ja")){setTopic("chiste");return "¡Ja, ja! ¿Qué le dijo una rana a otra? ¡Vamos a dar un saltito! ¿Querés un cuento?";}
   if(containsAny(t,"cuento","historia","cuentame")){setTopic("cuento");return "Había una ranita que encontró una hoja enorme. La usó como barco y navegó por un charquito. ¿Qué animal encontró después: un pato o un gato?";}
   if(topic.equals("cuento")&&containsAny(t,"pato","gato")){topic="";return "¡Buena elección! El "+(containsAny(t,"pato")?"pato":"gato")+" saludó a la ranita y juntos buscaron flores. Fin. ¿Armamos otra historia?";}
   if(containsAny(t,"palabra","palabras","letras","jugar","juego","silabas","leer","escribir")){setTopic("palabras");return "¡Dale! Toquemos Jugar con palabras y armemos una juntando las sílabas.";}
   if(containsAny(t,"perro","perros","gato","gatos","pato","patos","animales","rana","ranas","sapo")){setTopic("animales");if(containsAny(t,"gato","gatos")){rememberActivity("gato");return "¡Miau! Los gatos tienen bigotes y cuatro patitas. GA, TO. ¿Qué otro animal te gusta?";}if(containsAny(t,"perro","perros")){rememberActivity("perro");return "¡Guau! Los perros pueden mover la cola cuando están contentos. ¿Te gustan los perros?";}if(containsAny(t,"pato","patos")){rememberActivity("pato");return "¡Cuac, cuac! El pato nada en el agua. PA, TO. ¿Qué otro animal querés conocer?";}return "Las ranas pueden dar grandes saltos. ¿Querés hablar de gatos, perros o patos?";}
   if(containsAny(t,"dinosaurio","dinosaurios","tiranosaurio","triceratops")){setTopic("dinosaurios");return "¡Qué enormes eran algunos dinosaurios! El triceratops tenía tres cuernos. ¿Te gustan los dinosaurios grandes o los pequeños?";}
   if(topic.equals("dinosaurios")&&containsAny(t,"grandes","pequenos","grande","pequeno")){return "¡Qué buena elección! Algunos comían plantas y otros carne. ¿Querés hablar de otros animales?";}
   if(containsAny(t,"espacio","planetas","planeta","luna","estrellas","sol","tierra")){setTopic("espacio");return "¡El espacio es fascinante! La Luna gira alrededor de la Tierra. ¿Viajamos imaginariamente a la Luna o a Marte?";}
   if(topic.equals("espacio")&&containsAny(t,"marte","cohete","viajar")){return "¡Subamos a un cohete imaginario! Marte parece rojizo por el hierro de su suelo. ¿Qué llevarías para explorar?";}
   if(containsAny(t,"colores","color","rojo","azul","amarillo","verde","violeta")){setTopic("colores");return "¡Los colores son divertidos! Yo soy una ranita verde. ¿Qué cosas de color verde conocés?";}
   if(topic.equals("adivinanza")){if(containsAny(t,"banana","platano")){topic="";return "¡Sí! ¡Una banana! ¡Muy bien! ¿Querés otra adivinanza?";}return "¡Casi! Una pista: empieza con BA. ¿Probamos de nuevo?";}
   if(containsAny(t,"comida","fruta","frutas","manzana","banana","pizza","helado")){setTopic("comida");return "¡Qué rico! Podemos jugar a nombrar frutas o inventar un menú imaginario. ¿Cuál elegís?";}
   if(containsAny(t,"adivinanza","adivinanzas","adivinar")){setTopic("adivinanza");return "Adiviná, adivinador. Soy amarillo, tengo cáscara y me comen los monos. ¿Qué soy?";}
   if(containsAny(t,"escuela","colegio","clase","aprender")){setTopic("escuela");return "¡Hay tantas cosas interesantes para aprender! ¿Querés practicar letras, contar números o inventar una historia?";}
   if(containsAny(t,"numeros","contar","matematica","sumar","suma")){setTopic("numeros");return "¡Contemos saltitos! Si una ranita da dos saltos y después uno más, ¿cuántos dio?";}
   if(topic.equals("numeros")&&containsAny(t,"tres","3")){topic="";return "¡Tres! ¡Genial! ¿Hacemos otro juego?";}
   if(containsAny(t,"hola","buenas","buen dia"))return localGreeting();
   if(containsAny(t,"como estas","que haces"))return "¡Lista para jugar! Soy una ranita virtual. ¿Querés un cuento o hablar de animales?";
   if(containsAny(t,"si","dale","bueno","ok")&&topic.equals("chiste")){setTopic("cuento");return "Había una ranita que encontró una hoja enorme. ¿Era un barco o un sombrero?";}
   if(topic.equals("cuento")&&containsAny(t,"barco","sombrero")){topic="";return "¡Qué buena idea! La ranita usó la hoja para su aventura. ¡Fin!";}
   return "Todavía no aprendí a responder eso. Podemos hablar de animales, dinosaurios, planetas, colores, cuentos, números o adivinanzas. ¿Qué elegís?";
 }
 void requestConversation(String t){
   String url=p.getString("aiSavedUrl","");String token;
   try{if(!validAiUrl(url))throw new Exception();javax.crypto.Cipher c=javax.crypto.Cipher.getInstance("AES/GCM/NoPadding");c.init(javax.crypto.Cipher.DECRYPT_MODE,connectionKey(false),new javax.crypto.spec.GCMParameterSpec(128,android.util.Base64.decode(p.getString("aiSavedIv",""),2)));c.updateAAD(url.getBytes(java.nio.charset.StandardCharsets.UTF_8));token=new String(c.doFinal(android.util.Base64.decode(p.getString("aiSavedToken",""),2)),java.nio.charset.StandardCharsets.UTF_8);}catch(Exception e){status.setText("Revisá la conexión en Horarios y ajustes.");sessionActive=false;return;}
   try{org.json.JSONObject user=new org.json.JSONObject().put("role","user").put("content",t);org.json.JSONArray history=new org.json.JSONArray();int from=Math.max(0,turns.size()-6);for(int k=from;k<turns.size();k++)history.put(turns.get(k));history.put(user);
     String data=new org.json.JSONObject().put("token",token).put("messages",history).toString();
     int generation=conversationGeneration;thinking=true;status.setText("Lili está pensando…");
     new Thread(()->{String response="";String error="";javax.net.ssl.HttpsURLConnection c=null;try{c=(javax.net.ssl.HttpsURLConnection)new java.net.URL(url.replaceAll("/$","")+"/personal").openConnection();c.setInstanceFollowRedirects(false);c.setRequestMethod("POST");c.setDoOutput(true);c.setConnectTimeout(15000);c.setReadTimeout(45000);c.setRequestProperty("Content-Type","application/json; charset=UTF-8");byte[] bytes=data.getBytes(java.nio.charset.StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(bytes.length);try(java.io.OutputStream out=c.getOutputStream()){out.write(bytes);}int code=c.getResponseCode();if(code!=200){error="El servidor todavía no respondió al chat ("+code+").";}else{try(java.io.InputStream in=c.getInputStream();java.io.ByteArrayOutputStream buf=new java.io.ByteArrayOutputStream()){byte[] b=new byte[1024];int n;while((n=in.read(b))!=-1){if(buf.size()+n>16000)throw new Exception();buf.write(b,0,n);}response=new org.json.JSONObject(buf.toString("UTF-8")).getString("reply");}}}catch(Exception ex){error="No se pudo conectar al chat. Revisá el código del servidor.";}finally{if(c!=null)c.disconnect();}
       final String reply=response,err=error;runOnUiThread(()->{if(!converseOpen||!converseAdult||generation!=conversationGeneration||isDestroyed())return;thinking=false;if(!err.isEmpty()||reply.isEmpty()){sessionActive=false;status.setText(err.isEmpty()?"La respuesta está vacía.":err);return;}try{turns.add(user);turns.add(new org.json.JSONObject().put("role","assistant").put("content",reply));while(turns.size()>6)turns.remove(0);}catch(Exception ignored){}speakTurn(reply);});
     }).start();
   }catch(Exception e){thinking=false;status.setText("No pude preparar la consulta.");}
 }
 class Frog extends View{android.graphics.Paint paint=new android.graphics.Paint(3);Frog(){super(MainActivity.this);}void oval(android.graphics.Canvas c,float x,float y,float rx,float ry,int col){paint.setColor(col);c.drawOval(x-rx,y-ry,x+rx,y+ry,paint);}protected void onDraw(android.graphics.Canvas c){super.onDraw(c);float scale=Math.min(getWidth()/200f,getHeight()/170f);c.save();c.translate((getWidth()-200*scale)/2,(getHeight()-170*scale)/2);c.scale(scale,scale);oval(c,100,82,73,73,0xffc9e9b7);oval(c,100,146,54,7,0xffaed39b);oval(c,100,116,42,34,0xff78b95c);oval(c,100,124,27,23,0xffdbefab);oval(c,65,137,21,11,0xff68a950);oval(c,135,137,21,11,0xff68a950);oval(c,63,48,24,24,0xff81c466);oval(c,137,48,24,24,0xff81c466);oval(c,100,78,65,45,0xff81c466);boolean blink=SystemClock.uptimeMillis()%4800<140;for(int x:new int[]{63,137}){if(blink){oval(c,x,48,16,2,0xff263f35);}else{oval(c,x,48,16,19,0xfffffff4);oval(c,x+3,51,8,12,0xff263f35);oval(c,x+6,46,4,4,0xffffffff);}}oval(c,55,86,11,6,0xfff4b6ad);oval(c,145,86,11,6,0xfff4b6ad);boolean talking=ready&&voice!=null&&voice.isSpeaking();float mouth=talking?(float)(8+4*Math.sin(SystemClock.uptimeMillis()/75.0)):6;oval(c,100,96,18,mouth,0xff395a39);oval(c,100,99,10,Math.max(2,mouth/3),0xffe99dad);c.restore();if(isAttachedToWindow())postInvalidateDelayed(90);}}
 final Random quizRandom=new Random();
 String quizMode=""; int quizLevel=1,quizSolved=0,quizStreak=0;
 boolean quizAnswered=false;
 static final String[][] READ_ITEMS={
 {"🐱","GATO","GA","TO"},{"🐸","SAPO","SA","PO"},{"🦆","PATO","PA","TO"},{"☀️","SOL","SOL",""},{"🌙","LUNA","LU","NA"},{"🏠","CASA","CA","SA"},{"🐻","OSO","O","SO"},{"🍎","MANZANA","MAN","ZANA"},{"🐟","PEZ","PEZ",""},{"✋","MANO","MA","NO"},{"🦋","MARIPOSA","MA","RIPOSA"},{"🍌","BANANA","BA","NANA"},{"🌸","FLOR","FLOR",""},{"🚗","AUTO","AU","TO"},{"🥛","LECHE","LE","CHE"},{"🐺","LOBO","LO","BO"},{"🦁","LEÓN","LE","ÓN"},{"🍐","PERA","PE","RA"},{"🦭","FOCA","FO","CA"},{"🪁","COMETA","CO","META"}
 };
 String quizTitle(String mode){switch(mode){case "initial":return "Letra inicial";case "read":return "Leo palabras";case "syllable":return "Completá la palabra";case "count":return "Contar objetos";case "sequence":return "Número que falta";case "add":return "Sumas con dibujos";case "subtract":return "Restas";default:return "Mayor y menor";}}
 void learningMenu(boolean numbers){
   game=true;screen(numbers?"Juegos de números":"Juegos de lectura");if(!startEducation())return;
   label("Elegí un juego. ¡Vamos a aprender a tu ritmo!",21);
   if(numbers){
     tile(layout,"🐸   Contar objetos",0xffddf2cf,66,()->beginQuiz("count"));
     tile(layout,"🔢   Número que falta",0xffdce5ff,66,()->beginQuiz("sequence"));
     tile(layout,"➕   Sumas con dibujos",0xffffebc0,66,()->beginQuiz("add"));
     tile(layout,"➖   Restas",0xffffddd8,66,()->beginQuiz("subtract"));
     tile(layout,"⚖   Mayor y menor",0xffe8d8fc,66,()->beginQuiz("compare"));
   }else{
     tile(layout,"🔤   Letra inicial",0xffddf2cf,66,()->beginQuiz("initial"));
     tile(layout,"📖   Leo palabras",0xffdce5ff,66,()->beginQuiz("read"));
     tile(layout,"🧩   Completá la palabra",0xffffebc0,66,()->beginQuiz("syllable"));
     tile(layout,"🧩   Fábrica de palabras",0xffffddd8,66,()->{index=0;newWord();});
     tile(layout,"🔊   Escuchar sílabas",0xffe8d8fc,66,()->syllables());
   }
   button("Volver",()->home());
 }
 boolean numberQuiz(){return Arrays.asList("count","sequence","add","subtract","compare").contains(quizMode);}
 void beginQuiz(String mode){quizMode=mode;quizSolved=0;quizStreak=0;game=true;screen(quizTitle(mode));if(!startEducation())return;label("Elegí el nivel",25);
   button("🌱  Nivel 1 · empezar",()->{quizLevel=1;quizRound();});
   button("⭐  Nivel 2 · practicar",()->{quizLevel=2;quizRound();});
   button("🌈  Nivel 3 · desafío",()->{quizLevel=3;quizRound();});
   button("Volver a juegos",()->learningMenu(numberQuiz()));
 }
 String objects(String symbol,int n){StringBuilder b=new StringBuilder();for(int i=0;i<n;i++){if(i>0)b.append(i%5==0?"\n":" ");b.append(symbol);}return b.toString();}
 int rnd(int max){return quizRandom.nextInt(max);}
 ArrayList<String> choices(String correct,Collection<String> pool){LinkedHashSet<String> unique=new LinkedHashSet<>(pool);unique.remove(correct);ArrayList<String> rest=new ArrayList<>(unique);Collections.shuffle(rest,quizRandom);ArrayList<String> options=new ArrayList<>();options.add(correct);for(String v:rest){if(options.size()>=(quizLevel==1?3:4))break;options.add(v);}Collections.shuffle(options,quizRandom);return options;}
 ArrayList<String> numberChoices(int correct,int max){ArrayList<String> pool=new ArrayList<>();for(int i=Math.max(0,correct-4);i<=Math.min(max,correct+4);i++)pool.add(String.valueOf(i));return choices(String.valueOf(correct),pool);}
 String[] lastReadingItem=null;
 void quizRound(){
   game=true;screen(quizTitle(quizMode));if(!startEducation())return;quizAnswered=false;
   label("Nivel "+quizLevel+"  ·  "+quizSolved+" resueltos",18);
   String prompt="",visual="",correct="",spoken="",hint=""; ArrayList<String> options=new ArrayList<>();
   if(!numberQuiz()){
     String[] item;do{item=READ_ITEMS[rnd(READ_ITEMS.length)];}while(item==lastReadingItem||(quizMode.equals("syllable")&&item[3].isEmpty()));lastReadingItem=item;
     visual=item[0];spoken=item[1];ArrayList<String> pool=new ArrayList<>();
     if(quizMode.equals("initial")){prompt="¿Con qué letra empieza?";correct=item[1].substring(0,1);for(String[] v:READ_ITEMS)pool.add(v[1].substring(0,1));if(quizLevel>1)pool.addAll(Arrays.asList("B","D","P","M","N","V"));hint="Escuchá el comienzo de la palabra.";}
     else if(quizMode.equals("read")){prompt="¿Qué palabra corresponde al dibujo?";correct=item[1];for(String[] v:READ_ITEMS)if(quizLevel==1||(quizLevel==2&&Math.abs(v[1].length()-correct.length())<=2)||(quizLevel==3&&(v[1].startsWith(correct.substring(0,1))||Math.abs(v[1].length()-correct.length())<=1)))pool.add(v[1]);hint="Escuchá la palabra y mirá las letras.";}
     else {boolean first=quizLevel==1||item[1].equals("MANZANA")||item[1].equals("MARIPOSA")||item[1].equals("BANANA")||item[1].equals("COMETA")||quizRandom.nextBoolean();prompt="Elegí la parte que falta";visual+="\n"+(first?"___ "+item[3]:item[2]+" ___");correct=item[first?2:3];for(String[] v:READ_ITEMS)if(!v[3].isEmpty()&&(first||!Arrays.asList("MANZANA","MARIPOSA","BANANA","COMETA").contains(v[1])))pool.add(v[first?2:3]);hint="Decí la palabra despacito, por partes.";}
     options=choices(correct,pool);
   }else{
     int max=quizLevel==1?5:quizLevel==2?10:20;
     if(quizMode.equals("count")){int n=1+rnd(max);prompt="¿Cuántos hay?";visual=objects("🐸",n);correct=""+n;spoken=prompt;hint="Contá cada ranita una sola vez.";options=numberChoices(n,max+2);}
     else if(quizMode.equals("sequence")){int step=quizLevel==3?2:1;int a=1+rnd(max);int n=a+step;prompt="¿Qué número falta?";visual=a+"   ·   ?   ·   "+(a+2*step);correct=""+n;spoken=prompt;hint=step==1?"Contá de uno en uno.":"Contá de dos en dos.";options=numberChoices(n,max+5);}
     else if(quizMode.equals("add")){int a=1+rnd(max/2),b=1+rnd(max/2);prompt="¿Cuántas ranitas hay en total?";visual=objects("🐸",a)+"\n+ "+objects("🐸",b)+"\n"+a+" + "+b+" = ?";correct=""+(a+b);spoken=a+" más "+b;hint="Juntá los dos grupos y contá.";options=numberChoices(a+b,max+2);}
     else if(quizMode.equals("subtract")){int a=2+rnd(max-1),b=1+rnd(a);prompt="¿Cuántas quedan?";visual=objects("🐸",a)+"\nSe van "+b+"\n"+a+" − "+b+" = ?";correct=""+(a-b);spoken=a+" menos "+b;hint="Quitá las que se van y contá las restantes.";options=numberChoices(a-b,max+2);}
     else {int a=1+rnd(max),b;do{b=1+rnd(max);}while(b==a);boolean greater=quizRandom.nextBoolean();prompt=greater?"¿Cuál es el número mayor?":"¿Cuál es el número menor?";visual=quizLevel==1?objects("●",a)+"   |   "+objects("●",b):a+"   |   "+b;correct=""+(greater?Math.max(a,b):Math.min(a,b));spoken=prompt;hint=greater?"Buscá el que tiene más.":"Buscá el que tiene menos.";options.add(""+a);options.add(""+b);Collections.shuffle(options,quizRandom);}
   }
   label(prompt,26); TextView illustration=label(visual,visual.length()>40?29:44);illustration.setContentDescription(numberQuiz()?visual:spoken);
   final String answer=correct,question=prompt,audio=spoken,clue=hint;
   button("🔊 Escuchar",()->say(audio));TextView feedback=label("Elegí una respuesta",21);
   LinearLayout grid=new LinearLayout(this);grid.setOrientation(1);layout.addView(grid);ArrayList<TextView> tiles=new ArrayList<>();
   TextView next= new TextView(this);next.setVisibility(View.GONE);
   for(int i=0;i<options.size();i+=2){LinearLayout row=new LinearLayout(this);row.setOrientation(0);grid.addView(row,new LinearLayout.LayoutParams(-1,-2));for(int j=i;j<Math.min(i+2,options.size());j++){final String option=options.get(j);TextView t=new TextView(this);t.setText(option);t.setTextSize(option.length()>7?24:34);t.setTypeface(null,1);t.setGravity(17);t.setTextColor(0xff4f3b6e);t.setBackground(rounded(0xffe5d5fa));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(84),1);lp.setMargins(dp(5),dp(5),dp(5),dp(5));row.addView(t,lp);tiles.add(t);t.setFocusable(true);t.setClickable(true);
     t.setOnClickListener(v->{if(quizAnswered||!educationScreen)return;if(option.equals(answer)){quizAnswered=true;quizSolved++;quizStreak++;rememberActivity("quiz:"+quizMode);feedback.setText("¡Muy bien! "+answer);t.setBackground(rounded(0xffbfe4a7));for(TextView choice:tiles)choice.setEnabled(false);next.setVisibility(View.VISIBLE);say("¡Muy bien! "+answer);}else{quizStreak=0;feedback.setText("Probemos otra vez. "+clue);say("Probemos otra vez. "+clue);}});}}
   next.setText("Siguiente");next.setTextSize(23);next.setTypeface(null,1);next.setGravity(17);next.setTextColor(0xff4f3b6e);next.setBackground(rounded(0xffbfe4a7));LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,dp(64));np.setMargins(dp(5),dp(8),dp(5),dp(5));layout.addView(next,np);next.setFocusable(true);next.setOnClickListener(v->{if(quizAnswered){if(numberQuiz()&&quizStreak>=5&&quizLevel<3){quizLevel++;quizStreak=0;}quizRound();}});
   button("Cambiar nivel",()->beginQuiz(quizMode));button("Volver a juegos",()->learningMenu(numberQuiz()));
   say(question);
 }
 void syllables(){game=true;screen("Escuchá las sílabas");if(!startEducation())return;rememberActivity("silabas");for(String s:new String[]{"MA","ME","MI","MO","MU","PA","PE","PI","PO","PU","SA","SE","SI","SO","SU","LA","LE","LI","LO","LU","TA","TE","TI","TO","TU","NA","NE","NI","NO","NU","FA","FE","FI","FO","FU"})button(s,()->say(s));button("Volver a juegos",()->learningMenu(false));say("¡Vamos! Tocá una sílaba y escuchá cómo suena.");}
 void newWord(){answer="";used=new boolean[words[index].length-2];word();if(educationScreen)say("Vamos a armar la palabra "+words[index][1]);}
 void word(){game=true;String[] w=words[index];screen("Fábrica de palabras");if(!startEducation())return;label(w[0],72);label(answer.isEmpty()?"__":answer,40);button("🔊 Escuchar palabra",()->say(w[1]));for(int i=2;i<w.length;i++){final int j=i-2;if(!used[j])button(w[i],()->{used[j]=true;answer+=w[j+2];if(answer.equals(w[1]))recordWord(w[1]);word();if(educationScreen)say(answer.equals(w[1])?"¡Lo lograste! "+w[1]:answer.length()>=w[1].length()?"Vamos a probar otra vez, despacito":w[j+2]);});}if(answer.equals(w[1]))button("Siguiente palabra",()->{index=(index+1)%words.length;newWord();});button("Intentar otra vez",()->newWord());button("Volver a juegos",()->learningMenu(false));}
 android.os.Handler timer=new android.os.Handler(); Runnable tick; boolean watching=false; long deadline=0; static final String YT="com.google.android.apps.youtube.kids";
 String day(){return new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
 void resetDay(){if(!day().equals(p.getString("videoDay",""))){p.edit().putString("videoDay",day()).putInt("turns",0).putLong("remaining",1800000).apply();}}
 String clock(long ms){long sec=(Math.max(0,ms)+999)/1000;return String.format(Locale.US,"%02d:%02d",sec/60,sec%60);}
 void finishTurn(){watching=false;deadline=0;p.edit().putLong("deadline",0).putInt("turns",p.getInt("turns",0)+1).putLong("remaining",1800000).putLong("cooldown",System.currentTimeMillis()+7200000).commit();DevicePolicyManager dm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);if(dm.isDeviceOwnerApp(getPackageName())){dm.setLockTaskPackages(new ComponentName(this,Admin.class),new String[]{getPackageName()});try{dm.setPackagesSuspended(new ComponentName(this,Admin.class),new String[]{YT},true);}catch(Exception ignored){}}say("¡Qué lindo mirar videos! Ahora es hora de descansar un poquito. Después podemos volver a mirar.");}
 void video(){if(limitsOn()&&!insideAllowedHours()){say("Ahora estamos fuera del horario permitido.");return;}if(!limitsOn()){DevicePolicyManager dm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);try{if(dm.isDeviceOwnerApp(getPackageName())){ComponentName a=new ComponentName(this,Admin.class);dm.setPackagesSuspended(a,new String[]{YT},false);dm.setLockTaskPackages(a,new String[]{getPackageName(),YT});}Intent launch=getPackageManager().getLaunchIntentForPackage(YT);if(launch!=null)startActivity(launch);else say("No encontré la aplicación de videos.");}catch(Exception e){say("No pude abrir los videos.");}return;}resetDay();int turns=p.getInt("turns",0);long wait=p.getLong("cooldown",0)-System.currentTimeMillis();if(turns>=4){say("Por hoy terminamos con los videos. Mañana podemos mirar más.");return;}if(wait>0){say("Ahora es momento de descansar de los videos. Podemos jugar a otra cosa.");return;}DevicePolicyManager dm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);boolean managed=dm.isDeviceOwnerApp(getPackageName());ComponentName admin=new ComponentName(this,Admin.class);try{if(managed){dm.setPackagesSuspended(admin,new String[]{YT},false);dm.setLockTaskPackages(admin,new String[]{getPackageName(),YT});}Intent launch=getPackageManager().getLaunchIntentForPackage(YT);if(launch==null){say("Pedile a un adulto que instale YouTube Kids.");return;}deadline=System.currentTimeMillis()+p.getLong("remaining",1800000);p.edit().putLong("deadline",deadline).commit();watching=true;startActivity(launch);scheduleVideo();}catch(Exception ex){watching=false;p.edit().putLong("deadline",0).commit();say("Pedile ayuda a un adulto para abrir los videos.");}}
 void scheduleVideo(){timer.postDelayed(new Runnable(){int warning=0;public void run(){if(!watching)return;long left=deadline-System.currentTimeMillis();if(left<=0){finishTurn();return;}if(left<=60000&&warning<3){warning=3;say("Vamos terminando los videos.");}else if(left<=120000&&warning<2){warning=2;say("Ya casi es hora de hacer otra cosa.");}else if(left<=300000&&warning<1){warning=1;say("En un ratito vamos a despedirnos de los videos.");}timer.postDelayed(this,1000);}},1000);}
 @Override protected void onResume(){super.onResume();if(p==null)return;if(educationScreen&&!educationActive){if(!startEducation())return;}long d=p.getLong("deadline",0);if(d>0){watching=false;long left=d-System.currentTimeMillis();if(left<=0)finishTurn();else p.edit().putLong("remaining",left).putLong("deadline",0).commit();if(p.contains("pin"))home();}}
 android.os.Handler eduHandler=new android.os.Handler(); Runnable eduTick; boolean educationActive=false,educationScreen=false; long eduStart=0; TextView eduClock;
 void eduReset(){String today=day();if(!today.equals(p.getString("eduDay",""))){p.edit().putString("eduDay",today).putLong("eduUsed",0).commit();}}
 boolean limitsOn(){return p.getBoolean("limitsOn",true);}
 long eduRemaining(){if(!limitsOn())return Long.MAX_VALUE/2;eduReset();return Math.max(0,p.getInt("educationMinutes",240)*60000L-p.getLong("eduUsed",0)-(educationActive?android.os.SystemClock.elapsedRealtime()-eduStart:0));}
 void endEducation(){if(eduTick!=null)eduHandler.removeCallbacks(eduTick);if(educationActive){long elapsed=Math.max(0,android.os.SystemClock.elapsedRealtime()-eduStart);educationActive=false;p.edit().putLong("eduUsed",p.getLong("eduUsed",0)+elapsed).commit();}}
 boolean startEducation(){educationScreen=true;if(!limitsOn())return true;if(!insideAllowedHours()||eduRemaining()<=0){educationScreen=false;screen("Hora de descansar");label("Fuera del horario permitido o se terminó el tiempo de hoy. Podés volver cuando corresponda.",22);button("Volver",()->home());say("¡Muy bien por todo lo que aprendiste! Ahora es hora de descansar. Mañana seguimos.");return false;}educationActive=true;eduStart=android.os.SystemClock.elapsedRealtime();eduClock=null;eduTick=new Runnable(){public void run(){if(!educationActive)return;long left=eduRemaining();if(left<=0||!insideAllowedHours()){endEducation();startEducation();return;}eduHandler.postDelayed(this,1000);}};eduHandler.postDelayed(eduTick,1000);return true;}
 boolean insideAllowedHours(){if(!limitsOn())return true;Calendar n=Calendar.getInstance();int t=n.get(Calendar.HOUR_OF_DAY)*60+n.get(Calendar.MINUTE);int a=p.getInt("startMinute",0),b=p.getInt("endMinute",1439);return a<=b?t>=a&&t<=b:t>=a||t<=b;}
 String formatMinute(int n){return String.format(java.util.Locale.ROOT,"%02d:%02d",n/60,n%60);}
 void editHours(){int a=p.getInt("startMinute",0),b=p.getInt("endMinute",1439);
   new TimePickerDialog(this,(v,h,m)->{int start=h*60+m;new TimePickerDialog(this,(w,eh,em)->{p.edit().putInt("startMinute",start).putInt("endMinute",eh*60+em).commit();adult();},b/60,b%60,true).show();},a/60,a%60,true).show();
 }
 void editEducationLimit(){EditText e=new EditText(this);e.setInputType(2);e.setText(String.valueOf(p.getInt("educationMinutes",240)));AlertDialog d=new AlertDialog.Builder(this).setTitle("Minutos educativos diarios").setView(e).setNegativeButton("Cancelar",null).setPositiveButton("Guardar",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(x->{try{int m=Integer.parseInt(e.getText().toString());if(m<0||m>720)throw new Exception();p.edit().putInt("educationMinutes",m).commit();d.dismiss();adult();}catch(Exception ex){e.setError("Ingresá entre 0 y 720 minutos");}}));d.show();}
 void parent(){parent(()->adult());}
 void parent(Runnable after){if(!p.contains("pin"))return;EditText e=new EditText(this);e.setInputType(18);AlertDialog d=new AlertDialog.Builder(this).setTitle("Código de adultos").setView(e).setNegativeButton("Cancelar",null).setPositiveButton("Entrar",null).create();d.setOnShowListener(v->d.getButton(-1).setOnClickListener(x->{long now=System.currentTimeMillis();if(now<p.getLong("pinLockUntil",0)){e.setError("Esperá 30 segundos antes de intentar otra vez");return;}if(!hash(e.getText().toString()).equals(p.getString("pin",""))){int fails=p.getInt("pinFailures",0)+1;if(fails>=5){p.edit().putInt("pinFailures",0).putLong("pinLockUntil",now+30000).apply();e.setError("Esperá 30 segundos");}else{p.edit().putInt("pinFailures",fails).apply();e.setError("Código incorrecto");}return;}p.edit().remove("pinFailures").remove("pinLockUntil").apply();d.dismiss();after.run();}));d.show();}
 void adult(){screen("Horarios y ajustes");adultOpen=true;label(limitsOn()?"Límites de uso activos":"Límites de uso desactivados",19);button(limitsOn()?"Desactivar límites":"Activar límites",()->new AlertDialog.Builder(this).setTitle(limitsOn()?"¿Desactivar límites?":"¿Activar límites?").setNegativeButton("Cancelar",null).setPositiveButton("Confirmar",(d,x)->{p.edit().putBoolean("limitsOn",!limitsOn()).commit();adult();}).show());button("Horario permitido: "+formatMinute(p.getInt("startMinute",0))+"–"+formatMinute(p.getInt("endMinute",1439)),()->editHours());label("Palabras armadas: "+p.getStringSet("learnedWords",Collections.emptySet()).size(),18);button("🔒 Memoria y privacidad",()->memoryPanel());button("Configurar apodo local",()->editNickname());button("🎧 Elegir voz local",()->voiceOptions());button("Velocidad de la voz",()->chooseSpeed());button("🎙 Instalar idioma del micrófono",()->installSpeechLanguage());button("🔑 Conexión OpenAI · llave de acceso",()->aiTest());resetDay();label("YouTube: "+Math.max(0,4-p.getInt("turns",0))+" turnos disponibles. Restante: "+clock(p.getLong("remaining",1800000))+" | Descanso: "+clock(p.getLong("cooldown",0)-System.currentTimeMillis()),18);label("Límite diario de juegos y charla: "+p.getInt("educationMinutes",240)+" minutos",20);button("Cambiar límite educativo",()->editEducationLimit());DevicePolicyManager dm=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);boolean owner=dm.isDeviceOwnerApp(getPackageName());label(owner?"Dispositivo administrado":"Modo de prueba: Android todavía permite salir",18);if(owner)button("Activar modo protegido",()->{dm.setLockTaskPackages(new ComponentName(this,Admin.class),new String[]{getPackageName()});startLockTask();home();});button("Salir del modo protegido",()->{try{stopLockTask();}catch(Exception ignored){}startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));});button("Volver",()->home());}
 @Override public void onBackPressed(){if(game||adultOpen)home();else parent();}
 @Override protected void onPause(){if(!askingMicPermission&&(aiTestOpen||adultOpen||converseOpen)){stopConversation();closeAiTest();home();if(voice!=null)voice.stop();}endEducation();super.onPause();}
 @Override protected void onDestroy(){stopConversation();closeAiTest();endEducation();if(voice!=null){voice.stop();voice.shutdown();}super.onDestroy();}
}


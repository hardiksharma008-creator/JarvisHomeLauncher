package com.jarvis.v4;

import android.graphics.drawable.GradientDrawable;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.speech.*;
import android.speech.tts.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.*;

public class HomeActivity extends Activity {
    LinearLayout root, chatBox;
    TextView status, clock, reply;
    EditText input;
    Button send, mic, mode;
    CoreView core;
    TextToSpeech tts;
    SpeechRecognizer recognizer;
    boolean onlineMode = false, listening = false;
    String lastReply = "Systems online. JARVIS ready.";
    Handler handler = new Handler();
    final String LOCAL_URL = "http://127.0.0.1:8082/v1/chat/completions";

    int cyan = Color.rgb(35,220,255);
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(3,9,18));
        getWindow().setNavigationBarColor(Color.rgb(3,9,18));
        buildUI();
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("en","IN"));
                tts.setSpeechRate(0.88f);
            }
        });
        tick();
        status.setText("● LOCAL CORE READY  |  ONLINE AI NOT CONFIGURED");
    }
    void buildUI() {
        root = new LinearLayout(this); root.setOrientation(1);
        root.setPadding(18,16,18,12); root.setBackgroundColor(Color.rgb(3,9,18));
        setContentView(root);
        TextView brand = label("J.A.R.V.I.S",25,cyan); brand.setGravity(Gravity.CENTER);
        root.addView(brand,new LinearLayout.LayoutParams(-1,48));
        TextView sub = label("PERSONAL INTELLIGENCE • V4.0",10,Color.LTGRAY); sub.setGravity(Gravity.CENTER);
        root.addView(sub);
        clock = label("--:--",27,Color.WHITE); clock.setGravity(Gravity.CENTER);
        root.addView(clock,new LinearLayout.LayoutParams(-1,48));
        TextView date = label("TACTICAL INTERFACE  /  INDIA",10,cyan); date.setGravity(Gravity.CENTER); root.addView(date);
        core = new CoreView(this);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1,0,1);
        cp.topMargin=8; cp.bottomMargin=8; root.addView(core,cp);
        status = label("● INITIALIZING",10,cyan); status.setGravity(Gravity.CENTER);
        root.addView(status,new LinearLayout.LayoutParams(-1,28));
        reply = label(lastReply,14,Color.WHITE); reply.setGravity(Gravity.CENTER);
        reply.setPadding(8,8,8,8); reply.setBackground(panel());
        root.addView(reply,new LinearLayout.LayoutParams(-1,76));
        mode = button("MODE: OFFLINE"); root.addView(mode);
        mode.setOnClickListener(v -> {
            onlineMode = !onlineMode;
            mode.setText(onlineMode ? "MODE: ONLINE (SETUP REQUIRED)" : "MODE: OFFLINE");
            status.setText(onlineMode ? "ONLINE ENDPOINT NOT SET • USING LOCAL CORE" : "LOCAL QWEN CORE • 127.0.0.1:8082");
        });
        LinearLayout row = new LinearLayout(this); row.setOrientation(0); row.setPadding(0,8,0,4);
        input = new EditText(this); input.setSingleLine(true); input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY); input.setHint("Ask JARVIS…");
        input.setBackground(panel()); input.setPadding(12,0,12,0);
        row.addView(input,new LinearLayout.LayoutParams(0,52,1));
        send = button("SEND"); row.addView(send,new LinearLayout.LayoutParams(74,52));
        send.setOnClickListener(v -> submit());
        root.addView(row);
        mic = button("◉  SPEAK"); root.addView(mic);
        mic.setOnClickListener(v -> startVoice());
        TextView footer = label("HOME  •  AI CORE  •  VOICE INTERFACE",9,Color.GRAY);
        footer.setGravity(Gravity.CENTER); root.addView(footer);
    }
    GradientDrawable panel() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.rgb(8,22,36)); d.setCornerRadius(12);
        d.setStroke(1,Color.rgb(20,115,145)); return d;
    }
    TextView label(String s,int size,int color) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    Button button(String s) {
        Button b=new Button(this); b.setText(s); b.setTextColor(cyan);
        b.setTextSize(12); b.setAllCaps(false); b.setBackground(panel()); return b;
    }
    void tick() {
        clock.setText(new java.text.SimpleDateFormat("HH:mm:ss",Locale.getDefault()).format(new Date()));
        handler.postDelayed(this::tick,1000);
    }
    void submit() {
        String q=input.getText().toString().trim(); if(q.isEmpty()) return;
        input.setText(""); ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(input.getWindowToken(),0);
        reply.setText("PROCESSING REQUEST…");
        core.invalidate();
        new Thread(() -> {
            String answer = askLocal(q);
            final String a=answer;
            runOnUiThread(() -> { lastReply=a; reply.setText(a); speak(a); core.invalidate(); });
        }).start();
    }
    String askLocal(String q) {
        HttpURLConnection c=null;
        try {
            URL u=new URL(LOCAL_URL); c=(HttpURLConnection)u.openConnection();
            c.setConnectTimeout(1800); c.setReadTimeout(25000); c.setRequestMethod("POST");
            c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json");
            JSONObject msg=new JSONObject(); msg.put("role","user");
            msg.put("content","Reply in natural Hindi-English Hinglish. You are JARVIS, concise and helpful. User: "+q);
            JSONArray messages=new JSONArray(); messages.put(msg);
            JSONObject body=new JSONObject(); body.put("messages",messages); body.put("temperature",0.7); body.put("max_tokens",180);
            try(OutputStream os=c.getOutputStream()){ os.write(body.toString().getBytes("UTF-8")); }
            if(c.getResponseCode()!=200) return "Local AI unavailable. Start llama-server in Termux on port 8082.";
            StringBuilder sb=new StringBuilder();
            try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream()))) {
                String line; while((line=r.readLine())!=null) sb.append(line);
            }
            JSONObject result=new JSONObject(sb.toString());
            return result.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim();
        } catch(Exception e) { return "JARVIS local core is offline. Termux mein llama-server start karke dobara try karein."; }
        finally { if(c!=null)c.disconnect(); }
    }
    void speak(String text) {
        if(tts!=null) tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"jarvis_reply");
    }
    void startVoice() {
        if(!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.setText("VOICE INPUT NOT AVAILABLE ON THIS DEVICE"); return;
        }
        if(checkSelfPermission("android.permission.RECORD_AUDIO")!=PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},77); return;
        }
        try {
            recognizer=SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener() {
                public void onReadyForSpeech(Bundle b){status.setText("● LISTENING…");}
                public void onBeginningOfSpeech(){}
                public void onRmsChanged(float v){}
                public void onBufferReceived(byte[] b){}
                public void onEndOfSpeech(){status.setText("PROCESSING VOICE…");}
                public void onError(int e){status.setText("VOICE INPUT ENDED • TAP TO RETRY");}
                public void onResults(Bundle b){
                    ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if(a!=null&&!a.isEmpty()){input.setText(a.get(0));submit();}
                }
                public void onPartialResults(Bundle b){}
                public void onEvent(int t,Bundle b){}
            });
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"hi-IN");
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,"hi-IN");
            i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak to JARVIS");
            recognizer.startListening(i);
        } catch(Exception e){status.setText("MIC START FAILED");}
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g) {
        super.onRequestPermissionsResult(r,p,g); if(r==77&&g.length>0&&g[0]==0)startVoice();
    }
    @Override protected void onDestroy() {
        super.onDestroy(); handler.removeCallbacksAndMessages(null);
        if(tts!=null){tts.stop();tts.shutdown();}
        if(recognizer!=null)recognizer.destroy();
    }
    class CoreView extends View {
        Paint p=new Paint(3); float angle=0;
        CoreView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        protected void onDraw(Canvas c) {
            super.onDraw(c); float x=getWidth()/2f,y=getHeight()/2f;
            float r=Math.min(getWidth(),getHeight())*.31f;
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.5f); p.setColor(cyan);
            p.setAlpha(100); c.drawCircle(x,y,r*1.5f,p); c.drawCircle(x,y,r*1.25f,p);
            p.setAlpha(220); p.setStrokeWidth(3); c.save(); c.rotate(angle,x,y);
            c.drawArc(x-r*1.45f,y-r*1.45f,x+r*1.45f,y+r*1.45f,25,105,false,p);
            c.drawArc(x-r*1.25f,y-r*1.25f,x+r*1.25f,y+r*1.25f,205,95,false,p); c.restore();
            p.setStyle(Paint.Style.FILL); p.setAlpha(25); p.setShader(new RadialGradient(x,y,r,
                new int[]{Color.WHITE,cyan,Color.TRANSPARENT},null,Shader.TileMode.CLAMP));
            c.drawCircle(x,y,r,p); p.setShader(null); p.setAlpha(255);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); c.drawCircle(x,y,r*.7f,p);
            p.setStyle(Paint.Style.FILL); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(15);
            c.drawText("J.A.R.V.I.S",x,y+5,p); p.setTextSize(9);
            c.drawText("NEURAL CORE",x,y+r*1.9f,p);
            angle=(angle+1.1f)%360; postInvalidateDelayed(35);
        }
    }
}

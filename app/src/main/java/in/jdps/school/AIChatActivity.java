package in.jdps.school;

import android.app.*;
import android.os.*;
import android.content.*;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class AIChatActivity extends Activity {
    private static final String ENDPOINT = "https://jdpsl.netlify.app/.netlify/functions/ai-chat";
    private static final int VOICE_REQUEST = 701;
    private final ArrayList<JSONObject> conversation = new ArrayList<>();
    private LinearLayout root, messages, composer;
    private ScrollView scroll;
    private EditText input;
    private TextToSpeech tts;
    private String role = "student", studentClass = "", studentName = "", roll = "", sessionToken = "";
    private boolean hasStarted = false, ttsReady = false;
    private final int bg = Color.rgb(17,19,24), panel = Color.rgb(34,38,47), accent = Color.rgb(255,121,46), white = Color.WHITE;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        tts = new TextToSpeech(this, status -> { if(status == TextToSpeech.SUCCESS) { ttsReady=true; tts.setSpeechRate(0.94f); } });
        role = getIntent().getStringExtra("role") == null ? "student" : getIntent().getStringExtra("role");
        if ("teacher".equals(role)) {
            sessionToken = getIntent().getStringExtra("sessionToken");
            if (sessionToken == null || sessionToken.trim().isEmpty()) { finish(); return; }
            studentName = getIntent().getStringExtra("displayName"); showChat();
        } else showStudentGate();
    }

    private void showStudentGate() {
        root = column(); root.setPadding(dp(22),dp(24),dp(22),dp(24)); root.setBackgroundColor(bg);
        addText(root,"JDPS AI HELP",24,accent,true);
        addText(root,"Only students of Classes 3 to 6 can use AI Help.",14,white,false);
        Spinner classes = new Spinner(this);
        String[] classOptions = {"Select class","Class 3","Class 4","Class 5","Class 6"};
        classes.setAdapter(spinnerAdapter(classOptions)); classes.setBackground(round(panel,14)); root.addView(classes,params(-1,56));
        Spinner names = new Spinner(this); names.setEnabled(false);
        names.setAdapter(spinnerAdapter(new String[]{"Select your name"})); names.setBackground(round(panel,14)); root.addView(names,params(-1,56));
        EditText rollInput = new EditText(this); rollInput.setSingleLine(true); rollInput.setInputType(2); rollInput.setTextColor(white); rollInput.setHintTextColor(Color.rgb(174,180,190)); rollInput.setHint("Enter your roll number"); rollInput.setPadding(dp(16),0,dp(16),0); rollInput.setBackground(round(panel,14)); root.addView(rollInput,params(-1,56));
        Button verify=button("Verify & Open AI Help"); root.addView(verify,params(-1,52));
        verify.setOnClickListener(v -> {
            if(classes.getSelectedItemPosition()==0 || names.getSelectedItemPosition()==0 || rollInput.getText().toString().trim().isEmpty()){toast("Please select class, name and enter roll number.");return;}
            studentClass=classes.getSelectedItem().toString(); studentName=names.getSelectedItem().toString(); roll=rollInput.getText().toString().trim();
            if(!localRosterMatch(studentClass,studentName,roll)){toast("Details do not match. Please check your name and roll number.");return;}
            showChat();
        });
        classes.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?> p){}
            public void onItemSelected(AdapterView<?> p,View v,int pos,long id){
                if(pos==0){names.setEnabled(false);return;}
                ArrayList<String> choices=new ArrayList<>();choices.add("Select your name");choices.addAll(rosterNames(classOptions[pos]));
                names.setAdapter(spinnerAdapter(choices.toArray(new String[0])));names.setEnabled(true);
            }
        });
        setContentView(root);
    }

    private ArrayAdapter<String> spinnerAdapter(String[] values) {
        return new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, values) {
            @Override public View getView(int position, View convertView, android.view.ViewGroup parent) {
                TextView v = (TextView) super.getView(position, convertView, parent);
                v.setTextColor(white); v.setTextSize(16); v.setPadding(dp(14), dp(10), dp(14), dp(10));
                return v;
            }
            @Override public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                TextView v = (TextView) super.getDropDownView(position, convertView, parent);
                v.setTextColor(white); v.setTextSize(16); v.setPadding(dp(16), dp(14), dp(16), dp(14));
                v.setBackgroundColor(panel);
                return v;
            }
        };
    }

    private ArrayList<String> rosterNames(String cls){
        ArrayList<String> out=new ArrayList<>();
        try(InputStream in=getAssets().open("student_roster.json");ByteArrayOutputStream b=new ByteArrayOutputStream()){
            byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)b.write(buf,0,n);
            JSONArray a=new JSONArray(b.toString("UTF-8"));
            for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&cls.equals(o.optString("className")))out.add(o.optString("name"));}
        }catch(Exception ignored){} return out;
    }
    private boolean localRosterMatch(String cls,String name,String r){
        try(InputStream in=getAssets().open("student_roster.json");ByteArrayOutputStream b=new ByteArrayOutputStream()){
            byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)b.write(buf,0,n);
            JSONArray a=new JSONArray(b.toString("UTF-8"));
            for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&cls.equals(o.optString("className"))&&name.equals(o.optString("name"))&&r.equals(o.optString("rollNumber")))return true;}
        }catch(Exception ignored){} return false;
    }

    private void showChat(){
        root=column();root.setBackgroundColor(bg);
        LinearLayout header=row();header.setPadding(dp(18),dp(12),dp(16),dp(12));
        LinearLayout heading=column();heading.addView(text("JDPS AI",21,white,true));heading.addView(text("Your learning companion",11,Color.LTGRAY,false));
        header.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        Button fresh=button("＋ New chat");fresh.setTextSize(12);header.addView(fresh,params(104,40));fresh.setOnClickListener(v->resetChat());
        root.addView(header);

        scroll=new ScrollView(this);scroll.setFillViewport(true);
        LinearLayout content=column();content.setPadding(dp(18),dp(8),dp(18),dp(12));content.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout hero=column();hero.setGravity(Gravity.CENTER);hero.setPadding(dp(10),dp(8),dp(10),dp(12));
        ImageView avatar=new ImageView(this);avatar.setImageResource(R.drawable.ai_character_bg);avatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
        hero.addView(avatar,params(220,190));
        TextView welcome=text("Hello, "+(studentName==null?"":studentName)+"!",25,white,true);welcome.setGravity(Gravity.CENTER);hero.addView(welcome);
        TextView sub=text("What would you like to learn today?",14,Color.LTGRAY,false);sub.setGravity(Gravity.CENTER);sub.setPadding(0,dp(6),0,dp(14));hero.addView(sub);
        content.addView(hero,params(-1,-2));
        messages=column();content.addView(messages,params(-1,-2));
        composer=buildComposer();content.addView(composer,params(-1,-2));
        scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        addBubble("Hello! I am your JDPS AI Assistant. Ask me anything about your studies.",false);
        setContentView(root);
    }

    private LinearLayout buildComposer(){
        LinearLayout shell=column();shell.setPadding(dp(12),dp(10),dp(12),dp(8));shell.setBackground(round(panel,26));
        input=new EditText(this);input.setTextColor(white);input.setHintTextColor(Color.rgb(174,180,190));input.setHint("Ask anything…");input.setTextSize(16);
        input.setMinLines(1);input.setMaxLines(4);input.setPadding(dp(8),dp(8),dp(8),dp(8));input.setBackgroundColor(Color.TRANSPARENT);
        shell.addView(input,params(-1,-2));
        LinearLayout actions=row();actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView voice=text("🎙 Voice",13,Color.LTGRAY,true);voice.setPadding(dp(10),dp(8),dp(10),dp(8));actions.addView(voice,new LinearLayout.LayoutParams(0,dp(42),1));
        voice.setOnClickListener(v->startVoiceInput());
        Button speak=button("🔊");speak.setTextSize(16);actions.addView(speak,params(46,42));speak.setOnClickListener(v->speakLastAnswer());
        Button send=button("↑");send.setTextSize(22);actions.addView(send,params(48,42));
        send.setOnClickListener(v->submitInput());
        shell.addView(actions);return shell;
    }

    private void submitInput(){
        String q=input.getText().toString().trim();if(q.isEmpty())return;
        input.setText("");((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);
        if(!hasStarted){hasStarted=true;for(int i=0;i<((LinearLayout)scroll.getChildAt(0)).getChildCount();i++){View child=((LinearLayout)scroll.getChildAt(0)).getChildAt(i);if(child!=messages&&child!=composer)child.setVisibility(View.GONE);}}
        sendMessage(q);
    }

    private void startVoiceInput(){
        try{
            Intent intent=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,java.util.Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak your question");
            startActivityForResult(intent,VOICE_REQUEST);
        }catch(Exception e){toast("Voice input is not available on this device.");}
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==VOICE_REQUEST&&resultCode==RESULT_OK&&data!=null){
            ArrayList<String> results=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if(results!=null&&!results.isEmpty()){input.setText(results.get(0));input.setSelection(input.length());}
        }
    }
    private void speakLastAnswer(){
        for(int i=conversation.size()-1;i>=0;i--){JSONObject m=conversation.get(i);if("model".equals(m.optString("role"))){if(ttsReady)tts.speak(m.optString("text"),TextToSpeech.QUEUE_FLUSH,null,"jdps-answer");else toast("Voice is getting ready.");return;}}
        toast("Ask a question first.");
    }
    private void resetChat(){conversation.clear();messages.removeAllViews();hasStarted=false;LinearLayout content=(LinearLayout)scroll.getChildAt(0);for(int i=0;i<content.getChildCount();i++)content.getChildAt(i).setVisibility(View.VISIBLE);addBubble("Hello! I am your JDPS AI Assistant. Ask me anything about your studies.",false);}

    private void sendMessage(String q){
        addBubble(q,true);try{JSONObject u=new JSONObject();u.put("role","user");u.put("text",q);conversation.add(u);}catch(Exception ignored){}
        ProgressBar progress=new ProgressBar(this);messages.addView(progress,params(36,36));
        new Thread(()->{
            String answer;
            JSONArray answerImages = new JSONArray();
            try{
                JSONObject payload=new JSONObject();payload.put("role",role);
                if("student".equals(role)){payload.put("className",studentClass);payload.put("studentName",studentName);payload.put("rollNumber",roll);}else payload.put("sessionToken",sessionToken);
                JSONArray history=new JSONArray();for(JSONObject item:conversation)history.put(item);payload.put("messages",history);
                HttpURLConnection c=(HttpURLConnection)new URL(ENDPOINT).openConnection();c.setRequestMethod("POST");c.setConnectTimeout(20000);c.setReadTimeout(60000);c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json; charset=UTF-8");
                try(OutputStream os=c.getOutputStream()){os.write(payload.toString().getBytes(StandardCharsets.UTF_8));}
                int code=c.getResponseCode();InputStream is=code<400?c.getInputStream():c.getErrorStream();ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=is.read(buf))!=-1)out.write(buf,0,n);
                JSONObject result=new JSONObject(out.toString("UTF-8"));if(code>=400)throw new Exception(result.optString("error","AI service unavailable"));
                answer=result.optString("text","I could not generate a response."); answerImages=result.optJSONArray("images")==null?new JSONArray():result.optJSONArray("images"); JSONObject model=new JSONObject();model.put("role","model");model.put("text",answer);conversation.add(model);c.disconnect();
            }catch(Exception e){answer="Sorry, AI is temporarily unavailable. "+e.getMessage();}
            final String reply=answer; final JSONArray imgs=answerImages; runOnUiThread(()->{messages.removeView(progress);addAssistantBubble(reply,imgs);});
        }).start();
    }
    private void addAssistantBubble(String markdown, JSONArray images) {
        WebView view = new WebView(this);
        view.setBackgroundColor(Color.TRANSPARENT);
        view.getSettings().setJavaScriptEnabled(false);
        view.getSettings().setLoadsImagesAutomatically(true);
        view.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView web, String url) {
                web.evaluateJavascript("(function(){return Math.max(document.body.scrollHeight,document.documentElement.scrollHeight);})()", value -> {
                    try {
                        int height = (int)(Double.parseDouble(value.replace("\"","")) * getResources().getDisplayMetrics().density);
                        web.setLayoutParams(new LinearLayout.LayoutParams(-1, Math.max(dp(180), height + dp(20))));
                    } catch(Exception ignored) {}
                });
            }
        });
        StringBuilder html = new StringBuilder("<html><head><meta name='viewport' content='width=device-width, initial-scale=1'><style>body{background:#22262f;color:#ffffff;font-family:Arial,sans-serif;font-size:16px;line-height:1.48;margin:0;padding:16px}h1{font-size:23px;color:#ff9a5c;margin:4px 0 12px}h2{font-size:20px;color:#ffad78;margin:18px 0 8px}h3{font-size:17px;color:#ffd0ad;margin:15px 0 6px}p{margin:8px 0 12px}ul,ol{padding-left:23px}li{margin:5px 0}strong{color:#ffffff}img{width:100%;height:auto;max-height:260px;object-fit:contain;border-radius:12px;margin:8px 0}.caption{font-size:12px;color:#c4c8d0;margin:0 0 10px}</style></head><body>");
        html.append(markdownToHtml(markdown));
        for(int i=0;i<images.length();i++){
            JSONObject image=images.optJSONObject(i); if(image==null)continue;
            String url=image.optString("url",""); if(!url.startsWith("https://"))continue;
            html.append("<img src='").append(url.replace("&","&amp;").replace("'","&#39;")).append("'/><div class='caption'>").append(escapeHtml(image.optString("title","Educational image"))).append("</div>");
        }
        html.append("</body></html>");
        view.loadDataWithBaseURL("https://commons.wikimedia.org/",html.toString(),"text/html","UTF-8",null);
        view.setBackground(round(panel,20));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(360));p.setMargins(0,dp(6),0,dp(6));messages.addView(view,p);
        if(scroll!=null)scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }

    private String markdownToHtml(String text) {
        String s=escapeHtml(text==null?"":text).replace("\r","");
        s=s.replaceAll("(?m)^### (.+)$","<h3>$1</h3>").replaceAll("(?m)^## (.+)$","<h2>$1</h2>").replaceAll("(?m)^# (.+)$","<h1>$1</h1>");
        s=s.replaceAll("\\*\\*(.+?)\\*\\*","<strong>$1</strong>").replaceAll("\\*(.+?)\\*","<em>$1</em>");
        String[] lines=s.split("\n"); StringBuilder out=new StringBuilder(); boolean ul=false,ol=false;
        for(String line:lines){
            String t=line.trim();
            if(t.matches("^[-*] .+")){if(!ul){if(ol){out.append("</ol>");ol=false;}out.append("<ul>");ul=true;}out.append("<li>").append(t.substring(2)).append("</li>");}
            else if(t.matches("^\\d+[.)] .+")){if(!ol){if(ul){out.append("</ul>");ul=false;}out.append("<ol>");ol=true;}out.append("<li>").append(t.replaceFirst("^\\d+[.)] ","")).append("</li>");}
            else {if(ul){out.append("</ul>");ul=false;}if(ol){out.append("</ol>");ol=false;}if(t.startsWith("<h"))out.append(t);else if(!t.isEmpty()&&!t.matches("[-—_]{2,}"))out.append("<p>").append(t).append("</p>");}
        }
        if(ul)out.append("</ul>");if(ol)out.append("</ol>");return out.toString();
    }
    private String escapeHtml(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");}

    private void addBubble(String value,boolean mine){
        TextView t=text(value,15,white,false);t.setPadding(dp(15),dp(12),dp(15),dp(12));t.setBackground(round(mine?Color.rgb(78,62,52):panel,20));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(6),0,dp(6));messages.addView(t,p);
        if(scroll!=null)scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }
    private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),Color.rgb(62,67,78));return d;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private LinearLayout.LayoutParams params(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private TextView text(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,Typeface.BOLD);return t;}
    private TextView addText(LinearLayout p,String s,int z,int c,boolean b){TextView t=text(s,z,c,b);t.setPadding(0,dp(10),0,dp(10));p.addView(t);return t;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(white);b.setAllCaps(false);b.setBackground(round(accent,16));return b;}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    @Override protected void onDestroy(){conversation.clear();if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
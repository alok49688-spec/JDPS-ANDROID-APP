package in.jdps.school;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class AIChatActivity extends Activity {
    private static final String ENDPOINT = "https://jdpsl.netlify.app/.netlify/functions/ai-chat";
    private final ArrayList<JSONObject> conversation = new ArrayList<>();
    private LinearLayout root, messages;
    private String role = "student", studentClass = "", studentName = "", roll = "", sessionToken = "";
    private boolean verified = false;
    private final int bg = Color.rgb(23,25,28), accent = Color.rgb(255,121,46), white = Color.WHITE;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        role = getIntent().getStringExtra("role") == null ? "student" : getIntent().getStringExtra("role");
        if ("teacher".equals(role)) {
            sessionToken = getIntent().getStringExtra("sessionToken");
            if (sessionToken == null || sessionToken.trim().isEmpty()) { finish(); return; }
            verified = true;
            studentName = getIntent().getStringExtra("displayName");
            showChat();
        } else showStudentGate();
    }

    private void showStudentGate() {
        root = column(); root.setPadding(22,24,22,24); root.setBackgroundColor(bg);
        addText(root, "JDPS AI HELP", 24, accent, true);
        addText(root, "Only students of Classes 3 to 6 can use AI Help.", 14, white, false);
        Spinner classes = new Spinner(this);
        String[] classOptions = {"Select class", "Class 3", "Class 4", "Class 5", "Class 6"};
        classes.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, classOptions));
        root.addView(classes, params(-1,52));
        Spinner names = new Spinner(this);
        names.setEnabled(false);
        names.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Select your name"}));
        root.addView(names, params(-1,52));
        EditText rollInput = new EditText(this); rollInput.setSingleLine(true);
        rollInput.setInputType(2); rollInput.setHint("Enter your roll number");
        root.addView(rollInput, params(-1,54));
        Button verify = button("Verify & Open AI Help"); root.addView(verify, params(-1,52));
        TextView note = addText(root, "Your name and roll number must match the school list.", 12, Color.LTGRAY, false);
        verify.setOnClickListener(v -> {
            if (classes.getSelectedItemPosition() == 0 || names.getSelectedItemPosition() == 0 || rollInput.getText().toString().trim().isEmpty()) {
                toast("Please select class, name and enter roll number."); return;
            }
            studentClass = classes.getSelectedItem().toString();
            studentName = names.getSelectedItem().toString();
            roll = rollInput.getText().toString().trim();
            if (!localRosterMatch(studentClass, studentName, roll)) {
                toast("Details do not match. Please check your name and roll number."); return;
            }
            verified = true;
            showChat();
        });
        classes.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                if (pos == 0) { names.setEnabled(false); return; }
                ArrayList<String> list = rosterNames(classOptions[pos]);
                ArrayList<String> choices = new ArrayList<>(); choices.add("Select your name"); choices.addAll(list);
                names.setAdapter(new ArrayAdapter<String>(AIChatActivity.this, android.R.layout.simple_spinner_dropdown_item, choices));
                names.setEnabled(true);
            }
        });
        setContentView(root);
    }

    private ArrayList<String> rosterNames(String cls) {
        ArrayList<String> out = new ArrayList<>();
        try (InputStream in = getAssets().open("student_roster.json"); ByteArrayOutputStream b = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096]; int n; while ((n=in.read(buf))!=-1) b.write(buf,0,n);
            JSONArray a = new JSONArray(b.toString("UTF-8"));
            for (int i=0;i<a.length();i++) { JSONObject o=a.optJSONObject(i); if(o!=null && cls.equals(o.optString("className"))) out.add(o.optString("name")); }
        } catch(Exception ignored) {}
        return out;
    }

    private boolean localRosterMatch(String cls, String name, String r) {
        try (InputStream in = getAssets().open("student_roster.json"); ByteArrayOutputStream b = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096]; int n; while ((n=in.read(buf))!=-1) b.write(buf,0,n);
            JSONArray a = new JSONArray(b.toString("UTF-8"));
            for (int i=0;i<a.length();i++) { JSONObject o=a.optJSONObject(i); if(o!=null && cls.equals(o.optString("className")) && name.equals(o.optString("name")) && r.equals(o.optString("rollNumber"))) return true; }
        } catch(Exception ignored) {}
        return false;
    }

    private void showChat() {
        root = column(); root.setBackgroundColor(bg);
        LinearLayout header = row(); header.setPadding(16,12,16,12);
        LinearLayout titles = column(); titles.addView(text("JDPS AI Assistant",20,white,true));
        titles.addView(text("studentClass.isEmpty() ? \"Teacher access\" : studentClass + \" • \" + studentName",12,Color.LTGRAY,false));
        header.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
        Button clear = button("New chat"); header.addView(clear,params(100,42));
        clear.setOnClickListener(v -> { conversation.clear(); messages.removeAllViews(); addBubble("Hello! Ask me anything about your studies.", false); });
        root.addView(header);
        ScrollView scroll = new ScrollView(this); messages = column(); messages.setPadding(14,10,14,10); scroll.addView(messages);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        addBubble("Hello! I am your JDPS AI Assistant. How can I help you today?", false);
        LinearLayout composer = row(); composer.setPadding(10,8,10,10);
        EditText input = new EditText(this); input.setHint("Ask your question..."); input.setTextColor(white); input.setHintTextColor(Color.LTGRAY);
        input.setBackgroundColor(Color.rgb(52,54,56)); composer.addView(input,new LinearLayout.LayoutParams(0,52,1));
        Button send = button("Send"); composer.addView(send,params(76,52));
        send.setOnClickListener(v -> { String q=input.getText().toString().trim(); if(!q.isEmpty()){ input.setText(""); sendMessage(q); } });
        root.addView(composer); setContentView(root);
    }

    private void sendMessage(String q) {
        addBubble(q,true);
        try { JSONObject u=new JSONObject(); u.put("role","user"); u.put("text",q); conversation.add(u); } catch(Exception ignored) {}
        ProgressBar progress = new ProgressBar(this); messages.addView(progress,params(36,36));
        new Thread(() -> {
            String answer;
            try {
                JSONObject payload=new JSONObject(); payload.put("role",role);
                if ("student".equals(role)) { payload.put("className",studentClass); payload.put("studentName",studentName); payload.put("rollNumber",roll); }
                else payload.put("sessionToken",sessionToken);
                JSONArray history=new JSONArray(); for(JSONObject item:conversation) history.put(item);
                payload.put("messages",history);
                HttpURLConnection c=(HttpURLConnection)new URL(ENDPOINT).openConnection();
                c.setRequestMethod("POST"); c.setConnectTimeout(20000); c.setReadTimeout(60000);
                c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json; charset=UTF-8");
                try(OutputStream os=c.getOutputStream()){os.write(payload.toString().getBytes(StandardCharsets.UTF_8));}
                InputStream is=(c.getResponseCode()<400)?c.getInputStream():c.getErrorStream();
                ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] buf=new byte[4096]; int n; while((n=is.read(buf))!=-1)out.write(buf,0,n);
                JSONObject result=new JSONObject(out.toString("UTF-8"));
                if(c.getResponseCode()>=400) throw new Exception(result.optString("error","AI service unavailable"));
                answer=result.optString("text","I could not generate a response.");
                JSONObject model=new JSONObject(); model.put("role","model"); model.put("text",answer); conversation.add(model);
                c.disconnect();
            } catch(Exception e) { answer="Sorry, AI is temporarily unavailable. "+e.getMessage(); }
            final String reply=answer;
            runOnUiThread(() -> { messages.removeView(progress); addBubble(reply,false); });
        }).start();
    }

    private void addBubble(String value, boolean mine) {
        TextView t=text(value,15,white,false); t.setPadding(14,11,14,11);
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(mine?Color.rgb(91,65,48):Color.rgb(52,54,56)); d.setCornerRadius(22); t.setBackground(d);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,6,0,6); messages.addView(t,p);
    }
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}\n    private LinearLayout.LayoutParams params(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private TextView text(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,1);return t;}
    private TextView addText(LinearLayout p,String s,int z,int c,boolean b){TextView t=text(s,z,c,b);t.setPadding(0,10,0,10);p.addView(t);return t;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(white);b.setAllCaps(false);b.setBackgroundColor(accent);return b;}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    @Override protected void onDestroy(){conversation.clear(); verified=false; super.onDestroy();}
}
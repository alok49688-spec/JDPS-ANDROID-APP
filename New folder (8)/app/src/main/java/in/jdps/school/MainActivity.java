package in.jdps.school;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;
import android.database.Cursor;
import android.provider.OpenableColumns;

public class MainActivity extends Activity {
    private static final String PASS = "ALOK29";
    private static final String PREF = "jdps_store";
    private LinearLayout root, content;
    private int green = Color.rgb(23,75,50), gold = Color.rgb(226,187,58);
    private final int pad = 18;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        showLock();
    }

    private void showLock() {
        root = new LinearLayout(this); root.setOrientation(1); root.setGravity(Gravity.CENTER);
        root.setPadding(28,28,28,28); root.setBackgroundColor(green);
        TextView logo = new TextView(this); logo.setText("JDPS"); logo.setTextColor(gold);
        logo.setTextSize(32); logo.setGravity(Gravity.CENTER); logo.setTypeface(null,1);
        root.addView(logo, new LinearLayout.LayoutParams(-1,100));
        TextView title = new TextView(this); title.setText("JUNIOR DELHI PUBLIC SCHOOL");
        title.setTextColor(-1); title.setTextSize(21); title.setGravity(Gravity.CENTER);
        root.addView(title);
        TextView sub = new TextView(this); sub.setText("ऐप खोलने के लिए पासवर्ड दर्ज करें");
        sub.setTextColor(-1); sub.setGravity(Gravity.CENTER); sub.setPadding(0,10,0,20); root.addView(sub);
        EditText pass = new EditText(this); pass.setSingleLine(true); pass.setHint("Password");
        pass.setInputType(129); pass.setGravity(Gravity.CENTER); pass.setBackgroundColor(-1);
        root.addView(pass, new LinearLayout.LayoutParams(-1,55));
        Button unlock = button("UNLOCK APP"); root.addView(unlock, full());
        unlock.setOnClickListener(v -> {
            if (PASS.equals(pass.getText().toString())) showHome();
            else Toast.makeText(this,"गलत पासवर्ड",Toast.LENGTH_SHORT).show();
        });
        setContentView(root);
    }

    private void showHome() {
        root = new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.rgb(247,248,242));
        TextView header = new TextView(this);
        header.setText("JUNIOR DELHI PUBLIC SCHOOL\\nLalganj • Vaishali • Bihar");
        header.setTextColor(-1); header.setTextSize(19); header.setTypeface(null,1);
        header.setGravity(Gravity.CENTER); header.setPadding(12,26,12,26); header.setBackgroundColor(green);
        root.addView(header);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this); content.setOrientation(1); content.setPadding(pad,pad,pad,28);
        scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        section("School Information");
        info("Established: 2024\\nBoard: CBSE\\nMedium: English\\nClasses: Play Group to Class 8\\nAddress: Jalalpur Road, Near BSNL Tower, Lalganj, Vaishali, Bihar – 844121\\nDirector: Upendra Kumar\\nManaging Director: Mr. Vipul Kumar\\nContact: 7033703370");
        action("Admission Registration", this::registration);
        action("Hindi Notice Maker", this::noticeMaker);
        action("Import Parent Numbers (CSV from Excel)", () -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, 42);
        });
        action("About / Contact School", () -> infoDialog("Junior Delhi Public School",
            "Jalalpur Road, Near BSNL Tower, Lalganj, Vaishali, Bihar – 844121\\nPhone: 7033703370\\nClasses: Play Group to Class 8"));
        TextView foot = new TextView(this); foot.setText("JDPS • Learn, Grow & Discover");
        foot.setTextColor(green); foot.setGravity(Gravity.CENTER); foot.setPadding(0,24,0,8); content.addView(foot);
    }

    private void registration() {
        LinearLayout box = page("Admission Registration");
        EditText name = field(box,"Student full name");
        EditText dob = field(box,"Date of birth");
        EditText cls = field(box,"Applying for class");
        EditText father = field(box,"Father's name");
        EditText mother = field(box,"Mother's name");
        EditText mobile = field(box,"Parent mobile number");
        EditText address = field(box,"Address");
        Button save = button("SUBMIT REGISTRATION"); box.addView(save,full());
        save.setOnClickListener(v -> {
            if(name.length()==0 || mobile.length()==0) { toast("Student name aur mobile number zaroori hai"); return; }
            try {
                SharedPreferences p=getSharedPreferences(PREF,0);
                JSONArray a=new JSONArray(p.getString("registrations","[]"));
                JSONObject o=new JSONObject();
                o.put("student",name.getText().toString()); o.put("dob",dob.getText().toString());
                o.put("class",cls.getText().toString()); o.put("father",father.getText().toString());
                o.put("mother",mother.getText().toString()); o.put("mobile",mobile.getText().toString());
                o.put("address",address.getText().toString()); o.put("submitted",new Date().toString());
                a.put(o); p.edit().putString("registrations",a.toString()).apply();
                toast("Registration is device par save ho gaya");
                showHome();
            } catch(Exception e) { toast("Save nahi ho paya"); }
        });
    }

    private void noticeMaker() {
        LinearLayout box=page("हिंदी सूचना बनाएं");
        EditText heading=field(box,"सूचना का शीर्षक");
        EditText message=field(box,"सूचना का पूरा संदेश");
        message.setMinLines(5); message.setGravity(Gravity.TOP|Gravity.START);
        EditText date=field(box,"दिनांक");
        Button preview=button("NOTICE IMAGE बनाएं"); box.addView(preview,full());
        preview.setOnClickListener(v -> {
            if(heading.length()==0 || message.length()==0) { toast("शीर्षक और संदेश लिखें"); return; }
            Bitmap bmp=makeNotice(heading.getText().toString(),message.getText().toString(),
                date.length()==0 ? new java.text.SimpleDateFormat("dd-MM-yyyy",Locale.getDefault()).format(new Date()) : date.getText().toString());
            shareBitmap(bmp);
        });
    }

    private Bitmap makeNotice(String heading,String message,String date) {
        int w=1080,h=1350; Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(b); c.drawColor(Color.rgb(250,249,241));
        Paint p=new Paint(3); p.setColor(green); c.drawRect(0,0,w,260,p);
        p.setColor(gold); p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD)); p.setTextSize(54);
        c.drawText("JUNIOR DELHI PUBLIC SCHOOL",w/2,90,p);
        p.setColor(Color.WHITE); p.setTextSize(30); c.drawText("Lalganj, Vaishali, Bihar",w/2,145,p);
        p.setColor(gold); p.setTextSize(58); c.drawText("सूचना",w/2,220,p);
        p.setColor(green); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(48); p.setTypeface(Typeface.DEFAULT_BOLD);
        c.drawText(heading,w/2,370,p);
        p.setTypeface(Typeface.DEFAULT); p.setTextSize(40); p.setColor(Color.DKGRAY);
        drawWrapped(c,message,p,100,480,880,58);
        p.setColor(green); p.setTextSize(34); c.drawText("दिनांक: "+date,w/2,1180,p);
        p.setColor(gold); p.setStrokeWidth(8); c.drawLine(60,1270,1020,1270,p);
        return b;
    }
    private void drawWrapped(Canvas c,String text,Paint p,int x,int y,int max,int lineH) {
        String[] words=text.split("\\\\s+"); String line="";
        for(String word:words){ String test=line.isEmpty()?word:line+" "+word;
            if(p.measureText(test)>max && !line.isEmpty()){ c.drawText(line,x,y,p); y+=lineH; line=word; }
            else line=test;
        } if(!line.isEmpty()) c.drawText(line,x,y,p);
    }
    private void shareBitmap(Bitmap bmp) {
        try {
            File f=new File(getCacheDir(),"jdps-notice.png");
            FileOutputStream out=new FileOutputStream(f); bmp.compress(Bitmap.CompressFormat.PNG,100,out); out.close();
            Uri uri=androidx.core.content.FileProvider.getUriForFile(this,"in.jdps.school.fileprovider",f);
            Intent i=new Intent(Intent.ACTION_SEND); i.setType("image/png"); i.putExtra(Intent.EXTRA_STREAM,uri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i,"Notice image share karein"));
        } catch(Exception e){ toast("Image share nahi ho payi"); }
    }

    @Override protected void onActivityResult(int req,int res,Intent data) {
        super.onActivityResult(req,res,data);
        if(req==42 && res==RESULT_OK && data!=null) {
            try {
                InputStream in=getContentResolver().openInputStream(data.getData());
                BufferedReader br=new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                ArrayList<String> nums=new ArrayList<>(); String line;
                while((line=br.readLine())!=null) {
                    String[] cells=line.split(",");
                    for(String cell:cells) {
                        String n=cell.replaceAll("[^0-9+]","");
                        if(n.matches("\\\\+?\\\\d{10,13}")) nums.add(n);
                    }
                } br.close();
                JSONArray a=new JSONArray(); for(String n:nums) a.put(n);
                getSharedPreferences(PREF,0).edit().putString("parent_numbers",a.toString()).apply();
                toast(nums.size()+" mobile numbers import hue");
            } catch(Exception e){ toast("CSV file read nahi ho payi. Excel se CSV export karein."); }
        }
    }

    private LinearLayout page(String title) {
        content.removeAllViews(); TextView t=new TextView(this); t.setText(title); t.setTextSize(22); t.setTypeface(null,1); t.setTextColor(green); t.setPadding(0,8,0,16); content.addView(t);
        Button back=button("← Back"); content.addView(back,full()); back.setOnClickListener(v->showHome()); return content;
    }
    private EditText field(LinearLayout parent,String hint) {
        EditText e=new EditText(this); e.setHint(hint); e.setTextSize(16); e.setPadding(14,8,14,8);
        LinearLayout.LayoutParams lp=full(); lp.bottomMargin=10; e.setBackgroundColor(Color.WHITE); parent.addView(e,lp); return e;
    }
    private void action(String label,Runnable r){ Button b=button(label); LinearLayout.LayoutParams lp=full(); lp.bottomMargin=10; content.addView(b,lp); b.setOnClickListener(v->r.run()); }
    private Button button(String s){ Button b=new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setAllCaps(false); b.setTextSize(15); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green)); return b; }
    private LinearLayout.LayoutParams full(){ return new LinearLayout.LayoutParams(-1,-2); }
    private void section(String s){ TextView t=new TextView(this); t.setText(s); t.setTextSize(21); t.setTypeface(null,1); t.setTextColor(green); t.setPadding(0,8,0,8); content.addView(t); }
    private void info(String s){ TextView t=new TextView(this); t.setText(s); t.setTextSize(15); t.setTextColor(Color.DKGRAY); t.setPadding(0,4,0,18); content.addView(t); }
    private void infoDialog(String t,String m){ new AlertDialog.Builder(this).setTitle(t).setMessage(m).setPositiveButton("OK",null).show(); }
    private void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
}

package in.jdps.school;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import androidx.core.content.FileProvider;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

public class MainActivity extends Activity {
    private static final String PREF="jdps_store";
    private final int GREEN=Color.rgb(0,128,55), DARK=Color.rgb(0,86,42), YELLOW=Color.rgb(255,215,0), RED=Color.rgb(225,35,40), BG=Color.rgb(247,250,244);
    private LinearLayout root, body, content;
    private String currentPage="home";

    @Override public void onCreate(Bundle state){ super.onCreate(state); getWindow().setStatusBarColor(DARK); getWindow().setNavigationBarColor(DARK); showLogin(); }

    private GradientDrawable shape(int color,int radius){ GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d; }
    private TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(null,1); return t; }
    private LinearLayout column(){ LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l; }
    private LinearLayout row(){ LinearLayout l=new LinearLayout(this); l.setOrientation(0); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private void showLogin(){
        LinearLayout l=column(); l.setGravity(Gravity.CENTER); l.setPadding(28,28,28,28); l.setBackgroundColor(BG);
        ImageView logo=new ImageView(this); logo.setImageResource(R.mipmap.ic_launcher); logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        l.addView(logo,new LinearLayout.LayoutParams(150,150));
        TextView title=text("Junior Delhi Public School",25,DARK,true); title.setGravity(Gravity.CENTER); l.addView(title);
        TextView sub=text("STAFF PORTAL  •  LALGANJ, VAISHALI",12,GREEN,true); sub.setGravity(Gravity.CENTER); sub.setPadding(0,8,0,28); l.addView(sub);
        EditText pass=new EditText(this); pass.setSingleLine(true); pass.setHint("Enter staff password"); pass.setInputType(129); pass.setPadding(16,8,16,8); pass.setBackground(shape(Color.WHITE,18)); l.addView(pass,lp(-1,56));
        Button b=button("Login to JDPS"); LinearLayout.LayoutParams bp=lp(-1,54); bp.topMargin=18; l.addView(b,bp);
        b.setOnClickListener(v->{ if("ALOK29".equals(pass.getText().toString())) showShell("home"); else toast("Incorrect password"); });
        TextView note=text("Authorized school staff only",12,Color.GRAY,false); note.setGravity(Gravity.CENTER); note.setPadding(0,22,0,0); l.addView(note);
        setContentView(l);
    }
    private void showShell(String page){
        currentPage=page; root=column(); root.setBackgroundColor(BG);
        LinearLayout header=column(); header.setPadding(20,18,20,18); header.setBackground(shape(GREEN,0));
        LinearLayout hr=row();
        ImageView logo=new ImageView(this); logo.setImageResource(R.mipmap.ic_launcher); logo.setScaleType(ImageView.ScaleType.CENTER_CROP); hr.addView(logo,new LinearLayout.LayoutParams(52,52));
        LinearLayout titles=column(); titles.setPadding(12,0,0,0); titles.addView(text("Junior DPS",22,Color.WHITE,true)); titles.addView(text("STAFF MANAGEMENT APP",10,Color.rgb(235,255,235),true)); hr.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
        header.addView(hr); root.addView(header);
        ScrollView scroll=new ScrollView(this); body=column(); body.setPadding(16,16,16,24); scroll.addView(body); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=row(); nav.setPadding(4,6,4,6); nav.setBackgroundColor(Color.WHITE);
        navItem(nav,"⌂","Home","home"); navItem(nav,"＋","Admission","admission"); navItem(nav,"✎","Notice","notice"); navItem(nav,"☷","Staff","staff"); navItem(nav,"⚙","Admin","admin");
        root.addView(nav); setContentView(root);
        switch(page){case "admission": admissionPage();break;case "notice":noticePage();break;case "staff":staffPage();break;case "parents":parentsPage();break;case "admin":adminPage();break;default:homePage();}
    }
    private void navItem(LinearLayout nav,String glyph,String label,String page){
        LinearLayout item=column(); item.setGravity(Gravity.CENTER); TextView a=text(glyph,22,page.equals(currentPage)?GREEN:Color.GRAY,true); a.setGravity(Gravity.CENTER); item.addView(a); TextView b=text(label,10,page.equals(currentPage)?GREEN:Color.DKGRAY,true); b.setGravity(Gravity.CENTER); item.addView(b);
        nav.addView(item,new LinearLayout.LayoutParams(0,-2,1)); item.setOnClickListener(v->showShell(page));
    }
    private void homePage(){
        LinearLayout hero=column(); hero.setPadding(20,20,20,20); hero.setBackground(shape(DARK,22));
        hero.addView(text("GREAT PLACE TO GROW",11,YELLOW,true));
        TextView h=text("Welcome to\nJunior Delhi Public School",25,Color.WHITE,true); h.setPadding(0,8,0,6); hero.addView(h);
        hero.addView(text("Jalalpur Road • Lalganj • Vaishali, Bihar",12,Color.WHITE,false));
        body.addView(hero);
        title("Quick actions");
        LinearLayout r=row(); tile(r,"Admission","Register new student","＋",()->showShell("admission")); tile(r,"Create Notice","Hindi / English","✎",()->showShell("notice")); body.addView(r);
        LinearLayout r2=row(); tile(r2,"Parent Contacts","Import & share","☎",()->showShell("parents")); tile(r2,"Staff Directory","Meet our team","★",()->showShell("staff")); body.addView(r2);
        title("School information");
        cardText("Established: 2024\nBoard: CBSE  •  Medium: English\nClasses: Play Group to Class 8\nAddress: Jalalpur Road, Near BSNL Tower, Lalganj, Vaishali, Bihar – 844121\nDirector: Upendra Kumar\nManaging Director: Mr. Vipul Kumar\nContact: 7033703370");
    }
    private void tile(LinearLayout parent,String title,String sub,String icon,Runnable action){
        LinearLayout c=column(); c.setPadding(14,14,10,14); c.setBackground(shape(Color.WHITE,18)); TextView ic=text(icon,25,GREEN,true); c.addView(ic); c.addView(text(title,14,DARK,true)); c.addView(text(sub,10,Color.GRAY,false));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1); p.setMargins(4,6,4,6); parent.addView(c,p); c.setOnClickListener(v->action.run());
    }
    private void title(String s){ TextView t=text(s,18,DARK,true); t.setPadding(2,20,0,8); body.addView(t); }
    private void cardText(String s){ TextView t=text(s,14,Color.DKGRAY,false); t.setPadding(16,16,16,16); t.setBackground(shape(Color.WHITE,16)); body.addView(t); }
    private void admissionPage(){
        title("Admission registration"); cardText("Enter student and guardian details. Records are currently saved on this device.");
        EditText name=field("Student full name"), dob=field("Date of birth"), cls=field("Applying for class"), father=field("Father's name"), mother=field("Mother's name"), mobile=field("Parent mobile number"), address=field("Full address");
        Button save=button("Save admission record"); body.addView(save,lp(-1,52));
        save.setOnClickListener(v->{ if(name.length()==0||mobile.length()==0){toast("Student name and parent mobile are required");return;}
            try{SharedPreferences p=getSharedPreferences(PREF,0); JSONArray a=new JSONArray(p.getString("registrations","[]")); JSONObject o=new JSONObject();
                o.put("student",val(name));o.put("dob",val(dob));o.put("class",val(cls));o.put("father",val(father));o.put("mother",val(mother));o.put("mobile",val(mobile));o.put("address",val(address));o.put("submitted",new Date().toString());a.put(o);p.edit().putString("registrations",a.toString()).apply();toast("Admission saved on this device");showShell("admin");
            }catch(Exception e){toast("Could not save record");}});
    }
    private void noticePage(){
        title("Notice maker"); cardText("Long Hindi and English text will wrap automatically. Preview height grows with the notice so content is not clipped.");
        EditText heading=field("Notice heading / शीर्षक"), message=field("Write full notice / पूरी सूचना लिखें"), date=field("Date / दिनांक");
        message.setMinLines(7); message.setGravity(Gravity.TOP|Gravity.START);
        Button preview=button("Generate & share notice image"); body.addView(preview,lp(-1,54));
        preview.setOnClickListener(v->{if(heading.length()==0||message.length()==0){toast("Enter notice heading and message");return;}
            String dt=date.length()==0?new SimpleDateFormat("dd-MM-yyyy",Locale.getDefault()).format(new Date()):val(date);
            shareBitmap(makeNotice(val(heading),val(message),dt));});
    }
    private Bitmap makeNotice(String heading,String message,String date){
        int w=1080, margin=86, maxText=908; Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL)); p.setTextSize(43);
        ArrayList<String> lines=wrap(message,p,maxText); Paint hp=new Paint(Paint.ANTI_ALIAS_FLAG); hp.setTypeface(Typeface.create("sans-serif",Typeface.BOLD)); hp.setTextSize(53);
        ArrayList<String> heads=wrap(heading,hp,maxText); int headerH=300, bodyTop=headerH+100+heads.size()*70+55, lineH=66, footer=190;
        int h=Math.max(1100,bodyTop+lines.size()*lineH+footer); Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888); Canvas c=new Canvas(b); c.drawColor(Color.rgb(255,255,250));
        p.setColor(GREEN); c.drawRect(0,0,w,headerH,p); p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD)); p.setTextSize(52); p.setColor(YELLOW); c.drawText("JUNIOR DELHI PUBLIC SCHOOL",w/2,92,p);
        p.setTextSize(31); p.setColor(Color.WHITE); c.drawText("Lalganj • Vaishali • Bihar",w/2,150,p); p.setTextSize(62); p.setColor(YELLOW); c.drawText("सूचना",w/2,245,p);
        hp.setColor(DARK); hp.setTextAlign(Paint.Align.CENTER); int y=headerH+95; for(String line:heads){c.drawText(line,w/2,y,hp);y+=70;}
        p.setTextAlign(Paint.Align.LEFT); p.setColor(Color.rgb(45,50,45)); p.setTextSize(43); y=bodyTop; for(String line:lines){c.drawText(line,margin,y,p);y+=lineH;}
        p.setColor(GREEN); p.setTextSize(34); p.setTextAlign(Paint.Align.RIGHT); c.drawText("दिनांक: "+date,w-margin,h-100,p);
        p.setColor(YELLOW); p.setStrokeWidth(9); c.drawLine(55,h-48,w-55,h-48,p); return b;
    }
    private ArrayList<String> wrap(String text,Paint p,int width){
        ArrayList<String> out=new ArrayList<>(); StringBuilder line=new StringBuilder();
        // Preserve explicit newlines and wrap by measured width (Unicode Hindi is measured by Android's font engine).
        for(String paragraph:text.split("\\n",-1)){String[] words=paragraph.split("\\s+"); for(String word:words){if(word.isEmpty())continue;String test=line.length()==0?word:line+" "+word;
            if(p.measureText(test)>width&&line.length()>0){out.add(line.toString());line.setLength(0);line.append(word);}else{if(line.length()>0)line.append(' ');line.append(word);}}
            out.add(line.toString());line.setLength(0);
        } return out;
    }
    private void shareBitmap(Bitmap bmp){
        try{File f=new File(getCacheDir(),"jdps-notice.png");FileOutputStream out=new FileOutputStream(f);bmp.compress(Bitmap.CompressFormat.PNG,100,out);out.close();Uri uri=FileProvider.getUriForFile(this,"in.jdps.school.fileprovider",f);
            Intent i=new Intent(Intent.ACTION_SEND);i.setType("image/png");i.putExtra(Intent.EXTRA_STREAM,uri);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Share JDPS notice"));}
        catch(Exception e){toast("Notice image could not be shared");}
    }
    private void staffPage(){
        title("Our school team"); cardText("Our teachers and staff work together to make every day a great place to grow.");
        ImageView photo=new ImageView(this); int id=getResources().getIdentifier("staff_team","drawable",getPackageName()); if(id!=0)photo.setImageResource(id);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP); photo.setBackground(shape(Color.WHITE,18)); photo.setClipToOutline(true);
        LinearLayout.LayoutParams pp=lp(-1,250); pp.bottomMargin=12; body.addView(photo,pp);
        TextView caption=text("JDPS • Our Staff",15,DARK,true); caption.setGravity(Gravity.CENTER); body.addView(caption);
    }
    private void parentsPage(){
        title("Parent contacts"); cardText("Import a CSV exported from Excel. This starter build stores numbers on this device. Select WhatsApp from the Android share options to share a prepared notice.");
        Button importBtn=button("Import parent numbers (CSV)"); body.addView(importBtn,lp(-1,52));
        importBtn.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("text/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,42);});
        Button share=button("Share a message with parents"); LinearLayout.LayoutParams p=lp(-1,52);p.topMargin=12;body.addView(share,p);
        share.setOnClickListener(v->{String msg="Dear Parents,\nPlease find the latest notice from Junior Delhi Public School. Regards, JDPS.";Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,msg);startActivity(Intent.createChooser(i,"Share using WhatsApp or another app"));});
        JSONArray a; try{a=new JSONArray(getSharedPreferences(PREF,0).getString("parent_numbers","[]"));}catch(Exception e){a=new JSONArray();}
        cardText("Saved parent numbers: "+a.length());
    }
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==42&&res==RESULT_OK&&data!=null){try{
        InputStream in=getContentResolver().openInputStream(data.getData());BufferedReader br=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8));ArrayList<String> nums=new ArrayList<>();String line;
        while((line=br.readLine())!=null){for(String cell:line.split(",")){String n=cell.replaceAll("[^0-9+]","");if(n.matches("\\+?\\d{10,13}")&&!nums.contains(n))nums.add(n);}}br.close();
        JSONArray a=new JSONArray();for(String n:nums)a.put(n);getSharedPreferences(PREF,0).edit().putString("parent_numbers",a.toString()).apply();toast(nums.size()+" parent numbers imported");showShell("parents");
    }catch(Exception e){toast("Could not read CSV. Export Excel as CSV first.");}}}
    private void adminPage(){
        title("Admin dashboard"); SharedPreferences pref=getSharedPreferences(PREF,0); JSONArray a;
        try{a=new JSONArray(pref.getString("registrations","[]"));}catch(Exception e){a=new JSONArray();}
        cardText("Admission records saved on this phone: "+a.length());
        Button records=button("View admission records"); body.addView(records,lp(-1,50)); records.setOnClickListener(v->showRecords());
        Button school=button("School profile"); LinearLayout.LayoutParams p=lp(-1,50);p.topMargin=10;body.addView(school,p);
        school.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Junior Delhi Public School").setMessage("Jalalpur Road, Near BSNL Tower, Lalganj, Vaishali, Bihar – 844121\nPhone: 7033703370\nDirector: Upendra Kumar\nManaging Director: Mr. Vipul Kumar").setPositiveButton("OK",null).show());
        Button logout=button("Logout");p=lp(-1,50);p.topMargin=10;body.addView(logout,p);logout.setOnClickListener(v->showLogin());
        cardText("Cloud sync is not configured yet. Google Sheets requires a secure backend or Apps Script endpoint before live syncing can be enabled.");
    }
    private void showRecords(){
        JSONArray a;try{a=new JSONArray(getSharedPreferences(PREF,0).getString("registrations","[]"));}catch(Exception e){a=new JSONArray();}
        StringBuilder s=new StringBuilder();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null)s.append(i+1).append(". ").append(o.optString("student")).append(" • ").append(o.optString("class")).append("\nParent: ").append(o.optString("mobile")).append("\n\n");}
        new AlertDialog.Builder(this).setTitle("Admission records").setMessage(s.length()==0?"No records yet":s.toString()).setPositiveButton("Close",null).show();
    }
    private EditText field(String hint){EditText e=new EditText(this);e.setHint(hint);e.setTextSize(15);e.setSingleLine(false);e.setPadding(14,10,14,10);e.setBackground(shape(Color.WHITE,14));LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=10;body.addView(e,p);return e;}
    private String val(EditText e){return e.getText().toString().trim();}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setTextSize(14);b.setAllCaps(false);b.setTypeface(null,1);b.setBackground(shape(GREEN,16));return b;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}

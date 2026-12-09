package in.jdps.school;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import androidx.core.content.FileProvider;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

public class MainActivity extends Activity {
    private static final String PREF="jdps_store";
    private static final String STAFF_PASSWORD="ALOK29"; // Replace with secure server-side authentication before production.
    private final int GREEN=Color.rgb(0,133,65), DARK=Color.rgb(0,83,47), DEEP=Color.rgb(0,65,39), YELLOW=Color.rgb(255,211,0), BG=Color.rgb(247,250,246), INK=Color.rgb(35,49,41), MUTED=Color.rgb(111,125,116), WHITE=Color.WHITE;
    private LinearLayout root, body;
    private String currentPage="home";

    @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(DEEP);getWindow().setNavigationBarColor(DEEP);getWindow().getDecorView().setSystemUiVisibility(0);showLogin();}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private GradientDrawable outline(int color,int radius,int stroke){GradientDrawable d=shape(color,radius);d.setStroke(dp(1),stroke);return d;}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(android.graphics.Typeface.DEFAULT,android.graphics.Typeface.BOLD);t.setIncludeFontPadding(true);return t;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void showLogin(){
        LinearLayout page=col(); page.setGravity(Gravity.CENTER); page.setPadding(dp(24),dp(30),dp(24),dp(26)); page.setBackgroundColor(BG);
        LinearLayout top=col(); top.setGravity(Gravity.CENTER); top.setPadding(dp(22),dp(26),dp(22),dp(24)); top.setBackground(shape(WHITE,28));
        ImageView logo=new ImageView(this); logo.setImageResource(R.mipmap.ic_launcher); logo.setScaleType(ImageView.ScaleType.FIT_CENTER); top.addView(logo,lp(150,150));
        TextView title=txt("Junior Delhi Public School",25,DARK,true); title.setGravity(Gravity.CENTER); title.setPadding(0,dp(14),0,0); top.addView(title,lp(-1,-2));
        TextView sub=txt("STAFF PORTAL  •  LALGANJ, VAISHALI",11,GREEN,true); sub.setGravity(Gravity.CENTER); sub.setPadding(0,dp(7),0,dp(22)); top.addView(sub,lp(-1,-2));
        TextView welcome=txt("Welcome back",20,INK,true); welcome.setGravity(Gravity.CENTER); top.addView(welcome,lp(-1,-2));
        TextView help=txt("Sign in to manage school activities",13,MUTED,false); help.setGravity(Gravity.CENTER); help.setPadding(0,dp(5),0,dp(18)); top.addView(help,lp(-1,-2));
        EditText pass=new EditText(this); pass.setSingleLine(true); pass.setHint("Enter staff password"); pass.setInputType(129); pass.setTextSize(16); pass.setPadding(dp(16),dp(8),dp(16),dp(8)); pass.setBackground(outline(BG,14,Color.rgb(226,235,227))); top.addView(pass,lp(-1,54));
        Button login=button("Login to JDPS  →"); LinearLayout.LayoutParams bp=lp(-1,54); bp.topMargin=dp(16); top.addView(login,bp);
        login.setOnClickListener(v->{hideKeyboard(pass); if(STAFF_PASSWORD.equals(pass.getText().toString()))showShell("home"); else toast("Incorrect password. Please try again.");});
        TextView note=txt("🔒  Authorized school staff only",12,MUTED,false); note.setGravity(Gravity.CENTER); note.setPadding(0,dp(18),0,0); top.addView(note);
        page.addView(top,lp(-1,-2)); TextView footer=txt("GREAT PLACE TO GROW",11,GREEN,true); footer.setGravity(Gravity.CENTER); footer.setPadding(0,dp(22),0,0); page.addView(footer); setContentView(page);
    }
    private void hideKeyboard(View v){try{((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(),0);}catch(Exception ignored){}}
    private void showShell(String page){
        currentPage=page; root=col(); root.setBackgroundColor(BG);
        LinearLayout header=row(); header.setPadding(dp(17),dp(12),dp(17),dp(12)); header.setBackgroundColor(GREEN);
        ImageView logo=new ImageView(this); logo.setImageResource(R.mipmap.ic_launcher); logo.setScaleType(ImageView.ScaleType.FIT_CENTER); header.addView(logo,lp(46,46));
        LinearLayout brand=col(); brand.setPadding(dp(11),0,0,0); brand.addView(txt("Junior DPS",21,WHITE,true)); brand.addView(txt("SCHOOL STAFF PORTAL",10,Color.rgb(232,255,239),true)); header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView badge=txt("STAFF",10,DARK,true); badge.setGravity(Gravity.CENTER); badge.setPadding(dp(12),dp(8),dp(12),dp(8)); badge.setBackground(shape(YELLOW,18)); header.addView(badge); root.addView(header,lp(-1,-2));
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(false); scroll.setClipToPadding(false); body=col(); body.setPadding(dp(16),dp(17),dp(16),dp(24)); scroll.addView(body); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=row(); nav.setPadding(dp(4),dp(7),dp(4),dp(7)); nav.setBackgroundColor(WHITE); nav.setElevation(dp(10));
        navItem(nav,"⌂","Home","home"); navItem(nav,"＋","Admission","admission"); navItem(nav,"✎","Notice","notice"); navItem(nav,"♧","Our Team","staff"); navItem(nav,"⚙","Admin","admin"); root.addView(nav,lp(-1,62)); setContentView(root);
        switch(page){case "admission":admissionPage();break;case "notice":noticePage();break;case "staff":staffPage();break;case "parents":parentsPage();break;case "admin":adminPage();break;default:homePage();}
    }
    private void navItem(LinearLayout nav,String glyph,String label,String page){LinearLayout item=col();item.setGravity(Gravity.CENTER);int color=page.equals(currentPage)?GREEN:MUTED;TextView a=txt(glyph,21,color,true);a.setGravity(Gravity.CENTER);item.addView(a);TextView b=txt(label,10,color,true);b.setGravity(Gravity.CENTER);item.addView(b);nav.addView(item,new LinearLayout.LayoutParams(0,-1,1));item.setOnClickListener(v->showShell(page));}
    private void homePage(){
        TextView hello=txt("GOOD DAY, SCHOOL TEAM",11,GREEN,true); hello.setPadding(dp(2),dp(2),0,dp(9)); body.addView(hello);
        LinearLayout hero=col(); hero.setPadding(dp(20),dp(21),dp(20),dp(20)); hero.setBackground(shape(DEEP,24));
        TextView eyebrow=txt("GREAT PLACE TO GROW",11,YELLOW,true); hero.addView(eyebrow);
        TextView welcome=txt("Everything your\nschool needs, in one place.",25,WHITE,true); welcome.setPadding(0,dp(10),0,dp(9)); hero.addView(welcome);
        hero.addView(txt("Junior Delhi Public School  •  Lalganj",12,Color.rgb(232,245,235),false));
        LinearLayout pill=row(); pill.setPadding(dp(12),dp(8),dp(12),dp(8)); pill.setBackground(shape(Color.rgb(0,99,55),18)); LinearLayout.LayoutParams pp=lp(-2,-2); pp.topMargin=dp(15); hero.addView(pill,pp); pill.addView(txt("●  STAFF ACCESS",10,YELLOW,true)); body.addView(hero);
        section("Quick access"); LinearLayout r=row(); tile(r,"Admission","New student entry","＋",()->showShell("admission")); tile(r,"Notice Maker","Create & share notice","✎",()->showShell("notice")); body.addView(r);
        LinearLayout r2=row(); tile(r2,"Parent Contacts","Import & share","☎",()->showShell("parents")); tile(r2,"Our Team","Meet our staff","♧",()->showShell("staff")); body.addView(r2);
        section("School overview"); LinearLayout stats=row(); stat(stats,"2024","Established"); stat(stats,"CBSE","Board"); stat(stats,"PG–8","Classes"); body.addView(stats);
        section("School information");
        LinearLayout info=col(); info.setPadding(dp(16),dp(16),dp(16),dp(16)); info.setBackground(shape(WHITE,18));
        info.addView(txt("Junior Delhi Public School",16,DARK,true)); TextView address=txt("Jalalpur Road, Near BSNL Tower, Lalganj, Vaishali, Bihar – 844121\nMedium: English\nDirector: Upendra Kumar\nManaging Director: Mr. Vipul Kumar\nContact: 7033703370",13,INK,false); address.setLineSpacing(dp(4),1f); address.setPadding(0,dp(9),0,0); info.addView(address); body.addView(info);
        TextView foot=txt("A place to learn, grow and discover.",12,MUTED,false); foot.setGravity(Gravity.CENTER); foot.setPadding(0,dp(20),0,0); body.addView(foot);
    }
    private void stat(LinearLayout parent,String value,String label){LinearLayout c=col();c.setGravity(Gravity.CENTER);c.setPadding(dp(8),dp(13),dp(8),dp(13));c.setBackground(shape(WHITE,16));TextView v=txt(value,18,GREEN,true);v.setGravity(Gravity.CENTER);c.addView(v);TextView l=txt(label,10,MUTED,false);l.setGravity(Gravity.CENTER);c.addView(l);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(3),0,dp(3),0);parent.addView(c,p);}
    private void tile(LinearLayout parent,String title,String sub,String icon,Runnable action){LinearLayout c=col();c.setPadding(dp(14),dp(14),dp(10),dp(14));c.setBackground(outline(WHITE,18,Color.rgb(235,241,235)));TextView ic=txt(icon,25,GREEN,true);c.addView(ic);TextView t=txt(title,14,DARK,true);t.setPadding(0,dp(5),0,dp(2));c.addView(t);c.addView(txt(sub,10,MUTED,false));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(4),dp(5),dp(4),dp(5));parent.addView(c,p);c.setOnClickListener(v->action.run());}
    private void section(String s){TextView t=txt(s,18,DARK,true);t.setPadding(dp(2),dp(19),0,dp(9));body.addView(t);}
    private void cardText(String s){TextView t=txt(s,14,INK,false);t.setLineSpacing(dp(3),1f);t.setPadding(dp(15),dp(15),dp(15),dp(15));t.setBackground(shape(WHITE,16));body.addView(t);}
    private EditText field(String hint){EditText e=new EditText(this);e.setHint(hint);e.setTextSize(15);e.setPadding(dp(14),dp(9),dp(14),dp(9));e.setBackground(outline(WHITE,13,Color.rgb(225,234,226)));LinearLayout.LayoutParams p=lp(-1,-2);p.bottomMargin=dp(10);body.addView(e,p);return e;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(WHITE);b.setTextSize(14);b.setAllCaps(false);b.setTypeface(null,1);b.setBackground(shape(GREEN,14));b.setBackgroundTintList(ColorStateList.valueOf(GREEN));return b;}
    private void admissionPage(){section("Admission registration");cardText("Enter student and guardian details. Records in this build are saved on this device.");EditText name=field("Student full name *"),dob=field("Date of birth"),cls=field("Applying for class"),father=field("Father's name"),mother=field("Mother's name"),mobile=field("Parent mobile number *"),address=field("Full address");Button save=button("SAVE ADMISSION RECORD");body.addView(save,lp(-1,52));save.setOnClickListener(v->{if(name.length()==0||mobile.length()==0){toast("Student name and parent mobile are required");return;}try{SharedPreferences p=getSharedPreferences(PREF,0);JSONArray a=new JSONArray(p.getString("registrations","[]"));JSONObject o=new JSONObject();o.put("student",val(name));o.put("dob",val(dob));o.put("class",val(cls));o.put("father",val(father));o.put("mother",val(mother));o.put("mobile",val(mobile));o.put("address",val(address));o.put("submitted",new Date().toString());a.put(o);p.edit().putString("registrations",a.toString()).apply();toast("Admission saved on this device");showShell("admin");}catch(Exception ex){toast("Could not save record");}});}
    private void noticePage(){
        section("Notice Maker"); cardText("Create a clean school notice in Hindi or English. The exported notice uses automatic line wrapping and expands vertically for longer text.");
        EditText heading=field("Notice heading / शीर्षक"); EditText message=field("Write the complete notice here / पूरी सूचना लिखें"); message.setMinLines(8); message.setGravity(Gravity.TOP|Gravity.START); message.setInputType( android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES );
        EditText date=field("Date / दिनांक (optional)"); Button preview=button("Generate & Share Notice  →"); body.addView(preview,lp(-1,54));
        preview.setOnClickListener(v->{if(heading.length()==0||message.length()==0){toast("Please enter notice heading and message");return;}String dt=date.length()==0?new SimpleDateFormat("dd MMMM yyyy",Locale.getDefault()).format(new Date()):val(date);hideKeyboard(message);shareBitmap(makeNotice(val(heading),val(message),dt));});
    }
    private Bitmap makeNotice(String heading,String message,String date){
        final int w=1080, margin=88, contentW=w-margin*2;
        TextPaint bodyPaint=new TextPaint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
        bodyPaint.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));
        bodyPaint.setTextSize(42); bodyPaint.setColor(INK);
        TextPaint titlePaint=new TextPaint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
        titlePaint.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        titlePaint.setTextSize(54); titlePaint.setColor(DARK);
        StaticLayout titleLayout=makeLayout(heading,titlePaint,contentW);
        StaticLayout bodyLayout=makeLayout(message,bodyPaint,contentW);
        int headerH=300, titleTop=headerH+70, bodyTop=titleTop+titleLayout.getHeight()+48;
        int footerH=190, h=Math.max(1120,bodyTop+bodyLayout.getHeight()+footerH);
        Bitmap bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(bmp); c.drawColor(Color.rgb(255,255,251));
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(GREEN); c.drawRect(0,0,w,headerH,p);
        p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD)); p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(49); p.setColor(YELLOW); c.drawText("JUNIOR DELHI PUBLIC SCHOOL",w/2,82,p);
        p.setTextSize(30); p.setColor(WHITE); c.drawText("Lalganj  •  Vaishali  •  Bihar",w/2,142,p);
        p.setTextSize(62); p.setColor(YELLOW); c.drawText("सूचना",w/2,244,p);
        c.save(); c.translate(margin,titleTop); titleLayout.draw(c); c.restore();
        c.save(); c.translate(margin,bodyTop); bodyLayout.draw(c); c.restore();
        p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD)); p.setTextSize(34); p.setTextAlign(Paint.Align.RIGHT); p.setColor(GREEN);
        c.drawText("दिनांक: "+date,w-margin,h-104,p);
        p.setColor(YELLOW); p.setStrokeWidth(9); c.drawLine(55,h-48,w-55,h-48,p);
        return bmp;
    }
    private StaticLayout makeLayout(String text,TextPaint paint,int width){
        if(Build.VERSION.SDK_INT>=23){
            return StaticLayout.Builder.obtain(text,0,text.length(),paint,width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(true)
                .setLineSpacing(12f,1.0f)
                .setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY)
                .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE)
                .build();
        }
        return new StaticLayout(text,paint,width,Layout.Alignment.ALIGN_NORMAL,1.0f,12f,true);
    }
    private void shareBitmap(Bitmap bmp){try{File f=new File(getCacheDir(),"jdps-notice-"+System.currentTimeMillis()+".png");FileOutputStream out=new FileOutputStream(f);bmp.compress(Bitmap.CompressFormat.PNG,100,out);out.flush();out.close();Uri uri=FileProvider.getUriForFile(this,"in.jdps.school.fileprovider",f);Intent i=new Intent(Intent.ACTION_SEND);i.setType("image/png");i.putExtra(Intent.EXTRA_STREAM,uri);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Share JDPS notice"));}catch(Exception e){toast("Notice image could not be shared");}}
    private void staffPage(){section("Our Team");TextView intro=txt("The people who make every day a great place to grow.",14,MUTED,false);intro.setPadding(dp(2),0,0,dp(14));body.addView(intro);ImageView photo=new ImageView(this);int id=getResources().getIdentifier("staff_team","drawable",getPackageName());if(id!=0)photo.setImageResource(id);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);photo.setBackground(shape(WHITE,20));photo.setClipToOutline(true);LinearLayout.LayoutParams pp=lp(-1,285);pp.bottomMargin=dp(12);body.addView(photo,pp);TextView caption=txt("JUNIOR DELHI PUBLIC SCHOOL  •  OUR STAFF",12,GREEN,true);caption.setGravity(Gravity.CENTER);caption.setPadding(0,dp(7),0,dp(15));body.addView(caption);cardText("Our teachers and staff work together to support students, encourage curiosity and create a positive learning environment.");}
    private void parentsPage(){section("Parent contacts");cardText("Import a CSV exported from Excel. This starter build stores contacts on this device. Choose WhatsApp from the Android share menu to share a prepared message.");Button imp=button("IMPORT PARENT NUMBERS (CSV)");body.addView(imp,lp(-1,52));imp.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("text/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,42);});Button share=button("SHARE MESSAGE WITH PARENTS");LinearLayout.LayoutParams sp=lp(-1,52);sp.topMargin=dp(12);body.addView(share,sp);share.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,"Dear Parents,\nPlease find the latest notice from Junior Delhi Public School.\nRegards, JDPS");startActivity(Intent.createChooser(i,"Share using WhatsApp or another app"));});JSONArray a;try{a=new JSONArray(getSharedPreferences(PREF,0).getString("parent_numbers","[]"));}catch(Exception e){a=new JSONArray();}section("Saved contacts");cardText("Parent mobile numbers imported: "+a.length());}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==42&&res==RESULT_OK&&data!=null){try{InputStream in=getContentResolver().openInputStream(data.getData());BufferedReader br=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8));ArrayList<String> nums=new ArrayList<>();String line;while((line=br.readLine())!=null){for(String cell:line.split(",")){String n=cell.replaceAll("[^0-9+]","");if(n.matches("\\+?\\d{10,13}")&&!nums.contains(n))nums.add(n);}}br.close();JSONArray a=new JSONArray();for(String n:nums)a.put(n);getSharedPreferences(PREF,0).edit().putString("parent_numbers",a.toString()).apply();toast(nums.size()+" parent numbers imported");showShell("parents");}catch(Exception e){toast("Could not read CSV. Export Excel as CSV first.");}}}
    private void adminPage(){section("Admin dashboard");SharedPreferences pref=getSharedPreferences(PREF,0);JSONArray a;try{a=new JSONArray(pref.getString("registrations","[]"));}catch(Exception e){a=new JSONArray();}cardText("Admission records saved on this phone: "+a.length());Button records=button("VIEW ADMISSION RECORDS");body.addView(records,lp(-1,50));records.setOnClickListener(v->showRecords());Button parent=button("PARENT CONTACTS");LinearLayout.LayoutParams p=lp(-1,50);p.topMargin=dp(10);body.addView(parent,p);parent.setOnClickListener(v->showShell("parents"));Button logout=button("LOG OUT");p=lp(-1,50);p.topMargin=dp(10);body.addView(logout,p);logout.setOnClickListener(v->showLogin());section("School profile");cardText("Junior Delhi Public School\nJalalpur Road, Near BSNL Tower, Lalganj, Vaishali, Bihar – 844121\nDirector: Upendra Kumar\nManaging Director: Mr. Vipul Kumar\nContact: 7033703370\n\nCloud sync is not configured. Admission records are stored locally on this device.");}
    private void showRecords(){JSONArray a;try{a=new JSONArray(getSharedPreferences(PREF,0).getString("registrations","[]"));}catch(Exception e){a=new JSONArray();}StringBuilder s=new StringBuilder();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null)s.append(i+1).append(". ").append(o.optString("student")).append(" • ").append(o.optString("class")).append("\nParent: ").append(o.optString("mobile")).append("\n\n");}new AlertDialog.Builder(this).setTitle("Admission records").setMessage(s.length()==0?"No records yet":s.toString()).setPositiveButton("Close",null).show();}
    private String val(EditText e){return e.getText().toString().trim();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}

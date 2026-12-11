package in.jdps.school;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import androidx.core.content.FileProvider;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

public class MainActivity extends Activity {
    private static final String PREF = "jdps_store";
    private static final String SHEETS_API_URL = "https://script.google.com/macros/s/AKfycbwKk_ZkMM0AxHaEpOnDRW_9c_cFnrhyUfF0lbvsLRe8d6yznSm62SHEvF8Yno4iXr59/exec";
    private static final String SHEETS_API_KEY = "JDPS_STAFF_2026_SECURE_KEY";
    private static final int GREEN = Color.rgb(79, 70, 229);
    private static final int DARK = Color.rgb(17, 24, 39);
    private static final int DEEP = Color.rgb(24, 31, 54);
    private static final int YELLOW = Color.rgb(199, 210, 254);
    private static final int BG = Color.rgb(246, 247, 251);
    private static final int MUTED = Color.rgb(107, 114, 128);
    private static final int LINE = Color.rgb(229, 231, 239);
    private static final int SOFT_GREEN = Color.rgb(238, 242, 255);
    private LinearLayout root, body;
    private String currentPage = "home";
private final ArrayDeque<String> pageHistory = new ArrayDeque<>();
private boolean navigatingBack = false;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(24, 31, 54));
        getWindow().setNavigationBarColor(Color.WHITE);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
        showPublicHome();
    }

    private void showPublicHome() {
        LinearLayout page = column();
        page.setPadding(dp(18), dp(18), dp(18), dp(24));
        page.setBackgroundColor(Color.rgb(239, 247, 255));
        LinearLayout top = row();
        ImageView logo = new ImageView(this);
        int logoId = getResources().getIdentifier("ic_launcher", "mipmap", getPackageName());
        if (logoId != 0) logo.setImageResource(logoId);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        top.addView(logo, lp(52, 52));
        LinearLayout school = column();
        school.setPadding(dp(10), 0, 0, 0);
        school.addView(text("Junior Delhi Public School", 16, DARK, true));
        school.addView(text("Lalganj • Vaishali, Bihar", 11, MUTED, false));
        top.addView(school, new LinearLayout.LayoutParams(0, -2, 1));
        Button admin = button("Admin");
        admin.setTextSize(11);
        top.addView(admin, lp(72, 40));
        admin.setOnClickListener(v -> requestAdminAccess());
        page.addView(top);
        LinearLayout hero = column();
        hero.setPadding(dp(20), dp(22), dp(20), dp(22));
        hero.setBackground(shape(Color.WHITE, 24));
        hero.addView(text("Welcome to JDPS! 🌈", 25, Color.rgb(35, 75, 125), true));
        TextView sub = text("Learn • Play • Grow • Shine", 13, MUTED, true);
        sub.setPadding(0, dp(7), 0, 0);
        hero.addView(sub);
        LinearLayout.LayoutParams hp = lp(-1, -2); hp.topMargin = dp(18);
        page.addView(hero, hp);
        TextView prompt = text("What would you like to do today?", 17, DARK, true);
        prompt.setPadding(dp(3), dp(22), 0, dp(10));
        page.addView(prompt);
        LinearLayout first = row();
        publicTile(first, "👩‍🏫", "Teacher Login", "Check homework & manage classes", () -> requestTeacherAccess());
        publicTile(first, "🎥", "Online Class", "Join your class meeting", () -> showOnlineClasses());
        page.addView(first);
        LinearLayout second = row();
        publicTile(second, "📸", "Submit Homework", "Send your notebook pages", () -> studentHomeworkPage());
        publicTile(second, "📝", "Student Registration", "Register and pay ₹500", () -> showShell("admission"));
        page.addView(second);
        TextView footer = text("A happy place for every young learner 💙", 12, MUTED, false);
        footer.setGravity(Gravity.CENTER); footer.setPadding(0, dp(22), 0, 0); page.addView(footer);
        setContentView(page);
    }

    private void publicTile(LinearLayout parent, String icon, String title, String desc, Runnable action) {
        LinearLayout card = column(); card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(15), dp(12), dp(15));
        card.setBackground(outline(Color.WHITE, 20, Color.rgb(222, 234, 247)));
        card.addView(text(icon, 31, DARK, true));
        TextView heading = text(title, 14, DARK, true); heading.setPadding(0, dp(8), 0, dp(3)); card.addView(heading);
        card.addView(text(desc, 10, MUTED, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(150), 1);
        p.setMargins(dp(4), dp(5), dp(4), dp(5)); parent.addView(card, p);
        card.setOnClickListener(v -> action.run());
    }

    private void requestTeacherAccess() {
        EditText password = new EditText(this); password.setSingleLine(true);
        password.setHint("Teacher password"); password.setInputType(129);
        new AlertDialog.Builder(this).setTitle("Teacher Login").setView(password)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Login", (d, w) -> {
                if ("ALOK29".equals(password.getText().toString())) showShell("home");
                else toast("Incorrect teacher password");
            }).show();
    }

    private void requestAdminAccess() {
        EditText password = new EditText(this); password.setSingleLine(true);
        password.setHint("Admin password"); password.setInputType(129);
        new AlertDialog.Builder(this).setTitle("Admin Panel").setView(password)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Continue", (d, w) -> {
                if ("ADMIN29".equals(password.getText().toString())) showShell("admin");
                else toast("Incorrect admin password");
            }).show();
    }

    private void studentHomeworkPage() {
        LinearLayout page = column(); page.setPadding(dp(20), dp(22), dp(20), dp(24)); page.setBackgroundColor(BG);
        page.addView(text("Submit Homework", 23, DARK, true));
        page.addView(text("Select your class and enter your details before choosing notebook photos.", 13, MUTED, false));
        Spinner cls = new Spinner(this);
        String[] classes = {"Select class", "LKG", "UKG", "Class 1", "Class 2", "Class 3", "Class 4", "Class 5", "Class 6", "Class 7", "Class 8"};
        cls.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, classes));
        page.addView(cls, lp(-1, 52));
        EditText student = new EditText(this); student.setHint("Student name"); page.addView(student, lp(-1, 52));
        EditText roll = new EditText(this); roll.setHint("Roll number"); roll.setInputType(2); page.addView(roll, lp(-1, 52));
        Spinner subject = new Spinner(this);
        String[] subjects = {"Select subject", "English", "Hindi", "Mathematics", "Science", "Social Studies", "Computer"};
        subject.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, subjects));
        page.addView(subject, lp(-1, 52));
        Button camera = button("Choose homework page photo"); page.addView(camera, lp(-1, 52));
        camera.setOnClickListener(v -> {
            if (cls.getSelectedItemPosition() == 0 || student.length() == 0 || subject.getSelectedItemPosition() == 0) {
                toast("Please select class, subject and enter student name first"); return;
            }
            Intent pick = new Intent(Intent.ACTION_GET_CONTENT); pick.setType("image/*");
            startActivityForResult(Intent.createChooser(pick, "Choose homework page photo"), 44);
        });
        Button back = button("Back to Home"); LinearLayout.LayoutParams bp = lp(-1, 48); bp.topMargin = dp(12);
        page.addView(back, bp); back.setOnClickListener(v -> showPublicHome()); setContentView(page);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private GradientDrawable outline(int color, int radius, int strokeColor) {
        GradientDrawable d = shape(color, radius);
        d.setStroke(dp(1), strokeColor);
        return d;
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, 1);
        t.setIncludeFontPadding(true);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }

    private void showLogin() {
        LinearLayout page = column();
        page.setGravity(Gravity.CENTER);
        page.setPadding(dp(26), dp(28), dp(26), dp(28));
        page.setBackgroundColor(BG);

        LinearLayout logoWrap = column();
        logoWrap.setGravity(Gravity.CENTER);
        logoWrap.setBackground(shape(Color.WHITE, 28));
        logoWrap.setElevation(dp(5));
        ImageView logo = new ImageView(this);
        int logoId = getResources().getIdentifier("ic_launcher", "mipmap", getPackageName());
        if (logoId != 0) logo.setImageResource(logoId);
        else {
            TextView monogram = text("JDPS", 28, GREEN, true);
            monogram.setGravity(Gravity.CENTER);
            logoWrap.addView(monogram, lp(112, 112));
        }
        if (logoId != 0) {
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            logoWrap.addView(logo, lp(112, 112));
        }
        page.addView(logoWrap, lp(132, 132));

        TextView title = text("Junior Delhi Public School", 25, DARK, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(22), 0, dp(4));
        page.addView(title);

        TextView subtitle = text("STAFF PORTAL  •  LALGANJ, VAISHALI", 12, GREEN, true);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, dp(28));
        page.addView(subtitle);

        Button studentClasses = button("Online Classes  •  Student / Teacher");
        LinearLayout.LayoutParams classLp = lp(-1, 52);
        classLp.bottomMargin = dp(22);
        page.addView(studentClasses, classLp);
        studentClasses.setOnClickListener(v -> showOnlineClasses());

        TextView label = text("STAFF PASSWORD", 11, MUTED, true);
        label.setPadding(dp(3), 0, 0, dp(7));
        page.addView(label);

        EditText pass = new EditText(this);
        pass.setSingleLine(true);
        pass.setHint("Enter your password");
        pass.setTextSize(16);
        pass.setInputType(129);
        pass.setPadding(dp(16), 0, dp(16), 0);
        pass.setBackground(outline(Color.WHITE, 15, Color.rgb(224, 232, 222)));
        page.addView(pass, lp(-1, 54));

        Button login = button("Login to staff portal");
        LinearLayout.LayoutParams bp = lp(-1, 54);
        bp.topMargin = dp(14);
        page.addView(login, bp);
        login.setOnClickListener(v -> {
            if ("ALOK29".equals(pass.getText().toString())) {
                hideKeyboard(pass);
                showShell("home");
            } else {
                pass.setError("Incorrect password");
            }
        });

        TextView note = text("Authorized school staff only", 12, MUTED, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(22), 0, 0);
        page.addView(note);
        setContentView(page);
    }

    private void hideKeyboard(View v) {
        try {
            ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(v.getWindowToken(), 0);
        } catch (Exception ignored) {}
    }

    private void showShell(String page) {
        if (!navigatingBack && currentPage != null && !page.equals(currentPage)) pageHistory.push(currentPage);
        currentPage = page;
        root = column();
        root.setBackgroundColor(BG);

        LinearLayout header = row();
        header.setPadding(dp(18), dp(12), dp(18), dp(12));
        header.setBackgroundColor(Color.WHITE);
        TextView monogram = text("JD", 17, Color.WHITE, true);
        monogram.setGravity(Gravity.CENTER);
        monogram.setBackground(shape(GREEN, 13));
        header.addView(monogram, lp(44, 44));
        LinearLayout titles = column();
        titles.setPadding(dp(12), 0, 0, 0);
        titles.addView(text("Junior Delhi Public School", 15, DARK, true));
        titles.addView(text("STAFF WORKSPACE  /  LALGANJ", 9, MUTED, true));
        header.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));
        TextView badge = text("STAFF", 9, GREEN, true);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(shape(SOFT_GREEN, 18));
        header.addView(badge, lp(48, 30));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setFillViewport(false);
        body = column();
        body.setPadding(dp(17), dp(18), dp(17), dp(24));
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout navWrap = column();
        navWrap.setPadding(dp(12), dp(8), dp(12), dp(8));
        navWrap.setBackgroundColor(Color.WHITE);
        navWrap.setElevation(dp(12));
        LinearLayout nav = row();
        nav.setBackground(shape(Color.WHITE, 18));
        nav.setPadding(dp(4), dp(5), dp(4), dp(5));
        navItem(nav, "⌂", "Home", "home");
        navItem(nav, "＋", "Admission", "admission");
        navItem(nav, "✎", "Notice", "notice");
        navItem(nav, "★", "Team", "staff");
        navItem(nav, "⚙", "Admin", "admin");
        navItemShare(nav);
        navWrap.addView(nav);
        root.addView(navWrap);
        setContentView(root);

        switch (page) {
            case "admission": admissionPage(); break;
            case "notice": noticePage(); break;
            case "staff": staffPage(); break;
            case "parents": parentsPage(); break;
            case "admin": adminPage(); break;
            case "online": showOnlineClasses(); break;
            default: homePage();
        }
    }

    private void navItem(LinearLayout nav, String glyph, String label, String page) {
        boolean active = page.equals(currentPage);
        LinearLayout item = column();
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(3), dp(8), dp(3), dp(8));
        TextView icon = text(glyph, 20, active ? GREEN : MUTED, true);
        icon.setGravity(Gravity.CENTER);
        item.addView(icon);
        TextView caption = text(label, 9, active ? GREEN : MUTED, active);
        caption.setGravity(Gravity.CENTER);
        item.addView(caption);
        if (active) item.setBackground(shape(SOFT_GREEN, 13));
        nav.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
        item.setOnClickListener(v -> {
            if ("admin".equals(page)) requestAdminAccess();
            else showShell(page);
        });
    }

    private void navItemShare(LinearLayout nav) {
        LinearLayout item = column();
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(3), dp(8), dp(3), dp(8));
        TextView icon = text("↗", 20, MUTED, true);
        icon.setGravity(Gravity.CENTER);
        item.addView(icon);
        TextView caption = text("Share", 9, MUTED, false);
        caption.setGravity(Gravity.CENTER);
        item.addView(caption);
        nav.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
        item.setOnClickListener(v -> shareInstalledApk());
    }

    private void shareInstalledApk() {
        try {
            File source = new File(getApplicationInfo().sourceDir);
            File apk = new File(getCacheDir(), "JDPS-Staff-App.apk");
            try (InputStream in = new FileInputStream(source);
                 OutputStream out = new FileOutputStream(apk)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            }
            Uri uri = FileProvider.getUriForFile(
                this, "in.jdps.school.fileprovider", apk
            );
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/vnd.android.package-archive");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.putExtra(Intent.EXTRA_SUBJECT, "JDPS Staff App APK");
            send.putExtra(Intent.EXTRA_TEXT, "Junior Delhi Public School – Staff App");
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(send, "Share JDPS Staff App"));
        } catch (Exception e) {
            toast("Could not share APK: " + e.getMessage());
        }
    }

    private void sectionTitle(String s, String sub) {
        TextView t = text(s, 19, DARK, true);
        t.setPadding(dp(1), dp(17), 0, dp(4));
        body.addView(t);
        if (sub != null && !sub.isEmpty()) {
            TextView st = text(sub, 12, MUTED, false);
            st.setPadding(dp(1), 0, 0, dp(10));
            body.addView(st);
        }
    }

    private void homePage() {
        TextView eyebrow = text("MONDAY – FRIDAY  •  STAFF WORKSPACE", 10, GREEN, true);
        eyebrow.setPadding(dp(2), 0, 0, dp(8));
        body.addView(eyebrow);

        LinearLayout hero = column();
        hero.setPadding(dp(22), dp(24), dp(22), dp(24));
        hero.setBackground(shape(GREEN, 24));
        TextView tag = text("JDPS  /  STAFF PORTAL", 10, Color.WHITE, true);
        hero.addView(tag);
        TextView welcome = text("Welcome back.\nLet's get things done.", 27, Color.WHITE, true);
        welcome.setPadding(0, dp(12), 0, dp(8));
        hero.addView(welcome);
        hero.addView(text("Your everyday school tools, all in one place.", 12, Color.rgb(235, 235, 255), false));
        TextView established = text("CBSE  •  ENGLISH MEDIUM  •  EST. 2024", 9, Color.WHITE, true);
        established.setPadding(0, dp(18), 0, 0);
        hero.addView(established);
        body.addView(hero);

        SharedPreferences pref = getSharedPreferences(PREF, 0);
        int admissions = 0, parents = 0;
        try { admissions = new JSONArray(pref.getString("registrations", "[]")).length(); } catch (Exception ignored) {}
        try { parents = new JSONArray(pref.getString("parent_numbers", "[]")).length(); } catch (Exception ignored) {}

        sectionTitle("At a glance", "Your saved records on this device");
        LinearLayout stats = row();
        statCard(stats, "ADMISSIONS", String.valueOf(admissions));
        statCard(stats, "PARENT CONTACTS", String.valueOf(parents));
        body.addView(stats);

        sectionTitle("Online learning", "Class-wise live Google Meet sessions");
        Button online = button("Open Online Classes");
        body.addView(online, lp(-1, 50));
        online.setOnClickListener(v -> showOnlineClasses());

        sectionTitle("Quick actions", "The tools you use most");
        LinearLayout r1 = row();
        tile(r1, "Admission", "Register a student", "＋", () -> showShell("admission"));
        tile(r1, "Create Notice", "Hindi / English", "✎", () -> showShell("notice"));
        body.addView(r1);
        LinearLayout r2 = row();
        tile(r2, "Parent Contacts", "Import & share", "☎", () -> showShell("parents"));
        tile(r2, "Our Team", "Meet our staff", "★", () -> showShell("staff"));
        body.addView(r2);

        sectionTitle("School profile", "Junior Delhi Public School • Lalganj");
        cardText("Established: 2024\nBoard: CBSE  •  Medium: English\nClasses: Play Group to Class 8\nAddress: Jalalpur Road, Near BSNL Tower, Lalganj, Vaishali, Bihar – 844121\nDirector: Upendra Kumar\nManaging Director: Mr. Vipul Kumar\nContact: 7033703370");
    }

    private void tile(LinearLayout parent, String heading, String sub, String glyph, Runnable action) {
        LinearLayout c = column();
        c.setPadding(dp(17), dp(17), dp(15), dp(16));
        c.setBackground(outline(Color.WHITE, 18, LINE));
        c.setElevation(dp(1));
        TextView ic = text(glyph, 27, GREEN, true);
        c.addView(ic);
        TextView h = text(heading, 14, DARK, true);
        h.setPadding(0, dp(5), 0, dp(2));
        c.addView(h);
        c.addView(text(sub, 10, MUTED, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(132), 1);
        p.setMargins(dp(4), dp(5), dp(4), dp(5));
        parent.addView(c, p);
        c.setOnClickListener(v -> action.run());
    }

    private void cardText(String s) {
        TextView t = text(s, 14, Color.rgb(54, 64, 56), false);
        t.setPadding(dp(17), dp(16), dp(17), dp(16));
        t.setBackground(outline(Color.WHITE, 18, LINE));
        t.setLineSpacing(dp(3), 1.05f);
        body.addView(t);
    }

    private EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(14);
        e.setSingleLine(false);
        e.setPadding(dp(14), dp(9), dp(14), dp(9));
        e.setBackground(outline(Color.WHITE, 14, LINE));
        LinearLayout.LayoutParams p = lp(-1, -2);
        p.bottomMargin = dp(10);
        body.addView(e, p);
        return e;
    }

    private String val(EditText e) { return e.getText().toString().trim(); }

    private void admissionPage() {
        sectionTitle("New admission", "Student and parent details");
        cardText("Registration charge: ₹500. Admission is free of cost. Complete the details, then choose a payment method.");
        EditText name = field("Student full name *");
        EditText dob = field("Date of birth (select from calendar)");
        dob.setFocusable(false);
        dob.setClickable(true);
        dob.setCompoundDrawablesWithIntrinsicBounds(0, 0, android.R.drawable.ic_menu_my_calendar, 0);
        dob.setOnClickListener(v -> {
            Calendar today = Calendar.getInstance();
            DatePickerDialog picker = new DatePickerDialog(this, (view, year, month, day) ->
                dob.setText(String.format(Locale.getDefault(), "%02d-%02d-%04d", day, month + 1, year)),
                today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));
            picker.getDatePicker().setMaxDate(today.getTimeInMillis());
            picker.show();
        });
        TextView classLabel = text("Applying for class", 12, MUTED, true);
        classLabel.setPadding(dp(2), 0, 0, dp(6));
        body.addView(classLabel);
        Spinner cls = new Spinner(this);
        String[] classOptions = {"Select class", "Play Group", "Nursery", "LKG", "UKG",
            "Class 1", "Class 2", "Class 3", "Class 4", "Class 5", "Class 6", "Class 7", "Class 8"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        cls.setAdapter(adapter);
        cls.setBackground(outline(Color.WHITE, 14, LINE));
        LinearLayout.LayoutParams cp = lp(-1, 52); cp.bottomMargin = dp(10);
        body.addView(cls, cp);
        EditText father = field("Father's name");
        EditText mother = field("Mother's name");
        EditText mobile = field("Parent mobile number *");
        EditText address = field("Full address");
        Button next = button("Next • Choose payment method");
        body.addView(next, lp(-1, 54));
        next.setOnClickListener(v -> {
            if (name.length() == 0 || mobile.length() == 0 || cls.getSelectedItemPosition() == 0) {
                toast("Enter student name, mobile number and select class");
                return;
            }
            JSONObject record = new JSONObject();
            String regId = "JDPS-" + System.currentTimeMillis();
            try {
                record.put("action", "add");
                record.put("key", SHEETS_API_KEY);
                record.put("registrationId", regId);
                record.put("student", val(name));
                record.put("dob", val(dob));
                record.put("class", cls.getSelectedItem().toString());
                record.put("father", val(father));
                record.put("mother", val(mother));
                record.put("mobile", val(mobile));
                record.put("address", val(address));
                record.put("amount", 500);
                record.put("paymentStatus", "PENDING");
                record.put("paymentMode", "");
            } catch (Exception ex) { toast("Could not prepare registration"); return; }
            showPaymentSelection(record);
        });
    }

    private void showPaymentSelection(JSONObject record) {
        body.removeAllViews();
        sectionTitle("Choose payment method", "Select one option, then tap Next");
        cardText("Student: " + record.optString("student") + "\\nRegistration charge: ₹500\\nAdmission fee: FREE");
        RadioGroup choices = new RadioGroup(this);
        choices.setOrientation(RadioGroup.VERTICAL);
        choices.setPadding(dp(12), dp(8), dp(12), dp(8));
        choices.setBackground(outline(Color.WHITE, 16, LINE));

        RadioButton gpay = new RadioButton(this);
        gpay.setId(View.generateViewId());
        gpay.setText("  Google Pay");
        gpay.setTextSize(16); gpay.setTextColor(DARK);
        setPaymentAppIcon(gpay, "com.google.android.apps.nbu.paisa.user", "G");
        gpay.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));
        choices.addView(gpay, lp(-1, 58));

        RadioButton phonepe = new RadioButton(this);
        phonepe.setId(View.generateViewId());
        phonepe.setText("  PhonePe");
        phonepe.setTextSize(16); phonepe.setTextColor(DARK);
        setPaymentAppIcon(phonepe, "com.phonepe.app", "P");
        phonepe.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));
        choices.addView(phonepe, lp(-1, 58));

        RadioButton paytm = new RadioButton(this);
        paytm.setId(View.generateViewId());
        paytm.setText("  Paytm");
        paytm.setTextSize(16); paytm.setTextColor(DARK);
        setPaymentAppIcon(paytm, "net.one97.paytm", "P");
        paytm.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));
        choices.addView(paytm, lp(-1, 58));

        RadioButton cash = new RadioButton(this);
        cash.setId(View.generateViewId());
        cash.setText("  Cash payment at school");
        cash.setTextSize(16); cash.setTextColor(DARK);
        cash.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));
        choices.addView(cash, lp(-1, 58));
        body.addView(choices, lp(-1, -2));

        TextView note = text("Payment status will remain PENDING until the school verifies receipt of ₹500.", 12, MUTED, false);
        note.setPadding(dp(4), dp(12), dp(4), dp(12));
        body.addView(note);
        Button next = button("Next • Submit registration");
        body.addView(next, lp(-1, 54));
        Button back = button("Back to details");
        LinearLayout.LayoutParams backLp = lp(-1, 48); backLp.topMargin = dp(8);
        body.addView(back, backLp);
        back.setOnClickListener(v -> admissionPage());

        next.setOnClickListener(v -> {
            int selected = choices.getCheckedRadioButtonId();
            if (selected == -1) {
                toast("Please select G Pay, PhonePe or Cash");
                return;
            }
            String mode = selected == gpay.getId() ? "GOOGLE_PAY" :
                selected == phonepe.getId() ? "PHONEPE" :
                selected == paytm.getId() ? "PAYTM" : "CASH";
            try { record.put("paymentMode", mode); }
            catch (Exception ex) { toast("Could not save payment choice"); return; }
            next.setEnabled(false);
            postAdmission(record, next, record.optString("registrationId"));
        });
    }

    private void setPaymentAppIcon(RadioButton button, String packageName, String fallback) {
        try {
            android.graphics.drawable.Drawable icon = getPackageManager().getApplicationIcon(packageName);
            icon.setBounds(0, 0, dp(30), dp(30));
            button.setCompoundDrawables(icon, null, null, null);
            button.setCompoundDrawablePadding(dp(12));
        } catch (Exception ignored) {
            TextView unused = null;
            android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
            circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            circle.setColor("G".equals(fallback) ? Color.WHITE : Color.rgb(95, 37, 159));
            circle.setStroke(dp(1), LINE);
            circle.setSize(dp(30), dp(30));
            button.setCompoundDrawables(circle, null, null, null);
            button.setCompoundDrawablePadding(dp(12));
        }
    }

    private void launchUpiPayment(String registrationId, String mode) {
        String uri = "upi://pay?pa=7079091036@ybl&pn=VIPUL%20KUMAR&am=500&cu=INR&tn=" +
            Uri.encode("JDPS Registration " + registrationId);
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        String packageName = "GOOGLE_PAY".equals(mode)
            ? "com.google.android.apps.nbu.paisa.user"
            : "PHONEPE".equals(mode) ? "com.phonepe.app" : "net.one97.paytm";
        intent.setPackage(packageName);
        try {
            startActivity(intent);
        } catch (Exception first) {
            try {
                Intent chooserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                startActivity(Intent.createChooser(chooserIntent, "Choose UPI payment app"));
            } catch (Exception second) {
                toast("Selected UPI app is not available. Install it or contact the school.");
            }
        }
    }

    private void noticePage() {
        sectionTitle("Notice maker", "Create a shareable school notice");
        cardText("Write your notice in Hindi or English. The generated image can be shared using WhatsApp or another app.");
        EditText heading = field("Notice heading / शीर्षक");
        EditText message = field("Write full notice / पूरी सूचना लिखें");
        message.setMinLines(7);
        message.setGravity(Gravity.TOP | Gravity.START);
        EditText date = field("Date / दिनांक (optional)");
        Button share = button("Generate & share notice image");
        body.addView(share, lp(-1, 54));
        share.setOnClickListener(v -> {
            if (heading.length() == 0 || message.length() == 0) {
                toast("Enter notice heading and message");
                return;
            }
            String dt = date.length() == 0
                ? new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date())
                : val(date);
            shareBitmap(makeNotice(val(heading), val(message), dt));
        });
    }

    private Bitmap makeNotice(String heading, String message, String date) {
        int w = 1080, margin = 86, maxText = 908;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        p.setTextSize(43);
        ArrayList<String> lines = wrap(message, p, maxText);
        Paint hp = new Paint(Paint.ANTI_ALIAS_FLAG);
        hp.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        hp.setTextSize(53);
        ArrayList<String> heads = wrap(heading, hp, maxText);
        int headerH = 300, bodyTop = headerH + 100 + heads.size() * 70 + 55, lineH = 66, footer = 190;
        int h = Math.max(1100, bodyTop + lines.size() * lineH + footer);
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b); c.drawColor(Color.rgb(255, 255, 250));
        p.setColor(GREEN); c.drawRect(0, 0, w, headerH, p);
        p.setTextAlign(Paint.Align.CENTER); p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        p.setTextSize(52); p.setColor(YELLOW); c.drawText("JUNIOR DELHI PUBLIC SCHOOL", w / 2, 92, p);
        p.setTextSize(31); p.setColor(Color.WHITE); c.drawText("Lalganj • Vaishali • Bihar", w / 2, 150, p);
        p.setTextSize(62); p.setColor(YELLOW); c.drawText("सूचना", w / 2, 245, p);
        hp.setColor(DARK); hp.setTextAlign(Paint.Align.CENTER);
        int y = headerH + 95;
        for (String line : heads) { c.drawText(line, w / 2, y, hp); y += 70; }
        p.setTextAlign(Paint.Align.LEFT); p.setColor(Color.rgb(45, 50, 45)); p.setTextSize(43); y = bodyTop;
        for (String line : lines) { c.drawText(line, margin, y, p); y += lineH; }
        p.setColor(GREEN); p.setTextSize(34); p.setTextAlign(Paint.Align.RIGHT);
        c.drawText("दिनांक: " + date, w - margin, h - 100, p);
        p.setColor(YELLOW); p.setStrokeWidth(9); c.drawLine(55, h - 48, w - 55, h - 48, p);
        return b;
    }

    private ArrayList<String> wrap(String value, Paint p, int width) {
        ArrayList<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String paragraph : value.split("\\n", -1)) {
            String[] words = paragraph.split("\\s+");
            for (String word : words) {
                if (word.isEmpty()) continue;
                String test = line.length() == 0 ? word : line + " " + word;
                if (p.measureText(test) > width && line.length() > 0) {
                    out.add(line.toString()); line.setLength(0); line.append(word);
                } else {
                    if (line.length() > 0) line.append(' ');
                    line.append(word);
                }
            }
            out.add(line.toString()); line.setLength(0);
        }
        return out;
    }

    private void shareBitmap(Bitmap bmp) {
        try {
            File f = new File(getCacheDir(), "jdps-notice.png");
            FileOutputStream out = new FileOutputStream(f);
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out); out.close();
            Uri uri = FileProvider.getUriForFile(this, "in.jdps.school.fileprovider", f);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("image/png");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, "Share JDPS notice"));
        } catch (Exception e) { toast("Notice image could not be shared"); }
    }

    private void staffPage() {
        sectionTitle("Our school team", "The people who make JDPS a great place to grow");
        cardText("Our teachers and staff work together to support every student's learning and development.");
    }

    private void parentsPage() {
        sectionTitle("Parent contacts", "Import and share school communications");
        cardText("Import a CSV exported from Excel. This starter version stores numbers on this phone. Choose WhatsApp from the Android share menu to send a prepared message.");
        Button importBtn = button("Import parent numbers (CSV)");
        body.addView(importBtn, lp(-1, 52));
        importBtn.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("text/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, 42);
        });
        Button share = button("Share a message with parents");
        LinearLayout.LayoutParams p = lp(-1, 52); p.topMargin = dp(12);
        body.addView(share, p);
        share.setOnClickListener(v -> {
            String msg = "Dear Parents,\nPlease find the latest notice from Junior Delhi Public School.\nRegards,\nJDPS";
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain"); i.putExtra(Intent.EXTRA_TEXT, msg);
            startActivity(Intent.createChooser(i, "Share using WhatsApp or another app"));
        });
        JSONArray a;
        try { a = new JSONArray(getSharedPreferences(PREF, 0).getString("parent_numbers", "[]")); }
        catch (Exception e) { a = new JSONArray(); }
        sectionTitle("Imported contacts", null);
        cardText("Saved parent numbers on this phone: " + a.length());
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 42 && res == RESULT_OK && data != null) {
            try {
                InputStream in = getContentResolver().openInputStream(data.getData());
                BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                ArrayList<String> nums = new ArrayList<>();
                String line;
                while ((line = br.readLine()) != null) {
                    for (String cell : line.split(",")) {
                        String n = cell.replaceAll("[^0-9+]", "");
                        if (n.matches("\\+?\\d{10,13}") && !nums.contains(n)) nums.add(n);
                    }
                }
                br.close();
                JSONArray a = new JSONArray();
                for (String n : nums) a.put(n);
                getSharedPreferences(PREF, 0).edit().putString("parent_numbers", a.toString()).apply();
                toast(nums.size() + " parent numbers imported");
                showShell("parents");
            } catch (Exception e) { toast("Could not read CSV. Export Excel as CSV first."); }
        }
    }

    private static final String[] ONLINE_CLASS_NAMES = {
        "LKG", "UKG", "Class 1", "Class 2", "Class 3", "Class 4",
        "Class 5", "Class 6", "Class 7", "Class 8"
    };

    private void showOnlineClasses() {
        LinearLayout page = column();
        page.setBackgroundColor(BG);
        page.setPadding(dp(18), dp(22), dp(18), dp(24));
        TextView heading = text("JDPS Online Classes", 23, DARK, true);
        page.addView(heading);
        TextView sub = text("Select your class to join its live lesson.", 13, MUTED, false);
        sub.setPadding(0, dp(5), 0, dp(16));
        page.addView(sub);

        Button teacher = button("Teacher: Add / Update Meeting Link");
        page.addView(teacher, lp(-1, 50));
        teacher.setOnClickListener(v -> requestMeetingAdminAccess());

        LinearLayout list = column();
        LinearLayout.LayoutParams listLp = lp(-1, -2);
        listLp.topMargin = dp(16);
        page.addView(list, listLp);
        Button back = button("Back");
        LinearLayout.LayoutParams backLp = lp(-1, 46);
        backLp.topMargin = dp(14);
        page.addView(back, backLp);
        back.setOnClickListener(v -> {
            if (currentPage != null && !"home".equals(currentPage)) showShell("home");
            else showPublicHome();
        });
        setContentView(page);
        loadOnlineClassLinks(list);
    }

    private void loadOnlineClassLinks(LinearLayout list) {
        list.removeAllViews();
        TextView loading = text("Loading scheduled classes...", 13, MUTED, false);
        list.addView(loading);
        new Thread(() -> {
            try {
                String url = SHEETS_API_URL + "?action=listMeetings&key=" +
                    URLEncoder.encode(SHEETS_API_KEY, "UTF-8");
                JSONObject result = new JSONObject(httpRequest(url, null));
                if (!"success".equals(result.optString("status")))
                    throw new Exception(result.optString("message", "Could not load classes"));
                JSONArray meetings = result.optJSONArray("meetings");
                if (meetings == null) meetings = new JSONArray();
                JSONArray rows = meetings;
                runOnUiThread(() -> renderOnlineClassLinks(list, rows));
            } catch (Exception ex) {
                runOnUiThread(() -> {
                    list.removeAllViews();
                    list.addView(text("Online class schedule is temporarily unavailable. Please try again later.", 12, MUTED, false));
                });
            }
        }).start();
    }

    private void renderOnlineClassLinks(LinearLayout list, JSONArray meetings) {
        list.removeAllViews();
        boolean any = false;
        for (String className : ONLINE_CLASS_NAMES) {
            LinearLayout classCard = column();
            classCard.setPadding(dp(14), dp(12), dp(14), dp(12));
            classCard.setBackground(outline(Color.WHITE, 16, LINE));
            LinearLayout.LayoutParams cp = lp(-1, -2);
            cp.bottomMargin = dp(10);
            list.addView(classCard, cp);
            classCard.addView(text(className, 16, DARK, true));
            int count = 0;
            for (int i = 0; i < meetings.length(); i++) {
                JSONObject m = meetings.optJSONObject(i);
                if (m == null || !className.equalsIgnoreCase(m.optString("className"))) continue;
                String meetUrl = m.optString("meetingUrl");
                if (!meetUrl.startsWith("https://meet.google.com/")) continue;
                any = true; count++;
                TextView details = text(m.optString("subject", "Online Class") + " • " +
                    m.optString("date", "") + " • " + m.optString("time", ""), 12, MUTED, false);
                details.setPadding(0, dp(7), 0, dp(7));
                classCard.addView(details);
                Button join = button("Join Google Meet");
                classCard.addView(join, lp(-1, 42));
                join.setOnClickListener(v -> {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(meetUrl))); }
                    catch (Exception e) { toast("Could not open Google Meet"); }
                });
            }
            if (count == 0) classCard.addView(text("No class scheduled", 11, MUTED, false));
        }
        if (!any) {
            TextView note = text("No online classes have been scheduled yet.", 12, MUTED, false);
            note.setPadding(0, dp(8), 0, 0);
            list.addView(note);
        }
    }

    private void requestMeetingAdminAccess() {
        EditText password = new EditText(this);
        password.setSingleLine(true);
        password.setHint("Teacher or Admin password");
        password.setInputType(129);
        new AlertDialog.Builder(this).setTitle("Staff access")
            .setMessage("Teachers and Admins can schedule Google Meet classes.")
            .setView(password)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Continue", (d, w) -> {
                String entered = password.getText().toString();
                if (!"ALOK29".equals(entered) && !"ADMIN29".equals(entered)) {
                    toast("Incorrect staff password");
                    return;
                }
                hideKeyboard(password);
                showAddMeetingLinks();
            }).show();
    }

    private void showAddMeetingLinks() {
        LinearLayout form = column();
        form.setPadding(dp(8), dp(4), dp(8), dp(4));
        Spinner cls = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, ONLINE_CLASS_NAMES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        cls.setAdapter(adapter);
        form.addView(text("Class", 12, MUTED, true));
        form.addView(cls, lp(-1, 48));

        EditText subject = new EditText(this);
        subject.setHint("Subject (e.g. Mathematics)");
        form.addView(subject, lp(-1, 50));

        EditText date = new EditText(this);
        date.setHint("Select class date");
        date.setFocusable(false);
        date.setClickable(true);
        date.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) ->
                date.setText(String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day)),
                now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
        });
        form.addView(date, lp(-1, 50));

        EditText time = new EditText(this);
        time.setHint("Select class time");
        time.setFocusable(false);
        time.setClickable(true);
        time.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            new TimePickerDialog(this, (view, hour, minute) ->
                time.setText(String.format(Locale.getDefault(), "%02d:%02d", hour, minute)),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), false).show();
        });
        form.addView(time, lp(-1, 50));

        EditText link = new EditText(this);
        link.setHint("Google Meet link (https://meet.google.com/...)");
        link.setTextSize(14);
        link.setSingleLine(true);
        link.setInputType(URI_INPUT_TYPE);
        form.addView(link, lp(-1, 54));

        new AlertDialog.Builder(this).setTitle("Schedule Online Class")
            .setView(form)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save Class", (d, w) -> {
                String meetingUrl = link.getText().toString().trim();
                String subjectText = subject.getText().toString().trim();
                String dateText = date.getText().toString().trim();
                String timeText = time.getText().toString().trim();
                if (subjectText.isEmpty() || dateText.isEmpty() || timeText.isEmpty()) {
                    toast("Enter subject, date and time");
                    return;
                }
                if (!meetingUrl.matches("https://meet\\.google\\.com/.*")) {
                    toast("Please paste a valid Google Meet link");
                    return;
                }
                saveOnlineMeeting(cls.getSelectedItem().toString(), subjectText, dateText, timeText, meetingUrl);
            }).show();
    }

    private static final int URI_INPUT_TYPE = 17;

    private void saveOnlineMeeting(String className, String subject, String date, String time, String meetingUrl) {
        new Thread(() -> {
            try {
                JSONObject data = new JSONObject();
                data.put("action", "saveMeeting");
                data.put("key", SHEETS_API_KEY);
                data.put("className", className);
                data.put("subject", subject);
                data.put("date", date);
                data.put("time", time);
                data.put("meetingUrl", meetingUrl);
                JSONObject result = new JSONObject(httpRequest(SHEETS_API_URL, data.toString()));
                if (!"success".equals(result.optString("status")))
                    throw new Exception(result.optString("message", "Save failed"));
                runOnUiThread(() -> {
                    toast("Online class scheduled for " + className);
                    showOnlineClasses();
                });
            } catch (Exception e) {
                runOnUiThread(() -> toast("Class could not be saved. The Apps Script backend needs the saveMeeting/listMeetings actions."));
            }
        }).start();
    }

    private void adminPage() {
        sectionTitle("Admission Management", "Registered students and payment control");
        Button records = button("Refresh registered students");
        body.addView(records, lp(-1, 50));
        records.setOnClickListener(v -> showRecords());
        cardText("Registration charge: ₹500 • Admission: FREE. Mark a student PAID only after confirming the payment in the bank / UPI account or receiving cash.");
        Button school = button("School profile");
        LinearLayout.LayoutParams sp = lp(-1, 48); sp.topMargin = dp(10);
        body.addView(school, sp);
        school.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Junior Delhi Public School")
            .setMessage("Jalalpur Road, Near BSNL Tower, Lalganj, Vaishali, Bihar – 844121\\nPhone: 7033703370")
            .setPositiveButton("OK", null).show());
        Button logout = button("Logout");
        LinearLayout.LayoutParams lp = lp(-1, 48); lp.topMargin = dp(10);
        body.addView(logout, lp);
        logout.setOnClickListener(v -> showPublicHome());
    }

    private void statCard(LinearLayout parent, String label, String value) {
        LinearLayout c = column();
        c.setPadding(dp(12), dp(14), dp(12), dp(14));
        c.setBackground(outline(Color.WHITE, 16, LINE));
        TextView v = text(value, 25, GREEN, true);
        c.addView(v);
        TextView l = text(label, 9, MUTED, true);
        l.setPadding(0, dp(3), 0, 0);
        c.addView(l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(78), 1);
        p.setMargins(dp(3), dp(5), dp(3), dp(5));
        parent.addView(c, p);
    }

    private void showRecords() {
        toast("Loading registered students...");
        new Thread(() -> {
            try {
                String url = SHEETS_API_URL + "?action=list&key=" + URLEncoder.encode(SHEETS_API_KEY, "UTF-8");
                JSONObject result = new JSONObject(httpRequest(url, null));
                if (!"success".equals(result.optString("status"))) throw new Exception(result.optString("message"));
                JSONArray records = result.optJSONArray("records");
                if (records == null) records = new JSONArray();
                JSONArray finalRecords = records;
                runOnUiThread(() -> displayCloudRecords(finalRecords));
            } catch (Exception ex) { runOnUiThread(() -> toast("Records error: " + ex.getMessage())); }
        }).start();
    }

    private void displayCloudRecords(JSONArray records) {
        body.removeAllViews();
        sectionTitle("Registered Students", records.length() + " total records");
        int paid = 0, pending = 0;
        for (int i = 0; i < records.length(); i++) {
            JSONObject o = records.optJSONObject(i);
            if (o != null && "PAID".equalsIgnoreCase(o.optString("paymentStatus"))) paid++; else pending++;
        }
        LinearLayout stats = row();
        statCard(stats, "TOTAL", String.valueOf(records.length()));
        statCard(stats, "PAID", String.valueOf(paid));
        statCard(stats, "PENDING", String.valueOf(pending));
        body.addView(stats);
        for (int i = 0; i < records.length(); i++) {
            JSONObject o = records.optJSONObject(i);
            if (o == null) continue;
            final JSONObject rec = o;
            String id = o.optString("registrationId");
            String status = o.optString("paymentStatus", "PENDING");
            LinearLayout card = column();
            card.setPadding(dp(15), dp(14), dp(15), dp(14));
            card.setBackground(outline(Color.WHITE, 17, LINE));
            LinearLayout.LayoutParams cardLp = lp(-1, -2); cardLp.bottomMargin = dp(10);
            body.addView(card, cardLp);
            LinearLayout top = row();
            top.addView(text(o.optString("student", "Student"), 16, DARK, true),
                new LinearLayout.LayoutParams(0, -2, 1));
            TextView badge = text(status.toUpperCase(Locale.ROOT), 10,
                "PAID".equalsIgnoreCase(status) ? Color.rgb(22, 130, 75) : Color.rgb(180, 110, 20), true);
            badge.setPadding(dp(9), dp(5), dp(9), dp(5));
            badge.setBackground(shape("PAID".equalsIgnoreCase(status) ? Color.rgb(225, 247, 235) : Color.rgb(255, 244, 220), 20));
            top.addView(badge); card.addView(top);
            card.addView(text(o.optString("class") + "  •  " + o.optString("dob"), 12, MUTED, false));
            card.addView(text("Parent: " + o.optString("mobile") + "\\nReg. ID: " + id, 12, MUTED, false));
            card.addView(text("Registration charge: ₹500  •  Mode: " + o.optString("paymentMode", "—"), 12, DARK, true));
            if ("PAID".equalsIgnoreCase(status)) {
                Button slip = button("Generate / Share receipt");
                LinearLayout.LayoutParams bp = lp(-1, 44); bp.topMargin = dp(8);
                card.addView(slip, bp);
                slip.setOnClickListener(v -> shareReceipt(rec));
            } else {
                LinearLayout actions = row();
                Button mark = button("Mark as PAID");
                Button cash = button("Paid by Cash");
                LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, dp(44), 1);
                ap.topMargin = dp(8); ap.rightMargin = dp(5); actions.addView(mark, ap);
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(44), 1);
                cp.topMargin = dp(8); cp.leftMargin = dp(5); actions.addView(cash, cp);
                card.addView(actions);
                mark.setOnClickListener(v -> markRecordPaid(id, "UPI"));
                cash.setOnClickListener(v -> markRecordPaid(id, "CASH"));
            }
        }
    }

    private void markRecordPaid(String registrationId, String mode) {
        new AlertDialog.Builder(this).setTitle("Confirm payment")
            .setMessage("Confirm that ₹500 has actually been received by " + mode + "?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Confirm PAID", (d, w) -> {
                JSONObject data = new JSONObject();
                try {
                    data.put("action", "updatePayment");
                    data.put("key", SHEETS_API_KEY);
                    data.put("registrationId", registrationId);
                    data.put("paymentStatus", "PAID");
                    data.put("paymentMode", mode);
                    data.put("amount", 500);
                } catch (Exception ignored) {}
                new Thread(() -> {
                    try {
                        JSONObject result = new JSONObject(httpRequest(SHEETS_API_URL, data.toString()));
                        if (!"success".equals(result.optString("status"))) throw new Exception(result.optString("message", "Update failed"));
                        runOnUiThread(() -> {
                            toast("Payment marked PAID. Receipt is ready.");
                            showRecords();
                        });
                    } catch (Exception ex) {
                        runOnUiThread(() -> toast("Could not update payment: " + ex.getMessage() + ". Apps Script updatePayment action must be enabled."));
                    }
                }).start();
            }).show();
    }

    private void shareReceipt(JSONObject rec) {
        final int width = 1000;
        final int height = 1500;
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        canvas.drawColor(Color.rgb(247, 248, 252));

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setColor(Color.rgb(225, 229, 238));
        line.setStrokeWidth(2);

        // Main invoice sheet
        p.setColor(Color.WHITE);
        canvas.drawRoundRect(35, 35, 965, 1465, 28, 28, p);

        // School header
        p.setColor(GREEN);
        canvas.drawRoundRect(35, 35, 965, 275, 28, 28, p);
        p.setColor(Color.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        p.setTextSize(43);
        canvas.drawText("JUNIOR DELHI PUBLIC SCHOOL", 500, 105, p);
        p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        p.setTextSize(25);
        canvas.drawText("Jalalpur Road, Near BSNL Tower", 500, 153, p);
        canvas.drawText("Lalganj, Vaishali, Bihar - 844121", 500, 190, p);
        p.setTextSize(22);
        canvas.drawText("REGISTRATION FEE • OFFICIAL RECEIPT", 500, 238, p);

        // Paid status and receipt metadata
        p.setTextAlign(Paint.Align.LEFT);
        p.setColor(DARK);
        p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        p.setTextSize(34);
        canvas.drawText("PAYMENT RECEIPT", 75, 345, p);
        p.setColor(Color.rgb(22, 130, 75));
        canvas.drawRoundRect(755, 300, 910, 360, 30, 30, p);
        p.setColor(Color.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(26);
        canvas.drawText("PAID", 832, 340, p);

        String receiptId = rec.optString("registrationId", "—");
        String date = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(new Date());
        p.setTextAlign(Paint.Align.LEFT);
        p.setColor(MUTED);
        p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        p.setTextSize(23);
        canvas.drawText("Receipt No.: " + receiptId, 75, 405, p);
        canvas.drawText("Receipt Date: " + date, 75, 445, p);
        canvas.drawText("Academic Session: 2026-2027", 75, 485, p);
        canvas.drawLine(75, 520, 925, 520, line);

        // Student details section
        p.setColor(GREEN);
        p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        p.setTextSize(27);
        canvas.drawText("STUDENT & PARENT DETAILS", 75, 575, p);

        String[][] details = {
            {"Student Name", rec.optString("student", "—")},
            {"Father's Name", rec.optString("father", "—")},
            {"Class", rec.optString("class", "—")},
            {"Date of Birth", rec.optString("dob", "—")},
            {"Parent Phone", rec.optString("mobile", "—")},
            {"Address", rec.optString("address", "—")}
        };
        int y = 635;
        p.setTextSize(23);
        for (String[] detail : details) {
            p.setColor(MUTED);
            p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            canvas.drawText(detail[0], 80, y, p);
            p.setColor(DARK);
            p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            canvas.drawText(detail[1].isEmpty() ? "—" : detail[1], 330, y, p);
            y += 58;
        }
        canvas.drawLine(75, 1000, 925, 1000, line);

        // Invoice table
        p.setColor(GREEN);
        p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        p.setTextSize(27);
        canvas.drawText("FEE DETAILS", 75, 1050, p);
        p.setColor(Color.rgb(241, 243, 249));
        canvas.drawRoundRect(75, 1080, 925, 1140, 10, 10, p);
        p.setColor(DARK);
        p.setTextSize(22);
        canvas.drawText("Description", 95, 1119, p);
        p.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Amount", 900, 1119, p);
        p.setTextAlign(Paint.Align.LEFT);
        p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        canvas.drawText("Registration Charge", 95, 1185, p);
        p.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("₹500.00", 900, 1185, p);
        p.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("Admission Fee", 95, 1245, p);
        p.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("FREE", 900, 1245, p);
        canvas.drawLine(75, 1275, 925, 1275, line);

        p.setColor(DARK);
        p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        p.setTextSize(28);
        p.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("TOTAL AMOUNT RECEIVED", 95, 1330, p);
        p.setColor(Color.rgb(22, 130, 75));
        p.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("₹500.00", 900, 1330, p);

        p.setTextAlign(Paint.Align.CENTER);
        p.setColor(MUTED);
        p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        p.setTextSize(19);
        canvas.drawText("Payment Mode: " + rec.optString("paymentMode", "—"), 500, 1380, p);
        canvas.drawText("Admission is free of cost. Receipt issued for registration charge only.", 500, 1420, p);
        canvas.drawText("Thank you • Junior Delhi Public School", 500, 1450, p);

        String receiptText = "JUNIOR DELHI PUBLIC SCHOOL\n"
            + "Jalalpur Road, Near BSNL Tower, Lalganj, Vaishali, Bihar - 844121\n"
            + "REGISTRATION FEE RECEIPT - PAID\n"
            + "Receipt No.: " + receiptId + "\n"
            + "Session: 2026-2027\n"
            + "Student: " + rec.optString("student") + "\n"
            + "Father's Name: " + rec.optString("father") + "\n"
            + "Class: " + rec.optString("class") + "\n"
            + "Phone: " + rec.optString("mobile") + "\n"
            + "Address: " + rec.optString("address") + "\n"
            + "Registration Charge: ₹500.00\nAdmission Fee: FREE\n"
            + "Total Received: ₹500.00\nPayment Mode: " + rec.optString("paymentMode")
            + "\nStatus: PAID\nDate: " + date
            + "\nAdmission is free of cost. Receipt issued for registration charge only.";

        try {
            File f = new File(getCacheDir(), "JDPS-Paid-Invoice-" + receiptId + ".png");
            try (FileOutputStream out = new FileOutputStream(f)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            Uri uri = FileProvider.getUriForFile(this, "in.jdps.school.fileprovider", f);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("image/png");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.putExtra(Intent.EXTRA_TEXT, receiptText);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(send, "Share paid fee invoice"));
        } catch (Exception e) {
            toast("Invoice could not be generated: " + e.getMessage());
        } finally {
            bmp.recycle();
        }
    }

    private void postAdmission(JSONObject record, Button saveButton, String registrationId) {
        new Thread(() -> {
            try {
                JSONObject result = new JSONObject(httpRequest(SHEETS_API_URL, record.toString()));
                if (!"success".equals(result.optString("status"))) throw new Exception(result.optString("message", "Admission was not saved"));
                runOnUiThread(() -> {
                    saveButton.setEnabled(true);
                    String mode = record.optString("paymentMode", "");
                    toast("Registration submitted. Payment status: PENDING.");
                    if ("GOOGLE_PAY".equals(mode) || "PHONEPE".equals(mode) || "PAYTM".equals(mode)) {
                        launchUpiPayment(registrationId, mode);
                    } else {
                        toast("Cash selected. Please pay ₹500 at school. Admin will verify and mark PAID.");
                    }
                    showShell("admission");
                });
            } catch (Exception ex) {
                runOnUiThread(() -> {
                    saveButton.setEnabled(true);
                    toast("Could not sync registration: " + ex.getMessage());
                });
            }
        }).start();
    }

    private String httpRequest(String address, String postBody) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(25000);
        // Apps Script ContentService redirects its response to googleusercontent.
        // Do not let HttpURLConnection silently turn a POST into a GET.
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("Accept", "application/json");
        if (postBody != null) {
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            byte[] bytes = postBody.getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = connection.getOutputStream()) { os.write(bytes); }
        } else {
            connection.setRequestMethod("GET");
        }

        int status = connection.getResponseCode();
        String redirect = connection.getHeaderField("Location");
        if (status >= 300 && status < 400 && redirect != null) {
            connection.disconnect();
            // The POST has already reached Apps Script; fetch its redirected response.
            connection = (HttpURLConnection) new URL(redirect).openConnection();
            connection.setConnectTimeout(20000);
            connection.setReadTimeout(25000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("Accept", "application/json");
            status = connection.getResponseCode();
        }

        InputStream stream = (status >= 200 && status < 300)
            ? connection.getInputStream() : connection.getErrorStream();
        if (stream == null) {
            connection.disconnect();
            throw new IOException("Apps Script HTTP " + status);
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        try (InputStream in = stream) {
            int count;
            while ((count = in.read(buffer)) != -1) output.write(buffer, 0, count);
        }
        connection.disconnect();
        String response = output.toString("UTF-8").trim();
        if (response.startsWith("<") || response.toLowerCase(Locale.ROOT).contains("<!doctype html")) {
            throw new IOException("Apps Script returned a web page, not JSON. Deploy the Apps Script with both doGet and doPost, then update the Web App deployment.");
        }
        if (status < 200 || status >= 300) throw new IOException("Apps Script HTTP " + status + ": " + response);
        return response;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(null, 1);
        b.setBackground(shape(GREEN, 14));
        b.setPadding(dp(12), 0, dp(12), 0);
        return b;
    }

    private void toast(String s) {
    Toast.makeText(this, s, Toast.LENGTH_LONG).show();
}

@Override
public void onBackPressed() {
    if (!pageHistory.isEmpty()) {
        String previousPage = pageHistory.pop();
        navigatingBack = true;
        showShell(previousPage);
        navigatingBack = false;
    } else if (!"home".equals(currentPage)) {
        navigatingBack = true;
        showShell("home");
        navigatingBack = false;
    } else {
        new AlertDialog.Builder(this)
            .setTitle("Exit JDPS Staff App?")
            .setMessage("Do you want to close the app?")
            .setNegativeButton("Stay", null)
            .setPositiveButton("Exit", (dialog, which) -> finish())
            .show();
    }
}
}


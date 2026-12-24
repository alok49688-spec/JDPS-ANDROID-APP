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
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.Drawable;
import androidx.core.content.FileProvider;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

public class MainActivity extends Activity {
    private static final String PREF = "jdps_store";
    private static final String SHEETS_API_URL = "https://script.google.com/macros/s/AKfycbxG1q05hE0v4dr26QriCw_4KjUtjDS4Vffk6TpOQgBXaA4_CeJTBYY4Nv8MbsLrSzTH/exec";
    private static final String SHEETS_API_KEY = "JDPS_STAFF_2026_SECURE_KEY";
    // JDPS premium dark-glass visual system
    private static final int GREEN = Color.rgb(255, 121, 46); // #FF792E accent orange
    private static final int DARK = Color.rgb(248, 248, 248);
    private static final int DEEP = Color.rgb(23, 25, 28); // #17191C
    private static final int YELLOW = Color.rgb(255, 121, 46); // orange accent
    private static final int BG = Color.rgb(23, 25, 28); // #17191C
    private static final int MUTED = Color.rgb(190, 193, 197);
    private static final int LINE = Color.argb(58, 255, 255, 255);
    private static final int SOFT_GREEN = Color.argb(38, 255, 121, 46);
    private LinearLayout root, body;
    private String currentPage = "home";
private final ArrayDeque<String> pageHistory = new ArrayDeque<>();
private boolean navigatingBack = false;
    private boolean welcomeAnnounced = false;
    private String selectedReviewClass = "";
    private static final int HOMEWORK_PICKER_REQUEST = 44;
    private String pendingHomeworkClass, pendingHomeworkRoll, pendingHomeworkStudent, pendingHomeworkSubject;
    private final ArrayList<Uri> pendingHomeworkUris = new ArrayList<>();
    private String staffRole = "teacher";
    private String staffPassword = "";
    private boolean staffSession = false;
    private String staffSessionToken = "";
    private String staffLoginId = "";
    private String staffDisplayName = "";
    private JSONArray staffSubjects = new JSONArray();
    private String staffClassName = "";
    private String adminHomeworkMode = "ALL";
    private String pendingPaymentStudent = "";
    private String pendingPaymentMobile = "";
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(23, 25, 28));
        getWindow().setNavigationBarColor(Color.rgb(23, 25, 28));
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().getDecorView().setSystemUiVisibility(0);
        }
        showPublicHome();
    }

    private void showSplashScreen() {
        currentPage = "splash";
        LinearLayout splash = column();
        splash.setGravity(Gravity.CENTER);
        splash.setPadding(dp(18), dp(20), dp(18), dp(22));
        splash.setBackgroundColor(Color.rgb(8, 55, 32));
        ImageView campus = new ImageView(this);
        try (InputStream in = getAssets().open("jdps_campus.jpg")) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            campus.setImageBitmap(bitmap);
        } catch (Exception ignored) {}
        // Preserve the original landscape photo proportions; never crop or stretch it.
        campus.setScaleType(ImageView.ScaleType.FIT_CENTER);
        campus.setAdjustViewBounds(true);
        campus.setBackground(shape(Color.WHITE, 18));
        campus.setClipToOutline(true);
        LinearLayout.LayoutParams campusLp = lp(-1, dp(430));
        campusLp.gravity = Gravity.CENTER;
        splash.addView(campus, campusLp);

        TextView welcome = text("Welcome to JDPS", 24, Color.WHITE, true);
        welcome.setGravity(Gravity.CENTER);
        welcome.setPadding(0, dp(20), 0, dp(8));
        splash.addView(welcome, lp(-1, -2));
        setContentView(splash);
        if (Build.VERSION.SDK_INT >= 21) {
            campus.setAlpha(0f); welcome.setAlpha(0f);
            campus.animate().alpha(1f).setDuration(550).start();
            welcome.animate().alpha(1f).setDuration(650).setStartDelay(250).start();
            
        }
        try {
            ttsHolder = new android.speech.tts.TextToSpeech(this, status -> {
                if (status == android.speech.tts.TextToSpeech.SUCCESS && ttsHolder != null) {
                    int languageResult = ttsHolder.setLanguage(new Locale("hi", "IN"));
                    ttsHolder.setSpeechRate(0.88f);
                    ttsHolder.speak("जूनियर दिल्ली पब्लिक स्कूल में आपका स्वागत है।", android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "JDPS_WELCOME");
                }
            });
        } catch (Exception ignored) {}
        new Handler().postDelayed(() -> showPublicHome(), 4800);
    }
    private android.speech.tts.TextToSpeech ttsHolder;

    @Override protected void onDestroy() {
        if (ttsHolder != null) { ttsHolder.stop(); ttsHolder.shutdown(); ttsHolder = null; }
        super.onDestroy();
    }

    private void showPublicHome() {
        currentPage = "public";
        pageHistory.clear();
        LinearLayout page = column();
        page.setPadding(dp(18), dp(18), dp(18), dp(10));
        applySchoolBackdrop(page);

        LinearLayout top = row();
        top.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        int logoId = getResources().getIdentifier("ic_launcher", "mipmap", getPackageName());
        if (logoId != 0) logo.setImageResource(logoId);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        top.addView(logo, lp(76, 76));

        LinearLayout school = column();
        school.setGravity(Gravity.CENTER_VERTICAL);
        school.setPadding(dp(12), 0, 0, 0);
        school.addView(text("Junior Delhi Public School", 17, DARK, true));
        school.addView(text("Lalganj • Vaishali, Bihar", 11, MUTED, false));
        top.addView(school, new LinearLayout.LayoutParams(0, -2, 1));
        Button admin = button("Admin");
        admin.setTextSize(11);
        top.addView(admin, lp(76, 42));
        admin.setOnClickListener(v -> requestAdminAccess());
        page.addView(top);

        LinearLayout hero = column();
        hero.setGravity(Gravity.CENTER);
        hero.setPadding(dp(12), dp(12), dp(12), dp(12));
        hero.setBackground(outline(Color.WHITE, 24, LINE));
        ImageView campus = new ImageView(this);
        try (InputStream in = getAssets().open("jdps_campus.jpg")) {
            campus.setImageBitmap(BitmapFactory.decodeStream(in));
        } catch (Exception ignored) {}
        campus.setScaleType(ImageView.ScaleType.FIT_CENTER);
        campus.setAdjustViewBounds(true);
        campus.setBackground(shape(Color.rgb(52,54,56), 18));
        campus.setClipToOutline(true);
        hero.addView(campus, lp(-1, -2));
        TextView welcome = text("Welcome to JDPS!", 23, GREEN, true);
        welcome.setPadding(0, dp(12), 0, dp(2));
        hero.addView(welcome);
        hero.addView(text("Learn • Play • Grow • Shine", 12, MUTED, true));
        LinearLayout.LayoutParams hp = lp(-1, -2);
        hp.topMargin = dp(14);
        page.addView(hero, hp);

        TextView prompt = text("What would you like to do today?", 17, DARK, true);
        prompt.setPadding(dp(3), dp(22), 0, dp(10));
        page.addView(prompt);

        LinearLayout first = row();
        publicTile(first, "👩‍🏫", "Teacher Login", "Homework review & class schedule", () -> requestTeacherAccess());
        publicTile(first, "🎓", "Students", "Online classes & homework submission", () -> showStudentHub());
        page.addView(first);

        LinearLayout second = row();
        publicTile(second, "📝", "Student Registration", "Register a new student", () -> showShell("admission"));
        page.addView(second);

        TextView footer = text("A happy place for every young learner 💙", 12, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(22), 0, dp(8));
        page.addView(footer);

        LinearLayout developer = row();
        developer.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        TextView designedBy = text("Designed by", 10, MUTED, false);
        designedBy.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        designedBy.setPadding(0, 0, dp(5), 0);
        developer.addView(designedBy);
        TextView designerName = text("Alok Shukla", 19, DARK, false);
        designerName.setTypeface(android.graphics.Typeface.create("cursive", android.graphics.Typeface.NORMAL));
        designerName.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        developer.addView(designerName);
        LinearLayout.LayoutParams developerLp = lp(-1, -2);
        developerLp.topMargin = dp(2);
        page.addView(developer, developerLp);
        setContentView(page);
        announceEnglishWelcomeOnce();
    }

    private void announceEnglishWelcomeOnce() {
        if (welcomeAnnounced) return;
        welcomeAnnounced = true;
        try {
            ttsHolder = new android.speech.tts.TextToSpeech(this, status -> {
                if (status == android.speech.tts.TextToSpeech.SUCCESS && ttsHolder != null) {
                    int languageResult = ttsHolder.setLanguage(Locale.US);
                    ttsHolder.setSpeechRate(0.9f);
                    ttsHolder.speak("Welcome to Junior Delhi Public School.", android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "JDPS_WELCOME_EN");
                }
            });
        } catch (Exception ignored) {}
    }

    private void publicTile(LinearLayout parent, String icon, String title, String desc, Runnable action) {
        LinearLayout card = column(); card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(15), dp(12), dp(15));
        card.setBackground(outline(Color.WHITE, 20, LINE));
        card.addView(text(icon, 31, DARK, true));
        TextView heading = text(title, 14, DARK, true); heading.setPadding(0, dp(8), 0, dp(3)); card.addView(heading);
        card.addView(text(desc, 10, MUTED, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(150), 1);
        p.setMargins(dp(4), dp(5), dp(4), dp(5)); parent.addView(card, p);
        card.setOnClickListener(v -> action.run());
    }

    private void showStudentHub() {
        if (!"students".equals(currentPage)) pageHistory.push(currentPage);
        currentPage = "students";
        LinearLayout page = column();
        page.setPadding(dp(18), dp(22), dp(18), dp(24));
        applySchoolBackdrop(page);

        Button back = button("← Back");
        page.addView(back, lp(110, 42));
        back.setOnClickListener(v -> onBackPressed());

        page.addView(text("Student Corner", 24, DARK, true));
        TextView subtitle = text("Choose what you want to do.", 13, MUTED, false);
        subtitle.setPadding(0, dp(5), 0, dp(16));
        page.addView(subtitle);

        LinearLayout options = row();
        publicTile(options, "📸", "Submit Homework", "Upload notebook photos", () -> studentHomeworkPage());
        publicTile(options, "🎥", "Online Classes", "View and join your class", () -> showOnlineClasses());
        page.addView(options);
        LinearLayout aiRow = row();
        publicTile(aiRow, "✨", "AI Help", "For Classes 3 to 6 • Ask doubts", () -> {
            Intent ai = new Intent(this, AIChatActivity.class);
            ai.putExtra("role", "student");
            startActivity(ai);
        });
        page.addView(aiRow);

        setContentView(page);
    }

    private void requestTeacherAccess() {
        LinearLayout form = column();
        form.setPadding(dp(8), dp(6), dp(8), dp(2));
        EditText loginId = new EditText(this);
        loginId.setSingleLine(true); loginId.setHint("Login ID");
        form.addView(loginId, lp(-1, 52));
        EditText password = new EditText(this);
        password.setSingleLine(true); password.setHint("Password"); password.setInputType(129);
        form.addView(password, lp(-1, 52));
        new AlertDialog.Builder(this).setTitle("Teacher Login").setView(form)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Login", (d, w) -> authenticateStaff(loginId.getText().toString().trim(), password.getText().toString(), false))
            .show();
    }

    private void requestAdminAccess() {
        LinearLayout form = column();
        form.setPadding(dp(8), dp(6), dp(8), dp(2));
        EditText password = new EditText(this);
        password.setSingleLine(true);
        password.setHint("Enter Admin Password");
        password.setInputType(129);
        form.addView(password, lp(-1, 52));
        new AlertDialog.Builder(this).setTitle("Admin Access").setView(form)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Open Admin", (d, w) -> {
                String entered = password.getText().toString();
                if (entered.trim().isEmpty()) {
                    password.setError("Enter admin password");
                    return;
                }
                hideKeyboard(password);
                // Password-only UI; the backend verifies the hidden admin account
                // and returns a real session token used by all admin API requests.
                authenticateStaff("admin", entered, true);
            }).show();
    }

    private void authenticateStaff(String loginId, String password, boolean adminRequested) {
        if (loginId.isEmpty() || password.isEmpty()) { toast("Enter Login ID and password"); return; }
        final ProgressDialog progress = ProgressDialog.show(this, "Signing in", "Verifying your account...", true, false);
        new Thread(() -> {
            try {
                JSONObject payload = new JSONObject();
                payload.put("action", "webLogin");
                payload.put("key", SHEETS_API_KEY);
                payload.put("loginId", loginId);
                payload.put("password", password);
                JSONObject result = new JSONObject(httpRequest(SHEETS_API_URL, payload.toString()));
                if (!"success".equals(result.optString("status")))
                    throw new Exception(result.optString("message", "Login failed"));
                JSONObject staff = result.optJSONObject("staff");
                if (staff == null) throw new Exception("Invalid staff response");
                String role = staff.optString("role", "teacher");
                if (adminRequested && !"admin".equalsIgnoreCase(role))
                    throw new Exception("This account does not have admin access");
                String token = result.optString("token", "");
                if (token.isEmpty()) throw new Exception("Server did not return a session token");
                runOnUiThread(() -> {
                    progress.dismiss();
                    staffRole = role; staffPassword = password; staffSessionToken = token;
                    staffLoginId = loginId; staffDisplayName = staff.optString("name", loginId);
                    staffSubjects = staff.optJSONArray("subjects") == null ? new JSONArray() : staff.optJSONArray("subjects");
                    staffClassName = staff.optString("className", "");
                    staffSession = true;
                    getSharedPreferences(PREF, 0).edit()
                        .putString("staff_role", staffRole).putString("staff_password", staffPassword)
                        .putString("staff_session_token", staffSessionToken).putString("staff_login_id", staffLoginId)
                        .putString("staff_display_name", staffDisplayName).putString("staff_subjects", staffSubjects.toString()).putString("staff_class_name", staffClassName).apply();
                    showShell("admin".equalsIgnoreCase(role) ? "admin" : "home");
                });
            } catch (Exception ex) {
                runOnUiThread(() -> { progress.dismiss(); toast("Login failed: " + ex.getMessage()); });
            }
        }).start();
    }

    private ArrayAdapter<String> themedSpinnerAdapter(String[] values) {
        return themedSpinnerAdapter(Arrays.asList(values));
    }

    private ArrayAdapter<String> themedSpinnerAdapter(List<String> values) {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, values) {
            @Override public View getView(int position, View convertView, android.view.ViewGroup parent) {
                TextView item = (TextView) super.getView(position, convertView, parent);
                item.setTextColor(Color.WHITE);
                item.setTextSize(15);
                item.setPadding(dp(14), dp(8), dp(10), dp(8));
                return item;
            }
            @Override public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                TextView item = (TextView) super.getDropDownView(position, convertView, parent);
                item.setTextColor(Color.WHITE);
                item.setTextSize(15);
                item.setPadding(dp(16), dp(12), dp(12), dp(12));
                item.setBackgroundColor(Color.rgb(52,54,56));
                return item;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private void studentHomeworkPage() {
        if (!"studentHomework".equals(currentPage)) pageHistory.push(currentPage);
        currentPage = "studentHomework";
        LinearLayout page = column(); page.setPadding(dp(20), dp(22), dp(20), dp(24)); page.setBackgroundColor(BG);
        Button topBack = button("← Back"); page.addView(topBack, lp(110, 42));
        topBack.setOnClickListener(v -> onBackPressed());
        page.addView(text("Submit Homework", 23, DARK, true));
        page.addView(text("Select your class and roll number. Your name will appear automatically.", 13, MUTED, false));
        Spinner cls = new Spinner(this);
        String[] classes = {"Select class", "Class 1", "Class 2", "Class 3", "Class 4", "Class 5", "Class 6"};
        cls.setAdapter(themedSpinnerAdapter(classes));
        page.addView(cls, lp(-1, 52));

        Spinner roll = new Spinner(this);
        roll.setEnabled(false);
        page.addView(roll, lp(-1, 52));
        TextView student = text("Student name will appear here", 14, MUTED, true);
        student.setPadding(dp(12), dp(13), dp(12), dp(13));
        student.setBackground(outline(Color.WHITE, 12, LINE));
        page.addView(student, lp(-1, 48));

        final HashMap<String, String> roster = loadStudentRoster();
        final ArrayList<String> selectedRolls = new ArrayList<>();
        final String[] selectedRoll = {""};
        final String[] selectedClass = {""};
        cls.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                selectedRolls.clear(); selectedRoll[0] = ""; selectedClass[0] = "";
                student.setText("Student name will appear here");
                if (position == 0) {
                    roll.setEnabled(false);
                    roll.setAdapter(themedSpinnerAdapter(new String[]{"Select class first"}));
                    return;
                }
                selectedClass[0] = classes[position];
                ArrayList<String> choices = new ArrayList<>(); choices.add("Select roll number");
                String prefix = classes[position] + "|";
                for (String key : roster.keySet()) if (key.startsWith(prefix)) selectedRolls.add(key.substring(prefix.length()));
                Collections.sort(selectedRolls, (a,b) -> {
                    try { return Integer.compare(Integer.parseInt(a), Integer.parseInt(b)); }
                    catch (Exception ex) { return a.compareToIgnoreCase(b); }
                });
                choices.addAll(selectedRolls);
                roll.setEnabled(true);
                roll.setAdapter(themedSpinnerAdapter(choices));
            }
        });
        roll.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position == 0 || selectedClass[0].isEmpty()) {
                    selectedRoll[0] = ""; student.setText("Student name will appear here"); return;
                }
                selectedRoll[0] = selectedRolls.get(position - 1);
                String name = roster.get(selectedClass[0] + "|" + selectedRoll[0]);
                student.setText(name == null ? "Student not found" : name);
            }
        });

        Spinner subject = new Spinner(this);
        String[] subjects = {"Select subject", "English", "Hindi", "Mathematics", "Science", "SST", "Computer"};
        subject.setAdapter(themedSpinnerAdapter(subjects));
        page.addView(subject, lp(-1, 52));
        TextView selected = text("No photos selected", 12, MUTED, false);
        selected.setPadding(0, dp(8), 0, dp(8)); page.addView(selected);
        Button choose = button("Choose photos (up to 8)"); page.addView(choose, lp(-1, 50));
        choose.setOnClickListener(v -> {
            if (selectedClass[0].isEmpty() || selectedRoll[0].isEmpty() || subject.getSelectedItemPosition() == 0) {
                toast("Select class, roll number and subject first"); return;
            }
            pendingHomeworkClass = selectedClass[0];
            pendingHomeworkRoll = selectedRoll[0];
            pendingHomeworkStudent = student.getText().toString().trim();
            pendingHomeworkSubject = "SST".equalsIgnoreCase(subject.getSelectedItem().toString()) ? "Social Studies" : subject.getSelectedItem().toString();
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.setType("image/*"); pick.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(pick, HOMEWORK_PICKER_REQUEST);
        });
        Button upload = button("Submit Homework"); LinearLayout.LayoutParams up = lp(-1, 50); up.topMargin = dp(10); page.addView(upload, up);
        upload.setOnClickListener(v -> uploadSelectedHomework());
        setContentView(page);
    }

    private HashMap<String, String> loadStudentRoster() {
        HashMap<String, String> roster = new HashMap<>();
        try (InputStream in = getAssets().open("student_roster.json");
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096]; int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            JSONArray students = new JSONArray(out.toString("UTF-8"));
            for (int i = 0; i < students.length(); i++) {
                JSONObject item = students.optJSONObject(i);
                if (item == null) continue;
                roster.put(item.optString("className") + "|" + item.optString("rollNumber"), item.optString("name"));
            }
        } catch (Exception ex) {
            toast("Student list could not be loaded. Please contact school office.");
        }
        return roster;
    }

    private void uploadSelectedHomework() {
        if (pendingHomeworkUris.isEmpty()) { toast("Please choose homework photos first"); return; }
        final ProgressDialog progress = ProgressDialog.show(this, "Uploading", "Please wait while photos upload...", true, false);
        new Thread(() -> {
            try {
                JSONObject payload = new JSONObject();
                payload.put("action", "submitHomework");
                payload.put("key", SHEETS_API_KEY);
                payload.put("student", pendingHomeworkStudent);
                payload.put("rollNumber", pendingHomeworkRoll == null ? "" : pendingHomeworkRoll);
                payload.put("className", pendingHomeworkClass);
                payload.put("subject", pendingHomeworkSubject);
                payload.put("homeworkDate", new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
                JSONArray files = new JSONArray();
                for (int i = 0; i < pendingHomeworkUris.size(); i++) {
                    Uri uri = pendingHomeworkUris.get(i);
                    byte[] bytes;
                    try (InputStream in = getContentResolver().openInputStream(uri);
                         ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                        if (in == null) throw new IOException("Cannot read selected photo");
                        byte[] buffer = new byte[8192]; int n;
                        while ((n = in.read(buffer)) != -1) {
                            out.write(buffer, 0, n);
                            if (out.size() > 5 * 1024 * 1024) throw new IOException("Each photo must be below 5 MB");
                        }
                        bytes = out.toByteArray();
                    }
                    String mime = getContentResolver().getType(uri);
                    if (mime == null || !(mime.equals("image/jpeg") || mime.equals("image/png") || mime.equals("image/webp")))
                        throw new IOException("Only JPG, PNG and WEBP photos are supported");
                    JSONObject file = new JSONObject();
                    file.put("fileName", "homework-" + (i + 1) + (mime.equals("image/png") ? ".png" : mime.equals("image/webp") ? ".webp" : ".jpg"));
                    file.put("mimeType", mime);
                    file.put("base64", android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP));
                    files.put(file);
                }
                payload.put("files", files);
                JSONObject result = new JSONObject(httpRequest(SHEETS_API_URL, payload.toString()));
                if (!"success".equals(result.optString("status"))) throw new Exception(result.optString("message", "Upload failed"));
                runOnUiThread(() -> {
                    progress.dismiss(); pendingHomeworkUris.clear();
                    toast("Homework submitted successfully!");
                    showPublicHome();
                });
            } catch (Exception ex) {
                runOnUiThread(() -> { progress.dismiss(); toast("Upload failed: " + ex.getMessage()); });
            }
        }).start();
    }

    // App-wide background is charcoal. Campus photo is shown only in the home hero.
    private Drawable schoolBackdrop() {
        return new ColorDrawable(BG);
    }

    private void applySchoolBackdrop(View view) {
        view.setBackgroundColor(BG);
    }

    private GradientDrawable shape(int color, int radius) {
        int glass = color == Color.WHITE ? Color.argb(210, 52, 54, 56)
            : color;
        GradientDrawable d = new GradientDrawable();
        d.setColor(glass);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private int thirtyAlpha() { return 30; }

    private GradientDrawable outline(int color, int radius, int strokeColor) {
        int glass = color == Color.WHITE ? Color.argb(210, 52, 54, 56) : color;
        GradientDrawable d = shape(glass, radius);
        d.setStroke(dp(1), Color.argb(42, 255, 255, 255));
        return d;
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        if (color == DARK) color = Color.rgb(248, 248, 248);
        else if (color == MUTED) color = Color.rgb(190, 193, 197);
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
        applySchoolBackdrop(root);

        LinearLayout header = row();
        header.setPadding(dp(18), dp(12), dp(18), dp(12));
        header.setBackground(shape(Color.argb(36, 245, 247, 250), 0));
        Button backTop = button("←");
        backTop.setTextSize(22);
        header.addView(backTop, lp(46, 42));
        backTop.setOnClickListener(v -> onBackPressed());
        LinearLayout titles = column();
        titles.setPadding(dp(12), 0, 0, 0);
        titles.addView(text("Junior Delhi Public School", 15, DARK, true));
        titles.addView(text("LALGANJ  •  VAISHALI, BIHAR", 9, MUTED, true));
        header.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));
        TextView badge = text("admin".equalsIgnoreCase(staffRole) ? "ADMIN" : "STAFF", 9, GREEN, true);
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

        LinearLayout headerActions = row();
        headerActions.setGravity(Gravity.CENTER_VERTICAL);
        Button publicHome = button("Public Home");
        publicHome.setTextSize(11);
        headerActions.addView(publicHome, lp(112, 38));
        publicHome.setOnClickListener(v -> {
            pageHistory.clear();
            currentPage = "public";
            showPublicHome();
        });
        Button logout = button("Logout");
        logout.setTextSize(11);
        LinearLayout.LayoutParams logoutLp = lp(82, 38);
        logoutLp.leftMargin = dp(8);
        headerActions.addView(logout, logoutLp);
        logout.setOnClickListener(v -> {
            pageHistory.clear();
            staffPassword = "";
            staffSessionToken = ""; staffLoginId = ""; staffDisplayName = ""; staffSubjects = new JSONArray();
            staffSession = false;
            getSharedPreferences(PREF, 0).edit().remove("staff_password").remove("staff_session_token").remove("staff_login_id").remove("staff_display_name").remove("staff_subjects").apply();
            currentPage = "public";
            showPublicHome();
        });
        LinearLayout.LayoutParams actionsLp = lp(-1, 46);
        actionsLp.topMargin = dp(8);
        actionsLp.leftMargin = dp(16);
        actionsLp.rightMargin = dp(16);
        root.addView(headerActions, actionsLp);
        setContentView(root);

        switch (page) {
            case "admission": admissionPage(); break;
            case "notice": noticePage(); break;
            case "staff": staffPage(); break;
            case "parents": parentsPage(); break;
            case "admin": adminPage(); break;
            case "adminActivity": adminActivityPage(); break;
            case "adminTeachers": adminTeachersPage(); break;
            case "adminHomeworkList": adminHomeworkListPage(); break;
            case "online": showOnlineClasses(); break;
            case "homeworkClass": homeworkClassPickerPage(); break;
            case "homeworkSubject": homeworkSubjectPickerPage(); break;
            case "homeworkResults": homeworkResultsLoadingPage(); break;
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

    private void exportTeacherStudentDetails() {
        toast("Preparing student Excel sheet...");
        new Thread(() -> {
            try {
                JSONArray students;
                try (InputStream in = getAssets().open("student_roster.json");
                     ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    byte[] buffer = new byte[4096];
                    int count;
                    while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                    students = new JSONArray(out.toString("UTF-8"));
                }

                JSONObject homeworkResult = new JSONObject(httpRequest(staffAuthQuery("listHomework"), null));
                if (!"success".equals(homeworkResult.optString("status"))) {
                    throw new Exception(homeworkResult.optString("message", "Could not fetch homework records"));
                }

                HashMap<String, Boolean> submitted = new HashMap<>();
                HashMap<String, Boolean> allChecked = new HashMap<>();
                JSONArray submissions = homeworkResult.optJSONArray("submissions");
                if (submissions != null) {
                    for (int i = 0; i < submissions.length(); i++) {
                        JSONObject row = submissions.optJSONObject(i);
                        if (row == null) continue;
                        String className = row.optString("className", "").trim();
                        String roll = row.optString("rollNumber", "").trim();
                        if (roll.isEmpty()) continue;
                        String key = className + "|" + roll;
                        submitted.put(key, true);
                        boolean reviewed = "REVIEWED".equalsIgnoreCase(row.optString("reviewStatus", ""));
                        if (!allChecked.containsKey(key)) allChecked.put(key, reviewed);
                        else allChecked.put(key, allChecked.get(key) && reviewed);
                    }
                }

                StringBuilder csv = new StringBuilder("\uFEFF");
                csv.append("Student Name,Class,Roll Number,Homework Submitted,Homework Checked\r\n");
                for (int i = 0; i < students.length(); i++) {
                    JSONObject student = students.optJSONObject(i);
                    if (student == null) continue;
                    String name = student.optString("name", "");
                    String cls = student.optString("className", "");
                    String roll = student.optString("rollNumber", "");
                    String key = cls.trim() + "|" + roll.trim();
                    boolean hasSubmission = Boolean.TRUE.equals(submitted.get(key));
                    boolean checked = hasSubmission && Boolean.TRUE.equals(allChecked.get(key));
                    if (!isAssignedSubjectForExport(submissions, cls, roll)) {
                        hasSubmission = false;
                        checked = false;
                    }
                    csv.append(csvCell(name)).append(',')
                       .append(csvCell(cls)).append(',')
                       .append(csvCell(roll)).append(',')
                       .append(hasSubmission ? "Submitted" : "No")
                       .append(',')
                       .append(checked ? "Yes" : "No")
                       .append("\r\n");
                }

                File exportFile = new File(getCacheDir(), "JDPS_Student_Homework_Report.csv");
                try (OutputStream out = new FileOutputStream(exportFile)) {
                    out.write(csv.toString().getBytes(StandardCharsets.UTF_8));
                }
                Uri uri = FileProvider.getUriForFile(this, "in.jdps.school.fileprovider", exportFile);
                runOnUiThread(() -> {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/csv");
                    send.putExtra(Intent.EXTRA_STREAM, uri);
                    send.putExtra(Intent.EXTRA_SUBJECT, "JDPS Student Homework Report");
                    send.putExtra(Intent.EXTRA_TEXT, "Open this CSV file in Microsoft Excel or Google Sheets.");
                    send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(send, "Export Student Details"));
                });
            } catch (Exception ex) {
                runOnUiThread(() -> toast("Excel export failed: " + ex.getMessage()));
            }
        }).start();
    }

    private boolean isAssignedSubjectForExport(JSONArray submissions, String className, String roll) {
        // listHomework is already filtered by the server to this teacher's assigned subjects.
        return submissions != null;
    }

    private String csvCell(String value) {
        String safe = value == null ? "" : value;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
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
        body.setPadding(dp(18), dp(22), dp(18), dp(26));
        TextView welcome = text("motherTeacher".equalsIgnoreCase(staffRole) ? "Mother Teacher Dashboard" : "Teacher Dashboard", 23, DARK, true);
        body.addView(welcome);
        TextView subtitle = text("Welcome, " + (staffDisplayName.isEmpty() ? "Teacher" : staffDisplayName) + ". Choose what you need to manage today.", 12, MUTED, false);
        subtitle.setPadding(0, dp(5), 0, dp(8));
        body.addView(subtitle);
        if (staffSubjects != null && staffSubjects.length() > 0) {
            StringBuilder assigned = new StringBuilder("Assigned subjects: ");
            for (int i = 0; i < staffSubjects.length(); i++) {
                if (i > 0) assigned.append(", ");
                assigned.append(staffSubjects.optString(i));
            }
            TextView subjectLine = text(assigned.toString(), 11, GREEN, true);
            subjectLine.setPadding(0, 0, 0, dp(12));
            body.addView(subjectLine);
        }

        LinearLayout services = row();
        dashboardTile(services, "📚", "Homework Review", "Review student submissions", () -> loadHomeworkSubmissions());
        dashboardTile(services, "🗓️", "Schedule Online Class", "Create a new class meeting", () -> showAddMeetingLinks());
        body.addView(services);
        LinearLayout aiServices = row();
        dashboardTile(aiServices, "✨", "AI Help", "Lesson plans, worksheets & question papers", () -> {
            Intent ai = new Intent(this, AIChatActivity.class);
            ai.putExtra("role", "teacher");
            ai.putExtra("sessionToken", staffSessionToken);
            ai.putExtra("displayName", staffDisplayName);
            startActivity(ai);
        });
        body.addView(aiServices);

        Button printStudents = button("📊  Print Students Details  •  Excel");
        LinearLayout.LayoutParams printLp = lp(-1, 50);
        printLp.topMargin = dp(8);
        body.addView(printStudents, printLp);
        printStudents.setOnClickListener(v -> exportTeacherStudentDetails());

        TextView note = text("Authorized teacher access", 10, MUTED, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(22), 0, 0);
        body.addView(note);
    }

    private void dashboardTile(LinearLayout parent, String glyph, String heading, String sub, Runnable action) {
        LinearLayout card = column();
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(14), dp(12), dp(14));
        card.setBackground(outline(Color.WHITE, 20, LINE));
        TextView icon = text(glyph, 29, DARK, true);
        card.addView(icon);
        TextView title = text(heading, 14, DARK, true);
        title.setPadding(0, dp(8), 0, dp(3));
        card.addView(title);
        card.addView(text(sub, 10, MUTED, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(126), 1);
        p.setMargins(dp(4), dp(5), dp(4), dp(5));
        parent.addView(card, p);
        card.setOnClickListener(v -> action.run());
    }

    private void tile(LinearLayout parent, String heading, String sub, String glyph, Runnable action) {
        LinearLayout c = column();
        c.setPadding(dp(17), dp(17), dp(15), dp(16));
        c.setBackground(outline(Color.WHITE, 20, LINE));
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
        TextView t = text(s, 14, DARK, false);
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
        sectionTitle("Student Registration", "Enter student and parent details");
        EditText name = field("Student full name *");
        EditText dob = field("Date of birth");
        dob.setFocusable(false);
        dob.setClickable(true);
        dob.setOnClickListener(v -> {
            Calendar today = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) ->
                dob.setText(String.format(Locale.getDefault(), "%02d-%02d-%04d", day, month + 1, year)),
                today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH)).show();
        });
        TextView classLabel = text("Applying for class", 12, MUTED, true);
        body.addView(classLabel);
        Spinner cls = new Spinner(this);
        String[] classOptions = {"Select class", "Play Group", "Nursery", "LKG", "UKG",
            "Class 1", "Class 2", "Class 3", "Class 4", "Class 5", "Class 6", "Class 7", "Class 8"};
        cls.setAdapter(themedSpinnerAdapter(classOptions));
        body.addView(cls, lp(-1, 52));
        EditText father = field("Father's name");
        EditText mother = field("Mother's name");
        EditText mobile = field("Parent mobile number *");
        EditText address = field("Full address");
        Button submit = button("Submit Registration");
        body.addView(submit, lp(-1, 54));
        submit.setOnClickListener(v -> {
            if (name.length() == 0 || mobile.length() == 0 || cls.getSelectedItemPosition() == 0) {
                toast("Enter student name, mobile number and select class");
                return;
            }
            JSONObject record = new JSONObject();
            try {
                record.put("action", "add");
                record.put("key", SHEETS_API_KEY);
                record.put("registrationId", "JDPS-" + System.currentTimeMillis());
                record.put("student", val(name));
                record.put("dob", val(dob));
                record.put("class", cls.getSelectedItem().toString());
                record.put("father", val(father));
                record.put("mother", val(mother));
                record.put("mobile", val(mobile));
                record.put("address", val(address));
            } catch (Exception ex) { toast("Could not prepare registration"); return; }
            submit.setEnabled(false);
            new Thread(() -> {
                try {
                    JSONObject result = new JSONObject(httpRequest(SHEETS_API_URL, record.toString()));
                    if (!"success".equals(result.optString("status")))
                        throw new Exception(result.optString("message", "Registration was not saved"));
                    runOnUiThread(() -> {
                        submit.setEnabled(true);
                        toast("Student registration submitted successfully.");
                        showRegistrationPayment(val(name), val(mobile));
                    });
                } catch (Exception ex) {
                    runOnUiThread(() -> {
                        submit.setEnabled(true);
                        toast("Could not save registration: " + ex.getMessage());
                    });
                }
            }).start();
        });
    }

    private void showRegistrationPayment(String studentName, String parentMobile) {
        if (!"registrationPayment".equals(currentPage)) pageHistory.push(currentPage);
        pendingPaymentStudent = studentName;
        pendingPaymentMobile = parentMobile;
        currentPage = "registrationPayment";
        LinearLayout panel = column();
        panel.setPadding(dp(20), dp(18), dp(20), dp(18));
        panel.setBackgroundColor(BG);
        Button topBack = button("← Back"); panel.addView(topBack, lp(110, 42));
        topBack.setOnClickListener(v -> onBackPressed());
        TextView title = text("Registration submitted!", 22, DARK, true);
        panel.addView(title);
        TextView sub = text("Proceed with the registration payment for " + studentName + ".", 14, MUTED, false);
        sub.setPadding(0, dp(8), 0, dp(18)); panel.addView(sub);
        Button proceed = button("Proceed with Payment");
        panel.addView(proceed, lp(-1, 54));
        Button later = button("Pay at School Office (Cash)");
        LinearLayout.LayoutParams laterLp = lp(-1, 50); laterLp.topMargin = dp(10);
        panel.addView(later, laterLp);
        proceed.setOnClickListener(v -> showPaymentMethods(studentName, parentMobile));
        later.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Cash payment")
            .setMessage("Please pay at the school office. The payment slip will be issued only after the office verifies the cash payment and marks it as paid.")
            .setPositiveButton("OK", (d,w) -> showPublicHome()).show());
        setContentView(panel);
    }

    private void showPaymentMethods(String studentName, String parentMobile) {
        pageHistory.push("registrationPayment");
        currentPage = "paymentMethods";
        String upiId = "7079091036@ybl";
        String payee = "VIPUL KUMAR";
        LinearLayout panel = column();
        panel.setPadding(dp(20), dp(18), dp(20), dp(20));
        panel.setBackgroundColor(BG);
        Button topBack = button("← Back"); panel.addView(topBack, lp(110, 42));
        topBack.setOnClickListener(v -> onBackPressed());
        panel.addView(text("Choose Payment Method", 22, DARK, true));
        panel.addView(text("Registration Fee: ₹500\nPayee: " + payee + "\nUPI ID: " + upiId + "\nPayment number: 7079091036", 14, DARK, true));
        panel.addView(text("Choose your preferred UPI app. The amount will be prefilled.", 12, MUTED, false));
        String[] labels = {"🟢  Google Pay", "🔵  PhonePe", "🔷  Paytm"};
        for (String label : labels) {
            Button method = button(label);
            LinearLayout.LayoutParams p = lp(-1, 54); p.topMargin = dp(12); panel.addView(method, p);
            method.setOnClickListener(v -> {
                Uri uri = Uri.parse("upi://pay").buildUpon()
                    .appendQueryParameter("pa", upiId)
                    .appendQueryParameter("pn", payee)
                    .appendQueryParameter("tn", "JDPS registration - " + studentName + " - " + parentMobile)
                    .appendQueryParameter("am", "500.00")
                    .appendQueryParameter("cu", "INR").build();
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                try { startActivity(Intent.createChooser(intent, "Pay registration fee with")); }
                catch (Exception ex) { toast("No UPI payment app found on this phone."); }
            });
        }
        Button cash = button("💵  Cash at School Office");
        LinearLayout.LayoutParams cp = lp(-1, 52); cp.topMargin = dp(12); panel.addView(cash, cp);
        cash.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Cash payment")
            .setMessage("Cash payment will be recorded only after school office verification. A payment slip is not generated until the admin marks it as paid.")
            .setPositiveButton("OK", (d,w) -> showPublicHome()).show());
        setContentView(panel);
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
        if (req == HOMEWORK_PICKER_REQUEST && res == RESULT_OK && data != null) {
            pendingHomeworkUris.clear();
            if (data.getClipData() != null) {
                android.content.ClipData clip = data.getClipData();
                for (int i = 0; i < clip.getItemCount() && i < 8; i++) pendingHomeworkUris.add(clip.getItemAt(i).getUri());
                if (clip.getItemCount() > 8) toast("Only the first 8 photos will be uploaded");
            } else if (data.getData() != null) pendingHomeworkUris.add(data.getData());
            toast(pendingHomeworkUris.size() + " photo(s) selected. Tap Submit Homework.");
        }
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
        "Play Group", "Nursery", "LKG", "UKG", "Class 1", "Class 2", "Class 3", "Class 4",
        "Class 5", "Class 6", "Class 7", "Class 8"
    };

    private void showOnlineClasses() {
        LinearLayout page = column();
        page.setBackgroundColor(BG);
        page.setPadding(dp(18), dp(22), dp(18), dp(24));
        if (!navigatingBack && !"online".equals(currentPage)) pageHistory.push(currentPage);
        currentPage = "online";
        Button backTop = button("← Back");
        page.addView(backTop, lp(110, 42));
        backTop.setOnClickListener(v -> onBackPressed());
        TextView heading = text("JDPS Online Classes", 23, DARK, true);
        page.addView(heading);
        TextView sub = text("Select your class to join its live lesson.", 13, MUTED, false);
        sub.setPadding(0, dp(5), 0, dp(16));
        page.addView(sub);

        LinearLayout list = column();
        LinearLayout.LayoutParams listLp = lp(-1, -2);
        listLp.topMargin = dp(16);
        page.addView(list, listLp);
        setContentView(page);
        loadOnlineClassLinks(list);
    }

    private void loadOnlineClassLinks(LinearLayout list) {
        list.removeAllViews();
        TextView loading = text("Loading scheduled classes...", 13, MUTED, false);
        list.addView(loading);
        new Thread(() -> {
            try {
                String url = staffAuthQuery("listMeetings");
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
        TextView choose = text("Choose your class", 17, DARK, true);
        choose.setPadding(0, dp(4), 0, dp(10));
        list.addView(choose);
        for (int i = 0; i < ONLINE_CLASS_NAMES.length; i += 2) {
            LinearLayout row = row();
            addClassIconTile(row, ONLINE_CLASS_NAMES[i], meetings);
            if (i + 1 < ONLINE_CLASS_NAMES.length) addClassIconTile(row, ONLINE_CLASS_NAMES[i + 1], meetings);
            list.addView(row);
        }
    }

    private void addClassIconTile(LinearLayout parent, String className, JSONArray meetings) {
        String glyph = className.equals("LKG") ? "🧸" :
            className.equals("UKG") ? "🎨" :
            className.equals("Class 1") ? "📘" :
            className.equals("Class 2") ? "📗" :
            className.equals("Class 3") ? "📙" :
            className.equals("Class 4") ? "🧮" :
            className.equals("Class 5") ? "🔬" :
            className.equals("Class 6") ? "🌍" :
            className.equals("Class 7") ? "📚" : "🎓";
        int count = 0;
        for (int i = 0; i < meetings.length(); i++) {
            JSONObject m = meetings.optJSONObject(i);
            if (m != null && className.equalsIgnoreCase(m.optString("className")) &&
                m.optString("meetingUrl").startsWith("https://meet.google.com/")) count++;
        }
        LinearLayout tile = column();
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(8), dp(13), dp(8), dp(12));
        tile.setBackground(outline(Color.WHITE, 20, Color.rgb(222, 234, 247)));
        TextView icon = text(glyph, 34, DARK, true);
        icon.setGravity(Gravity.CENTER);
        tile.addView(icon);
        TextView title = text(className, 14, DARK, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(7), 0, dp(3));
        tile.addView(title);
        TextView badge = text(count == 0 ? "No class yet" : count + " class(es)", 10, MUTED, false);
        badge.setGravity(Gravity.CENTER);
        tile.addView(badge);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(116), 1);
        p.setMargins(dp(4), dp(4), dp(4), dp(4));
        parent.addView(tile, p);
        tile.setOnClickListener(v -> showClassMeetings(className, meetings));
    }

    private void showClassMeetings(String className, JSONArray meetings) {
        pageHistory.push("online");
        currentPage = "classMeetings";
        LinearLayout page = column();
        page.setBackgroundColor(BG);
        page.setPadding(dp(18), dp(22), dp(18), dp(24));
        Button backTop = button("← Back");
        page.addView(backTop, lp(110, 42));
        backTop.setOnClickListener(v -> onBackPressed());
        TextView heading = text(className + " Online Classes", 22, DARK, true);
        page.addView(heading);
        TextView sub = text("Scheduled subjects and Google Meet links", 12, MUTED, false);
        sub.setPadding(0, dp(5), 0, dp(14));
        page.addView(sub);
        int count = 0;
        for (int i = 0; i < meetings.length(); i++) {
            JSONObject m = meetings.optJSONObject(i);
            if (m == null || !className.equalsIgnoreCase(m.optString("className"))) continue;
            String meetUrl = m.optString("meetingUrl");
            if (!meetUrl.startsWith("https://meet.google.com/")) continue;
            count++;
            LinearLayout card = column();
            card.setPadding(dp(14), dp(13), dp(14), dp(13));
            card.setBackground(outline(Color.WHITE, 20, LINE));
            LinearLayout.LayoutParams cp = lp(-1, -2);
            cp.bottomMargin = dp(9);
            page.addView(card, cp);
            card.addView(text(m.optString("subject", "Online Class"), 16, DARK, true));
            card.addView(text(m.optString("date", "") + " • " + m.optString("time", ""), 12, MUTED, false));
            Button join = button("Join Google Meet");
            LinearLayout.LayoutParams jp = lp(-1, 42);
            jp.topMargin = dp(9);
            card.addView(join, jp);
            join.setOnClickListener(v -> {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(meetUrl))); }
                catch (Exception e) { toast("Could not open Google Meet"); }
            });
        }
        if (count == 0) page.addView(text("Abhi is class ke liye koi online class schedule nahi hai.", 13, MUTED, false));
        setContentView(page);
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
        if (("motherTeacher".equalsIgnoreCase(staffRole) || "teacher".equalsIgnoreCase(staffRole)) && !staffClassName.isEmpty()) {
            cls.setAdapter(themedSpinnerAdapter(new String[]{staffClassName}));
        } else {
            cls.setAdapter(themedSpinnerAdapter(Arrays.asList(ONLINE_CLASS_NAMES)));
        }
        form.addView(text("Class", 12, MUTED, true));
        form.addView(cls, lp(-1, 48));

        Spinner subject = new Spinner(this);
        ArrayList<String> allowedSubjects = new ArrayList<>();
        if ("admin".equalsIgnoreCase(staffRole)) {
            allowedSubjects.addAll(Arrays.asList("English", "Hindi", "Mathematics", "Science", "Social Studies", "Computer"));
        } else {
            for (int i = 0; i < staffSubjects.length(); i++) {
                String assigned = staffSubjects.optString(i, "").trim();
                if (!assigned.isEmpty() && !allowedSubjects.contains(assigned)) allowedSubjects.add(assigned);
            }
        }
        if (allowedSubjects.isEmpty()) allowedSubjects.add("No subject assigned");
        subject.setAdapter(themedSpinnerAdapter(allowedSubjects));
        form.addView(text("Assigned subject", 12, MUTED, true));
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

        AlertDialog scheduleDialog = new AlertDialog.Builder(this).setTitle("Schedule Online Class")
            .setView(form)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save Class", (d, w) -> {
                String meetingUrl = link.getText().toString().trim();
                String subjectText = subject.getSelectedItem() == null ? "" : subject.getSelectedItem().toString().trim();
                String dateText = date.getText().toString().trim();
                if (!"admin".equalsIgnoreCase(staffRole) && !isAssignedSubject(subjectText)) {
                    toast("You can schedule only your assigned subject.");
                    return;
                }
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
            }).create();
        styleDialogFields(form);
        showStyledDialog(scheduleDialog);
    }

    private static final int URI_INPUT_TYPE = 17;

    private void saveOnlineMeeting(String className, String subject, String date, String time, String meetingUrl) {
        new Thread(() -> {
            try {
                JSONObject data = new JSONObject();
                data.put("action", "saveMeeting");
                data.put("key", SHEETS_API_KEY);
                data.put("sessionToken", getSharedPreferences(PREF, 0).getString("staff_session_token", staffSessionToken));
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


    private void adminTeachersPage() {
        sectionTitle("Manage Teachers", "Create and manage staff login accounts.");
        Button add = button("+ Add New Teacher");
        body.addView(add, lp(-1, 50));
        add.setOnClickListener(v -> showSaveTeacherDialog(null));
        TextView loading = text("Loading teacher accounts…", 13, MUTED, false);
        loading.setPadding(0, dp(12), 0, dp(8)); body.addView(loading);
        new Thread(() -> {
            try {
                JSONObject req = new JSONObject(); req.put("action", "listStaff"); req.put("key", SHEETS_API_KEY);
                req.put("sessionToken", getSharedPreferences(PREF, 0).getString("staff_session_token", staffSessionToken));
                JSONObject res = new JSONObject(httpRequest(SHEETS_API_URL, req.toString()));
                if (!"success".equals(res.optString("status"))) throw new Exception(res.optString("message"));
                JSONArray rows = res.optJSONArray("staff"); if (rows == null) rows = new JSONArray();
                JSONArray finalRows = rows;
                runOnUiThread(() -> renderAdminTeachers(finalRows));
            } catch (Exception ex) { runOnUiThread(() -> loading.setText("Could not load teachers: " + ex.getMessage())); }
        }).start();
    }

    private void renderAdminTeachers(JSONArray rows) {
        body.removeAllViews();
        sectionTitle("Manage Teachers", rows.length() + " staff accounts");
        Button add = button("+ Add New Teacher"); body.addView(add, lp(-1, 48)); add.setOnClickListener(v -> showSaveTeacherDialog(null));
        for (int i = 0; i < rows.length(); i++) {
            JSONObject staff = rows.optJSONObject(i); if (staff == null) continue;
            LinearLayout card = column(); card.setPadding(dp(14), dp(12), dp(14), dp(12)); card.setBackground(outline(Color.WHITE, 17, LINE));
            LinearLayout.LayoutParams cp = lp(-1, -2); cp.bottomMargin = dp(8); body.addView(card, cp);
            card.addView(text(staff.optString("name") + " • " + staff.optString("loginId"), 15, DARK, true));
            card.addView(text(staff.optString("role") + " • " + staff.optString("className") + " • " + staff.optString("status"), 12, MUTED, false));
            LinearLayout actions = row();
            Button edit = button("Edit"); Button reset = button("Reset Password");
            Button status = button("INACTIVE".equalsIgnoreCase(staff.optString("status")) ? "Activate" : "Deactivate");
            actions.addView(edit, new LinearLayout.LayoutParams(0, dp(40), 1));
            actions.addView(reset, new LinearLayout.LayoutParams(0, dp(40), 1));
            actions.addView(status, new LinearLayout.LayoutParams(0, dp(40), 1));
            card.addView(actions);
            edit.setOnClickListener(v -> showSaveTeacherDialog(staff));
            reset.setOnClickListener(v -> showResetTeacherPassword(staff.optString("loginId")));
            status.setOnClickListener(v -> changeTeacherStatus(staff.optString("loginId"), "INACTIVE".equalsIgnoreCase(staff.optString("status")) ? "ACTIVE" : "INACTIVE"));
        }
    }

    private void showSaveTeacherDialog(JSONObject existing) {
        LinearLayout form = column(); form.setPadding(dp(8), dp(4), dp(8), dp(4));
        EditText login = new EditText(this); login.setSingleLine(true); login.setHint("Login ID"); if (existing != null) login.setText(existing.optString("loginId")); form.addView(login, lp(-1, 48));
        EditText name = new EditText(this); name.setSingleLine(true); name.setHint("Teacher name"); if (existing != null) name.setText(existing.optString("name")); form.addView(name, lp(-1, 48));
        EditText password = new EditText(this); password.setSingleLine(true); password.setHint(existing == null ? "Password (min 6 characters)" : "New password (optional)"); password.setInputType(129); form.addView(password, lp(-1, 48));
        Spinner role = new Spinner(this); role.setAdapter(themedSpinnerAdapter(new String[]{"teacher", "motherTeacher"})); form.addView(role, lp(-1, 48));
        Spinner cls = new Spinner(this); cls.setAdapter(themedSpinnerAdapter(new String[]{"Play Group","Nursery","LKG","UKG","Class 1","Class 2","Class 3","Class 4","Class 5","Class 6","Class 7","Class 8"})); form.addView(cls, lp(-1, 48));
        EditText subjects = new EditText(this); subjects.setSingleLine(false); subjects.setHint("Subjects separated by commas (e.g. English, Hindi)"); form.addView(subjects, lp(-1, 60));
        if (existing != null) {
            login.setEnabled(false); role.setSelection("motherTeacher".equals(existing.optString("role")) ? 1 : 0);
            String oldClass = existing.optString("className"); for(int i=0;i<cls.getCount();i++) if(cls.getItemAtPosition(i).toString().equalsIgnoreCase(oldClass)) cls.setSelection(i);
            JSONArray a = existing.optJSONArray("subjects"); if(a != null) { StringBuilder b = new StringBuilder(); for(int i=0;i<a.length();i++){if(i>0)b.append(", ");b.append(a.optString(i));} subjects.setText(b.toString()); }
        }
        new AlertDialog.Builder(this).setTitle(existing == null ? "Add New Teacher" : "Edit Teacher")
            .setView(form).setNegativeButton("Cancel", null).setPositiveButton("Save", (d,w) -> {
                try {
                    JSONObject req = new JSONObject(); req.put("action","saveStaff"); req.put("key",SHEETS_API_KEY);
                    req.put("sessionToken",getSharedPreferences(PREF,0).getString("staff_session_token",staffSessionToken));
                    req.put("loginId",login.getText().toString().trim()); req.put("name",name.getText().toString().trim());
                    req.put("password",password.getText().toString()); req.put("role",role.getSelectedItem().toString()); req.put("className",cls.getSelectedItem().toString()); req.put("subjects",subjects.getText().toString());
                    postAdminTeacherRequest(req, "Teacher account saved");
                } catch(Exception ex){toast("Could not prepare teacher account");}
            }).show();
    }

    private void showResetTeacherPassword(String loginId) {
        EditText pass = new EditText(this); pass.setSingleLine(true); pass.setInputType(129); pass.setHint("New password (min 6 characters)");
        new AlertDialog.Builder(this).setTitle("Reset " + loginId + " password").setView(pass).setNegativeButton("Cancel",null)
            .setPositiveButton("Reset",(d,w)->{try{JSONObject req=new JSONObject();req.put("action","resetStaffPassword");req.put("key",SHEETS_API_KEY);req.put("sessionToken",staffSessionToken);req.put("loginId",loginId);req.put("password",pass.getText().toString());postAdminTeacherRequest(req,"Password reset");}catch(Exception ex){toast("Could not reset password");}}).show();
    }

    private void changeTeacherStatus(String loginId, String status) {
        try { JSONObject req=new JSONObject(); req.put("action","setStaffStatus"); req.put("key",SHEETS_API_KEY); req.put("sessionToken",staffSessionToken); req.put("loginId",loginId); req.put("status",status); postAdminTeacherRequest(req,"Account status updated"); }
        catch(Exception ex){toast("Could not update account");}
    }

    private void postAdminTeacherRequest(JSONObject req, String successMessage) {
        new Thread(() -> { try { JSONObject res=new JSONObject(httpRequest(SHEETS_API_URL,req.toString())); if(!"success".equals(res.optString("status")))throw new Exception(res.optString("message")); runOnUiThread(()->{toast(successMessage);showShell("adminTeachers");}); } catch(Exception ex){runOnUiThread(()->toast("Teacher update failed: "+ex.getMessage()));} }).start();
    }

    private void adminHomeworkListPage() {
        String heading = "REVIEWED".equals(adminHomeworkMode) ? "Checked Homework" : ("PENDING".equals(adminHomeworkMode) ? "Pending Homework" : "Submitted Homework");
        sectionTitle(heading, "Student • Class • Roll Number");
        body.addView(text("Loading student list…", 13, MUTED, false));
    }

    private void loadAdminHomeworkList() {
        new Thread(() -> {
            try {
                JSONObject res = new JSONObject(httpRequest(staffAuthQuery("listHomework"), null));
                if (!"success".equals(res.optString("status"))) throw new Exception(res.optString("message"));
                JSONArray all = res.optJSONArray("submissions");
                if (all == null) all = new JSONArray();
                TreeMap<String, ArrayList<JSONObject>> grouped = new TreeMap<>();
                for (int i = 0; i < all.length(); i++) {
                    JSONObject o = all.optJSONObject(i);
                    if (o == null) continue;
                    boolean checked = "REVIEWED".equalsIgnoreCase(o.optString("reviewStatus"));
                    if ("REVIEWED".equals(adminHomeworkMode) && !checked) continue;
                    if ("PENDING".equals(adminHomeworkMode) && checked) continue;
                    String className = o.optString("className", "Unassigned");
                    if (!grouped.containsKey(className)) grouped.put(className, new ArrayList<>());
                    grouped.get(className).add(o);
                }
                runOnUiThread(() -> {
                    body.removeAllViews();
                    String heading = "REVIEWED".equals(adminHomeworkMode) ? "Checked Homework" : ("PENDING".equals(adminHomeworkMode) ? "Pending Homework" : "Submitted Homework");
                    sectionTitle(heading, "Class-wise student list");
                    if (grouped.isEmpty()) {
                        body.addView(text("No matching student records found.", 13, MUTED, false));
                        return;
                    }
                    for (String className : grouped.keySet()) {
                        ArrayList<JSONObject> items = grouped.get(className);
                        LinearLayout card = column();
                        card.setPadding(dp(14), dp(13), dp(14), dp(13));
                        card.setBackground(outline(Color.WHITE, 17, LINE));
                        LinearLayout.LayoutParams cp = lp(-1, -2);
                        cp.bottomMargin = dp(9);
                        body.addView(card, cp);
                        card.addView(text(className + "  •  " + items.size() + " student(s)", 16, DARK, true));
                        for (JSONObject o : items) {
                            TextView studentRow = text(o.optString("student", "Student") + "   |   " + className + "   |   Roll: " + o.optString("rollNumber", "—"), 13, Color.WHITE, false);
                            studentRow.setPadding(dp(2), dp(10), dp(2), dp(10));
                            card.addView(studentRow);
                        }
                    }
                });
            } catch (Exception ex) {
                runOnUiThread(() -> toast("Homework list error: " + ex.getMessage()));
            }
        }).start();
    }

    private void adminPage() {
        body.setPadding(dp(16), dp(14), dp(16), dp(26));

        LinearLayout welcomeCard = column();
        welcomeCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        welcomeCard.setBackground(outline(Color.rgb(52,54,56), 22, Color.argb(90,255,121,46)));
        TextView eyebrow = text("JDPS • SCHOOL ADMINISTRATION", 10, GREEN, true);
        welcomeCard.addView(eyebrow);
        TextView heading = text("Admin Dashboard", 25, Color.WHITE, true);
        heading.setPadding(0, dp(7), 0, dp(3));
        welcomeCard.addView(heading);
        welcomeCard.addView(text("Welcome back, Administrator. Manage your school from one place.", 12, MUTED, false));
        LinearLayout.LayoutParams welcomeLp = lp(-1, -2);
        welcomeLp.bottomMargin = dp(16);
        body.addView(welcomeCard, welcomeLp);

        TextView overview = text("OVERVIEW", 11, MUTED, true);
        overview.setPadding(dp(2), dp(2), 0, dp(7));
        body.addView(overview);

        LinearLayout stats = row();
        statCard(stats, "Teachers", "—");
        statCard(stats, "Scheduled", "—");
        stats.getChildAt(0).setOnClickListener(v -> showShell("adminTeachers"));
        stats.getChildAt(1).setOnClickListener(v -> showAdminOnlineClasses());
        body.addView(stats);
        LinearLayout hwStats = row();
        statCard(hwStats, "Submitted", "—");
        statCard(hwStats, "Reviewed", "—");
        statCard(hwStats, "Pending", "—");
        // Homework summary cards are refreshed with server totals below; tap opens class-wise details.
        for (int i = 0; i < hwStats.getChildCount(); i++) {
            final int index = i;
            hwStats.getChildAt(i).setOnClickListener(v -> {
                adminHomeworkMode = index == 1 ? "REVIEWED" : (index == 2 ? "PENDING" : "ALL");
                showShell("adminHomeworkList");
                loadAdminHomeworkList();
            });
        }
        body.addView(hwStats);

        TextView modules = text("MANAGEMENT", 11, MUTED, true);
        modules.setPadding(dp(2), dp(18), 0, dp(8));
        body.addView(modules);

        LinearLayout firstRow = row();
        adminActionCard(firstRow, "♙", "Students", "View registrations & records", () -> showRecords());
        adminActionCard(firstRow, "▣", "Homework", "Review class submissions", () -> loadHomeworkSubmissions());
        body.addView(firstRow);

        LinearLayout secondRow = row();
        adminActionCard(secondRow, "▤", "Online Classes", "View scheduled class details", () -> showAdminOnlineClasses());
        adminActionCard(secondRow, "◷", "Activity Logs", "Recent staff login activity", () -> showAdminActivity());
        body.addView(secondRow);

        LinearLayout staffRow = row();
        adminActionCard(staffRow, "♙", "Manage Teachers", "Add, edit, reset and deactivate accounts", () -> showShell("adminTeachers"));
        body.addView(staffRow);

        LinearLayout signature = column();
        signature.setGravity(Gravity.CENTER);
        signature.setPadding(dp(12), dp(18), dp(12), dp(14));
        TextView signatureLabel = text("Designed & Developed by", 10, MUTED, false);
        signatureLabel.setGravity(Gravity.CENTER);
        signature.addView(signatureLabel);
        TextView signatureName = text("Alok Shukla", 25, GREEN, true);
        signatureName.setGravity(Gravity.CENTER);
        signatureName.setTypeface(android.graphics.Typeface.create("cursive", android.graphics.Typeface.BOLD));
        signatureName.setShadowLayer(dp(3), 0, dp(2), Color.argb(150, 255, 121, 46));
        signature.addView(signatureName);
        TextView signatureRole = text("JDPS • App Developer", 10, MUTED, true);
        signatureRole.setGravity(Gravity.CENTER);
        signature.addView(signatureRole);
        body.addView(signature, lp(-1, -2));

        Button shareApk = button("↗  Share JDPS App");
        LinearLayout.LayoutParams shareLp = lp(-1, 48);
        shareLp.topMargin = dp(8);
        body.addView(shareApk, shareLp);
        shareApk.setOnClickListener(v -> shareInstalledApk());

        TextView note = text("Registration fee verification remains separate from regular school-fee management.", 11, MUTED, false);
        note.setPadding(dp(3), dp(14), dp(3), dp(8));
        body.addView(note);

        TextView activityTitle = text("RECENT ACTIVITY", 11, MUTED, true);
        activityTitle.setPadding(dp(2), dp(14), 0, dp(7));
        body.addView(activityTitle);
        TextView logs = text("Loading activity…", 12, Color.WHITE, false);
        logs.setPadding(dp(14), dp(13), dp(14), dp(13));
        logs.setBackground(outline(Color.rgb(52,54,56), 16, LINE));
        body.addView(logs, lp(-1, -2));

        Button refresh = button("↻  Refresh dashboard");
        LinearLayout.LayoutParams refreshLp = lp(-1, 48);
        refreshLp.topMargin = dp(14);
        body.addView(refresh, refreshLp);
        refresh.setOnClickListener(v -> loadAdminSummary(stats, hwStats, logs));
        loadAdminSummary(stats, hwStats, logs);
    }

    private void adminActionCard(LinearLayout parent, String glyph, String title, String subtitle, Runnable action) {
        LinearLayout card = column();
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(15), dp(12), dp(14));
        card.setBackground(outline(Color.rgb(52,54,56), 19, LINE));
        TextView icon = text(glyph, 25, GREEN, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(Color.argb(42,255,121,46), 13));
        card.addView(icon, lp(46, 42));
        TextView name = text(title, 14, Color.WHITE, true);
        name.setPadding(0, dp(10), 0, dp(3));
        card.addView(name);
        card.addView(text(subtitle, 10, MUTED, false));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(132), 1);
        p.setMargins(dp(4), dp(4), dp(4), dp(4));
        parent.addView(card, p);
        card.setOnClickListener(v -> action.run());
    }

    private void styleDialogFields(View view) {
        if (view instanceof EditText) {
            EditText edit = (EditText) view;
            edit.setTextColor(Color.WHITE);
            edit.setHintTextColor(Color.rgb(170,177,185));
            edit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(93,205,190)));
        } else if (view instanceof TextView) {
            ((TextView) view).setTextColor(Color.WHITE);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) styleDialogFields(group.getChildAt(i));
        }
    }

    private void showStyledDialog(AlertDialog dialog) {
        dialog.setOnShowListener(v -> {
            if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.rgb(39,43,49)));
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.rgb(255,177,92));
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.rgb(93,205,190));
        });
        dialog.show();
    }

    private String formatLoginTimestamp(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "Time unavailable";
        String value = raw.trim();
        String[] patterns = {"yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'", "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", "yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd HH:mm:ss", "M/d/yyyy H:mm:ss", "M/d/yyyy h:mm:ss a"};
        for (String pattern : patterns) {
            try {
                SimpleDateFormat input = new SimpleDateFormat(pattern, Locale.US);
                if (pattern.endsWith("'Z'")) input.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date parsed = input.parse(value);
                if (parsed != null) return new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(parsed);
            } catch (Exception ignored) {}
        }
        return value;
    }

    private void showAdminOnlineClasses() {
        LinearLayout page = column(); page.setBackgroundColor(BG); page.setPadding(dp(18), dp(20), dp(18), dp(24));
        if (!navigatingBack && !"adminOnline".equals(currentPage)) pageHistory.push(currentPage);
        currentPage = "adminOnline";
        Button back = button("← Back"); page.addView(back, lp(110, 42)); back.setOnClickListener(v -> onBackPressed());
        page.addView(text("Online Class Schedule", 23, DARK, true));
        page.addView(text("Admin viewer • Scheduled class details only", 12, MUTED, false));
        LinearLayout list = column(); LinearLayout.LayoutParams listLp = lp(-1, -2); listLp.topMargin = dp(16); page.addView(list, listLp);
        setContentView(page); list.addView(text("Loading scheduled classes…", 13, MUTED, false));
        new Thread(() -> {
            try {
                JSONObject result = new JSONObject(httpRequest(staffAuthQuery("listMeetings"), null));
                if (!"success".equals(result.optString("status"))) throw new Exception(result.optString("message", "Unable to load schedule"));
                JSONArray meetings = result.optJSONArray("meetings"); if (meetings == null) meetings = new JSONArray();
                JSONArray finalMeetings = meetings; runOnUiThread(() -> renderAdminOnlineClasses(list, finalMeetings));
            } catch (Exception ex) { runOnUiThread(() -> { list.removeAllViews(); list.addView(text("Schedule unavailable: " + ex.getMessage(), 13, MUTED, false)); }); }
        }).start();
    }

    private void renderAdminOnlineClasses(LinearLayout list, JSONArray meetings) {
        list.removeAllViews();
        if (meetings.length() == 0) { list.addView(text("No online classes have been scheduled.", 14, MUTED, false)); return; }
        for (int i = 0; i < ONLINE_CLASS_NAMES.length; i++) {
            String cls = ONLINE_CLASS_NAMES[i]; ArrayList<JSONObject> matches = new ArrayList<>();
            for (int j = 0; j < meetings.length(); j++) { JSONObject m = meetings.optJSONObject(j); if (m != null && cls.equalsIgnoreCase(m.optString("className"))) matches.add(m); }
            if (matches.isEmpty()) continue;
            LinearLayout card = column(); card.setPadding(dp(15), dp(13), dp(15), dp(13)); card.setBackground(outline(Color.rgb(39,43,49), 17, LINE));
            LinearLayout.LayoutParams cp = lp(-1, -2); cp.bottomMargin = dp(9); list.addView(card, cp);
            card.addView(text(cls + " • " + matches.size() + " scheduled", 16, Color.WHITE, true));
            for (JSONObject m : matches) {
                LinearLayout detail = column(); detail.setPadding(dp(11), dp(10), dp(10), dp(10)); detail.setBackground(shape(Color.rgb(48,53,60), 12));
                LinearLayout.LayoutParams dpv = lp(-1, -2); dpv.topMargin = dp(8); card.addView(detail, dpv);
                detail.addView(text(m.optString("subject", "Subject"), 14, Color.rgb(93,205,190), true));
                detail.addView(text("Date: " + m.optString("date", "—"), 12, Color.WHITE, false));
                detail.addView(text("Time: " + m.optString("time", "—"), 12, Color.WHITE, false));
                detail.addView(text("Meeting link: " + m.optString("meetingUrl", "—"), 11, MUTED, false));
            }
        }
    }

    private void showAdminActivity() {
        showShell("adminActivity");
    }

    private void adminActivityPage() {
        sectionTitle("Activity Logs", "Recent teacher login and account activity");
        TextView logs = text("Loading activity…", 12, Color.WHITE, false);
        logs.setPadding(dp(14), dp(14), dp(14), dp(14));
        logs.setBackground(outline(Color.rgb(52,54,56), 16, LINE));
        body.addView(logs, lp(-1, -2));
        LinearLayout unusedStats = row();
        LinearLayout unusedHomework = row();
        loadAdminSummary(unusedStats, unusedHomework, logs);
    }

    private void loadAdminSummary(LinearLayout stats, LinearLayout hwStats, TextView logsView) {
        logsView.setText("Loading activity...");
        new Thread(() -> {
            try {
                JSONObject request = new JSONObject();
                request.put("action", "adminSummary");
                request.put("key", SHEETS_API_KEY);
                request.put("sessionToken", getSharedPreferences(PREF, 0).getString("staff_session_token", staffSessionToken));
                JSONObject result = new JSONObject(httpRequest(SHEETS_API_URL, request.toString()));
                if (!"success".equals(result.optString("status"))) throw new Exception(result.optString("message", "Could not load dashboard"));
                JSONArray logs = result.optJSONArray("loginLogs");
                StringBuilder summary = new StringBuilder();
                if (logs != null && logs.length() > 0) {
                    for (int i = 0; i < Math.min(logs.length(), 12); i++) {
                        JSONObject item = logs.optJSONObject(i); if (item == null) continue;
                        summary.append(item.optString("name", item.optString("loginId")))
                            .append(" • ").append(item.optString("status"))
                            .append(" • ").append(formatLoginTimestamp(item.optString("loginAt"))).append("\n");
                    }
                } else summary.append("No teacher activity recorded yet.");
                String activity = summary.toString();
                runOnUiThread(() -> {
                    stats.removeAllViews();
                    statCard(stats, "Teachers", String.valueOf(result.optInt("teachers")));
                    statCard(stats, "Scheduled", String.valueOf(result.optInt("scheduledClasses")));
                    hwStats.removeAllViews();
                    statCard(hwStats, "Submitted", String.valueOf(result.optInt("submitted")));
                    statCard(hwStats, "Reviewed", String.valueOf(result.optInt("reviewed")));
                    statCard(hwStats, "Pending", String.valueOf(result.optInt("pendingReview")));
                    logsView.setText(activity);
                });
            } catch (Exception ex) {
                runOnUiThread(() -> logsView.setText("Dashboard unavailable: " + ex.getMessage()));
            }
        }).start();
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
        c.setClickable(true);
        c.setFocusable(true);
        c.setOnClickListener(view -> {
            if ("Teachers".equalsIgnoreCase(label)) {
                showShell("adminTeachers");
            } else if ("Scheduled".equalsIgnoreCase(label)) {
                showAdminOnlineClasses();
            } else {
                adminHomeworkMode = "Reviewed".equalsIgnoreCase(label) ? "REVIEWED"
                    : ("Pending".equalsIgnoreCase(label) ? "PENDING" : "ALL");
                showShell("adminHomeworkList");
                loadAdminHomeworkList();
            }
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(78), 1);
        p.setMargins(dp(3), dp(5), dp(3), dp(5));
        parent.addView(c, p);
    }

    private boolean isAssignedSubject(String subject) {
        if ("admin".equalsIgnoreCase(staffRole)) return true;
        if (staffSubjects == null) return false;
        String requested = normalizeSubjectName(subject);
        for (int i = 0; i < staffSubjects.length(); i++) {
            if (requested.equals(normalizeSubjectName(staffSubjects.optString(i, "")))) return true;
        }
        return false;
    }

    private String normalizeSubjectName(String subject) {
        String value = subject == null ? "" : subject.trim().toLowerCase(Locale.US);
        if (value.equals("sst") || value.equals("social science") || value.equals("social studies")) {
            return "social studies";
        }
        return value;
    }

    private String staffAuthQuery(String action) throws Exception {
        String token = getSharedPreferences(PREF, 0).getString("staff_session_token", staffSessionToken);
        return SHEETS_API_URL + "?action=" + URLEncoder.encode(action, "UTF-8") +
            "&key=" + URLEncoder.encode(SHEETS_API_KEY, "UTF-8") +
            "&sessionToken=" + URLEncoder.encode(token, "UTF-8");
    }

    private void loadHomeworkSubmissions() {
        selectedReviewClass = "";
        showShell("homeworkClass");
    }

    private void homeworkClassPickerPage() {
        sectionTitle("Homework Review", "First select a class to review its homework.");
        String[] classes = "motherTeacher".equalsIgnoreCase(staffRole) ? new String[]{staffClassName} : new String[]{"Class 1", "Class 2", "Class 3", "Class 4", "Class 5", "Class 6"};
        String[] icons = {"1️⃣", "2️⃣", "3️⃣", "4️⃣", "5️⃣", "6️⃣"};
        for (int i = 0; i < classes.length; i += 2) {
            LinearLayout line = row();
            final String firstClass = classes[i];
            dashboardTile(line, icons[i], firstClass, "View homework", () -> {
                selectedReviewClass = firstClass;
                showShell("homeworkSubject");
            });
            if (i + 1 < classes.length) {
                final String secondClass = classes[i + 1];
                dashboardTile(line, icons[i + 1], secondClass, "View homework", () -> {
                    selectedReviewClass = secondClass;
                    showShell("homeworkSubject");
                });
            }
            body.addView(line);
        }
    }

    private void homeworkSubjectPickerPage() {
        sectionTitle(selectedReviewClass + " — Select Subject", "Choose a subject to see submitted homework.");
        String[][] allSubjects = {
            {"📘", "English"}, {"📕", "Hindi"},
            {"➗", "Mathematics"}, {"🔬", "Science"},
            {"🌍", "SST"}, {"💻", "Computer"}
        };
        ArrayList<String[]> subjects = new ArrayList<>();
        for (String[] item : allSubjects) {
            if ("admin".equalsIgnoreCase(staffRole) || isAssignedSubject(item[1])) subjects.add(item);
        }
        for (int i = 0; i < subjects.size(); i += 2) {
            LinearLayout line = row();
            for (int j = i; j < Math.min(i + 2, subjects.size()); j++) {
                final String subjectName = subjects.get(j)[1];
                dashboardTile(line, subjects.get(j)[0], subjectName, "View submissions", () -> {
                    selectedReviewSubject = "SST".equalsIgnoreCase(subjectName) ? "Social Studies" : subjectName;
                    showShell("homeworkResults");
                    fetchHomeworkForSelection();
                });
            }
            body.addView(line);
        }
    }

    private String selectedReviewSubject = "";

    private void homeworkResultsLoadingPage() {
        sectionTitle("Homework Review", selectedReviewClass + " • " + selectedReviewSubject);
        TextView loading = text("Loading submissions...", 14, MUTED, false);
        loading.setPadding(0, dp(14), 0, dp(14));
        body.addView(loading);
    }

    private void fetchHomeworkForSelection() {
        if (!isAssignedSubject(selectedReviewSubject)) {
            toast("You are not assigned to review this subject.");
            showShell("homeworkSubject");
            return;
        }
        new Thread(() -> {
            try {
                JSONObject result = new JSONObject(httpRequest(staffAuthQuery("listHomework"), null));
                if (!"success".equals(result.optString("status"))) throw new Exception(result.optString("message"));
                JSONArray source = result.optJSONArray("submissions");
                JSONArray filtered = new JSONArray();
                if (source != null) {
                    for (int i = 0; i < source.length(); i++) {
                        JSONObject item = source.optJSONObject(i);
                        if (item == null) continue;
                        if (selectedReviewClass.equalsIgnoreCase(item.optString("className", "").trim())
                            && selectedReviewSubject.equalsIgnoreCase(item.optString("subject", "").trim())) {
                            filtered.put(item);
                        }
                    }
                }
                final JSONArray finalRows = filtered;
                runOnUiThread(() -> displayHomeworkSubmissions(finalRows));
            } catch (Exception e) {
                runOnUiThread(() -> toast("Homework error: " + e.getMessage()));
            }
        }).start();
    }

    private void displayHomeworkSubmissions(JSONArray rows) {
        body.removeAllViews();
        sectionTitle(selectedReviewClass + " • " + selectedReviewSubject, rows.length() + " submissions");
        Button changeSelection = button("Change Class / Subject");
        LinearLayout.LayoutParams changeLp = lp(-1, 42); changeLp.bottomMargin = dp(10);
        body.addView(changeSelection, changeLp);
        changeSelection.setOnClickListener(v -> showShell("homeworkClass"));
        if (rows.length() == 0) {
            TextView empty = text("No homework submissions found for this class and subject.", 13, MUTED, false);
            empty.setPadding(dp(4), dp(18), dp(4), dp(18));
            body.addView(empty);
            return;
        }
        for (int i = 0; i < rows.length(); i++) {
            JSONObject item = rows.optJSONObject(i); if (item == null) continue;
            LinearLayout card = column(); card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackground(outline(Color.WHITE, 20, LINE));
            LinearLayout.LayoutParams cp = lp(-1, -2); cp.bottomMargin = dp(9); body.addView(card, cp);
            card.addView(text("Roll No. " + item.optString("rollNumber", "—") + " • " + item.optString("student") + " • " + item.optString("className"), 15, DARK, true));
            card.addView(text(item.optString("subject") + " • " + item.optString("homeworkDate"), 12, MUTED, false));
            JSONArray ids = new JSONArray();
            Object rawFileIds = item.opt("fileIds");
            if (rawFileIds instanceof JSONArray) {
                JSONArray returnedIds = (JSONArray) rawFileIds;
                for (int k = 0; k < returnedIds.length(); k++) {
                    String id = returnedIds.optString(k, "").trim();
                    if (!id.isEmpty()) ids.put(id);
                }
            } else if (rawFileIds != null) {
                String[] returnedIds = String.valueOf(rawFileIds).split(",");
                for (String id : returnedIds) {
                    id = id.trim();
                    if (!id.isEmpty()) ids.put(id);
                }
            }
            card.addView(text(ids.length() + " photo(s)", 11, MUTED, false));
            for (int j = 0; j < ids.length(); j++) {
                final String fileId = ids.optString(j);
                Button view = button("View Photo " + (j + 1));
                LinearLayout.LayoutParams vp = lp(-1, 40); vp.topMargin = dp(5); card.addView(view, vp);
                view.setOnClickListener(v -> viewPrivateHomeworkPhoto(fileId));
            }

            boolean alreadyChecked = "REVIEWED".equalsIgnoreCase(item.optString("reviewStatus", ""));
            CheckBox checked = new CheckBox(this);
            checked.setText(alreadyChecked ? "Homework Checked" : "Mark Homework as Checked");
            checked.setTextColor(Color.WHITE);
            checked.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));
            checked.setTextSize(14);
            checked.setChecked(alreadyChecked);
            checked.setEnabled(!alreadyChecked);
            LinearLayout.LayoutParams checkLp = lp(-1, 48);
            checkLp.topMargin = dp(7);
            card.addView(checked, checkLp);
            checked.setOnClickListener(v -> {
                if (checked.isChecked()) markHomeworkChecked(item, checked);
            });
        }
    }

    private void markHomeworkChecked(JSONObject item, CheckBox checkBox) {
        checkBox.setEnabled(false);
        checkBox.setText("Saving checked status...");
        new Thread(() -> {
            try {
                JSONObject request = new JSONObject();
                request.put("action", "reviewHomework");
                request.put("key", SHEETS_API_KEY);
                request.put("sessionToken", getSharedPreferences(PREF, 0).getString("staff_session_token", staffSessionToken));
                request.put("submissionId", item.optString("submissionId", ""));
                JSONObject result = new JSONObject(httpRequest(SHEETS_API_URL, request.toString()));
                if (!"success".equals(result.optString("status"))) throw new Exception(result.optString("message", "Could not save checked status"));
                item.put("reviewStatus", "REVIEWED");
                item.put("reviewedBy", staffDisplayName);
                runOnUiThread(() -> {
                    checkBox.setChecked(true);
                    checkBox.setText("Homework Checked • Saved");
                    checkBox.setEnabled(false);
                    toast("Homework checked and saved to database");
                });
            } catch (Exception ex) {
                runOnUiThread(() -> {
                    checkBox.setChecked(false);
                    checkBox.setText("Mark Homework as Checked");
                    checkBox.setEnabled(true);
                    toast("Could not update homework: " + ex.getMessage());
                });
            }
        }).start();
    }

    private void viewPrivateHomeworkPhoto(String fileId) {
        new Thread(() -> {
            try {
                String url = staffAuthQuery("getHomeworkFile") + "&fileId=" + URLEncoder.encode(fileId, "UTF-8");
                JSONObject result = new JSONObject(httpRequest(url, null));
                if (!"success".equals(result.optString("status"))) throw new Exception(result.optString("message"));
                byte[] bytes = android.util.Base64.decode(result.getString("base64"), android.util.Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                runOnUiThread(() -> {
                    if (bitmap == null) { toast("Could not display photo"); return; }
                    ImageView image = new ImageView(this); image.setImageBitmap(bitmap);
                    image.setAdjustViewBounds(true); image.setMaxHeight(dp(560));
                    new AlertDialog.Builder(this).setTitle(result.optString("fileName", "Homework Photo"))
                        .setView(image).setPositiveButton("Close", null).show();
                });
            } catch (Exception e) { runOnUiThread(() -> toast("Photo error: " + e.getMessage())); }
        }).start();
    }

    private void showRecords() {
        toast("Loading registered students...");
        new Thread(() -> {
            try {
                String url = SHEETS_API_URL + "?action=list&key=" + URLEncoder.encode(SHEETS_API_KEY, "UTF-8")
                    + "&sessionToken=" + URLEncoder.encode(getSharedPreferences(PREF, 0).getString("staff_session_token", staffSessionToken), "UTF-8");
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
        for (int i = 0; i < records.length(); i++) {
            JSONObject o = records.optJSONObject(i);
            if (o == null) continue;
            LinearLayout card = column();
            card.setPadding(dp(15), dp(14), dp(15), dp(14));
            card.setBackground(outline(Color.WHITE, 17, LINE));
            LinearLayout.LayoutParams cardLp = lp(-1, -2); cardLp.bottomMargin = dp(10);
            body.addView(card, cardLp);
            card.addView(text(o.optString("student", "Student"), 16, DARK, true));
            card.addView(text(o.optString("class") + " • DOB: " + o.optString("dob"), 12, MUTED, false));
            card.addView(text("Father: " + o.optString("father") + "\nMother: " + o.optString("mother"), 12, DARK, false));
            card.addView(text("Mobile: " + o.optString("mobile") + "\nAddress: " + o.optString("address"), 12, MUTED, false));
            card.addView(text("Registration ID: " + o.optString("registrationId"), 10, MUTED, false));
        }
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
        b.setBackground(shape(GREEN, 16));
        b.setElevation(dp(3));
        b.setPadding(dp(12), 0, dp(12), 0);
        return b;
    }

    private void toast(String s) {
    Toast.makeText(this, s, Toast.LENGTH_LONG).show();
}

@Override
public void onBackPressed() {
    if ("studentHomework".equals(currentPage)) {
        showPublicHome();
    } else if (!pageHistory.isEmpty()) {
        String previousPage = pageHistory.pop();
        navigatingBack = true;
        if ("public".equals(previousPage)) showPublicHome();
        else if ("online".equals(previousPage)) showOnlineClasses();
        else if ("studentHomework".equals(previousPage)) studentHomeworkPage();
        else if ("registrationPayment".equals(previousPage)) showRegistrationPayment(pendingPaymentStudent, pendingPaymentMobile);
        else showShell(previousPage);
        navigatingBack = false;
    } else if ("registrationPayment".equals(currentPage) || "paymentMethods".equals(currentPage)) {
        showPublicHome();
    } else if (!"home".equals(currentPage) && !"public".equals(currentPage)) {
        navigatingBack = true;
        if (staffSession) showShell("home"); else showPublicHome();
        navigatingBack = false;
    } else if ("home".equals(currentPage) && staffSession) {
        staffSession = false;
        staffPassword = "";
        showPublicHome();
    } else if ("public".equals(currentPage)) {
        new AlertDialog.Builder(this).setTitle("Exit JDPS?")
            .setMessage("Do you want to close the app?")
            .setNegativeButton("Stay", null)
            .setPositiveButton("Exit", (dialog, which) -> finish()).show();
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


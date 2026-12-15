package com.pascalfitness.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root, content, tabs;
    private DB db;
    private String page = "Home";
    private final String[] days = {"Monday","Tuesday","Wednesday","Thursday","Friday"};
    private final String[][] plans = {
        {"Push-ups 3×8–15","Dumbbell bench press 3×8–12","Shoulder press 2×8–12","Lateral raises 2×10–15","Triceps extensions 2×10–12"},
        {"Squats 3×10–15","Romanian deadlifts 3×10–12","Reverse lunges 2×8 each leg","Glute bridges 3×12–15","Calf raises 3×15–20"},
        {"Pull-ups 3×5–10","One-arm dumbbell rows 3×10 each","Bent-over rows 2×8–12","Biceps curls 3×10–12","Hammer curls 2×10–12"},
        {"Plank 3×20–40 sec","Side plank 2×20 sec each","Leg raises 2×10–12","Bird dogs 2×10 each","Gentle stretching 5–10 min"},
        {"Incline push-ups 2×10–15","Dumbbell chest press 2×10–12","Dumbbell rows 2×10–12","Lateral raises 2×10–15","Biceps curls 2×10–12"}
    };

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DB(this);
        show("Home");
    }

    private int c(String h) { return Color.parseColor(h); }
    private TextView text(String s, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(c("#F2F7FC")); if (bold) t.setTypeface(null, 1);
        t.setPadding(8,8,8,8); return t;
    }
    private Button button(String s, Runnable r) {
        Button b = new Button(this); b.setText(s); b.setTextColor(c("#071321"));
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(c("#35D6E8")));
        b.setOnClickListener(v -> r.run()); return b;
    }
    private void card(String title, String body) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(1);
        box.setPadding(14,10,14,10); box.setBackgroundColor(c("#14283B"));
        TextView h = text(title,18,true); TextView d = text(body,14,false);
        box.addView(h); box.addView(d); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,8,0,8); content.addView(box,p);
    }
    private void show(String p) {
        page=p;
        root = new LinearLayout(this); root.setOrientation(1); root.setPadding(14,12,14,8); root.setBackgroundColor(c("#071321"));
        TextView header=text("PASCAL FITNESS",22,true); root.addView(header);
        ScrollView scroll=new ScrollView(this); content=new LinearLayout(this); content.setOrientation(1);
        scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        tabs=new LinearLayout(this); tabs.setGravity(Gravity.CENTER); tabs.setBackgroundColor(c("#102235"));
        for(String name:new String[]{"Home","Training","Nutrition","Progress","Tools"}) {
            TextView tab=text(name,12,true); tab.setGravity(Gravity.CENTER); tab.setOnClickListener(v->show(name));
            tabs.addView(tab,new LinearLayout.LayoutParams(0,-2,1));
        }
        root.addView(tabs); setContentView(root);
        if(p.equals("Home")) home(); else if(p.equals("Training")) training(); else if(p.equals("Nutrition")) nutrition();
        else if(p.equals("Progress")) progress(); else tools();
    }
    private void home() {
        card("Welcome","Build strength steadily. Track workouts, food, water and progress.");
        card("This week's plan","Monday to Friday training • Weekend recovery");
        card("Water tracker","Today's water: "+db.water()+" ml");
        content.addView(button("Add 250 ml water",()->{db.addWater(250);show("Home");}));
        content.addView(button("View training plan",()->show("Training")));
    }
    private void training() {
        card("Five-day training plan","Warm up 5–10 minutes. Rest 60–120 seconds between sets. Stop with 2–3 good reps left.");
        for(int i=0;i<days.length;i++){
            final String day=days[i];
            card(day,join(plans[i]));
            content.addView(button("Log an exercise",()->logExercise(day)));
            content.addView(button("Mark "+day+" complete",()->{db.addLog(day,"Workout completed",1,1,0);Toast.makeText(this,"Saved",0).show();}));
        }
    }
    private String join(String[] a){StringBuilder s=new StringBuilder();for(String x:a)s.append("• ").append(x).append("\n");return s.toString();}
    private void logExercise(String day) {
        EditText exercise=new EditText(this); exercise.setHint("Exercise name");
        EditText sets=new EditText(this); sets.setHint("Sets"); sets.setInputType(2);
        EditText reps=new EditText(this); reps.setHint("Reps"); reps.setInputType(2);
        EditText weight=new EditText(this); weight.setHint("Weight (kg, optional)"); weight.setInputType(8194);
        LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.addView(exercise);l.addView(sets);l.addView(reps);l.addView(weight);
        new android.app.AlertDialog.Builder(this).setTitle("Log "+day).setView(l).setPositiveButton("Save",(d,w)->{
            db.addLog(day,exercise.getText().toString(),num(sets),num(reps),decimal(weight));
            Toast.makeText(this,"Workout saved",0).show();
        }).setNegativeButton("Cancel",null).show();
    }
    private int num(EditText e){try{return Integer.parseInt(e.getText().toString());}catch(Exception x){return 0;}}
    private double decimal(EditText e){try{return Double.parseDouble(e.getText().toString());}catch(Exception x){return 0;}}
    private void nutrition() {
        card("Food diary","Search the starter food list and add portions. Values are approximate and vary by preparation.");
        EditText search=new EditText(this);search.setHint("Search foods");content.addView(search);
        TextView results=text("",14,false);content.addView(results);
        String[] foods={"Egg","Milk","Mala","Yoghurt","Beef","Chicken","Tilapia","Omena","Beans","Ndengu","Cowpeas","Peas","Soya","Lentils","Groundnuts","Sukuma wiki","Spinach","Avocado","Sweet potato","Potato","Maize","Ugali","Rice","Chapati","Wholemeal bread","Banana","Pumpkin seeds","Sesame seeds"};
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){} public void onTextChanged(CharSequence s,int st,int before,int count){StringBuilder b=new StringBuilder();for(String f:foods)if(f.toLowerCase().contains(s.toString().toLowerCase()))b.append("• ").append(f).append("\n");results.setText(b.toString());}public void afterTextChanged(android.text.Editable e){}});
        results.setText(join(foods));
        content.addView(button("Add food entry",()->{
            EditText food=new EditText(this);food.setHint("Food");EditText protein=new EditText(this);protein.setHint("Protein grams (estimate)");protein.setInputType(8194);
            LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.addView(food);l.addView(protein);
            new android.app.AlertDialog.Builder(this).setTitle("Food entry").setView(l).setPositiveButton("Save",(d,w)->db.addFood(food.getText().toString(),decimal(protein))).setNegativeButton("Cancel",null).show();
        }));
        card("Nutrition note","Use balanced meals and enough food to support growth and training. No need for aggressive dieting or supplements.");
    }
    private void progress() {
        card("Workout history",db.history());
        card("Body measurements","Record measurements over time. Track trends, not daily changes.");
        content.addView(button("Add body measurement",()->{
            EditText name=new EditText(this);name.setHint("Measurement (e.g. body weight kg)");
            EditText value=new EditText(this);value.setHint("Value");value.setInputType(8194);
            LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.addView(name);l.addView(value);
            new android.app.AlertDialog.Builder(this).setTitle("Measurement").setView(l).setPositiveButton("Save",(d,w)->db.addMeasure(name.getText().toString(),decimal(value))).setNegativeButton("Cancel",null).show();
        }));
        card("Saved food entries",db.foodHistory());
    }
    private void tools() {
        card("Rest timer","A simple 90-second rest countdown.");
        content.addView(button("Start 90-second rest",()->{
            final int[] n={90};TextView timer=text("90 seconds",24,true);content.addView(timer);
            new android.os.CountDownTimer(90000,1000){public void onTick(long ms){timer.setText((ms/1000)+" seconds");}public void onFinish(){timer.setText("Rest complete");}}.start();
        }));
        card("Backup","Your entries are stored locally on this device. This starter version does not yet include export/restore.");
        card("Safety","Use secure equipment, controlled technique and adult/coach supervision for heavy lifts.");
    }

    private static class DB extends SQLiteOpenHelper {
        DB(Context c){super(c,"pascal_fitness.db",null,1);}
        public void onCreate(SQLiteDatabase d){
            d.execSQL("CREATE TABLE logs(id INTEGER PRIMARY KEY, day TEXT, exercise TEXT, sets INTEGER, reps INTEGER, weight REAL, created TEXT)");
            d.execSQL("CREATE TABLE water(id INTEGER PRIMARY KEY, ml INTEGER, created TEXT)");
            d.execSQL("CREATE TABLE measures(id INTEGER PRIMARY KEY, name TEXT, value REAL, created TEXT)");
            d.execSQL("CREATE TABLE foods(id INTEGER PRIMARY KEY, name TEXT, protein REAL, created TEXT)");
        }
        public void onUpgrade(SQLiteDatabase d,int a,int b){}
        String now(){return new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.getDefault()).format(new Date());}
        void addLog(String day,String ex,int sets,int reps,double w){getWritableDatabase().execSQL("INSERT INTO logs(day,exercise,sets,reps,weight,created) VALUES(?,?,?,?,?,?)",new Object[]{day,ex,sets,reps,w,now()});}
        void addWater(int ml){getWritableDatabase().execSQL("INSERT INTO water(ml,created) VALUES(?,?)",new Object[]{ml,now()});}
        int water(){Cursor c=getReadableDatabase().rawQuery("SELECT IFNULL(SUM(ml),0) FROM water WHERE substr(created,1,10)=?",new String[]{new SimpleDateFormat("yyyy-MM-dd",Locale.getDefault()).format(new Date())});int n=0;if(c.moveToFirst())n=c.getInt(0);c.close();return n;}
        void addMeasure(String n,double v){getWritableDatabase().execSQL("INSERT INTO measures(name,value,created) VALUES(?,?,?)",new Object[]{n,v,now()});}
        void addFood(String n,double p){getWritableDatabase().execSQL("INSERT INTO foods(name,protein,created) VALUES(?,?,?)",new Object[]{n,p,now()});}
        String history(){Cursor c=getReadableDatabase().rawQuery("SELECT day,exercise,sets,reps,weight,created FROM logs ORDER BY id DESC LIMIT 30",null);StringBuilder s=new StringBuilder();while(c.moveToNext())s.append(c.getString(0)).append(" • ").append(c.getString(1)).append(" • ").append(c.getInt(2)).append(" sets × ").append(c.getInt(3)).append(" reps • ").append(c.getDouble(4)).append(" kg\n");c.close();return s.length()==0?"No workouts logged yet.":s.toString();}
        String foodHistory(){Cursor c=getReadableDatabase().rawQuery("SELECT name,protein,created FROM foods ORDER BY id DESC LIMIT 30",null);StringBuilder s=new StringBuilder();while(c.moveToNext())s.append(c.getString(0)).append(" • ").append(c.getDouble(1)).append(" g protein\n");c.close();return s.length()==0?"No food entries yet.":s.toString();}
    }
}

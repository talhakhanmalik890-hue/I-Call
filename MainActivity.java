package com.talha.icallmanagerpro;

import android.app.*;
import android.os.*;
import android.Manifest;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.*;
import android.telecom.TelecomManager;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import android.database.Cursor;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, body, nav; EditText number; String tab="Dialer";
    int blue=0xff4778b8, ink=0xff202c3c, muted=0xff8792a3;
    @Override public void onCreate(Bundle b){super.onCreate(b);
        getWindow().setStatusBarColor(0xfff3f5f9);getWindow().setNavigationBarColor(0xfff3f5f9);
        getWindow().getDecorView().setSystemUiVisibility( View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        shell(); askPermissions(); promptDefaultDialer();
    }
    int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,1);return t;}
    android.graphics.drawable.GradientDrawable bg(int color,int rad){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(rad));return d;}
    LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    void shell(){root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(20),dp(18),dp(8));root.setBackgroundColor(0xfff3f5f9);setContentView(root);
        TextView logo=txt("iCall",30,ink,true);root.addView(logo);TextView sub=txt("MANAGER PRO  •  ANDROID 11",10,muted,true);root.addView(sub);
        body=new LinearLayout(this);body.setOrientation(1);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,0,1);bp.topMargin=dp(16);root.addView(body,bp);
        nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);root.addView(nav);
        for(String s:new String[]{"Dialer","Contacts","History","Recordings"}){TextView b=txt(s,11,blue,true);b.setGravity(Gravity.CENTER);b.setPadding(dp(5),dp(13),dp(5),dp(13));nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->show(s));}
        show("Dialer");
    }
    void askPermissions(){String[] ps={Manifest.permission.READ_CONTACTS,Manifest.permission.READ_CALL_LOG,Manifest.permission.CALL_PHONE};ArrayList<String> req=new ArrayList<>();for(String p:ps)if(checkSelfPermission(p)!=PackageManager.PERMISSION_GRANTED)req.add(p);if(!req.isEmpty())requestPermissions(req.toArray(new String[0]),5);}
    void promptDefaultDialer(){if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){TelecomManager tm=(TelecomManager)getSystemService(TELECOM_SERVICE);if(!getPackageName().equals(tm.getDefaultDialerPackage())){RoleManager rm=(RoleManager)getSystemService(ROLE_SERVICE);if(rm!=null&&rm.isRoleAvailable(RoleManager.ROLE_DIALER)&&!rm.isRoleHeld(RoleManager.ROLE_DIALER))startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_DIALER),8);}}}
    void show(String t){tab=t;body.removeAllViews();if(t.equals("Dialer"))dialer();else if(t.equals("Contacts"))contacts();else if(t.equals("History"))history();else recordings();}
    void title(String a,String b){body.addView(txt(a,23,ink,true));TextView s=txt(b,12,muted,false);s.setPadding(0,dp(4),0,dp(14));body.addView(s);}
    void dialer(){title("Dialer","Enter a number to place a call");
        number=new EditText(this);number.setSingleLine(true);number.setTextSize(27);number.setGravity(Gravity.CENTER);number.setHint("Enter number");number.setInputType(3);number.setPadding(dp(8),dp(13),dp(8),dp(13));number.setBackground(bg(-1,18));body.addView(number,lp(-1,dp(62)));
        String[][] keys={{"1","2","3"},{"4","5","6"},{"7","8","9"},{"*","0","#"}};
        LinearLayout grid=new LinearLayout(this);grid.setOrientation(1);LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,0,1);gp.topMargin=dp(12);body.addView(grid,gp);
        for(String[] row:keys){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER);grid.addView(r,new LinearLayout.LayoutParams(-1,0,1));for(String k:row){TextView key=txt(k,25,ink,false);key.setGravity(Gravity.CENTER);key.setBackground(bg(-1,50));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(57),1);p.setMargins(dp(9),dp(4),dp(9),dp(4));r.addView(key,p);key.setOnClickListener(v->{number.append(k);key.animate().scaleX(.9f).scaleY(.9f).setDuration(80).withEndAction(()->key.animate().scaleX(1).scaleY(1).setDuration(100)).start();});}}
        LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER);body.addView(actions);TextView del=txt("⌫",23,muted,true);del.setGravity(Gravity.CENTER);actions.addView(del,lp(dp(65),dp(55)));del.setOnClickListener(v->{int n=number.length();if(n>0)number.getText().delete(n-1,n);});
        TextView call=txt("☎",24,-1,true);call.setGravity(Gravity.CENTER);call.setBackground(bg(0xff31b66a,40));LinearLayout.LayoutParams cp=lp(dp(72),dp(58));cp.setMargins(dp(25),dp(4),dp(25),dp(4));actions.addView(call,cp);call.setOnClickListener(v->placeCall());
        TextView clear=txt("Clear",12,muted,true);clear.setGravity(Gravity.CENTER);actions.addView(clear,lp(dp(55),dp(55)));clear.setOnClickListener(v->number.setText(""));
    }
    void placeCall(){String n=number.getText().toString().trim();if(n.isEmpty()){Toast.makeText(this,"Number enter karein",0).show();return;}if(checkSelfPermission(Manifest.permission.CALL_PHONE)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.CALL_PHONE},5);return;}try{startActivity(new Intent(Intent.ACTION_CALL,Uri.parse("tel:"+Uri.encode(n))));}catch(Exception e){startActivity(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+Uri.encode(n))));}}
    LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(13),dp(12),dp(13),dp(12));c.setBackground(bg(-1,17));LinearLayout.LayoutParams p=lp(-1,-2);p.setMargins(0,dp(5),0,dp(7));c.setLayoutParams(p);return c;}
    void contacts(){title("Contacts","Phone contacts — permission required");EditText search=new EditText(this);search.setSingleLine(true);search.setHint("Search name or number");search.setBackground(bg(-1,15));body.addView(search,lp(-1,dp(48)));ScrollView sc=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);sc.addView(list);body.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        Runnable load=()->{list.removeAllViews();if(checkSelfPermission(Manifest.permission.READ_CONTACTS)!=0){list.addView(txt("Contacts permission allow karein.",14,muted,false));return;}Cursor c=getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,ContactsContract.CommonDataKinds.Phone.NUMBER},ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME+" LIKE ? OR "+ContactsContract.CommonDataKinds.Phone.NUMBER+" LIKE ?",new String[]{"%"+search.getText()+"%","%"+search.getText()+"%"},ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME+" ASC");if(c!=null){while(c.moveToNext()){String name=c.getString(0),n=c.getString(1);LinearLayout row=card();row.addView(txt(name==null?n:name,15,ink,true));row.addView(txt(n,12,muted,false));row.setOnClickListener(v->{numberFrom(n);});list.addView(row);}c.close();}};search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int count){load.run();}public void afterTextChanged(android.text.Editable e){}});load.run();}
    void numberFrom(String n){show("Dialer");number.setText(n);number.setSelection(number.length());}
    void history(){title("Call History","Recent incoming, outgoing and missed calls");ScrollView sc=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);sc.addView(list);body.addView(sc,new LinearLayout.LayoutParams(-1,0,1));if(checkSelfPermission(Manifest.permission.READ_CALL_LOG)!=0){list.addView(txt("Call log permission allow karein.",14,muted,false));return;}Cursor c=getContentResolver().query(CallLog.Calls.CONTENT_URI,null,null,null,CallLog.Calls.DATE+" DESC");if(c!=null){int count=0;while(c.moveToNext()&&count++<200){String n=c.getString(c.getColumnIndexOrThrow(CallLog.Calls.NUMBER));String name=c.getString(c.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME));long date=c.getLong(c.getColumnIndexOrThrow(CallLog.Calls.DATE));long dur=c.getLong(c.getColumnIndexOrThrow(CallLog.Calls.DURATION));int type=c.getInt(c.getColumnIndexOrThrow(CallLog.Calls.TYPE));String kind=type==1?"Incoming":type==2?"Outgoing":type==3?"Missed":"Call";LinearLayout x=card();x.addView(txt(name==null?n:name,15,ink,true));x.addView(txt(n+"  •  "+kind+"  •  "+dur+" sec",12,muted,false));x.addView(txt(new Date(date).toString(),10,muted,false));x.setOnClickListener(v->numberFrom(n));list.addView(x);}c.close();}}
    void recordings(){title("Recordings","Audio files and recording privacy");LinearLayout c=card();c.addView(txt("Call recording availability",16,ink,true));TextView note=txt("Android 11 aur phone manufacturer ki restrictions ki wajah se third-party apps har call ka audio record nahi kar sakti. Yeh app hidden recording ya restrictions bypass nahi karti. Sirf clear consent aur phone-supported recording method use karein.",13,muted,false);note.setPadding(0,dp(8),0,dp(8));c.addView(note);body.addView(c);Button pick=new Button(this);pick.setText("Choose saved audio");body.addView(pick);pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("audio/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivity(i);});}
}
package ir.habib.piabank;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout list;
    TextView status;
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(18,18,18,18); root.setBackgroundColor(0xFFFFF7E9);
        TextView title=new TextView(this); title.setText("پیابانک حبیب"); title.setTextSize(25); title.setTextColor(0xFF07366F); title.setGravity(Gravity.CENTER); title.setPadding(4,12,4,12); root.addView(title);
        TextView explain=new TextView(this); explain.setText("پیامک‌های بانکی روی همین گوشی دریافت می‌شوند. اطلاعات قبل از ارسال به حسابداری فقط در گوشی می‌ماند."); explain.setTextSize(15); explain.setTextColor(0xFF23476B); explain.setPadding(4,8,4,14); root.addView(explain);
        Button permission=new Button(this); permission.setText("فعال‌سازی دریافت پیامک"); permission.setOnClickListener(v->requestSms()); root.addView(permission);
        status=new TextView(this); status.setTextSize(14); status.setTextColor(0xFF087A45); status.setPadding(4,8,4,8); root.addView(status);
        Button refresh=new Button(this); refresh.setText("به‌روزرسانی فهرست"); refresh.setOnClickListener(v->render()); root.addView(refresh);
        ScrollView scroll=new ScrollView(this); list=new LinearLayout(this); list.setOrientation(1); scroll.addView(list); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root); requestSms(); render();
    }
    void requestSms(){
        if(checkSelfPermission(Manifest.permission.RECEIVE_SMS)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.RECEIVE_SMS},10);
        else status.setText("دریافت پیامک فعال است.");
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g); if(r==10){boolean ok=true;for(int x:g)ok &= x==PackageManager.PERMISSION_GRANTED;status.setText(ok?"دریافت پیامک فعال شد.":"مجوز پیامک داده نشد؛ دریافت خودکار کار نمی‌کند.");}}
    void render(){
        list.removeAllViews();
        try{
            JSONArray a=getSharedPreferences(SmsReceiver.PREF,0).getString(SmsReceiver.KEY,"[]").equals("[]")?new JSONArray():new JSONArray(getSharedPreferences(SmsReceiver.PREF,0).getString(SmsReceiver.KEY,"[]"));
            if(a.length()==0){TextView empty=new TextView(this);empty.setText("هنوز پیامک بانکی دریافت نشده است.");empty.setTextSize(16);empty.setPadding(8,20,8,20);list.addView(empty);return;}
            for(int i=a.length()-1;i>=0;i--){
                JSONObject o=a.getJSONObject(i); final String raw=o.optString("text");
                LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(12,12,12,12);card.setBackgroundColor(0xFFFFFFFF);
                TextView body=new TextView(this);body.setText(o.optString("sender")+"\n"+raw+"\n"+new SimpleDateFormat("yyyy/MM/dd HH:mm",Locale.US).format(new Date(o.optLong("receivedAt"))));body.setTextSize(14);body.setTextColor(0xFF173B61);card.addView(body);
                Button send=new Button(this);send.setText("ارسال مستقیم به حسابداری حبیب");send.setOnClickListener(v->{try{String url="https://drhabib400-a11y.github.io/hesab-hara/?text="+android.net.Uri.encode(raw);Intent open=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url));startActivity(open);}catch(Exception e){Toast.makeText(this,"باز کردن حسابداری ممکن نشد؛ اتصال اینترنت را بررسی کنید.",Toast.LENGTH_LONG).show();}});card.addView(send);
                Button copy=new Button(this);copy.setText("کپی متن پیامک");copy.setOnClickListener(v->{((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(android.content.ClipData.newPlainText("bank sms",raw));Toast.makeText(this,"متن کپی شد",Toast.LENGTH_SHORT).show();});card.addView(copy);
                list.addView(card); ViewSpace(card);
            }
        }catch(Exception e){status.setText("خطا در خواندن فهرست پیامک‌ها.");}
    }
    void ViewSpace(LinearLayout parent){TextView gap=new TextView(this);gap.setText(" ");parent.addView(gap);}
}

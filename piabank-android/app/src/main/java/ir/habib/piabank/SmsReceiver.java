package ir.habib.piabank;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.regex.Pattern;

public class SmsReceiver extends BroadcastReceiver {
    static final String PREF="piabank_local", KEY="inbox";
    @Override public void onReceive(Context context, Intent intent) {
        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) return;
        SmsMessage[] parts=Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if(parts==null || parts.length==0) return;
        StringBuilder body=new StringBuilder(); String sender="";
        for(SmsMessage p:parts){ if(sender.isEmpty()) sender=p.getOriginatingAddress(); body.append(p.getMessageBody()); }
        String text=body.toString();
        String normalized=normalize(text);
        boolean bankWord=Pattern.compile("واریز|برداشت|خرید|پرداخت|انتقال|مانده|موجودی|تراکنش|کسر|نشست|دریافت").matcher(normalized).find();
        boolean otp=Pattern.compile("رمز\u200c?پویا|رمز یکبار|کد تایید|کد تأیید|رمز ورود|verification|otp",Pattern.CASE_INSENSITIVE).matcher(normalized).find();
        boolean money=Pattern.compile("[0-9۰-۹٠-٩][0-9۰-۹٠-٩,٬.]{3,}").matcher(normalized).find();
        if(!bankWord || !money || otp) return;
        try {
            android.content.SharedPreferences pref=context.getSharedPreferences(PREF,Context.MODE_PRIVATE);
            JSONArray old=new JSONArray(pref.getString(KEY,"[]"));
            String hash=String.valueOf((sender+"|"+text).hashCode());
            for(int i=0;i<old.length();i++) if(hash.equals(old.getJSONObject(i).optString("hash"))) return;
            JSONObject item=new JSONObject();
            item.put("hash",hash); item.put("sender",sender); item.put("text",text);
            item.put("receivedAt",System.currentTimeMillis()); item.put("status","در انتظار بررسی");
            old.put(item);
            pref.edit().putString(KEY,old.toString()).apply();
        } catch(Exception ignored) {}
    }
    static String normalize(String s){
        return s.replace('ي','ی').replace('ك','ک').replace('۰','0').replace('۱','1').replace('۲','2').replace('۳','3').replace('۴','4').replace('۵','5').replace('۶','6').replace('۷','7').replace('۸','8').replace('۹','9').replace('٠','0').replace('١','1').replace('٢','2').replace('٣','3').replace('٤','4').replace('٥','5').replace('٦','6').replace('٧','7').replace('٨','8').replace('٩','9');
    }
}

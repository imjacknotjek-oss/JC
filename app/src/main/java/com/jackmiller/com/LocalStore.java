package com.jackmiller.com;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public final class LocalStore {
    private final SharedPreferences p;
    public LocalStore(Context c){p=c.getSharedPreferences("jc_wallet_demo",Context.MODE_PRIVATE);}
    public synchronized long getBalance(){return p.getLong("balance",125000);}
    public synchronized String getWalletId(){String id=p.getString("wallet_id",null);if(id==null){id="JC"+String.valueOf(100000+(Math.abs("jc-wallet-demo".hashCode())%899999));p.edit().putString("wallet_id",id).apply();}return id;}
    public synchronized String getTheme(){return p.getString("theme","orange");}
    public synchronized void setTheme(String theme){if("orange".equals(theme)||"blue".equals(theme)||"green".equals(theme)||"purple".equals(theme))p.edit().putString("theme",theme).apply();}
    public synchronized void topup(long amount){p.edit().putLong("balance",getBalance()+amount).apply();add("SALDO DEMO MASUK",amount);}
    public synchronized void transfer(String target,long amount){p.edit().putLong("balance",getBalance()-amount).apply();add("TRANSFER DEMO ke "+target,-amount);}
    private void add(String title,long amount){JSONArray a=transactions();JSONObject o=new JSONObject();try{o.put("title",title);o.put("amount",amount);o.put("time",System.currentTimeMillis());a.put(0,o);while(a.length()>200)a.remove(a.length()-1);p.edit().putString("transactions",a.toString()).apply();}catch(Exception ignored){}}
    public synchronized int getTransactionCount(){return transactions().length();}
    public synchronized List<String> getRecentTransactions(int max){JSONArray a=transactions();List<String> out=new ArrayList<>();for(int i=0;i<a.length()&&i<max;i++){JSONObject o=a.optJSONObject(i);if(o!=null){long n=o.optLong("amount");String sign=n>=0?"+":"−";out.add(o.optString("title")+"\n"+sign+java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("id","ID")).format(Math.abs(n)).replace(",00",""));}}return out;}
    public synchronized void clearTransactions(){p.edit().remove("transactions").apply();}
    private JSONArray transactions(){try{return new JSONArray(p.getString("transactions","[]"));}catch(Exception e){return new JSONArray();}}
}

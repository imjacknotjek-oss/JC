package com.jackmiller.com;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int INK=Color.rgb(35,25,20), MUTED=Color.rgb(130,111,98);
    private static final int ORANGE=Color.rgb(194,65,12), BG=Color.rgb(250,247,243);
    private LocalStore store;
    private LinearLayout body, nav;
    private String page="Beranda";

    @Override public void onCreate(Bundle b){super.onCreate(b);store=new LocalStore(this);getWindow().setStatusBarColor(INK);getWindow().setNavigationBarColor(INK);render();}
    private void render(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(BG);
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(20,16,20,16);header.setBackgroundColor(INK);
        TextView logo=label("JC",18,Color.WHITE,true);logo.setGravity(Gravity.CENTER);logo.setBackground(round(ORANGE,16));header.addView(logo,new LinearLayout.LayoutParams(44,44));
        LinearLayout names=new LinearLayout(this);names.setOrientation(1);names.setPadding(12,0,0,0);names.addView(label("JC Wallet",19,Color.WHITE,true));names.addView(label("DOMPET DIGITAL • PROTOTIPE",9,0xFFE6B99C,true));header.addView(names,new LinearLayout.LayoutParams(0,-2,1));
        header.addView(label("● DEMO",10,0xFFFFB37D,true));root.addView(header);
        body=new LinearLayout(this);body.setOrientation(1);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this);nav.setPadding(5,7,5,7);nav.setBackgroundColor(Color.WHITE);
        String[] tabs={"Beranda","QR Saya","Transfer","Aktivitas"};
        for(String t:tabs){TextView v=label((page.equals(t)?"● ":"")+t,11,page.equals(t)?ORANGE:MUTED,true);v.setGravity(Gravity.CENTER);v.setPadding(2,14,2,12);nav.addView(v,new LinearLayout.LayoutParams(0,-2,1));v.setOnClickListener(x->{page=t;render();});}
        root.addView(nav);setContentView(root);showPage();
    }
    private void showPage(){body.removeAllViews();body.setPadding(18,18,18,24);
        if(page.equals("Beranda"))home();else if(page.equals("QR Saya"))qr();else if(page.equals("Transfer"))transferPage();else activityPage();
    }
    private void home(){
        body.addView(label("Selamat datang 👋",22,INK,true));body.addView(label("Dompet digitalmu dalam satu tempat.",13,MUTED,false));
        LinearLayout wallet=card(ORANGE);wallet.setPadding(20,20,20,20);wallet.addView(label("TOTAL SALDO SIMULASI",11,0xFFFFE0CF,true));
        wallet.addView(label(rupiah(store.getBalance()),29,Color.WHITE,true));wallet.addView(label("Saldo demo — bukan uang sungguhan",11,0xFFFFD7BE,false));
        LinearLayout actions=new LinearLayout(this);actions.setPadding(0,16,0,0);
        TextView a=button("＋  Isi saldo demo");TextView b=button("↗  Transfer");actions.addView(a,new LinearLayout.LayoutParams(0,48,1));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,48,1);bp.leftMargin=9;actions.addView(b,bp);
        a.setOnClickListener(v->simulateTopup());b.setOnClickListener(v->{page="Transfer";render();});wallet.addView(actions);body.addView(wallet);
        body.addView(section("Akses cepat"));LinearLayout row=new LinearLayout(this);row.addView(tile("▦","QR Saya",()->{page="QR Saya";render();}),new LinearLayout.LayoutParams(0,94,1));row.addView(tile("↗","Transfer",()->{page="Transfer";render();}),new LinearLayout.LayoutParams(0,94,1));row.addView(tile("◷","Aktivitas",()->{page="Aktivitas";render();}),new LinearLayout.LayoutParams(0,94,1));body.addView(row);
        body.addView(section("Transaksi terbaru"));if(store.getTransactionCount()==0)body.addView(empty("Belum ada transaksi","Coba isi saldo demo untuk melihat riwayat."));
        else for(String s:store.getRecentTransactions(3))body.addView(listItem(s));
        body.addView(note());
    }
    private void qr(){
        body.addView(label("QR Saya",23,INK,true));body.addView(label("Kode identitas dompet untuk simulasi transfer internal.",13,MUTED,false));
        LinearLayout c=card(Color.WHITE);c.setGravity(Gravity.CENTER);c.setPadding(20,24,20,24);
        TextView qr=label("JC\nWALLET",28,ORANGE,true);qr.setGravity(Gravity.CENTER);qr.setBackground(round(0xFFFFF0E6,22));c.addView(qr,new LinearLayout.LayoutParams(190,150));
        c.addView(label("ID DOMPET",10,MUTED,true));c.addView(label(store.getWalletId(),20,INK,true));c.addView(label("Bagikan ID ini untuk demo transfer.",12,MUTED,false));
        body.addView(c);body.addView(note());
        TextView share=button("Salin ID dompet");share.setOnClickListener(v->{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(android.content.ClipData.newPlainText("Wallet ID",store.getWalletId()));Toast.makeText(this,"ID disalin",0).show();});body.addView(share);
    }
    private void transferPage(){
        body.addView(label("Transfer saldo",23,INK,true));body.addView(label("Kirim saldo simulasi ke ID dompet lain.",13,MUTED,false));
        EditText to=field("ID tujuan (contoh: JC123456)");EditText amount=field("Nominal (Rp)");amount.setInputType(InputType.TYPE_CLASS_NUMBER);
        body.addView(to);body.addView(amount);TextView send=button("Lanjutkan transfer demo");body.addView(send);
        send.setOnClickListener(v->{String dest=to.getText().toString().trim();long value;try{value=Long.parseLong(amount.getText().toString());}catch(Exception e){value=0;}
            if(dest.length()<4||dest.equalsIgnoreCase(store.getWalletId())){toast("Masukkan ID tujuan yang valid.");return;}
            if(value<1000){toast("Minimal transfer demo Rp1.000.");return;}
            if(value>store.getBalance()){toast("Saldo simulasi tidak cukup.");return;}
            final long n=value;new AlertDialog.Builder(this).setTitle("Konfirmasi transfer demo").setMessage("Kirim "+rupiah(n)+" ke "+dest+"?\nIni hanya simulasi, tidak ada uang yang berpindah.").setNegativeButton("Batal",null).setPositiveButton("Konfirmasi",(d,w)->{store.transfer(dest,n);toast("Transfer demo berhasil dicatat.");page="Aktivitas";render();}).show();
        });body.addView(note());
    }
    private void activityPage(){
        body.addView(label("Aktivitas",23,INK,true));body.addView(label("Riwayat transaksi simulasi pada perangkat ini.",13,MUTED,false));
        if(store.getTransactionCount()==0)body.addView(empty("Belum ada aktivitas","Transaksi demo akan tampil di sini."));
        else for(String s:store.getRecentTransactions(100))body.addView(listItem(s));
        TextView clear=button("Hapus riwayat demo");clear.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Hapus seluruh riwayat simulasi?").setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{store.clearTransactions();render();}).show());body.addView(clear);
        body.addView(note());
    }
    private void simulateTopup(){EditText input=field("Nominal (Rp)");input.setInputType(InputType.TYPE_CLASS_NUMBER);new AlertDialog.Builder(this).setTitle("Isi saldo demo").setMessage("Saldo ini hanya untuk menguji tampilan dan alur.").setView(input).setNegativeButton("Batal",null).setPositiveButton("Tambah",(d,w)->{try{long n=Long.parseLong(input.getText().toString());if(n<1000||n>10000000){toast("Masukkan Rp1.000 sampai Rp10.000.000.");return;}store.topup(n);render();}catch(Exception e){toast("Nominal tidak valid.");}}).show();}
    private LinearLayout card(int color){LinearLayout x=new LinearLayout(this);x.setOrientation(1);x.setPadding(16,16,16,16);x.setBackground(round(color,22));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=17;body.addView(x,p);return x;}
    private TextView tile(String icon,String title,Runnable run){TextView t=label(icon+"\n"+title,13,INK,true);t.setGravity(Gravity.CENTER);t.setBackground(round(Color.WHITE,18));t.setOnClickListener(v->run.run());return t;}
    private void simulateTopup(){EditText e=field("Nominal (Rp)");e.setInputType(InputType.TYPE_CLASS_NUMBER);new AlertDialog.Builder(this).setTitle("Isi saldo demo").setView(e).setNegativeButton("Batal",null).setPositiveButton("Tambah",(d,w)->{try{long n=Long.parseLong(e.getText().toString());if(n<1000||n>10000000)throw new Exception();store.topup(n);render();}catch(Exception ex){toast("Nominal Rp1.000–Rp10.000.000.");}}).show();}
    private TextView section(String s){TextView t=label(s,16,INK,true);t.setPadding(0,20,0,9);return t;}
    private TextView listItem(String s){TextView t=label(s,13,INK,false);t.setPadding(14,14,14,14);t.setBackground(round(Color.WHITE,15));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=7;body.addView(t,p);return t;}
    private TextView empty(String a,String b){TextView t=label(a+"\n"+b,14,MUTED,false);t.setGravity(Gravity.CENTER);t.setPadding(20,28,20,28);body.addView(t);return t;}
    private TextView note(){TextView t=label("MODE PROTOTIPE\nSaldo, QR, dan transfer pada versi ini hanya simulasi lokal. Belum terhubung ke bank, QRIS, atau uang sungguhan. Jangan gunakan untuk transaksi nyata.",11,0xFF76513C,false);t.setPadding(14,14,14,14);t.setBackground(round(0xFFFFEBDD,14));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=18;body.addView(t,p);return t;}
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(14);e.setHint(hint);e.setPadding(14,10,14,10);e.setBackground(round(Color.WHITE,14));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,54);p.topMargin=13;e.setLayoutParams(p);return e;}
    private TextView button(String s){TextView t=label(s,14,Color.WHITE,true);t.setGravity(Gravity.CENTER);t.setBackground(round(ORANGE,15));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,50);p.topMargin=13;t.setLayoutParams(p);return t;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private GradientDrawable round(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
    private String rupiah(long n){return NumberFormat.getCurrencyInstance(new Locale("id","ID")).format(n).replace(",00","");}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}

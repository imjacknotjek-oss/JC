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
    private static final int INK=Color.rgb(28,35,48), MUTED=Color.rgb(119,130,145), WHITE=Color.WHITE;
    private static final int BG=Color.rgb(246,248,251);
    private LocalStore store;
    private LinearLayout body, nav;
    private String page="Beranda";
    private int accent;

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        store=new LocalStore(this);
        accent=themeColor(store.getTheme());
        render();
    }

    private int themeColor(String name){
        if("blue".equals(name)) return Color.rgb(37,99,235);
        if("green".equals(name)) return Color.rgb(5,150,105);
        if("purple".equals(name)) return Color.rgb(124,58,237);
        return Color.rgb(234,88,12);
    }

    private void render(){
        getWindow().setStatusBarColor(INK);
        getWindow().setNavigationBarColor(WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1);
        root.setBackgroundColor(BG);

        LinearLayout header=new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(20,15,20,15);
        header.setBackgroundColor(INK);
        TextView mark=label("JC",17,WHITE,true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(accent,15));
        header.addView(mark,new LinearLayout.LayoutParams(42,42));
        LinearLayout names=new LinearLayout(this);
        names.setOrientation(1);
        names.setPadding(11,0,0,0);
        names.addView(label("JC Wallet",18,WHITE,true));
        names.addView(label("DOMPET DIGITAL",10,0xFFB9C3D0,true));
        header.addView(names,new LinearLayout.LayoutParams(0,-2,1));
        TextView profile=label("●",18,0xFFE6EDF5,true);
        profile.setGravity(Gravity.CENTER);
        profile.setBackground(round(0xFF39465A,30));
        header.addView(profile,new LinearLayout.LayoutParams(38,38));
        root.addView(header);

        body=new LinearLayout(this);
        body.setOrientation(1);
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        nav=new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(4,7,4,7);
        nav.setBackgroundColor(WHITE);
        nav.setElevation(12);
        String[][] tabs={{"Beranda","⌂"},{"QR Saya","▦"},{"Transfer","↗"},{"Aktivitas","◷"},{"Profil","●"}};
        for(String[] tab:tabs){
            boolean selected=page.equals(tab[0]);
            LinearLayout item=new LinearLayout(this);
            item.setOrientation(1);
            item.setGravity(Gravity.CENTER);
            TextView ico=label(tab[1],20,selected?accent:MUTED,true);
            ico.setGravity(Gravity.CENTER);
            TextView txt=label(tab[0],9,selected?accent:MUTED,selected);
            txt.setGravity(Gravity.CENTER);
            item.addView(ico);
            item.addView(txt);
            item.setPadding(2,3,2,3);
            nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));
            item.setOnClickListener(v->{page=tab[0];render();});
        }
        root.addView(nav);
        setContentView(root);
        showPage();
    }

    private void showPage(){
        body.removeAllViews();
        body.setPadding(18,18,18,25);
        if(page.equals("Beranda")) home();
        else if(page.equals("QR Saya")) qr();
        else if(page.equals("Transfer")) transferPage();
        else if(page.equals("Aktivitas")) activityPage();
        else profilePage();
    }

    private void home(){
        LinearLayout welcome=new LinearLayout(this);
        welcome.setGravity(Gravity.CENTER_VERTICAL);
        welcome.setOrientation(1);
        welcome.addView(label("Halo, selamat datang 👋",21,INK,true));
        welcome.addView(label("Kelola uangmu dengan lebih mudah.",12,MUTED,false));
        body.addView(welcome);
        LinearLayout wallet=card(accent);
        wallet.setPadding(20,19,20,20);
        LinearLayout top=new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(label("TOTAL SALDO",11,0xFFFFE8D9,true),new LinearLayout.LayoutParams(0,-2,1));
        top.addView(label("● DEMO",9,0xFFFFE8D9,true));
        wallet.addView(top);
        wallet.addView(label(rupiah(store.getBalance()),29,WHITE,true));
        wallet.addView(label("Saldo simulasi • bukan uang sungguhan",10,0xFFFFE8D9,false));
        LinearLayout actions=new LinearLayout(this);
        actions.setPadding(0,17,0,0);
        TextView add=lightButton("＋  Isi saldo");
        TextView send=lightButton("↗  Transfer");
        actions.addView(add,new LinearLayout.LayoutParams(0,45,1));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(0,45,1);sp.leftMargin=9;
        actions.addView(send,sp);
        add.setOnClickListener(v->simulateTopup());
        send.setOnClickListener(v->{page="Transfer";render();});
        wallet.addView(actions);
        LinearLayout.LayoutParams wp=new LinearLayout.LayoutParams(-1,-2);wp.topMargin=18;
        body.addView(wallet,wp);

        body.addView(section("Akses cepat"));
        LinearLayout quick=new LinearLayout(this);
        quick.addView(tile("▦","QR Saya",()->{page="QR Saya";render();}),new LinearLayout.LayoutParams(0,88,1));
        quick.addView(tile("↗","Transfer",()->{page="Transfer";render();}),new LinearLayout.LayoutParams(0,88,1));
        quick.addView(tile("◷","Aktivitas",()->{page="Aktivitas";render();}),new LinearLayout.LayoutParams(0,88,1));
        body.addView(quick);

        LinearLayout recentHeader=new LinearLayout(this);
        recentHeader.setGravity(Gravity.CENTER_VERTICAL);
        recentHeader.addView(label("Transaksi terbaru",16,INK,true),new LinearLayout.LayoutParams(0,-2,1));
        TextView all=label("Lihat semua",11,accent,true);
        recentHeader.addView(all);
        all.setOnClickListener(v->{page="Aktivitas";render();});
        body.addView(recentHeader,topMargin(20));
        if(store.getTransactionCount()==0) body.addView(empty("Belum ada transaksi","Transaksi demo akan muncul di sini."));
        else for(String s:store.getRecentTransactions(3)) body.addView(listItem(s));
        body.addView(note());
    }

    private void qr(){
        body.addView(label("QR Saya",23,INK,true));
        body.addView(label("Terima pembayaran atau bagikan identitas dompet.",12,MUTED,false));
        LinearLayout c=card(WHITE);
        c.setGravity(Gravity.CENTER);
        c.setPadding(20,23,20,23);
        TextView icon=label("▦",48,accent,true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(round(0xFFF1F4F8,24));
        c.addView(icon,new LinearLayout.LayoutParams(150,125));
        c.addView(label("QR PEMBAYARAN BELUM AKTIF",11,INK,true),topMargin(18));
        c.addView(label("ID DOMPET",10,MUTED,true),topMargin(13));
        c.addView(label(store.getWalletId(),20,INK,true),topMargin(4));
        c.addView(label("ID ini hanya untuk simulasi internal.",11,MUTED,false),topMargin(5));
        body.addView(c,topMargin(18));
        TextView copy=button("Salin ID dompet");
        body.addView(copy,topMargin(14));
        copy.setOnClickListener(v->{
            android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(android.content.ClipData.newPlainText("Wallet ID",store.getWalletId()));
            toast("ID dompet disalin.");
        });
        body.addView(note());
    }

    private void transferPage(){
        body.addView(label("Transfer",23,INK,true));
        body.addView(label("Kirim saldo demo ke pengguna JC Wallet lain.",12,MUTED,false));
        LinearLayout form=card(WHITE);
        EditText to=field("ID tujuan (contoh: JC123456)");
        EditText amount=field("Nominal transfer (Rp)");
        amount.setInputType(InputType.TYPE_CLASS_NUMBER);
        form.addView(label("PENERIMA",10,MUTED,true));
        form.addView(to);
        form.addView(label("NOMINAL",10,MUTED,true),topMargin(15));
        form.addView(amount);
        TextView send=button("Lanjutkan transfer demo");
        form.addView(send,topMargin(12));
        body.addView(form,topMargin(18));
        send.setOnClickListener(v->{
            String dest=to.getText().toString().trim();
            long value;
            try{value=Long.parseLong(amount.getText().toString());}catch(Exception e){value=0;}
            if(dest.length()<4||dest.equalsIgnoreCase(store.getWalletId())){toast("Masukkan ID tujuan yang valid.");return;}
            if(value<1000){toast("Minimal transfer demo Rp1.000.");return;}
            if(value>store.getBalance()){toast("Saldo simulasi tidak cukup.");return;}
            final long n=value;
            new AlertDialog.Builder(this).setTitle("Konfirmasi transfer demo")
                .setMessage("Kirim "+rupiah(n)+" ke "+dest+"?\nTidak ada uang sungguhan yang berpindah.")
                .setNegativeButton("Batal",null)
                .setPositiveButton("Konfirmasi",(d,w)->{store.transfer(dest,n);toast("Transfer demo dicatat.");page="Aktivitas";render();}).show();
        });
        body.addView(note());
    }

    private void activityPage(){
        body.addView(label("Aktivitas",23,INK,true));
        body.addView(label("Catatan transaksi pada perangkat ini.",12,MUTED,false));
        if(store.getTransactionCount()==0) body.addView(empty("Belum ada aktivitas","Transaksi demo akan tampil di sini."));
        else for(String s:store.getRecentTransactions(100)) body.addView(listItem(s));
        TextView clear=button("Hapus riwayat demo");
        body.addView(clear,topMargin(14));
        clear.setOnClickListener(v->new AlertDialog.Builder(this)
            .setMessage("Hapus seluruh riwayat simulasi?")
            .setNegativeButton("Batal",null)
            .setPositiveButton("Hapus",(d,w)->{store.clearTransactions();render();}).show());
        body.addView(note());
    }

    private void profilePage(){
        body.addView(label("Profil & pengaturan",23,INK,true));
        body.addView(label("Atur tampilan JC Wallet sesuai seleramu.",12,MUTED,false));
        LinearLayout account=card(WHITE);
        account.addView(label("ID DOMPET",10,MUTED,true));
        account.addView(label(store.getWalletId(),18,INK,true),topMargin(5));
        body.addView(account,topMargin(18));
        body.addView(section("Warna aplikasi"));
        String[][] choices={{"orange","Oranye"},{"blue","Biru"},{"green","Hijau"},{"purple","Ungu"}};
        for(String[] choice:choices){
            LinearLayout option=new LinearLayout(this);
            option.setGravity(Gravity.CENTER_VERTICAL);
            option.setPadding(14,12,14,12);
            option.setBackground(round(WHITE,14));
            TextView dot=label("●",23,themeColor(choice[0]),true);
            option.addView(dot,new LinearLayout.LayoutParams(38,-2));
            option.addView(label(choice[1],14,INK,true),new LinearLayout.LayoutParams(0,-2,1));
            option.addView(label(store.getTheme().equals(choice[0])?"✓":"›",18,accent,true));
            LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(-1,-2);op.topMargin=7;
            body.addView(option,op);
            option.setOnClickListener(v->{store.setTheme(choice[0]);accent=themeColor(choice[0]);toast("Warna aplikasi diperbarui.");render();});
        }
        body.addView(note());
    }

    private LinearLayout card(int color){
        LinearLayout x=new LinearLayout(this);x.setOrientation(1);x.setPadding(16,16,16,16);x.setBackground(round(color,22));return x;
    }
    private TextView tile(String icon,String title,Runnable run){
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setGravity(Gravity.CENTER);
        box.setBackground(round(WHITE,17));
        TextView i=label(icon,23,accent,true);i.setGravity(Gravity.CENTER);
        TextView t=label(title,11,INK,true);t.setGravity(Gravity.CENTER);
        box.addView(i);box.addView(t);
        box.setOnClickListener(v->run.run());
        return wrapAsText(box);
    }
    private TextView wrapAsText(LinearLayout box){TextView proxy=label("",1,INK,false);proxy.setVisibility(View.GONE);box.setTag(proxy);return proxy;}
    private void simulateTopup(){
        EditText e=field("Nominal (Rp)");e.setInputType(InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this).setTitle("Isi saldo demo").setView(e).setNegativeButton("Batal",null)
            .setPositiveButton("Tambah",(d,w)->{try{long n=Long.parseLong(e.getText().toString());if(n<1000||n>10000000)throw new Exception();store.topup(n);render();}catch(Exception ex){toast("Nominal Rp1.000–Rp10.000.000.");}}).show();
    }
    private TextView section(String s){TextView t=label(s,16,INK,true);t.setPadding(0,20,0,9);return t;}
    private TextView listItem(String s){TextView t=label(s,13,INK,false);t.setPadding(14,14,14,14);t.setBackground(round(WHITE,15));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=7;t.setLayoutParams(p);return t;}
    private TextView empty(String a,String b){TextView t=label(a+"\n"+b,13,MUTED,false);t.setGravity(Gravity.CENTER);t.setPadding(20,28,20,28);return t;}
    private TextView note(){TextView t=label("MODE PROTOTIPE\nSaldo dan transfer masih simulasi lokal. QR pembayaran, QRIS, serta penerimaan uang sungguhan belum aktif.",10,0xFF805B42,false);t.setPadding(13,13,13,13);t.setBackground(round(0xFFFFF0E4,14));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=18;t.setLayoutParams(p);return t;}
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(14);e.setHint(hint);e.setPadding(13,9,13,9);e.setBackground(round(BG,13));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,52);p.topMargin=8;e.setLayoutParams(p);return e;}
    private TextView button(String s){TextView t=label(s,14,WHITE,true);t.setGravity(Gravity.CENTER);t.setBackground(round(accent,14));return t;}
    private TextView lightButton(String s){TextView t=label(s,13,accent,true);t.setGravity(Gravity.CENTER);t.setBackground(round(WHITE,13));return t;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private GradientDrawable round(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
    private LinearLayout.LayoutParams topMargin(int n){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=n;return p;}
    private String rupiah(long n){return NumberFormat.getCurrencyInstance(new Locale("id","ID")).format(n).replace(",00","");}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}

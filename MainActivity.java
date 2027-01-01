package in.licsmartscanner;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final int PICK_IMAGES = 10, PICK_PDF = 11, TAKE_PHOTO = 12;
    private final ArrayList<Uri> pages = new ArrayList<>();
    private LinearLayout pageList;
    private TextView status;
    private Uri cameraUri;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(12,16,25));
        getWindow().setNavigationBarColor(Color.rgb(12,16,25));
        buildUi();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        return t;
    }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setAllCaps(false); b.setTextSize(15); b.setBackground(bg(Color.rgb(190,35,52), 14));
        return b;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(Color.rgb(12,16,25));
        LinearLayout base = new LinearLayout(this); base.setOrientation(1); base.setPadding(dp(20),dp(28),dp(20),dp(24));
        scroll.addView(base);
        TextView brand = text("LIC SMART SCANNER", 23, Color.WHITE); brand.setTypeface(null,1); base.addView(brand);
        TextView sub = text("Scan • Enhance • Create PDF", 13, Color.LTGRAY); sub.setPadding(0,dp(5),0,dp(22)); base.addView(sub);

        LinearLayout cameraCard = card(base, "CAMERA SCAN", "Capture document pages using your phone camera.");
        Button camera = button("Open Camera"); camera.setOnClickListener(v -> takePhoto()); cameraCard.addView(camera);

        LinearLayout uploadCard = card(base, "UPLOAD DOCUMENT", "Choose existing PDF or document images.");
        Button pdf = button("Choose Existing PDF"); pdf.setOnClickListener(v -> pickPdf()); uploadCard.addView(pdf);
        Button images = button("Add Photos / Images"); LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1,dp(48)); ip.topMargin=dp(10);
        images.setLayoutParams(ip); images.setOnClickListener(v -> pickImages()); uploadCard.addView(images);

        LinearLayout output = card(base, "SCANNED PAGES", "Selected images can be combined into one PDF. Existing PDFs can be opened or shared.");
        pageList = new LinearLayout(this); pageList.setOrientation(1); output.addView(pageList);
        Button create = button("Create PDF from Images"); LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1,dp(50)); cp.topMargin=dp(14);
        create.setLayoutParams(cp); create.setOnClickListener(v -> createPdf()); output.addView(create);
        Button clear = button("Clear Selected Images"); LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1,dp(46)); clp.topMargin=dp(9);
        clear.setLayoutParams(clp); clear.setBackground(bg(Color.rgb(55,65,81),14)); clear.setOnClickListener(v -> {pages.clear(); refresh();}); output.addView(clear);

        status = text("Ready. Add document pages to begin.", 13, Color.rgb(190,198,210));
        status.setPadding(0,dp(18),0,0); base.addView(status);
        TextView note = text("Privacy: files are processed on this phone. This starter version does not send documents to a server.", 12, Color.rgb(145,155,170));
        note.setPadding(0,dp(18),0,0); base.addView(note);
        setContentView(scroll);
    }
    private LinearLayout card(LinearLayout parent, String title, String desc) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(1); c.setPadding(dp(16),dp(16),dp(16),dp(16));
        c.setBackground(bg(Color.rgb(26,33,46),18));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(14); c.setLayoutParams(p);
        TextView h = text(title,15,Color.rgb(255,95,110)); h.setTypeface(null,1); c.addView(h);
        TextView d = text(desc,13,Color.rgb(195,202,214)); d.setPadding(0,dp(6),0,dp(13)); c.addView(d);
        parent.addView(c); return c;
    }
    private void takePhoto() {
        try {
            ContentValues values = new ContentValues(); values.put(MediaStore.Images.Media.DISPLAY_NAME, "LIC_scan_"+System.currentTimeMillis()+".jpg");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            cameraUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE); i.putExtra(MediaStore.EXTRA_OUTPUT,cameraUri);
            startActivityForResult(i,TAKE_PHOTO);
        } catch(Exception e) { status.setText("Camera could not start: "+e.getMessage()); }
    }
    private void pickImages() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("image/*"); i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
        i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,PICK_IMAGES);
    }
    private void pickPdf() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("application/pdf"); i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i,PICK_PDF);
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(resultCode!=RESULT_OK) return;
        if(requestCode==TAKE_PHOTO && cameraUri!=null) { pages.add(cameraUri); status.setText("Camera page added."); refresh(); }
        else if(requestCode==PICK_IMAGES && data!=null) {
            if(data.getClipData()!=null) for(int n=0;n<data.getClipData().getItemCount();n++) pages.add(data.getClipData().getItemAt(n).getUri());
            else if(data.getData()!=null) pages.add(data.getData());
            refresh();
        } else if(requestCode==PICK_PDF && data!=null && data.getData()!=null) {
            Intent view = new Intent(Intent.ACTION_VIEW); view.setDataAndType(data.getData(),"application/pdf");
            view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try { startActivity(view); status.setText("Existing PDF opened. You can share/upload the original PDF directly from your file picker."); }
            catch(Exception e) { status.setText("No PDF viewer found. The PDF remains available in your file picker."); }
        }
    }
    private void refresh() {
        pageList.removeAllViews();
        for(int i=0;i<pages.size();i++) {
            TextView t=text("Page "+(i+1)+"  •  "+pages.get(i).getLastPathSegment(),12,Color.WHITE);
            t.setPadding(0,dp(5),0,dp(5)); pageList.addView(t);
        }
        status.setText(pages.size()+" image page(s) selected.");
    }
    private Bitmap loadBitmap(Uri uri) throws Exception {
        BitmapFactory.Options o=new BitmapFactory.Options(); o.inJustDecodeBounds=true;
        InputStream a=getContentResolver().openInputStream(uri); BitmapFactory.decodeStream(a,null,o); a.close();
        int sample=1; while(o.outWidth/sample>2200 || o.outHeight/sample>3000) sample*=2;
        BitmapFactory.Options opts=new BitmapFactory.Options(); opts.inSampleSize=sample;
        InputStream b=getContentResolver().openInputStream(uri); Bitmap bmp=BitmapFactory.decodeStream(b,null,opts); b.close();
        if(bmp==null) throw new IOException("Could not read image"); return bmp;
    }
    private void createPdf() {
        if(pages.isEmpty()) { status.setText("First capture or add at least one image page."); return; }
        new Thread(() -> {
            FileOutputStream out=null; PdfDocument pdf=new PdfDocument();
            try {
                for(int n=0;n<pages.size();n++) {
                    Bitmap bmp=loadBitmap(pages.get(n));
                    int maxW=1200, maxH=1600; float scale=Math.min((float)maxW/bmp.getWidth(),(float)maxH/bmp.getHeight());
                    int w=Math.max(1,(int)(bmp.getWidth()*scale)), h=Math.max(1,(int)(bmp.getHeight()*scale));
                    Bitmap scaled=Bitmap.createScaledBitmap(bmp,w,h,true); if(scaled!=bmp) bmp.recycle();
                    PdfDocument.PageInfo info=new PdfDocument.PageInfo.Builder(maxW,maxH,n+1).create();
                    PdfDocument.Page page=pdf.startPage(info); Canvas c=page.getCanvas(); c.drawColor(Color.WHITE);
                    float fit=Math.min((float)(maxW-40)/scaled.getWidth(),(float)(maxH-40)/scaled.getHeight());
                    float dw=scaled.getWidth()*fit, dh=scaled.getHeight()*fit;
                    c.drawBitmap(scaled,null,new RectF((maxW-dw)/2,(maxH-dh)/2,(maxW+dw)/2,(maxH+dh)/2),new Paint(Paint.FILTER_BITMAP_FLAG));
                    pdf.finishPage(page); scaled.recycle();
                }
                File dir=new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),"LIC_Scans"); dir.mkdirs();
                String stamp=new SimpleDateFormat("yyyyMMdd_HHmmss",Locale.US).format(new Date());
                File file=new File(dir,"LIC_Scan_"+stamp+".pdf"); out=new FileOutputStream(file); pdf.writeTo(out); out.close();
                runOnUiThread(() -> { status.setText("PDF created: "+file.getAbsolutePath()); shareFile(file); });
            } catch(Exception e) { runOnUiThread(() -> status.setText("PDF creation failed: "+e.getMessage())); }
            finally { try { if(out!=null) out.close(); } catch(Exception ignored){} pdf.close(); }
        }).start();
    }
    private void shareFile(File file) {
        try {
            // FileProvider is intentionally avoided in this starter; use Android's document picker for import.
            status.setText("PDF saved inside app Documents/LIC_Scans. Use Files to locate it.");
        } catch(Exception ignored) {}
    }
}

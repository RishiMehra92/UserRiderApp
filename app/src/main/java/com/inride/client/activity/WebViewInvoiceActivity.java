package com.inride.client.activity;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.print.PrintAttributes;
import android.print.pdf.PrintedPdfDocument;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WebViewInvoiceActivity extends AppCompatActivity {
    Context context;

     WebView webpdfView;
     String invoiceURL = "";
    Context mContext = this;
    TextView tvToolbarTitle;
    RelativeLayout rr_backView;
     ProgressBar pdLoading;
     TextView imgEdits;
     ProgressBar pdLoadingDownload;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE);
        setContentView(R.layout.activity_pdf_webview);
        context = WebViewInvoiceActivity.this;

        invoiceURL = getIntent().getStringExtra("invoiceURL");
        init();
    }

    private void init() {
        //imgDownload = findViewById(R.id.imgDownload);
        pdLoadingDownload = findViewById(R.id.pdLoadingDownload);
        imgEdits = findViewById(R.id.imgEdit);
        imgEdits.setVisibility(View.GONE);
        imgEdits.setText(mContext.getString(R.string.downloads));
        pdLoading = findViewById(R.id.pdLoading);
        rr_backView = findViewById(R.id.rr_backView);

        imgEdits.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestPermission();
            }
        });
        webpdfView = findViewById(R.id.webpdfView);
        webpdfView.getSettings().setJavaScriptEnabled(true);
        webpdfView.setBackgroundColor(Color.WHITE);

        String css = "document.body.style.margin='0'; document.body.style.padding='0';";
        webpdfView.evaluateJavascript(css, null);


        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.view_invoice));

        if(invoiceURL != null && !invoiceURL.equalsIgnoreCase("")){

            webpdfView.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    pdLoading.setVisibility(View.GONE);
                    imgEdits.setVisibility(View.VISIBLE);
                }
            });

            webpdfView.loadUrl(invoiceURL);

        }


        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                 onBackPressed();
            }
        });

    }



    private void saveWebViewAsPdf(WebView webView, String filePath) {
        // Ensure background is not transparent
        webView.setBackgroundColor(Color.WHITE);
        pdLoadingDownload.setVisibility(View.VISIBLE);
        imgEdits.setVisibility(View.GONE);

        // Post ensures WebView is fully drawn
        webView.postDelayed(() -> {
            try {
                // Get WebView content size
                int contentWidth = webView.getWidth();
                int contentHeight = (int) (webView.getContentHeight() * webView.getScale());

                if (contentHeight == 0 || contentWidth == 0) {
                    Log.e("PDF", "WebView has no content yet");
                    return;
                }

                // PDF attributes
                PrintAttributes attributes = new PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setResolution(new PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .build();

                PrintedPdfDocument document = new PrintedPdfDocument(this, attributes);

                // A4 size in points (72dpi)
                int pageWidth = attributes.getMediaSize().getWidthMils() * 72 / 1000;
                int pageHeight = attributes.getMediaSize().getHeightMils() * 72 / 1000;

                // Scale WebView content to fit A4 width
               // float scale = (float) pageWidth / contentWidth;

                //float scale = (float) pageWidth / contentWidth;

                // scale *= 0.8f;


                /*while (yOffset < contentHeight) {
                    int remainingHeight = contentHeight - yOffset;
                    Log.e("remainingHeight",remainingHeight+"");
                    if (remainingHeight < 100) break;

                    PdfDocument.PageInfo pageInfo =
                            new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create();
                    PdfDocument.Page page = document.startPage(pageInfo);

                    Canvas canvas = page.getCanvas();
                    canvas.drawColor(Color.WHITE);

                    canvas.scale(scale, scale);
                    //canvas.translate(0, -yOffset);

                    canvas.translate(0, -yOffset + 0);


                    webView.draw(canvas);

                    document.finishPage(page);

                    yOffset += Math.min((int) (pageHeight / scale), remainingHeight);
                    pageNumber++;
                }*/

                PdfDocument.PageInfo pageInfo =
                        new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
                PdfDocument.Page page = document.startPage(pageInfo);

                Canvas canvas = page.getCanvas();
                canvas.drawColor(Color.WHITE);

// Scale to fit both width and height
                float scaleX = (float) pageWidth / contentWidth;
                float scaleY = (float) pageHeight / contentHeight;
                float scale = Math.min(scaleX, scaleY); // pick the smaller to fit inside

// Center horizontally and vertically
                float xOffset = (pageWidth - (contentWidth * scale)) / 2f;
                float yOffset = (pageHeight - (contentHeight * scale)) / 2f;

// Apply scale + centering
                canvas.translate(xOffset, yOffset);
                canvas.scale(scale, scale);

// Draw WebView
                webView.draw(canvas);

                document.finishPage(page);

                File file = new File(filePath);
                FileOutputStream out = new FileOutputStream(file);
                document.writeTo(out);
                document.close();
                out.close();

                Log.d("PDF", "Saved PDF at " + file.getAbsolutePath());

                Uri uri = FileProvider.getUriForFile(WebViewInvoiceActivity.this, getPackageName() + ".provider", file);
                sharePDF(uri);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 1000); // delay ensures WebView is fully rendered
    }


    private void sharePDF(Uri fileUri) {
        pdLoadingDownload.setVisibility(View.GONE);
        imgEdits.setVisibility(View.VISIBLE);

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");
        shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(Intent.createChooser(shareIntent, "Share PDF using"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No app found to share PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void requestPermission() {
        String[] permissionsArray;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsArray = new String[]{
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_MEDIA_AUDIO,
                    Manifest.permission.READ_MEDIA_IMAGES,
            };
        } else {
            permissionsArray = new String[]{
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
            };
        }

        int currentapiVersion = Build.VERSION.SDK_INT;
        if (currentapiVersion >= Build.VERSION_CODES.TIRAMISU) {
            if (Utils.hasPermissions(mContext, permissionsArray)) {
                // Page fully loaded here
                String filePath = getExternalFilesDir(null).getAbsolutePath() + "/InRideReceipt.pdf";
                saveWebViewAsPdf(webpdfView, filePath);
            } else {
                requestPermissions(permissionsArray,100);
            }
        } else {
            if (Utils.hasPermissions(mContext, permissionsArray)) {
                String filePath = getExternalFilesDir(null).getAbsolutePath() + "/InRideReceipt.pdf";
                saveWebViewAsPdf(webpdfView, filePath);
            } else {
                requestPermissions(permissionsArray,100);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            // If request is cancelled, the result arrays are empty
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                String filePath = getExternalFilesDir(null).getAbsolutePath() + "/InRideReceipt.pdf";
                saveWebViewAsPdf(webpdfView, filePath);
            } else {
                // Permission denied
                Log.d("Permission", "Permission denied for reading contacts");
                // You can show a message or handle the denial case as needed
            }
        }
    }

}
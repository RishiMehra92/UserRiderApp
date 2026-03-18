package com.inride.client.presentation.ridehistory.RideDetail;

import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;

import android.webkit.WebView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class CustomPrintDocumentAdapter extends PrintDocumentAdapter {

    private final WebView webView;
    private final File file;
    private final Listener listener;

    public interface Listener {
        void onSuccess();
        void onFailure(Exception e);
    }

    public CustomPrintDocumentAdapter(WebView webView, File file, Listener listener) {
        this.webView = webView;
        this.file = file;
        this.listener = listener;
    }

    @Override
    public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes,
                         CancellationSignal cancellationSignal,
                         LayoutResultCallback callback, Bundle extras) {

        PrintDocumentInfo info = new PrintDocumentInfo
                .Builder(file.getName())
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .build();
        callback.onLayoutFinished(info, true);
    }

    @Override
    public void onWrite(PageRange[] pages, ParcelFileDescriptor destination,
                        CancellationSignal cancellationSignal,
                        WriteResultCallback callback) {

        try {
            FileOutputStream out = new FileOutputStream(destination.getFileDescriptor());
            webView.saveWebArchive(file.getAbsolutePath(), false, value -> {
                if (value != null) {
                    callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                    listener.onSuccess();
                } else {
                    callback.onWriteFailed("Error saving web archive");
                    listener.onFailure(new Exception("Save failed"));
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            callback.onWriteFailed(e.toString());
            listener.onFailure(e);
        }
    }
}

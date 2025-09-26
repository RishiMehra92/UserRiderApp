package com.inride.client.Utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class CustomWaveSeekBar extends View {
    private Paint paintProgress, paintBackground;
    private List<Integer> amplitudes = new ArrayList<>();
    private int progress = 0;

    // Constructor for creating in code
    public CustomWaveSeekBar(Context context) {
        super(context);
        init();
    }

    // Constructor for inflating from XML
    public CustomWaveSeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    // Constructor with style attributes (optional but good practice)
    public CustomWaveSeekBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paintBackground = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintBackground.setColor(Color.GRAY);

        paintProgress = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintProgress.setColor(Color.BLUE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int barWidth = 5;
        int gap = 2;

        for (int i = 0; i < amplitudes.size(); i++) {
            int left = i * (barWidth + gap);
            int top = getHeight() - amplitudes.get(i);
            int right = left + barWidth;
            int bottom = getHeight();

            canvas.drawRect(
                    left,
                    top,
                    right,
                    bottom,
                    (i <= progress) ? paintProgress : paintBackground
            );
        }
    }

    public void setAmplitudes(List<Integer> amps) {
        this.amplitudes = amps;
        invalidate();
    }

    public void setProgress(int progress) {
        this.progress = progress;
        invalidate();
    }
}

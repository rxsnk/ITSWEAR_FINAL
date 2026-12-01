package com.example.itswear;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.VideoView;

public class KeepAspectRatioVideoView extends VideoView {
    private int videoWidth = 0;
    private int videoHeight = 0;

    public KeepAspectRatioVideoView(Context context) {
        super(context);
    }

    public KeepAspectRatioVideoView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public KeepAspectRatioVideoView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setVideoSize(int width, int height) {
        if (width > 0 && height > 0) {
            this.videoWidth = width;
            this.videoHeight = height;
            requestLayout();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);

        if (videoWidth > 0 && videoHeight > 0) {
            int calculatedHeight = width * videoHeight / videoWidth;
            setMeasuredDimension(width, calculatedHeight);
        } else {
            setMeasuredDimension(width, width);
        }
    }
}

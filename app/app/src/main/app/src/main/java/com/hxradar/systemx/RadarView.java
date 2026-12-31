package com.hxradar.systemx;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

public class RadarView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float angle = 0;

    public RadarView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = Math.min(cx, cy) - 15;

        canvas.drawColor(Color.rgb(2, 20, 7));

        paint.setColor(Color.rgb(20, 100, 35));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);

        for (int i = 1; i <= 4; i++) {
            canvas.drawCircle(cx, cy, radius * i / 4f, paint);
        }

        canvas.drawLine(cx - radius, cy, cx + radius, cy, paint);
        canvas.drawLine(cx, cy - radius, cx, cy + radius, paint);

        paint.setColor(Color.rgb(57, 255, 20));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy, 5, paint);

        paint.setColor(Color.argb(90, 57, 255, 20));
        canvas.drawArc(
            cx - radius, cy - radius,
            cx + radius, cy + radius,
            angle - 35, 35, true, paint
        );

        paint.setColor(Color.GREEN);
        paint.setStrokeWidth(3);
        canvas.drawLine(
            cx, cy,
            (float)(cx + radius * Math.cos(Math.toRadians(angle))),
            (float)(cy + radius * Math.sin(Math.toRadians(angle))),
            paint
        );

        angle = (angle + 2) % 360;
        postInvalidateDelayed(40);
    }
}

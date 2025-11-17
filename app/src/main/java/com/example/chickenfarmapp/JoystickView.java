
package com.example.chickenfarmapp;

import static androidx.constraintlayout.motion.utils.Oscillator.TAG;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;


public class JoystickView extends View {
    private Paint outerCirclePaint, innerCirclePaint, middleCirclePaint;
    private PointF center, touchPosition;
    private float radius, innerRadius, middleRadius;
    private OnJoystickMoveListener joystickListener;

    private Bitmap arrowUp, arrowDown, arrowLeft, arrowRight;
    private Bitmap arrowUp1, arrowDown1, arrowLeft1, arrowRight1;
    private Bitmap blueUp, blueDown, blueLeft, blueRight;
    private Rect upRect, downRect, leftRect, rightRect; // 箭头区域
    private int arrowSize; // 箭头尺寸
    private boolean isDragging = false; // 是否正在拖动
    private boolean isMove = true;


    public JoystickView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        // 外圈
        outerCirclePaint = new Paint();
        outerCirclePaint.setColor(Color.parseColor("#80B6C7DB"));
        outerCirclePaint.setStyle(Paint.Style.FILL);

        // 中间圈
        middleCirclePaint = new Paint();
        middleCirclePaint.setColor(Color.parseColor("#99B6C7DB"));
        middleCirclePaint.setStyle(Paint.Style.FILL);

        // 内圈 (摇杆)
        innerCirclePaint = new Paint();
        innerCirclePaint.setColor(Color.parseColor("#2A82E4"));
        innerCirclePaint.setStyle(Paint.Style.FILL);

        center = new PointF();
        touchPosition = new PointF();

        // 加载箭头图片
        arrowUp = BitmapFactory.decodeResource(context.getResources(), R.mipmap.arrow_up);
        arrowDown = BitmapFactory.decodeResource(context.getResources(), R.mipmap.arrow_down);
        arrowLeft = BitmapFactory.decodeResource(context.getResources(), R.mipmap.arrow_left);
        arrowRight = BitmapFactory.decodeResource(context.getResources(), R.mipmap.arrow_righ);
        arrowUp1 = BitmapFactory.decodeResource(context.getResources(), R.mipmap.arrow_up);
        arrowDown1 = BitmapFactory.decodeResource(context.getResources(), R.mipmap.arrow_down);
        arrowLeft1 = BitmapFactory.decodeResource(context.getResources(), R.mipmap.arrow_left);
        arrowRight1 = BitmapFactory.decodeResource(context.getResources(), R.mipmap.arrow_righ);

        blueUp = BitmapFactory.decodeResource(context.getResources(), R.mipmap.blue_up);
        blueDown = BitmapFactory.decodeResource(context.getResources(), R.mipmap.blue_down);
        blueLeft = BitmapFactory.decodeResource(context.getResources(), R.mipmap.blue_left);
        blueRight = BitmapFactory.decodeResource(context.getResources(), R.mipmap.blue_right);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        center.set(w / 2f, h / 2f);
        touchPosition.set(center.x, center.y);

        radius = Math.min(w, h) / 2.2f; // 外圈稍大
        middleRadius = radius * 0.65f;
        innerRadius = radius / 4f;

        arrowSize = (int) (radius * 0.5f); // 箭头大小
        arrowUp = Bitmap.createScaledBitmap(arrowUp, arrowSize, arrowSize, true);
        arrowDown = Bitmap.createScaledBitmap(arrowDown, arrowSize, arrowSize, true);
        arrowLeft = Bitmap.createScaledBitmap(arrowLeft, arrowSize, arrowSize, true);
        arrowRight = Bitmap.createScaledBitmap(arrowRight, arrowSize, arrowSize, true);

        arrowUp1 = Bitmap.createScaledBitmap(arrowUp1, arrowSize, arrowSize, true);
        arrowDown1 = Bitmap.createScaledBitmap(arrowDown1, arrowSize, arrowSize, true);
        arrowLeft1 = Bitmap.createScaledBitmap(arrowLeft, arrowSize, arrowSize, true);
        arrowRight1 = Bitmap.createScaledBitmap(arrowRight1, arrowSize, arrowSize, true);

        blueUp = Bitmap.createScaledBitmap(blueUp, arrowSize, arrowSize, true);
        blueDown = Bitmap.createScaledBitmap(blueDown, arrowSize, arrowSize, true);
        blueLeft = Bitmap.createScaledBitmap(blueLeft, arrowSize, arrowSize, true);
        blueRight = Bitmap.createScaledBitmap(blueRight, arrowSize, arrowSize, true);

        // 计算箭头的矩形区域
        float arrowOffset = radius * 0.83f;
        upRect = new Rect(
                (int) (center.x - arrowSize / 2),
                (int) (center.y - arrowOffset - arrowSize / 2),
                (int) (center.x + arrowSize / 2),
                (int) (center.y - arrowOffset + arrowSize / 2)
        );

        downRect = new Rect(
                (int) (center.x - arrowSize / 2),
                (int) (center.y + arrowOffset - arrowSize / 2),
                (int) (center.x + arrowSize / 2),
                (int) (center.y + arrowOffset + arrowSize / 2)
        );

        leftRect = new Rect(
                (int) (center.x - arrowOffset - arrowSize / 2),
                (int) (center.y - arrowSize / 2),
                (int) (center.x - arrowOffset + arrowSize / 2),
                (int) (center.y + arrowSize / 2)
        );

        rightRect = new Rect(
                (int) (center.x + arrowOffset - arrowSize / 2),
                (int) (center.y - arrowSize / 2),
                (int) (center.x + arrowOffset + arrowSize / 2),
                (int) (center.y + arrowSize / 2)
        );
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // 画外圈
        canvas.drawCircle(center.x, center.y, radius, outerCirclePaint);
        // 画中间圈
        canvas.drawCircle(center.x, center.y, middleRadius, middleCirclePaint);
        // 画内圈
        canvas.drawCircle(touchPosition.x, touchPosition.y, innerRadius, innerCirclePaint);

        // 绘制箭头
        float arrowOffset = radius * 0.83f;
        canvas.drawBitmap(arrowUp, center.x - arrowSize / 2, center.y - arrowOffset - arrowSize / 2, null);
        canvas.drawBitmap(arrowDown, center.x - arrowSize / 2, center.y + arrowOffset - arrowSize / 2, null);
        canvas.drawBitmap(arrowLeft, center.x - arrowOffset - arrowSize / 2, center.y - arrowSize / 2, null);
        canvas.drawBitmap(arrowRight, center.x + arrowOffset - arrowSize / 2, center.y - arrowSize / 2, null);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        float dx = x - center.x;
        float dy = y - center.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        float maxDistance = radius - innerRadius;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // 判断是否按下了箭头
                if (upRect.contains((int) x, (int) y)) {
                    if (joystickListener != null) joystickListener.onArrowClick("UP");
                    arrowUp = blueUp; // 更换图片
                    arrowDown = arrowDown1; // 更换图片
                    arrowLeft = arrowLeft1; // 更换图片
                    arrowRight = arrowRight1; // 更换图片
                    isMove = false;
                    return true;
                } else if (downRect.contains((int) x, (int) y)) {
                    if (joystickListener != null) joystickListener.onArrowClick("DOWN");
                    arrowDown = blueDown; // 更换图片
                    arrowUp = arrowUp1; // 更换图片
                    arrowLeft = arrowLeft1; // 更换图片
                    arrowRight = arrowRight1; // 更换图片
                    isMove = false;
                    return true;
                } else if (leftRect.contains((int) x, (int) y)) {
                    if (joystickListener != null) joystickListener.onArrowClick("LEFT");
                    arrowLeft = blueLeft; // 更换图片
                    arrowUp = arrowUp1; // 更换图片
                    arrowDown = arrowDown1; // 更换图片
                    arrowRight = arrowRight1; // 更换图片
                    isMove = false;
                    return true;
                } else if (rightRect.contains((int) x, (int) y)) {
                    if (joystickListener != null) joystickListener.onArrowClick("RIGHT");
                    arrowRight = blueRight;
                    arrowUp = arrowUp1; // 更换图片
                    arrowDown = arrowDown1; // 更换图片
                    arrowLeft = arrowLeft1; // 更换图片
                    isMove = false;
                    return true;
                }

                // **只允许按住内圈才能拖动**
                if (distance <= innerRadius) {
                    if (joystickListener != null) joystickListener.onArrowClick("CENTER");
                    arrowUp = arrowUp1; // 更换图片
                    arrowDown = arrowDown1; // 更换图片
                    arrowLeft = arrowLeft1; // 更换图片
                    arrowRight = arrowRight1;
                    isDragging = true; // 允许拖动
                    isMove = true;

                } else {
                    return false; // 外部点击无效
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (isDragging) { // 仅当拖动状态下才允许移动
                    isMove = true;

//                    float dx = x - center.x;
//                    float dy = y - center.y;
                    float distance_ = (float) Math.hypot(dx, dy); // 计算手指与中心点的距离

                    if (distance < maxDistance) {
                        touchPosition.set(x, y);
                    } else {
                        float ratio = maxDistance / distance;
                        touchPosition.set(center.x + dx * ratio, center.y + dy * ratio);
                    }

                    // 只有当手指距离中心点超过 10 像素才触发回调
                    if (distance_ > 50 && joystickListener != null) {
                        joystickListener.onJoystickMove(dx / radius, dy / radius);
                    }

                    invalidate();
                }
                break;


//            case MotionEvent.ACTION_MOVE:
//                if (isDragging) { // **仅当拖动状态下才允许移动**
//                    isMove = true;
//                    // 计算距离
////                    float moveDistance = distance; // 通常是 √(dx² + dy²)
////                    float minThreshold = 50f; // 拖动超过10才有效【】
//                    if (distance < maxDistance) {
//                        touchPosition.set(x, y);
//                    } else {
//                        float ratio = maxDistance / distance;
//                        touchPosition.set(center.x + dx * ratio, center.y + dy * ratio);
//                    }
//
//                    if (joystickListener != null) {
//                        joystickListener.onJoystickMove(dx / radius, dy / radius); // Move only if dragging
//                    }
//                    invalidate();
//                }
//                break;

            case MotionEvent.ACTION_UP:
                isDragging = false;
                touchPosition.set(center.x, center.y);
                if (joystickListener != null) {

                    if (isMove) {
//                        joystickListener.onJoystickMove(0, 0); // Reset movement
                        joystickListener.onJoystickEnd(); // Reset movement
                    }
                }
                invalidate();


                break;
        }
        return true;
    }

    public void changeBtnColor() {
        arrowUp = arrowUp1; // 更换图片
        arrowDown = arrowDown1; // 更换图片
        arrowLeft = arrowLeft1; // 更换图片
        arrowRight = arrowRight1; // 更换图片
        invalidate();

    }


    public void setOnJoystickMoveListener(OnJoystickMoveListener listener) {
        this.joystickListener = listener;
    }

    public interface OnJoystickMoveListener {
        void onJoystickMove(float xPercent, float yPercent);

        void onJoystickEnd();

        void onArrowClick(String direction);
    }
}
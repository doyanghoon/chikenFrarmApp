package com.example.chickenfarmapp;

import static androidx.constraintlayout.motion.utils.Oscillator.TAG;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

import android.view.ViewConfiguration;


import com.example.chickenfarmapp.util.PGMUtils_;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;


public class CustomView extends View {

    private Bitmap bitmap;
    private float scaleFactor = 1f;
    private float dragX = 800, dragY = 150;
    private Matrix matrix = new Matrix();

    private ArrayList<float[]> pointsGroup1 = new ArrayList<>();
    private ArrayList<float[]> pointsGroup1copy = new ArrayList<>();
    private ArrayList<ArrayList<float[]>> pointsGroup2 = new ArrayList<>();

    private boolean isPointDraggingEnabled = true;

    private ArrayList<float[]> newGroup = new ArrayList<>();
    private boolean isDrawingGroup1 = false;  // True if we are drawing points for Group 1
    private boolean isDrawingGroup2 = false;  // True if we are drawing points for Group 2
    private Paint paintGroup1, paintGroup2, linePaint, paintPath;
    private Path path;


    private GestureDetector gestureDetector;
    private boolean isDoubleTap = false;
    private boolean isDragging = false;
    private boolean isPonintMenu = false;
    private float startX, startY;
    private int touchSlop;
    private int draggedPointIndex = -1; // 用于记录当前被拖动的点的索引


    private int draggedGroup1Index = -1; // 记录 pointsGroup1 中被双击的点的索引
    private int draggedGroup2Index = -1; // 记录 pointsGroup2 中被双击的点的索引
    private int draggedGroup2SubIndex = -1; // 记录 pointsGroup2 中子列表的索引

    private boolean isFirstClick = true; // Flag to check if it's the first button click

    private float angleDegrees;
    private float width;
    private float height;

    private ScaleGestureDetector scaleGestureDetector;
    private boolean isScaling = false; // 标记是否在缩放模式
    private float initialDistance = 0; // 初始距离，用于判断缩放
    private float TOUCH_RADIUS;
    private float[][] pathPoints;
    private double[] PointsCar;
    private boolean editMode;
    private Path pathPonit;

    private Bitmap startPath, endPath, carImage;


    public CustomView(Context context, AttributeSet attrs) {
        super(context, attrs);
//        gestureDetector = new GestureDetector(context, new GestureListener());
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();


        // Initialize paints
        paintGroup1 = new Paint();
        paintGroup1.setColor(Color.RED);  // Set color for group 1
        paintGroup1.setStyle(Paint.Style.FILL);

        paintGroup2 = new Paint();
        paintGroup2.setColor(Color.BLUE);  // Set color for group 2
        paintGroup2.setStyle(Paint.Style.FILL);

        linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#FFEB3B"));  // Color for lines connecting points
        linePaint.setStrokeWidth(5f);  // Line thickness


        paintPath = new Paint();
        paintPath.setColor(Color.RED);      // 线条颜色
        paintPath.setStyle(Paint.Style.STROKE); // 仅绘制线条（不填充）
        paintPath.setStrokeWidth(2f);         // 线条宽度
        paintPath.setAntiAlias(true);         // 开启抗锯齿
    }

    public void setpaintGroup1(float[][] points) {
        String str = convertPointsArrayToJsonString(points);
        Log.i(TAG, "setpaintGroup1: ==============================" + str);
        if (points != null) {
            pointsGroup1 = new ArrayList<>();
            for (float[] point : points) {
                if (point.length >= 2) {  // 保证是 (x, y) 点
                    float[] point_ = new float[]{point[0] / 0.05f, point[1] / 0.05f};
                    pointsGroup1.add(point_);
                }
            }
            // 删除最后一个点
            if (!pointsGroup1.isEmpty()) {
                pointsGroup1.remove(pointsGroup1.size() - 1);
            }
        }

        invalidate(); // 重新绘制视图
    }

    public String convertPointsArrayToJsonString(float[][] points) {
        JSONArray array = new JSONArray();
        for (float[] point : points) {
            JSONArray sub = new JSONArray();
            try {
                sub.put(point[0]);
                sub.put(point[1]);
                array.put(sub);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }

        }
        return array.toString();
    }

    public void setpaintGroup2(ArrayList<ArrayList<float[]>> points) {
        try {

            // 将解析的点数据赋值给成员变量
            this.pointsGroup2 = points;

            invalidate();  // 重新绘制视图
        } catch (Exception e) {
            e.printStackTrace();
        }


        invalidate(); // 重新绘制视图
    }

    public void setPoints(float[][] points, Bitmap start, Bitmap end) {
        this.pathPoints = points;
        this.startPath = start;
        this.endPath = end;
        invalidate(); // 重新绘制视图
    }

    public void setCarPoints(double[] points, Bitmap Image) {
        this.PointsCar = points;
        this.carImage = Image;
        invalidate(); // 重新绘制视图
    }

    public void setEditMode(boolean edit) {
        this.editMode = edit;
    }


    // Method to load the Base64 image
    public void loadImageFromBase64(byte[] base64PGM, float startYaw, float width_, float height_, float resolution_, Context context) {

//        Log.i(TAG, "loadImageFromBase64: iiiiiiiiiiiiiiiiiiiiiiiiiii======" + base64PGM);
        if (base64PGM == null || base64PGM.length == 0) {
            return;
        }
        try {
            bitmap = PGMUtils_.loadPGM(base64PGM);
            invalidate();
        } catch (IOException e) {

            Log.i(TAG, "loadImageFromBase64: ===============地图解析错误！");
        }


    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (bitmap != null) {

            matrix.setScale(scaleFactor, scaleFactor);

            matrix.postRotate(angleDegrees, 0, 0);

            matrix.postTranslate(dragX, dragY);

            canvas.drawBitmap(bitmap, matrix, null);


            drawPointsAndLines(canvas, pointsGroup1, paintGroup1);

            drawPointsAndLines1(canvas, pointsGroup2, paintGroup2);

            drawLineFromJson(canvas, pathPoints);
            carPoint(canvas, PointsCar);
        }


    }


    private void drawPointsAndLines1(Canvas canvas, ArrayList<ArrayList<float[]>> pointsGroup2, Paint paintGroup2) {
        for (ArrayList<float[]> points : pointsGroup2) {
            if (points.size() > 1) {
                // Initialize a Path object for drawing lines
                Path path = new Path();

                // Move to the first point
                float[] startPoint = points.get(0);
                float startX = startPoint[0] * scaleFactor + dragX;
                float startY = startPoint[1] * scaleFactor + dragY;
                path.moveTo(startX, startY);

                // Add lines between consecutive points
                for (int i = 1; i < points.size(); i++) {
                    float[] endPoint = points.get(i);
                    float endX = endPoint[0] * scaleFactor + dragX;
                    float endY = endPoint[1] * scaleFactor + dragY;
                    path.lineTo(endX, endY);
                }

                // Close the path to connect the last point to the first one
                path.close();

                // Set the Paint style to STROKE to only draw the outline (no fill)
                paintGroup2.setStyle(Paint.Style.STROKE);

                // Draw the path (lines) on the canvas
                canvas.drawPath(path, paintGroup2);
            }

            // Draw the points (circles)
            for (float[] point : points) {
                float x = point[0] * scaleFactor + dragX;
                float y = point[1] * scaleFactor + dragY;

                // Set the Paint style to FILL for the points (circles)
                paintGroup2.setStyle(Paint.Style.FILL);

                // Draw a filled circle for each point
                canvas.drawCircle(x, y, 20, paintGroup2);
            }
        }
    }

    private void drawPointsAndLines(Canvas canvas, ArrayList<float[]> points, Paint paint) {
        Path path = new Path();

        if (points.size() > 1) {
            // Move to the first point
            float[] startPoint = points.get(0);
            float startX = startPoint[0] * scaleFactor + dragX;
            float startY = startPoint[1] * scaleFactor + dragY;
            path.moveTo(startX, startY);

            // Add lines between consecutive points
            for (int i = 1; i < points.size(); i++) {
                float[] endPoint = points.get(i);
                float endX = endPoint[0] * scaleFactor + dragX;
                float endY = endPoint[1] * scaleFactor + dragY;

                path.lineTo(endX, endY);
            }

            path.close();
        }
        linePaint.setStyle(Paint.Style.STROKE);

        // Draw the path (lines) on the canvas
        canvas.drawPath(path, linePaint);

        // Draw the points (circles)
        for (float[] point : points) {
            float x = point[0] * scaleFactor + dragX;
            float y = point[1] * scaleFactor + dragY;
            canvas.drawCircle(x, y, 20, paint);  // Draw a circle for each point
        }
    }


    public void drawLineFromJson(Canvas canvas, float[][] points) {
        path = new Path();
        if (pathPoints != null && pathPoints.length > 0) {
            path.moveTo(points[0][0] / 0.05f * scaleFactor + dragX, points[0][1] / 0.05f * scaleFactor + dragY);
            for (int i = 1; i < points.length; i++) {
                float x = points[i][0] / 0.05f * scaleFactor + dragX;
                float y = points[i][1] / 0.05f * scaleFactor + dragY;


                path.lineTo(x, y);
            }

            canvas.drawPath(path, paintPath);

            int bitmapWidth = startPath.getWidth();
            int bitmapHeight = startPath.getHeight();

            // Calculate the position for the startPath
            float startX = points[0][0] / 0.05f * scaleFactor + dragX;
            float startY = points[0][1] / 0.05f * scaleFactor + dragY;

            // Adjust the position to center the bitmap
            float centerX = startX - bitmapWidth / 2.0f;
            float centerY = startY - bitmapHeight;


            float endX = points[points.length - 1][0] / 0.05f * scaleFactor + dragX;
            float endY = points[points.length - 1][1] / 0.05f * scaleFactor + dragY;

            // Adjust the position to center the bitmap
            float centerX1 = endX - bitmapWidth / 2.0f;
            float centerY2 = endY - bitmapHeight;

            // 画起点图标
            if (startPath != null) {
                canvas.drawBitmap(startPath, centerX, centerY, null);
            }

            // 画终点图标
            if (endPath != null) {
                canvas.drawBitmap(endPath, centerX1, centerY2, null);
            }
        } else {
            path.reset();
//            invalidate();

        }
    }

    public void carPoint(Canvas canvas, double[] points) {
//        Log.i(TAG, "car: ===========" + points);
        if (points != null) {
            double lastValue = points[points.length - 1]; // 获取最后一个元素
            double rotate = (lastValue * -180) / Math.PI;

            int bitmapWidth = carImage.getWidth();
            int bitmapHeight = carImage.getHeight();

            float startX = (float) (points[0] / 0.05f * scaleFactor + dragX);
            float startY = (float) (points[1] / 0.05f * scaleFactor + dragY);


            // Create a Matrix for rotation
            Matrix matrix = new Matrix();


            float pivotX = bitmapWidth / 2.0f;
            float pivotY = bitmapHeight / 2.0f;


            matrix.setRotate((float) rotate, pivotX, pivotY);

            float translateX = startX - pivotX;
            float translateY = startY - pivotY;

            matrix.postTranslate(translateX, translateY);


            if (carImage != null) {

                canvas.drawBitmap(carImage, matrix, null);
            }
        } else {
            carImage = null;
        }
    }

    public void clearPath() {
        pathPoints = new float[0][0]; // 赋值为空数组
//        path.reset();
        invalidate();
    }

    public void clearCar() {
        PointsCar = null;
        invalidate(); // 触发 onDraw() 重新绘制
    }

    public void clearAll() {
        bitmap = null;  // 清空地图
        invalidate();   // 触发重绘
    }


    private float previousX = 0, previousY = 0;
    private boolean isPonint = true;

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        // 处理缩放手势
        if (scaleGestureDetector == null) {
            initGestureDetector(getContext());
        }

        // 处理缩放手势
        scaleGestureDetector.onTouchEvent(event);


        float[] point = new float[2];
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:

                previousX = event.getX();
                previousY = event.getY();

                isDragging = false; // 初始化拖拽标记
                isPonint = true;
                draggedPointIndex = -1; // 重置拖动点索引


                // 检查是否点击了某个点
                if (isPointTouched(previousX, previousY)) {
                    isDragging = true; // 标记为拖拽模式
                    isPonint = false;
                    if (isPointDraggingEnabled) {
                        isPonintMenu = true;//弹框
                    }

                }
                break;

            case MotionEvent.ACTION_MOVE:

                if (isDragging && draggedPointIndex >= 0) {
                    if (editMode && isPointDraggingEnabled) {
                        isPonint = false;
                        isPonintMenu = false;
                        // 拖动点时，更新该点的位置并重新绘制
                        float[] pointToDrag = getPointAtIndex();
                        pointToDrag[0] = (event.getX() - dragX) / scaleFactor;
                        pointToDrag[1] = (event.getY() - dragY) / scaleFactor;
                        invalidate(); // 实时更新连线
                    } else {
                        Log.i(TAG, "onTouchEvent: ===================+++++++++++++此模式禁止点，拖动");

                    }

                } else if (!isScaling) {
                    float dx = Math.abs(event.getX() - previousX);
                    float dy = Math.abs(event.getY() - previousY);

                    if (dx > touchSlop || dy > touchSlop) { // 只有移动超过阈值才触发拖拽
                        isDragging = true;
                        isPonint = false;
                        isPonintMenu = false;
                        dragX += event.getX() - previousX;
                        dragY += event.getY() - previousY;
                        previousX = event.getX();
                        previousY = event.getY();
                    } else {
                        isDragging = false;
                    }
                    invalidate();
                }
                break;

            case MotionEvent.ACTION_POINTER_DOWN:

                isScaling = true; // 进入缩放模式
                isDragging = false; // 进入拖拽模式
                isPonint = false;
                isPonintMenu = false;
                break;

            case MotionEvent.ACTION_POINTER_UP:

                if (event.getPointerCount() == 2) {
                    int remainingPointerIndex = (event.getActionIndex() == 0) ? 1 : 0;
                    previousX = event.getX(remainingPointerIndex);
                    previousY = event.getY(remainingPointerIndex);
                    isPonint = false;
                    isPonintMenu = false;
                    isScaling = false; // 进入缩放模式
                    isDragging = true; // 进入拖拽模式
                }
                break;
            case MotionEvent.ACTION_UP:

                if (isPonintMenu) {
                    if (editMode) {
                        showPopupMenu();
                        isPonintMenu = false;
                    } else {
                        Log.i(TAG, "onTouchEvent: ===================+++++++++++++此模式禁止点，拖动");

                    }
                }
                if (isPonint) { // 仅在非拖拽 & 非双击时绘制
                    point[0] = (event.getX() - dragX) / scaleFactor;
                    point[1] = (event.getY() - dragY) / scaleFactor;

                    if (isDrawingGroup1 && isPointInImage(point)) {
                        pointsGroup1.add(new float[]{point[0], point[1]});
                        invalidate();
                    } else if (isDrawingGroup2 && isPointInImage(point)) {
                        if (newGroup.isEmpty()) {
                            pointsGroup2.add(newGroup);
                        }
                        newGroup.add(new float[]{point[0], point[1]});
                        invalidate();
                    }
                }
                isDragging = false; // 复位拖拽状态
                draggedPointIndex = -1; // 重置拖动点
                break;
        }


        return true;

    }


    private boolean isPointInImage(float[] point) {
        if (bitmap == null) return false;
        float width = bitmap.getWidth();
        float height = bitmap.getHeight();
        return point[0] >= 0 && point[0] <= width && point[1] >= 0 && point[1] <= height;
    }


    public void startDrawingGroup1() {
        isDrawingGroup1 = true;
        isDrawingGroup2 = false;
        setPointDraggingEnabled(true);
    }

    public void startDrawingGroup2() {
        isDrawingGroup2 = true;
        isDrawingGroup1 = false;
        newGroup = new ArrayList<>();
        setPointDraggingEnabled(true);

    }

    public void stopPainting() {
        isDrawingGroup2 = false;
        isDrawingGroup1 = false;

    }

    public void setPointDraggingEnabled(boolean enabled) {
        isPointDraggingEnabled = enabled;
    }


    public ArrayList<float[]> getPointsGroup1(float newX, float newY, float height, float angle, float resolution) {

        pointsGroup1copy = pointsGroup1;
        if (pointsGroup1 != null && !pointsGroup1.isEmpty()) {
            ArrayList<float[]> pointsGroup = new ArrayList<>();
            float dx = newX; // 计算 x 轴偏移量
            float dy = newY + (height * resolution); // 计算 y 轴偏移量

            for (float[] point : pointsGroup1) {
                float x = (point[0] * resolution) + dx;
                float y = dy - (point[1] * resolution);
                // No rotation, just apply the translation
                pointsGroup.add(new float[]{x, y});
            }

            // 复制第一个点并添加到末尾
            float[] firstPoint = pointsGroup.get(0);
            pointsGroup.add(new float[]{firstPoint[0], firstPoint[1]});
            return pointsGroup;
        } else {
            return pointsGroup1;
        }
    }

    public ArrayList<ArrayList<float[]>> getPointsGroup2(float newX, float newY, float height, float angle, float resolution) {
        if (pointsGroup2 != null && !pointsGroup2.isEmpty()) {
            ArrayList<ArrayList<float[]>> pointsGroup = new ArrayList<>(pointsGroup2.size());
            float dx = newX; // 计算 x 轴偏移量
            float dy = newY + (height * resolution);
            ; // 计算 y 轴偏移量

            for (ArrayList<float[]> group : pointsGroup2) {
                ArrayList<float[]> newGroup = new ArrayList<>();
                for (float[] point : group) {
//                    float x = (point[0] + dx) * resolution;
//                    float y = (point[1] + dy) * resolution;

                    float x = (point[0] * resolution) + dx;
                    float y = dy - (point[1] * resolution);

                    // No rotation, just apply the translation
                    newGroup.add(new float[]{x, y});
                }

                // 复制第一个点并添加到末尾
                if (!newGroup.isEmpty()) {
                    float[] firstPoint = newGroup.get(0);
                    newGroup.add(new float[]{firstPoint[0], firstPoint[1]});
                }
                pointsGroup.add(newGroup);
            }
            return pointsGroup;
        } else {
            return pointsGroup2;
        }
    }


    public float getMaxDistanceAndAngle() {
//        float[] firstPoint = pointsGroup1copy.get(0);

        ArrayList<float[]> points = new ArrayList<>();
//        ArrayList<float[]> points = pointsGroup1copy;
//        points.add(new float[]{firstPoint[0], firstPoint[1]});

        for (float[] pt : pointsGroup1copy) {
            points.add(new float[]{pt[0], pt[1]});  // 拷贝每个点
        }

        // 添加第一个点到末尾，闭合路径
        float[] Point1 = points.get(0);
        float[] Point2 = points.get(1);
//        points.add(new float[]{firstPoint[0], firstPoint[1]});

//        StringBuilder sb = new StringBuilder();
//        sb.append("[");
//        for (int i = 0; i < points.size(); i++) {
//            sb.append(Arrays.toString(points.get(i)));
//            if (i < points.size() - 1) {
//                sb.append(", ");
//            }
//        }
//        sb.append("]");

//        StringBuilder sb1 = new StringBuilder();
//        sb1.append("[");
//        for (int i = 0; i < pointsGroup1.size(); i++) {
//            sb1.append(Arrays.toString(pointsGroup1.get(i)));
//            if (i < pointsGroup1.size() - 1) {
//                sb1.append(", ");
//            }
//        }
//        sb1.append("]");
//        Log.i(TAG, "getPointsGroup1: ===============================" + sb.toString());
//        Log.i(TAG, "getPointsGroup1: ===============================" + sb1.toString());
        if (points == null || points.size() < 2)
//            return new Object[]{new float[]{0, 0}, null, null}; // Not enough points
            return 0;
//        float maxDistance = 0;
//        float angleDegrees = 0;
//        float[] point1 = null;  // First point of the maximum distance
//        float[] point2 = null;  // Second point of the maximum distance
//

//        float maxDistance = 0f;
//        float[] longestP1 = null;
//        float[] longestP2 = null;

//        for (int i = 0; i < points.size() - 1; i++) {
//            float[] p1 = points.get(i);
//            float[] p2 = points.get(i + 1);
//
//            float dx = p2[0] - p1[0];
//            float dy = p2[1] - p1[1];
//
//            float distance = (float) Math.sqrt(dx * dx + dy * dy);
//            Log.i(TAG, "getMaxDistanceAndAngle: " + distance);
//
//            if (distance > maxDistance) {
//                maxDistance = distance;
//                longestP1 = p1;
//                longestP2 = p2;
//            }
//        }
//
//        Log.i(TAG, "getMaxDistanceAndAnglep1: " + longestP1[0] + "," + longestP1[1]);
//        Log.i(TAG, "getMaxDistanceAndAnglep2: " + longestP2[0] + "," + longestP2[1]);

        float dx = Point2[0] - Point1[0];
        float dy = Point2[1] - Point1[1];

        float angleRad = (float) Math.atan2(-dy, dx);
        if (angleRad < 0) {
            angleRad += 2 * Math.PI;
        }

        // 转换为正上为 0，顺时针为正方向
        float finalAngle = (float) ((Math.PI * 2.5 - angleRad) % (2 * Math.PI));

        Log.i(TAG, "transformedRad: " + finalAngle);


//        angleDegrees = finalAngle;


//        point1 = Point1;
//        point1 = Point2;


//        for (int i = 0; i < points.size() - 1; i++) {
//            float[] p1 = points.get(i);
//            float[] p2 = points.get(i + 1);
//
//
//            float dx = p2[0] - p1[0];
//            float dy = p2[1] - p1[1];
//
//
//            float distance = (float) Math.sqrt(dx * dx + dy * dy);
//            if (distance >= maxDistance) {
//                maxDistance = distance;
//
//                Log.i(TAG, "getMaxDistanceAndAnglep1: " + p1[0] + "," + p1[1]);
//                Log.i(TAG, "getMaxDistanceAndAnglep2: " + p2[0] + "," + p2[1]);
//
////                float angle = (float) Math.atan2(dy, -dx);
//                // 反转 Y 轴
//                float angleRad = (float) Math.atan2(-dy, dx);
//                if (angleRad < 0) {
//                    angleRad += 2 * Math.PI;
//                }
//
//                // 转换为正上为 0，顺时针为正方向
//                float finalAngle = (float) ((Math.PI * 2.5 - angleRad) % (2 * Math.PI));
//
//                Log.i(TAG, "transformedRad: " + finalAngle);
//
//
//                angleDegrees = finalAngle;
//
//                point1 = p1;
//                point2 = p2;
//            }
//        }
        return finalAngle;

//        return new Object[]{new float[]{maxDistance, angleDegrees}, point1, point2}; // Return max distance, angle, and the two points
    }


    public void clearPoints() {
        pointsGroup1.clear();
        pointsGroup2.clear();
        invalidate();
    }


    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        TOUCH_RADIUS = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24, getResources().getDisplayMetrics());
    }

    private boolean isPointTouched(float x, float y) {
        draggedGroup1Index = -1;
        draggedGroup2Index = -1;
        draggedGroup2SubIndex = -1;

        // 检查 pointsGroup1 中的点
        for (int i = 0; i < pointsGroup1.size(); i++) {
            float[] point = pointsGroup1.get(i);
            float pointX = point[0] * scaleFactor + dragX;
            float pointY = point[1] * scaleFactor + dragY;

            if (isWithinRadius(x, y, pointX, pointY)) { // 改成更精准的判断
                draggedGroup1Index = i;
                draggedPointIndex = i;
                return true;
            }
        }

        // 检查 pointsGroup2 中的点
        for (int i = 0; i < pointsGroup2.size(); i++) {
            ArrayList<float[]> group = pointsGroup2.get(i);
            for (int j = 0; j < group.size(); j++) {
                float[] point = group.get(j);
                float pointX = point[0] * scaleFactor + dragX;
                float pointY = point[1] * scaleFactor + dragY;

                if (isWithinRadius(x, y, pointX, pointY)) {
                    draggedGroup2Index = i;
                    draggedGroup2SubIndex = j;
                    draggedPointIndex = j;
                    return true;
                }
            }
        }
        return false;
    }

    // 判断点击点是否在圆形范围内
    private boolean isWithinRadius(float touchX, float touchY, float centerX, float centerY) {
        float dx = touchX - centerX;
        float dy = touchY - centerY;
        return (dx * dx + dy * dy) <= (TOUCH_RADIUS * TOUCH_RADIUS); // 直接比较平方，避免开方运算
    }


    // 获取当前拖动的点
    private float[] getPointAtIndex() {
        if (draggedGroup1Index != -1) {
            // 返回 pointsGroup1 中的点
            return pointsGroup1.get(draggedGroup1Index);
        } else if (draggedGroup2Index != -1 && draggedGroup2SubIndex != -1) {
            // 返回 pointsGroup2 中的点
            return pointsGroup2.get(draggedGroup2Index).get(draggedGroup2SubIndex);
        }
        return null; // 如果没有找到点，返回 null
    }

    public void initGestureDetector(Context context) {
        scaleGestureDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                scaleFactor *= detector.getScaleFactor();
                scaleFactor = Math.max(0.5f, Math.min(scaleFactor, 10.0f)); // 限制缩放范围
                invalidate();
                return true;
            }
        });

//        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
//            @Override
//            public boolean onDoubleTap(MotionEvent e) {
//                isDoubleTap = true;
//                if (isPointTouched(e.getX(), e.getY())) {
//                    showPopupMenu(e.getX(), e.getY());
//                }
//                return true;
//            }
//        });
    }

    // 显示弹出菜单
    private void showPopupMenu() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("选择操作");
        builder.setItems(new CharSequence[]{"插入点", "删除点"}, (dialog, which) -> {
            switch (which) {
                case 0: // 插入点
                    insertPoint();
                    break;
                case 1: // 删除点
                    deletePoint();
                    break;
            }
        });
        builder.setNegativeButton("取消", null); // 取消按钮
        builder.show();
    }


    // 插入点
    private void insertPoint() {
        Log.i(TAG, "insertPoint: 插入点");

        if (draggedGroup1Index != -1) {

            if (draggedGroup1Index + 1 < pointsGroup1.size()) {

                float[] midPoint = calculateMidPoint(pointsGroup1.get(draggedGroup1Index), pointsGroup1.get(draggedGroup1Index + 1));

                pointsGroup1.add(draggedGroup1Index + 1, midPoint);
            } else {
                float[] midPoint = calculateMidPoint(pointsGroup1.get(draggedGroup1Index), pointsGroup1.get(draggedGroup1Index - 1));
                pointsGroup1.add(draggedGroup1Index, midPoint);
            }
            invalidate();

        } else if (draggedGroup2Index != -1 && draggedGroup2SubIndex != -1) {
            ArrayList<float[]> group = pointsGroup2.get(draggedGroup2Index);
            Gson gsonPoints1 = new Gson();
            String jsonStringPoints1 = gsonPoints1.toJson(group);

            Log.i(TAG, "insertPoint: ========================" + jsonStringPoints1);

            if (draggedGroup2SubIndex + 1 < group.size()) {

                float[] midPoint = calculateMidPoint(group.get(draggedGroup2SubIndex), group.get(draggedGroup2SubIndex + 1));

                group.add(draggedGroup2SubIndex + 1, midPoint);
            } else {
                float[] midPoint = calculateMidPoint(group.get(draggedGroup2SubIndex), group.get(draggedGroup2SubIndex - 1));
                group.add(draggedGroup2SubIndex, midPoint);
            }
            invalidate();


        }
    }

    // 删除点
    private void deletePoint() {
        Log.i(TAG, "insertPoint: 删除点");
        if (draggedGroup1Index != -1) {
            // 删除 pointsGroup1 中的点
            pointsGroup1.remove(draggedGroup1Index);
        } else if (draggedGroup2Index != -1 && draggedGroup2SubIndex != -1) {
            // 删除 pointsGroup2 中的点
            ArrayList<float[]> group = pointsGroup2.get(draggedGroup2Index);
            group.remove(draggedGroup2SubIndex);
            if (group.isEmpty()) {
                pointsGroup2.remove(draggedGroup2Index); // 如果子列表为空，移除整个子列表
            }
        }
        invalidate(); // 刷新界面

    }

    public static float[] calculateMidPoint(float[] point1, float[] point2) {
        float midX = (point1[0] + point2[0]) / 2;
        float midY = (point1[1] + point2[1]) / 2;
        return new float[]{midX, midY};
    }


}

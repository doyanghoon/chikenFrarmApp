package com.example.chickenfarmapp.util;


public class ApiConstants {


    public static final String BASE_URL = "https://nest-test.bigvalue.ai/api"; // 基础 URL
//    public static final String BASE_URL = "https://robot.sweetai.cn/api"; // 基础 URL
    public static final String BASE_WEBS_URL = "nest-test.bigvalue.ai"; // 基础 URL
//    public static final String BASE_WEBS_URL = "robot.sweetai.cn"; // 基础 URL
    private static String deviceId = ""; // 默认 deviceId（防止空值）

    public static void setDeviceId(String id) {
        deviceId = id;
    }

    public static final String LOGIN_POST = BASE_URL + "/authorize/login";
    public static final String modify_PUT = BASE_URL + "/user/passwd";

    public static String property_POST() {
        return BASE_URL + "/device-instance/" + deviceId + "/property";
    }


    public static String queryDevice_detail() {
        return BASE_URL + "/device-instance/" + deviceId + "/detail";
    }

    //功能
    public static String MISSIONON_POST() {
        return BASE_URL + "/device/invoked/" + deviceId + "/function/autoMove";
    }

    public static String MISS1_POST() {
        return BASE_URL + "/device/invoked/" + deviceId + "/function/motorOn";
    }

    public static String setInitialPose() {
        return BASE_URL + "/device/invoked/" + deviceId + "/function/setInitialPose";
    }

    public static String AUTO_POST() {
        return BASE_URL + "/device/invoked/" + deviceId + "/function/auto";
    }

    public static String BORROW_POST() {
        return BASE_URL + "/device/invoked/" + deviceId + "/function/borrow";
    }

    public static String planningPath_POST() {
        return BASE_URL + "/device/invoked/" + deviceId + "/function/planningPath";
    }

    public static String LIFT_POST() {
        return BASE_URL + "/device/invoked/" + deviceId + "/function/lift";
    }

    public static String MAPGENERATOR_POST() {
        return BASE_URL + "/device/invoked/" + deviceId + "/function/mapGenerator";
    }

    public static String MAPPHOTO_GET(String id) {
        return BASE_URL + "/map/photo/" + id;
    }

    public static String MAPUPLOAD_POST() {
        return BASE_URL + "/device/invoked/" + deviceId + "/function/mapUpload";
    }

    public static String MOVE_POST() {
        return BASE_URL + "/device/invoked/" + deviceId + "/function/move";
    }

    public static String DEVICE_DETAIL_POST() {
        return BASE_URL + "/device-instance/" + deviceId + "/detail";
    }

    public static final String PHOTO_QUERY_POST = BASE_URL + "/map/photo/_query/no-paging";

    public static final String PHOTO_ADD_POST(String id) {
        return BASE_URL + "/map/photo/" + id;
    }

    public static final String DEVICE_QUERY_POST = BASE_URL + "/device-instance/_query/no-paging";


    public static final String DOWNLOAD_POST = BASE_URL + "/map/photo/download";


}


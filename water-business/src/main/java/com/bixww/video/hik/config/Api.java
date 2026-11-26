package com.bixww.video.hik.config;

public interface Api {
    public static final String CODE_SUCCESS = "0";
    public static final String ARTEMIS_PATH = "/artemis";

    public static final String ROOT_INDEXCODE = "root000000";

    public static final String REGIONS_ROOT = Api.ARTEMIS_PATH + "/api/resource/v1/regions/root";

    public static final String CAMERAS_PREVIEW = Api.ARTEMIS_PATH + "/api/video/v2/cameras/previewURLs";

    public static final String CAMERAS_PREVIEW_V1 = Api.ARTEMIS_PATH + "/api/video/v1/cameras/previewURLs";

    public static final String RESOURCE_RESOURCESBYPARAMS = Api.ARTEMIS_PATH + "/api/irds/v2/resource/resourcesByParams";

    public static final String RESOURCE_SUBREGIONS = Api.ARTEMIS_PATH + "/api/irds/v2/resource/subResources";

    public static final String RESOURCE_REGIONINDEXCODE = Api.ARTEMIS_PATH + "/api/irds/v2/region/nodesByParams";

    public static final String RESOURCE_REGIONINDEXCODE_V1 = Api.ARTEMIS_PATH + "/api/resource/v1/cameras";

    public static final String RESOURCE_CHILD_UNITS_WITH_CAMERA = Api.ARTEMIS_PATH + "/api/resource/v1/unit/getChildUnitsWithCameraByUnitIndexCode";

    public static final String RESOURCE_ALL_CAMERAS_BY_UNIT_INDEX_CODES = Api.ARTEMIS_PATH + "/api/resource/v3/cameras/getAllCamerasByUnitIndexCodes";

    public static final String CAMERAS_PREVIEW_PIC = Api.ARTEMIS_PATH + "/api/video/v1/manualCapture";
    public static final String CAMERAS_PREVIEW_TALK = Api.ARTEMIS_PATH + "/api/video/v1/cameras/talkURLs";
}

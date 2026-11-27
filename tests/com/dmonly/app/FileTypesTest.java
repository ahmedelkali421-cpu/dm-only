package com.dmonly.app;

import java.util.Arrays;

public class FileTypesTest {
    static int passed, total;

    static void check(String[] accept, String[] want) {
        total++;
        String[] got = FileTypes.mimeTypes(accept);
        if (Arrays.equals(got, want)) passed++;
        else System.out.println("FAIL " + Arrays.toString(accept) + " -> " + Arrays.toString(got));
    }

    public static void main(String[] args) {
        // الحالة التي كانت تخفي الفيديو: كل الأنواع في نص واحد
        check(new String[]{"image/jpeg,image/png,video/mp4,video/quicktime"},
                new String[]{"image/jpeg", "image/png", "video/mp4", "video/quicktime"});
        check(new String[]{"image/*", "video/*"}, new String[]{"image/*", "video/*"});
        check(new String[]{".mp4, .MOV,image/png"},
                new String[]{"video/mp4", "video/quicktime", "image/png"});
        check(new String[]{""}, new String[0]);
        check(null, new String[0]);
        check(new String[]{"*/*"}, new String[0]);
        check(new String[]{"image/png,.xyz"}, new String[0]);
        System.out.println(passed + "/" + total + " passed");
        if (passed != total) System.exit(1);
    }
}

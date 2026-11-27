package com.dmonly.app;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** يحول أنواع الملفات التي يقبلها الموقع (مثل "image/png,.mp4") إلى أنواع يفهمها Android. */
final class FileTypes {

    private FileTypes() {
    }

    private static final Map<String, String> EXTENSIONS = Map.ofEntries(
            Map.entry("jpg", "image/jpeg"), Map.entry("jpeg", "image/jpeg"),
            Map.entry("png", "image/png"), Map.entry("gif", "image/gif"),
            Map.entry("webp", "image/webp"), Map.entry("heic", "image/heic"),
            Map.entry("heif", "image/heif"), Map.entry("avif", "image/avif"),
            Map.entry("mp4", "video/mp4"), Map.entry("mov", "video/quicktime"),
            Map.entry("m4v", "video/x-m4v"), Map.entry("webm", "video/webm"),
            Map.entry("3gp", "video/3gpp"), Map.entry("mkv", "video/x-matroska"),
            Map.entry("mp3", "audio/mpeg"), Map.entry("m4a", "audio/mp4"),
            Map.entry("aac", "audio/aac"), Map.entry("ogg", "audio/ogg"),
            Map.entry("pdf", "application/pdf"));

    /** قائمة فارغة تعني: كل أنواع الملفات. */
    static String[] mimeTypes(String[] accept) {
        Set<String> types = new LinkedHashSet<>();
        if (accept == null) return new String[0];
        for (String entry : accept) {
            if (entry == null) continue;
            // بعض المواقع تضع كل الأنواع في نص واحد مفصول بفواصل
            for (String raw : entry.split(",")) {
                String type = raw.trim().toLowerCase(Locale.ROOT);
                if (type.isEmpty()) continue;
                if (type.equals("*") || type.equals("*/*")) return new String[0];
                if (type.startsWith(".")) {
                    String mime = EXTENSIONS.get(type.substring(1));
                    if (mime == null) return new String[0]; // نوع لا نعرفه: نعرض كل الملفات
                    types.add(mime);
                } else if (type.contains("/")) {
                    types.add(type);
                }
            }
        }
        return types.toArray(new String[0]);
    }
}

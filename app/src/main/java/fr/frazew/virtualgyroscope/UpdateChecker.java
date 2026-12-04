package fr.frazew.virtualgyroscope;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.text.Html;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UpdateChecker {

    private static final String REPO_BASE =
            "https://github.com" + "/monimoniq39-design/SoftGyro";

    public static void checkForUpdates(Activity activity) {
        Toast.makeText(activity, "Buscando actualizaciones...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                // 1. Leemos releases.atom (no tiene limite de API 403)
                String atomXml = downloadText(REPO_BASE + "/releases.atom");

                // Extraemos el ultimo tag desde <id>tag:github.com,2008:Repository/.../TAG</id>
                Matcher tagMatcher = Pattern.compile("<id>tag:github\\.com,\\d+:Repository/\\d+/([^<]+)</id>").matcher(atomXml);
                if (!tagMatcher.find()) {
                    throw new Exception("No se encontraron versiones en GitHub");
                }
                String latestTag = tagMatcher.group(1).trim();

                // Extraemos las notas de la release si existen
                String notes = "Nueva versión lista para descargar.";
                Matcher contentMatcher = Pattern.compile("<content[^>]*>(.*?)</content>", Pattern.DOTALL).matcher(atomXml);
                if (contentMatcher.find()) {
                    String rawHtml = Html.fromHtml(contentMatcher.group(1)).toString();
                    notes = Html.fromHtml(rawHtml).toString().trim();
                }

                // 2. Buscamos el enlace directo del APK en expanded_assets
                String assetsHtml = downloadText(REPO_BASE + "/releases/expanded_assets/" + latestTag);
                Matcher apkMatcher = Pattern.compile("href=\"(/monimoniq39-design/SoftGyro/releases/download/[^\"]+\\.apk)\"").matcher(assetsHtml);

                String apkUrl = "";
                String apkName = "SoftGyro_" + latestTag + ".apk";
                if (apkMatcher.find()) {
                    apkUrl = "https://github.com" + apkMatcher.group(1);
                    apkName = apkUrl.substring(apkUrl.lastIndexOf('/') + 1);
                }

                String currentVersion = BuildConfig.VERSION_NAME;
                String finalApkUrl = apkUrl;
                String finalApkName = apkName;
                String finalNotes = notes;

                activity.runOnUiThread(() -> {
                    if (!latestTag.equalsIgnoreCase(currentVersion) && !finalApkUrl.isEmpty()) {
                        showUpdateDialog(activity, latestTag, finalNotes, finalApkUrl, finalApkName);
                    } else {
                        Toast.makeText(activity, "Ya tenés la última versión (" + currentVersion + ")", Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                final String errorMsg = e.getClass().getSimpleName() + ": " + e.getMessage();
                activity.runOnUiThread(() ->
                        Toast.makeText(activity, errorMsg, Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    private static String downloadText(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android)");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        int code = conn.getResponseCode();
        if (code != 200) {
            throw new Exception("HTTP " + code);
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        reader.close();
        return sb.toString();
    }

    private static void showUpdateDialog(Activity activity, String version, String notes, String url, String fileName) {
        new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("Nueva versión disponible: " + version)
                .setMessage(notes)
                .setPositiveButton("Descargar APK", (dialog, which) -> {
                    DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
                    request.setTitle("Descargando SoftGyro " + version);
                    request.setDescription("Actualización desde GitHub");
                    request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);

                    DownloadManager manager = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
                    if (manager != null) {
                        manager.enqueue(request);
                        Toast.makeText(activity, "Descargando en la carpeta Descargas...", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Más tarde", null)
                .show();
    }
}

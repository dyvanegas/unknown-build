package unknownbuild.arg;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;

import cpw.mods.fml.common.FMLLog;

/**
 * Creates the out-of-game ARG files inside unknown_build/. Only files in
 * that folder are ever created, and existing files are never overwritten.
 */
public final class ArgFiles {

    private static final String README_NAME = "LEEME_primero.txt";

    private static final String README_TEXT =
            "BUILD 422 - NOTA INTERNA\r\n"
          + "\r\n"
          + "Si esto abre, ya es tarde.\r\n"
          + "No borres nada.\r\n"
          + "\r\n"
          + "La rama 422 no se publico. Si estas leyendo esto es porque alguien\r\n"
          + "la abrio de nuevo, y el registro de sesiones ya no coincide con lo que\r\n"
          + "recuerdo haber guardado.\r\n"
          + "\r\n"
          + "Esperados: 2.\r\n"
          + "\r\n"
          + "- I.V.\r\n";

    private ArgFiles() {
    }

    public static void writeFirstRunFiles(File folder) {
        if (folder == null || !folder.isDirectory()) {
            return;
        }
        writeIfMissing(new File(folder, README_NAME), README_TEXT);
    }

    private static void writeIfMissing(File target, String text) {
        if (target.exists()) {
            return;
        }
        Writer out = null;
        try {
            out = new OutputStreamWriter(new FileOutputStream(target), "UTF-8");
            out.write(text);
        } catch (IOException e) {
            FMLLog.warning("[UNKNOWN BUILD] Could not write %s: %s", target.getName(), e.toString());
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}

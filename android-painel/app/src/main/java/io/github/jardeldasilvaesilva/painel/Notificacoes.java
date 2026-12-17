package io.github.jardeldasilvaesilva.painel;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

/**
 * Estrutura pronta para notificacoes do painel.
 * Hoje os alertas ao vivo aparecem com o painel aberto (pagina).
 * Push com o app fechado exige ligar o Firebase Cloud Messaging
 * (google-services.json + servico de mensagens + backend enviando);
 * quando ligar, o servico FCM chama mostrar() daqui.
 */
final class Notificacoes {
    static final String CANAL = "painel_alertas";

    static void criarCanal(Context ctx) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm =
            (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel canal = new NotificationChannel(
            CANAL, "Alertas do Painel do Jardel", NotificationManager.IMPORTANCE_DEFAULT);
        canal.setDescription("Alguém abriu, instalou ou voltou a usar seus aplicativos.");
        nm.createNotificationChannel(canal);
    }

    static void mostrar(Context ctx, String titulo, String texto) {
        criarCanal(ctx);
        Intent abrir = new Intent(ctx, MainActivity.class);
        abrir.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(
            ctx, 0, abrir,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(ctx, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(pi)
            .setAutoCancel(true);
        NotificationManager nm =
            (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify((int) (System.currentTimeMillis() % 100000), b.build());
    }
}

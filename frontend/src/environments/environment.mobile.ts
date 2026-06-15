/**
 * Build para Android.
 * Celular físico: IP de tu PC en la misma WiFi (ipconfig → Ethernet/Wi-Fi).
 * Emulador Android: usa http://10.0.2.2:8080 en lugar de la IP local.
 * El WebSocket se deriva automáticamente desde apiUrl (ws://.../ws/chat-native).
 */
export const environment = {
  production: true,
  apiUrl: 'http://192.168.1.121:8080/api',
  appName: 'GOFIX',
  slogan: 'Reparamos, conectamos y solucionamos.',
};

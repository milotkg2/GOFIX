import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'cl.gofix.app',
  appName: 'GOFIX',
  webDir: 'www',
  server: {
    // http evita Mixed Content al llamar API local sin HTTPS (Capacitor usa https por defecto)
    androidScheme: 'http',
  },
};

export default config;

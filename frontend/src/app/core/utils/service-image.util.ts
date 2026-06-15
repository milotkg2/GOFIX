const SERVICE_IMAGES: Record<string, string> = {

  'cambio de pantalla': 'assets/img/CambioPantalla.jpg',

  'cambio de bateria': 'assets/img/CambioBateria.jpg',

  'cambio de batería': 'assets/img/CambioBateria.jpg',

  'cambio de puerto de carga': 'assets/img/PuertoCarga.jpg',

  'diagnostico general': 'assets/img/Diagnostico.jpg',

  'diagnóstico general': 'assets/img/Diagnostico.jpg',

  'reparacion por agua': 'assets/img/ReparacionPorAgua.jpg',

  'reparación por agua': 'assets/img/ReparacionPorAgua.jpg',

  'limpieza interna': 'assets/img/Limpieza.jpg',

  'reparacion de parlante y microfono': 'assets/img/ParlanteMic.jpg',

  'reparación de parlante y micrófono': 'assets/img/ParlanteMic.jpg',

  'bano quimico': 'assets/img/BanoQuimico.jpg',

  'baño químico': 'assets/img/BanoQuimico.jpg',

};



export function getServiceImage(name: string): string {

  const normalized = name

    .toLowerCase()

    .normalize('NFD')

    .replace(/[\u0300-\u036f]/g, '');

  return SERVICE_IMAGES[normalized] || SERVICE_IMAGES[name.toLowerCase()] || 'assets/img/Otro.jpg';

}


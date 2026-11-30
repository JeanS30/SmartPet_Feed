#include <Servo.h>

// Pines según el circuito en Tinkercad
const int SERVO_PIN = 11;
const int LED_VERDE = 10;
const int LED_ROJO  = 9;
const int TRIG_PIN  = 7;
const int ECHO_PIN  = 6;

// Calibración del depósito (en cm)
const int DIST_LLENO = 5;   
const int DIST_VACIO = 25;  

Servo compuerta;

// Variable global que guarda el nivel actual (inicia en 100)
int nivelActual = 100; 

void setup() {
  Serial.begin(9600);

  pinMode(LED_VERDE, OUTPUT);
  pinMode(LED_ROJO, OUTPUT);
  pinMode(TRIG_PIN, OUTPUT);
  pinMode(ECHO_PIN, INPUT);

  compuerta.attach(SERVO_PIN);
  compuerta.write(0); // Compuerta cerrada al inicio
  
  actualizarLEDs(nivelActual);
}

void loop() {
  // Revisa si llegó un comando por el Monitor Serie
  if (Serial.available() > 0) {
    String comando = Serial.readStringUntil('\n');
    comando.trim(); 

    if (comando == "STATUS") {
      // Si el sensor físico marca vacío, actualizamos el nivel a 0
      int nivelSensor = medirNivel();
      if (nivelSensor == 0) nivelActual = 0; 

      String estado = (nivelActual > 0) ? "OK" : "VACIO";
      Serial.print("nivel=");
      Serial.print(nivelActual);
      Serial.print(",estado=");
      Serial.println(estado);
      actualizarLEDs(nivelActual);
    }
    else if (comando.startsWith("FEED:")) {
      int gramos = comando.substring(5).toInt();

      // Verifica si el sensor físico está muy lejos (vacío)
      int nivelSensor = medirNivel();
      if (nivelSensor == 0) nivelActual = 0;

      if (gramos <= 0) {
        Serial.println("ERR:GRAMOS");
      } else if (nivelActual == 0) {
        Serial.println("ERR:VACIO");
      } else {
        dispensar(gramos);
        
        // Restamos el nivel según los gramos (10g = 1%)
        int nivelConsumido = gramos / 10; 
        nivelActual -= nivelConsumido;
        if (nivelActual < 0) nivelActual = 0;

        // Respuesta completa
        Serial.print("OK:");
        Serial.print(gramos);
        Serial.print(",nivel=");
        Serial.println(nivelActual); 
        
        actualizarLEDs(nivelActual);
      }
    }
  }

  delay(100);
}

// Función corregida para medir nivel
int medirNivel() {
  digitalWrite(TRIG_PIN, LOW);
  delayMicroseconds(2);
  digitalWrite(TRIG_PIN, HIGH);
  delayMicroseconds(10);
  digitalWrite(TRIG_PIN, LOW);

  long duracion = pulseIn(ECHO_PIN, HIGH, 30000);
  if (duracion == 0) return 0; // Sin lectura = vacío

  int distancia = duracion * 0.034 / 2;
  
  // Corrección matemática para que no falle cerca del sensor
  if (distancia <= DIST_LLENO) return 100;
  if (distancia >= DIST_VACIO) return 0;
  
  int porcentaje = map(distancia, DIST_LLENO, DIST_VACIO, 100, 0);
  return constrain(porcentaje, 0, 100);
}

void actualizarLEDs(int nivel) {
  if (nivel > 0) {
    digitalWrite(LED_VERDE, HIGH);
    digitalWrite(LED_ROJO, LOW);
  } else {
    digitalWrite(LED_VERDE, LOW);
    digitalWrite(LED_ROJO, HIGH);
  }
}

void dispensar(int gramos) {
  compuerta.write(90);                 // Abre compuerta
  int tiempoMs = constrain(gramos * 30, 500, 3000); 
  delay(tiempoMs);
  compuerta.write(0);                  // Cierra compuerta
}

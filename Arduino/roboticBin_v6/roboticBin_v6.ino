#include <ESP32Servo.h>
#include <ThingSpeak.h>
#include <WiFi.h>

// ---- Pins ----
Servo motor;
Servo mot;
#define SERVO_SORT 32   // Servo for sorting waste
#define SERVO_DOOR 4    // Servo for door
#define METAL_PIN 15    // Metal detector

// Ultrasonic Non-metal (kutambua waste inayoingia)
#define TRIG_NONMETAL 13
#define ECHO_NONMETAL 14

// Ultrasonic Door
#define TRIG_DOOR 19
#define ECHO_DOOR 18

// Ultrasonic Level Non-metal
#define TRIG_LEVEL_NONMETAL 17
#define ECHO_LEVEL_NONMETAL 25

// Ultrasonic Level Metal
#define TRIG_LEVEL_METAL 21
#define ECHO_LEVEL_METAL 23

#define LED_WIFI 22

// ---- WiFi & ThingSpeak ----
const char* ssid     = "wifi";       // weka SSID yako
const char* password = "tumiayako";  // password ya WiFi yako
WiFiClient client;

unsigned long myChannelNumber = 2634942;       
const char * myWriteAPIKey = "8LG6F6T1JQ3MUCBK";

int mlango = 60; 
unsigned long lastUpdateTS = 0;

int getDistance(int trigPin, int echoPin) {
  digitalWrite(trigPin, LOW);
  delayMicroseconds(2);
  digitalWrite(trigPin, HIGH);
  delayMicroseconds(10);
  digitalWrite(trigPin, LOW);
  long duration = pulseIn(echoPin, HIGH);
  int distance = duration * 0.034 / 2;
  return distance;
}

void setup() {
  Serial.begin(115200);

  // Servo motors
  motor.attach(SERVO_SORT);
  mot.attach(SERVO_DOOR);

  // Pin modes
  pinMode(TRIG_NONMETAL, OUTPUT);
  pinMode(ECHO_NONMETAL, INPUT);

  pinMode(TRIG_DOOR, OUTPUT);
  pinMode(ECHO_DOOR, INPUT);

  pinMode(TRIG_LEVEL_NONMETAL, OUTPUT);
  pinMode(ECHO_LEVEL_NONMETAL, INPUT);

  pinMode(TRIG_LEVEL_METAL, OUTPUT);
  pinMode(ECHO_LEVEL_METAL, INPUT);

  pinMode(METAL_PIN, INPUT);
  pinMode(LED_WIFI, OUTPUT);

  // WiFi
  WiFi.begin(ssid, password);
  Serial.print("Connecting to WiFi");
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.println("\nWiFi connected");
  digitalWrite(LED_WIFI, HIGH);

  // ThingSpeak init
  ThingSpeak.begin(client);

  // Default servo positions
  motor.write(90);
  mot.write(180);
  delay(1000);
}

void loop() {
  // Soma door distance
  mlango = getDistance(TRIG_DOOR, ECHO_DOOR);

  // Soma metal detector
  int metal = digitalRead(METAL_PIN);

  // Soma ultrasonic inayo detect waste (non-metal distance)
  int distanceWaste = getDistance(TRIG_NONMETAL, ECHO_NONMETAL);
  delay(100);
  metal = digitalRead(METAL_PIN);
  delay(100);
  // Soma ultrasonic za level
  int distanceNonMetal = getDistance(TRIG_LEVEL_NONMETAL, ECHO_LEVEL_NONMETAL);
  int distanceMetal    = getDistance(TRIG_LEVEL_METAL, ECHO_LEVEL_METAL);
  delay(100);
  metal = digitalRead(METAL_PIN);
  delay(100);

  if (distanceNonMetal > 33) distanceNonMetal = 33;
  if (distanceMetal > 33) distanceMetal = 33;

  int levelNonMetal = 100 - (distanceNonMetal * 100 / 33);
  int levelMetal    = 100 - (distanceMetal * 100 / 33);

  // ---------- Sorting Logic ----------
  if (metal == HIGH) {
    Serial.println("Metal waste detected");
    motor.write(0);      // fungua upande wa metal
    delay(1500);
    motor.write(90);     // rudi neutral
  }
  else if (distanceWaste < 18 && metal == LOW) {
    Serial.println("Non-metal waste detected");
    motor.write(180);    // fungua upande wa non-metal
    delay(1500);
    motor.write(90);     // rudi neutral
  }

  // ---------- Door Logic ----------
  if (mlango <= 35 && (levelNonMetal < 85 || levelMetal < 89)) {
    Serial.println("Opening door...");
    mot.write(90);  // fungua mlango
    delay(1500);
  } else {
    mot.write(180); // funga mlango
  }

  // ---------- Report Levels ----------
  Serial.println("Non-metal waste level: " + String(levelNonMetal) + "%");
  Serial.println("Metal waste level: " + String(levelMetal) + "%");
  Serial.println("Door distance: " + String(mlango));
  Serial.println("Metal sensor: " + String(metal));
  Serial.println("-----------");

  // ---------- ThingSpeak Update ----------
  if (millis() - lastUpdateTS > 20000) { // update kila 20s
    ThingSpeak.setField(1, levelMetal);
    ThingSpeak.setField(2, levelNonMetal);

    int httpCode = ThingSpeak.writeFields(myChannelNumber, myWriteAPIKey);

    if (httpCode == 200) {
      Serial.println("Data sent to ThingSpeak successfully!");
    } else {
      Serial.println("Problem sending data. HTTP error code: " + String(httpCode));
    }

    lastUpdateTS = millis();
  }

  delay(200);
}

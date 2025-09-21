#include <WiFi.h>
#include <HTTPClient.h>
#include "DHT.h"
#include <ESP32Servo.h>   // tumia ESP32Servo
#include <ArduinoJson.h>

#define DHTPIN 32
#define DHTTYPE DHT11
#define FAN_PIN 14
#define LIGHT_PIN 13
#define DOOR_PIN  27  // servo connected to this pin

DHT dht(DHTPIN, DHTTYPE);
Servo myServo;

String server = "";
int num = 0;
const char* ssid = "CODER";
const char* password = "01mudrikcoder";

void setup() {
  Serial.begin(115200);

  pinMode(FAN_PIN, OUTPUT);
  pinMode(LIGHT_PIN, OUTPUT);

  // Attach servo kwa ESP32
  myServo.attach(DOOR_PIN);  // 500–2400 µs pulse width range
  myServo.write(90); // mlango umefungwa mwanzo
  digitalWrite(FAN_PIN,HIGH);

  dht.begin();

  WiFi.begin(ssid, password);
  Serial.print("Connecting to WiFi...");
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.println("\n✅ Connected to WiFi!");

  // Jaribu kuvuta domain mpaka ipatikane
  while (server == "") {
    server = fetchDomainFromThingspeak();
    if (server != "") {
      Serial.println("✅ Domain fetched: " + server);
    } else {
      Serial.println("⚠️ Failed to fetch domain, retrying...");
      delay(3000); // subiri kidogo kisha jaribu tena
    }
  }

  Serial.println("🚀 Using server: " + server);

}

void loop() {
  if (WiFi.status() == WL_CONNECTED && server != "") {
      sendTemperatureHumidity();
      fetchDeviceStatus();
  }
  delay(2000);
}

void sendTemperatureHumidity() {
  float temp = dht.readTemperature();
  float hum = dht.readHumidity();

  if (isnan(temp) || isnan(hum)) {
    Serial.println("Failed to read from DHT sensor!");
    return;
  }

  HTTPClient http;
  String url = server + "/api/mc/tem-status?temp=" + String(temp) + "&hum=" + String(hum);
  http.begin(url);
  http.addHeader("Content-Type", "application/json");

  int httpResponseCode = http.PUT("");
  if (httpResponseCode > 0) {
    Serial.println("Temp/Hum sent: " + String(temp) + " / " + String(hum));
  } else {
    Serial.println("Error sending data: " + String(httpResponseCode));
  }
  http.end();
}

void fetchDeviceStatus() {
  HTTPClient http;
  String url = server + "/api/mc/device-status";
  http.begin(url);
  int httpResponseCode = http.GET();

  if (httpResponseCode == 200) {
    String payload = http.getString();
    Serial.println("Device Status: " + payload);

    if (payload.indexOf("\"fanOn\":true") >= 0) {
      digitalWrite(FAN_PIN, LOW);
    } else {
      digitalWrite(FAN_PIN, HIGH);
    }

    if (payload.indexOf("\"lightOn\":true") >= 0) {
      digitalWrite(LIGHT_PIN, HIGH);
    } else {
      digitalWrite(LIGHT_PIN, LOW);
    }

    if (payload.indexOf("\"doorStatus\":true") >= 0) {
      if(num == 0){
        openDoor();
        num = 1;
      }
      
    } else {
      if(num == 1){
        closeDoor();
        num = 0;
      }
      
    }
  } else {
    Serial.println("Failed to fetch status: " + String(httpResponseCode));
  }
  http.end();
}

void openDoor() {
  for (int pos = 90; pos <= 180; pos ++) {
    myServo.write(pos);
    delay(10);  // speed ya kufungua
  }
  delay(500);
  myServo.write(180);
  
}

void closeDoor() {
  for (int pos = 180; pos >= 90; pos --) {
    myServo.write(pos);
    delay(10); // speed ya kufunga
  }
  delay(500);
  myServo.write(90);
  
}

String fetchDomainFromThingspeak() {
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("⚠️ WiFi not connected!");
    return "";
  }

  HTTPClient http;
  String url = "https://api.thingspeak.com/channels/2653317/feeds.json?api_key=YHEJKMD4TPE7L5DL&results=1";
  http.begin(url);

  int httpResponseCode = http.GET();
  if (httpResponseCode == 200) {
    String payload = http.getString();
    Serial.println("📩 Response: " + payload);

    // Parse JSON
    DynamicJsonDocument doc(1024);
    DeserializationError error = deserializeJson(doc, payload);
    if (!error) {
      JsonArray feeds = doc["feeds"].as<JsonArray>();
      if (feeds.size() > 0) {
        String domain = feeds[0]["field1"].as<String>();
        http.end();
        return domain;
      }
    } else {
      Serial.println("❌ JSON parse error");
    }
  } else {
    Serial.println("❌ HTTP GET failed, code: " + String(httpResponseCode));
  }

  http.end();
  return "";
}
